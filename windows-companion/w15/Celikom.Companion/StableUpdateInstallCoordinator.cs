namespace Celikom.Companion;

/// <summary>
/// W124/W140: the single production stable-update transaction. Signed feed
/// discovery and package staging run in the background during playback. The
/// verified package is retained until the existing strict safe-point gate
/// allows the Supervisor-controlled in-place installation.
/// </summary>
public static class StableUpdateInstallCoordinator
{
    public sealed record Context(
        bool BridgeEnabled,
        bool YandexProcessRunning,
        bool PlaybackStateKnown,
        bool InstallerBusy,
        bool HasSession,
        bool NativeWasInstalled,
        bool BridgeResponds = false);

    public enum Outcome
    {
        TrustNotConfigured,
        Deferred,
        DownloadedWaitingForSafePoint,
        NoUpdate,
        PendingTransaction,
        SupervisorNotReady,
        InstallerLaunchFailed,
        InstallerStarted,
        Failed
    }

    public sealed record Result(
        Outcome Outcome,
        Version? TargetVersion = null,
        string? DiagnosticCode = null);

    public static async Task<Result> CheckAndInstallAsync(
        Func<Context> getContext,
        CancellationToken cancellationToken = default,
        bool installRequested = false, bool pendingOnly = false, bool backgroundStartup = false,
        IProgress<StableUpdateDownloadProgress>? downloadProgress = null,
        Action<StableUpdateManifestVerifier.VerifiedRelease>? releaseObserved = null)
    {
        ArgumentNullException.ThrowIfNull(getContext);
        if (!OperatingSystem.IsWindows())
            return new(Outcome.Failed, null, "STABLE_UPDATE_CHECK_FAILED");
        if (!StableUpdateTrustConfiguration.TryGetProduction(out var trust) ||
            trust is null)
            return new(Outcome.TrustNotConfigured);

        // This gate deliberately ignores active playback. Only another
        // installer/integration operation may suppress background discovery.
        if (!CanDownload(getContext()) || (pendingOnly && !CanInstall(getContext())))
            return new(Outcome.Deferred);

        StableUpdatePackageStager.VerifiedInstaller? staged = null;
        StableUpdateRollbackJournal.Record? record = null;
        var journalPhase = StableUpdateRollbackJournal.Phase.Prepared;
        var keepPendingPackage = false;
        var root = StableUpdateRollbackJournal.DefaultPrivateRoot;

        try
        {
            // Authenticate the currently installed version and all companion
            // payloads without downloading its installer. This gives us the
            // anti-downgrade sequence even before the first LKG bootstrap.
            var installedRelease =
                await StableUpdateBootstrapper.FetchInstalledManifestReleaseAsync(
                    trust.OfficialOrigin, trust.ManifestPublicKeyDer, cancellationToken);

            var lastAcceptedSequence = installedRelease.Sequence;
            var hasLastKnownGood = false;
            StableUpdateRollbackJournal.CachedVerifiedPackage? verifiedBase = null;
            try
            {
                var cached = StableUpdateRollbackJournal.GetLastKnownGood(
                    root, trust.ManifestPublicKeySha256);
                if (cached.Release.Version != AppUpdateManager.RunningVersion ||
                    cached.Release.Sequence != installedRelease.Sequence)
                {
                    // A manual upgrade may leave a perfectly verified but older
                    // LKG cache. Its 80 MB replacement must not block checking
                    // or staging the next signed release while Yandex is playing.
                    if (!StableUpdateRecoveryPreparationPolicy.CanStageWithStaleBase(
                            cached.Release.Version, cached.LastAcceptedSequence,
                            installedRelease.Version, installedRelease.Sequence))
                        return new(Outcome.PendingTransaction, null,
                            "STABLE_UPDATE_STALE_BASE_ROLLBACK_REJECTED");
                    lastAcceptedSequence = Math.Max(
                        lastAcceptedSequence, cached.LastAcceptedSequence);
                    DiagnosticLog.Record("STABLE_UPDATE_RECOVERY_DOWNLOAD_ALLOWED");
                }
                else
                {
                    lastAcceptedSequence = Math.Max(
                        cached.LastAcceptedSequence, cached.Release.Sequence);
                    verifiedBase = cached;
                    hasLastKnownGood = true;
                }
            }
            catch (IOException e) when (e.Message == "STABLE_ROLLBACK_RECORD_MISSING")
            {
                // First signed bootstrap: the immutable current-version
                // manifest supplies the monotonic sequence until LKG is seeded.
            }

            catch (IOException e) when (e.Message == "STABLE_ROLLBACK_LAST_KNOWN_GOOD_NOT_READY")
            {
                var old = StableUpdateRollbackJournal.Read(root);
                // If the previous Supervisor died, a stale ticket must not
                // permanently prevent the *next* signed update. The current
                // installed image and immutable manifest were just verified.
                if (!getContext().InstallerBusy &&
                    StableUpdateRollbackJournal.TryExpireStaleWithoutDowngrade(
                        root, trust.ManifestPublicKeySha256, installedRelease,
                        DateTimeOffset.UtcNow))
                {
                    old = StableUpdateRollbackJournal.Read(root);
                    DiagnosticLog.Record("STABLE_UPDATE_STALE_JOURNAL_EXPIRED_NO_ROLLBACK");
                }
                if (old.State == StableUpdateRollbackJournal.Phase.ManualRecovery &&
                    StableUpdateRollbackJournal.IsVerifiedRecoveryImage(
                        old, installedRelease, trust.ManifestPublicKeySha256))
                {
                    // A previous attempt is over. Keep its failure evidence,
                    // but do not freeze this verified installation at that version.
                    // The consumed failed target sequence still cannot be replayed.
                    verifiedBase = StableUpdateRollbackJournal.GetVerifiedManualRecoveryBase(
                        root, trust.ManifestPublicKeySha256, installedRelease);
                    lastAcceptedSequence = Math.Max(
                        verifiedBase.LastAcceptedSequence, verifiedBase.Release.Sequence);
                    hasLastKnownGood = true;
                    DiagnosticLog.Record("STABLE_UPDATE_RECOVERED_VERIFIED_CURRENT_NO_ROLLBACK");
                }
                else
                {
                    // Existing manual upgrade to a strictly newer signed image
                    // may seed a new base even if an older transaction failed.
                    if (!StableUpdateRollbackJournal.CanReseedAfterManualUpgrade(old,
                            installedRelease.Version, installedRelease.Sequence,
                            trust.ManifestPublicKeySha256))
                        return new(Outcome.PendingTransaction, null, "STABLE_UPDATE_BLOCKED_PENDING_JOURNAL");
                    // ManualRecovery may contain the *older* 68→69 ticket,
                    // while the actual signed 71 installation is healthy.
                    // Never make an 80 MB LKG re-seed a prerequisite for
                    // discovering/downloading a newer signed release during
                    // Yandex playback. Only *installation* needs that base.
                    var recoveryDecision = StableUpdateManualRecoveryPolicy.Decide(
                        pendingOnly, CanInstall(getContext()));
                    if (recoveryDecision == StableUpdateManualRecoveryPolicy.Decision.Defer)
                        return new(Outcome.Deferred, null,
                            "STABLE_UPDATE_RECOVERY_BASE_DEFERRED");
                    // Stage the newer signed package first. Even a safe startup
                    // must not spend its short prelaunch window downloading a
                    // previous installer before validating the pending target.
                    // Anti-downgrade includes the consumed failed sequence.
                    lastAcceptedSequence = Math.Max(lastAcceptedSequence,
                        old.TargetSequence);
                    DiagnosticLog.Record("STABLE_UPDATE_RECOVERY_DOWNLOAD_ALLOWED");
                }
            }

            if (!CanDownload(getContext()))
                return new(Outcome.Deferred);

            var latest = await StableUpdateManifestFetcher.FetchSignedIfNewerAsync(
                trust.OfficialOrigin, trust.ManifestPublicKeyDer,
                AppUpdateManager.RunningVersion, lastAcceptedSequence,
                cancellationToken);
            if (latest is null)
            {
                StableUpdatePackageStager.CleanupPendingPackages();
                // Seed the initial rollback image only when the strict safe
                // point is available. This never blocks music or installs.
                if (!pendingOnly && !hasLastKnownGood && CanDownload(getContext()))
                {
                    try
                    {
                        await StableUpdateBootstrapper.EnsureInitialLastKnownGoodAsync(
                            trust.OfficialOrigin, trust.ManifestPublicKeyDer,
                            trust.ManifestPublicKeySha256, cancellationToken,
                            downloadProgress, StableUpdateDownloadPurpose.RecoveryPackage);
                        DiagnosticLog.Record("STABLE_UPDATE_RECOVERY_BASE_READY");
                    }
                    catch (OperationCanceledException) when (cancellationToken.IsCancellationRequested)
                    {
                        throw;
                    }
                    catch
                    {
                        // Lack of a cached previous installer is not an OTA
                        // discovery failure; retry at the next background poll.
                        DiagnosticLog.Record("STABLE_UPDATE_RECOVERY_BASE_DEFERRED");
                    }
                }
                return new(Outcome.NoUpdate);
            }

            if (!CanDownload(getContext()))
                return new(Outcome.Deferred);

            releaseObserved?.Invoke(latest);

            // The package is fully manifest-SHA-256/PE verified before it
            // enters the durable pending cache. A later pass re-verifies it
            // against the freshly authenticated latest manifest.
            staged = pendingOnly
                ? StableUpdatePackageStager.TryReusePending(latest)
                : await StableUpdatePackageStager.FetchOrReusePendingAsync(latest, cancellationToken, downloadProgress);
            if (staged is null) return new(Outcome.Deferred);
            if (pendingOnly && !hasLastKnownGood)
            {
                // Starting Windows should never synchronously download the
                // previous 80 MB setup. The background scheduler will cache
                // that signed base without touching playback; try next launch.
                keepPendingPackage = true;
                return new(Outcome.Deferred, latest.Version,
                    "STABLE_UPDATE_RECOVERY_BASE_DEFERRED");
            }
            if (!installRequested)
            {
                keepPendingPackage = true;
                if (!hasLastKnownGood && CanDownload(getContext()))
                {
                    try
                    {
                        // Only the signed *download* happens during playback.
                        // Installer launch still requires the strict safe gate.
                        await StableUpdateBootstrapper.EnsureInitialLastKnownGoodAsync(
                            trust.OfficialOrigin, trust.ManifestPublicKeyDer,
                            trust.ManifestPublicKeySha256, cancellationToken,
                            downloadProgress, StableUpdateDownloadPurpose.RecoveryPackage);
                        DiagnosticLog.Record("STABLE_UPDATE_RECOVERY_BASE_READY");
                    }
                    catch (OperationCanceledException) when (cancellationToken.IsCancellationRequested)
                    {
                        throw;
                    }
                    catch
                    {
                        // A failed base cache must not erase the validated
                        // future target; retry independently next check.
                        DiagnosticLog.Record("STABLE_UPDATE_RECOVERY_BASE_DEFERRED");
                    }
                }
                return new(Outcome.DownloadedWaitingForSafePoint, latest.Version,
                    "STABLE_UPDATE_DOWNLOADED_WAITING_FOR_SAFE_POINT");
            }

            if (!CanInstall(getContext()))
            {
                keepPendingPackage = true;
                return new(Outcome.DownloadedWaitingForSafePoint, latest.Version,
                    "STABLE_UPDATE_DOWNLOADED_WAITING_FOR_SAFE_POINT");
            }

            // Initial LKG bootstrap is intentionally deferred until Yandex is
            // idle; its download is not allowed to interrupt playback either.
            var lastKnownGood = verifiedBase ??
                await StableUpdateBootstrapper.EnsureInitialLastKnownGoodAsync(
                    trust.OfficialOrigin, trust.ManifestPublicKeyDer,
                    trust.ManifestPublicKeySha256, cancellationToken,
                    downloadProgress, StableUpdateDownloadPurpose.RecoveryPackage);

            // Bootstrap can take time. If Yandex started meanwhile, retain the
            // verified pending package and retry only at a later safe point.
            if (!CanInstall(getContext()))
            {
                keepPendingPackage = true;
                return new(Outcome.DownloadedWaitingForSafePoint, latest.Version,
                    "STABLE_UPDATE_DOWNLOADED_WAITING_FOR_SAFE_POINT");
            }

            StableUpdatePackageStager.VerifyInstaller(
                staged.Path, latest);

            cancellationToken.ThrowIfCancellationRequested();
            record = StableUpdateRollbackJournal.PrepareManifestVerified(
                root,
                lastKnownGood.Release,
                lastKnownGood.InstallerPath,
                latest,
                staged.Path,
                trust.ManifestPublicKeySha256,
                AppUpdateManager.RunningVersion,
                DateTimeOffset.UtcNow,
                getContext().HasSession,
                getContext().NativeWasInstalled);

            // The durable DPAPI transaction now owns byte-identical verified
            // previous and target installers. The pending cache can be removed.
            keepPendingPackage = false;

            if (!await StableUpdateSupervisorLauncher.StartAsync(record, CancellationToken.None))
            {
                TryAdvance(record.Id, StableUpdateRollbackJournal.Phase.Prepared,
                    StableUpdateRollbackJournal.Phase.ManualRecovery);
                return new(Outcome.SupervisorNotReady, latest.Version,
                    "STABLE_UPDATE_SUPERVISOR_FAILED");
            }

            // The helper is alive and has validated its DPAPI journal and image.
            // Recheck safety after the async handshake; no await follows this check.
            if (!CanInstall(getContext()))
            {
                TryAdvance(record.Id, StableUpdateRollbackJournal.Phase.Prepared,
                    StableUpdateRollbackJournal.Phase.ManualRecovery);
                return new(Outcome.Deferred, latest.Version,
                    "STABLE_UPDATE_SAFE_POINT_LOST_DURING_HANDSHAKE");
            }

            StableUpdateRollbackJournal.Advance(
                root, record.Id, StableUpdateRollbackJournal.Phase.Prepared,
                StableUpdateRollbackJournal.Phase.InstallerStarted);
            journalPhase = StableUpdateRollbackJournal.Phase.InstallerStarted;

            var targetInstaller = StableUpdateRollbackJournal.GetTargetInstallerPath(
                root, record.Id);
            StableUpdatePackageStager.VerifyInstaller(
                targetInstaller, latest);

            try
            {
                AppUpdateManager.MarkPending(latest.Version);
                AppUpdateManager.LaunchManifestVerified(
                    targetInstaller, record.Id, latest, trust.ManifestPublicKeySha256, backgroundStartup);
            }
            catch
            {
                AppUpdateManager.ClearPending();
                TryAdvance(record.Id, journalPhase,
                    StableUpdateRollbackJournal.Phase.ManualRecovery);
                return new(Outcome.InstallerLaunchFailed, latest.Version,
                    "STABLE_UPDATE_INSTALL_LAUNCH_FAILED");
            }

            return new(Outcome.InstallerStarted, latest.Version);
        }
        catch (OperationCanceledException) when (cancellationToken.IsCancellationRequested)
        {
            if (record is not null)
                TryAdvance(record.Id, journalPhase,
                    StableUpdateRollbackJournal.Phase.ManualRecovery);
            else if (staged is not null)
                keepPendingPackage = true;
            throw;
        }
        catch (Exception e) when (IsPendingTransaction(e))
        {
            if (record is not null)
                TryAdvance(record.Id, journalPhase,
                    StableUpdateRollbackJournal.Phase.ManualRecovery);
            else if (staged is not null)
                keepPendingPackage = true;
            return new(Outcome.PendingTransaction, null, "STABLE_UPDATE_BLOCKED_PENDING_JOURNAL");
        }
        catch
        {
            if (record is not null)
                TryAdvance(record.Id, journalPhase,
                    StableUpdateRollbackJournal.Phase.ManualRecovery);
            else if (staged is not null)
                keepPendingPackage = true;
            return new(Outcome.Failed, null, "STABLE_UPDATE_CHECK_FAILED");
        }
        finally
        {
            if (staged is not null && !keepPendingPackage)
                StableUpdatePackageStager.CleanupStagedPackage(staged);
        }
    }

    private static bool CanDownload(Context context) =>
        StableUpdateInstallSafety.CanDownload(context.InstallerBusy);

    private static bool CanInstall(Context context) =>
        StableUpdateInstallSafety.CanInstall(
            context.BridgeEnabled,
            context.YandexProcessRunning,
            context.PlaybackStateKnown,
            context.InstallerBusy);

    private static bool IsPendingTransaction(Exception error) =>
        error.Message.Contains("LAST_KNOWN_GOOD_NOT_READY", StringComparison.Ordinal) ||
        error.Message.Contains("PENDING_EXISTS", StringComparison.Ordinal) ||
        error.Message.Contains("TRANSACTION_ALREADY_ACTIVE", StringComparison.Ordinal);

    private static void TryAdvance(
        Guid id, StableUpdateRollbackJournal.Phase expected,
        StableUpdateRollbackJournal.Phase next)
    {
        try
        {
            StableUpdateRollbackJournal.Advance(
                StableUpdateRollbackJournal.DefaultPrivateRoot, id, expected, next);
        }
        catch { /* A newer Supervisor phase always wins; never overwrite it. */ }
    }
}

internal static class StableUpdateManualRecoveryPolicy
{
    internal enum Decision { Defer, StageSignedUpdate }

    // The signed installed image and failed journal have been checked.
    // Stage first; do not download 80 MB of previous setup on startup.
    internal static Decision Decide(bool pendingOnly, bool canInstall) =>
        pendingOnly && !canInstall ? Decision.Defer : Decision.StageSignedUpdate;
}

internal static class StableUpdateRecoveryPreparationPolicy
{
    // Never stage when the stored accepted sequence is ahead of the actual
    // signed installed image: a manual downgrade must fail closed.
    internal static bool CanStageWithStaleBase(
        Version cachedVersion, long acceptedSequence,
        Version installedVersion, long installedSequence) =>
        cachedVersion is not null && installedVersion is not null &&
        installedVersion > cachedVersion && installedSequence > acceptedSequence;
}
