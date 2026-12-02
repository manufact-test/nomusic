using System.Buffers;
using System.Security.Cryptography;
using System.Text.Json;

namespace Celikom.Companion;

/// <summary>
/// W155 durable, user-scoped DPAPI record for the in-place stable updater.
/// No installer is executed by this class. Production callers use
/// PrepareManifestVerified, which verifies and hash-binds both packages before
/// retaining byte-identical previous and target installers for the independent Supervisor.
/// </summary>
public static class StableUpdateRollbackJournal
{
    public enum Phase
    {
        Prepared, InstallerStarted, NewAppObserved, Healthy,
        RollbackNeeded, RollbackStarted, Restored, ManualRecovery, Seeded
    }

    public enum Decision { Wait, AcceptNewVersion, RequestRollback, ManualRecovery }

    public sealed record HealthEvidence(
        bool ExactVerifiedNewExe, bool BridgeResponds,
        bool SessionPreserved, bool NativeIntegrationConsistent);

    public sealed record Record(
        int Schema, Guid Id, Phase State, string PreviousVersion,
        string TargetVersion, string PreviousSha256, string TargetSha256,
        string ManifestPublicKeySha256, long PreviousSize, long PreviousSequence,
        long TargetSequence, long DeadlineUnix, int RollbackAttempts,
        bool ExpectedSession, bool NativeWasInstalled,
        string SessionIdentitySha256 = "",
        string PreviousApplicationSha256 = "", string TargetApplicationSha256 = "",
        string PreviousNativeHostSha256 = "", string TargetNativeHostSha256 = "",
        string PreviousRendererSha256 = "", string TargetRendererSha256 = "",
        string PreviousSupervisorSha256 = "", string TargetSupervisorSha256 = "",
        long TargetSize = 0);

    private const string TicketName = "stable-update-rollback.dpapi";
    public static string DefaultPrivateRoot => Path.Combine(
        Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
        "CELIKOM", "Windows", "StableRollback");
    private const string PreviousName = "previous-verified-setup.exe";
    private const string TargetName = "target-verified-setup.exe";
    public static string GetSnapshotDirectory(string privateRoot, Guid transaction)
    {
        if (transaction == Guid.Empty)
            throw new IOException("STABLE_ROLLBACK_TRANSACTION_INVALID");
        return Path.Combine(FullRoot(privateRoot), transaction.ToString("N"));
    }

    public static string GetTargetInstallerPath(string privateRoot, Guid transaction) =>
        Path.Combine(GetSnapshotDirectory(privateRoot, transaction), TargetName);

    public static bool IsAllowedTransition(Phase from, Phase to) => Allowed(from, to);
    private static readonly byte[] Purpose =
        System.Text.Encoding.UTF8.GetBytes("CELIKOM.Windows.StableRollback.W109.v2");

    /// <summary>
    /// Validates both manifest-verified installers before writing a transaction.
    /// A prior installed app is NOT automatically a trusted rollback package:
    /// retain a separate verified manifest-verified installer with the correct version.
    /// </summary>
    public static Record PrepareManifestVerified(
        string privateRoot, StableUpdateManifestVerifier.VerifiedRelease previous,
        string previousInstaller,
        StableUpdateManifestVerifier.VerifiedRelease target, string targetInstaller,
        string pinnedManifestPublicKeySha256, Version runningVersion,
        DateTimeOffset now, bool hasSession, bool nativeWasInstalled)
    {
        // Capture the EXISTING account/installation identity before the
        // installer can replace any files. Never create a new DPAPI session.
        var identity = hasSession
            ? SignedUpdateSessionIdentity.ReadExistingFingerprint()
            : "";
        if (hasSession && identity is null)
            throw new IOException("STABLE_ROLLBACK_EXISTING_SESSION_UNREADABLE");
        return PrepareCore(privateRoot, previous, previousInstaller, target,
            targetInstaller, pinnedManifestPublicKeySha256, runningVersion, now,
            hasSession, nativeWasInstalled,
            StableUpdatePackageStager.VerifyInstaller, identity ?? "");
    }

    // CI-only verifier seam; real entry point above always calls the full
    // SHA256 + manifest SHA-256 + PE identity verifier.
    internal static Record PrepareCore(
        string privateRoot, StableUpdateManifestVerifier.VerifiedRelease previous,
        string previousInstaller,
        StableUpdateManifestVerifier.VerifiedRelease target, string targetInstaller,
        string pinnedManifestPublicKeySha256, Version runningVersion,
        DateTimeOffset now, bool hasSession, bool nativeWasInstalled,
        Action<string, StableUpdateManifestVerifier.VerifiedRelease> verify,
        string sessionIdentitySha256 = "")
    {
        RequireWindows();
        // When there was an existing login, its identity witness is
        // mandatory even for synthetic CI transactions. No silent bypass.
        if (hasSession && !ValidSha(sessionIdentitySha256) ||
            !hasSession && sessionIdentitySha256.Length != 0)
            throw new IOException("STABLE_ROLLBACK_SESSION_FINGERPRINT_INVALID");
        if (previous.Version != runningVersion ||
            target.Version <= previous.Version ||
            target.Sequence <= previous.Sequence ||
            target.RollbackFrom != null || previous.RollbackFrom != null ||
            !ValidSha(previous.Sha256) || !ValidSha(target.Sha256) ||
            !ValidSha(pinnedManifestPublicKeySha256) ||
            !ValidSha(previous.ApplicationSha256) || !ValidSha(target.ApplicationSha256) ||
            !ValidSha(previous.NativeHostSha256) || !ValidSha(target.NativeHostSha256) ||
            !ValidSha(previous.RendererSha256) || !ValidSha(target.RendererSha256) ||
            !ValidSha(previous.SupervisorSha256) || !ValidSha(target.SupervisorSha256) ||
            previous.PackageSize is < 10_000 or > 125_000_000 ||
            target.PackageSize is < 10_000 or > 125_000_000 ||
            previous.Sequence <= 0 || target.Sequence <= 0 ||
            now > target.ExpiresAt)
            throw new IOException("STABLE_ROLLBACK_PLAN_INVALID");
        verify(previousInstaller, previous);
        verify(targetInstaller, target);
        var root = FullRoot(privateRoot);
        Directory.CreateDirectory(root);
        using var exclusive = AcquireLock(root);
        Guid? supersededSnapshotId = null;
        var preserveFailedJournal = false;
        if (File.Exists(JournalPath(root)))
        {
            // A failed update must never block a strictly newer signed release.
            // ManualRecovery may be superseded ONLY when the current running
            // version is byte-identical to one of the retained signed images.
            var previousTransaction = ReadRecord(root);
            preserveFailedJournal = previousTransaction.State == Phase.ManualRecovery &&
                IsVerifiedRecoveryImage(previousTransaction, previous, pinnedManifestPublicKeySha256) &&
                Version.TryParse(previousTransaction.TargetVersion, out var failedVersion) &&
                target.Version > failedVersion && target.Sequence > previousTransaction.TargetSequence;
            if (!preserveFailedJournal &&
                previousTransaction.State is not (Phase.Seeded or Phase.Healthy or Phase.Restored))
                throw new IOException("STABLE_ROLLBACK_PENDING_EXISTS");
            supersededSnapshotId = previousTransaction.Id;
        }

        var identifier = Guid.NewGuid();
        var snapshot = Path.Combine(root, identifier.ToString("N"));
        Directory.CreateDirectory(snapshot);
        var copiedPrevious = Path.Combine(snapshot, PreviousName);
        var copiedTarget = Path.Combine(snapshot, TargetName);
        try
        {
            // Preserve a late-confirmed rollback incident even after the
            // subsequent update's old snapshot has been safely retired.
            if (supersededSnapshotId is Guid restoredId)
            {
                // Immutable audit evidence remains even when a later release
                // succeeds; never forge Healthy or erase failed history.
                var originalEvidence = Path.Combine(root, restoredId.ToString("N"),
                    "late-restoration-original.dpapi");
                if (preserveFailedJournal)
                    File.Copy(JournalPath(root),
                        Path.Combine(snapshot, "superseded-manual-recovery.dpapi"),
                        overwrite: false);
                else if (File.Exists(originalEvidence))
                    File.Copy(originalEvidence,
                        Path.Combine(snapshot, "superseded-manual-recovery.dpapi"),
                        overwrite: false);
            }
            CopyVerifiedImage(previousInstaller, copiedPrevious, previous.PackageSize, previous.Sha256);
            CopyVerifiedImage(targetInstaller, copiedTarget, target.PackageSize, target.Sha256);
            verify(copiedPrevious, previous);
            verify(copiedTarget, target);
            var record = new Record(3, identifier, Phase.Prepared,
                previous.Version.ToString(4), target.Version.ToString(4),
                previous.Sha256, target.Sha256, pinnedManifestPublicKeySha256,
                previous.PackageSize, previous.Sequence, target.Sequence,
                now.AddMinutes(10).ToUnixTimeSeconds(), 0,
                hasSession, nativeWasInstalled, sessionIdentitySha256,
                previous.ApplicationSha256, target.ApplicationSha256,
                previous.NativeHostSha256, target.NativeHostSha256,
                previous.RendererSha256, target.RendererSha256,
                previous.SupervisorSha256, target.SupervisorSha256,
                TargetSize: target.PackageSize);
            WriteRecord(root, record);
            // The new transaction now owns a byte-identical previous package
            // and a verified target package. Only after its DPAPI journal is
            // durable may the superseded snapshot be discarded.
            if (supersededSnapshotId is Guid oldId && oldId != identifier)
            {
                var oldSnapshot = Path.Combine(root, oldId.ToString("N"));
                try
                {
                    if (Directory.Exists(oldSnapshot) &&
                        (File.GetAttributes(oldSnapshot) & FileAttributes.ReparsePoint) == 0)
                        Directory.Delete(oldSnapshot, recursive: true);
                }
                catch { /* The new journal and snapshot are already complete. */ }
            }
            return record;
        }
        catch
        {
            try { Directory.Delete(snapshot, recursive: true); } catch { }
            throw;
        }
    }

    // DPAPI records are atomically replaced. Readers of this snapshot never
    // contend for the previous supervisor's exclusive transaction lock.
    public static Record ReadSnapshot(string privateRoot)
    {
        RequireWindows();
        var root = FullRoot(privateRoot);
        EnsureNoReparseAncestors(root);
        return ReadRecord(root);
    }

    public static Record Read(string privateRoot)
    {
        RequireWindows();
        var root = FullRoot(privateRoot);
        using var exclusive = AcquireLock(root);
        return ReadRecord(root);
    }

    /// <summary>
    /// Seeds the first signed rollback package for this exact installed build.
    /// The signed immutable manifest, manifest public-key fingerprint and installed payload
    /// hashes must all agree. This does not run an installer or touch Yandex.
    /// </summary>
    public static Record SeedInitialLastKnownGoodVerified(
        string privateRoot, StableUpdateManifestVerifier.VerifiedRelease release,
        string signedInstaller, string pinnedManifestPublicKeySha256,
        string installedApplicationPath, string installedNativeHostPath,
        string installedRendererPath, string installedSupervisorPath) =>
        SeedInitialLastKnownGoodCore(privateRoot, release, signedInstaller,
            pinnedManifestPublicKeySha256, AppUpdateManager.RunningVersion,
            installedApplicationPath, installedNativeHostPath,
            installedRendererPath, installedSupervisorPath, DateTimeOffset.UtcNow,
            StableUpdatePackageStager.VerifyInstaller,
            (path, hash) => StableUpdatePayloadVerifier.MatchesFile(path, hash));

    // An explicitly installed newer, signed release can supersede a failed
    // transaction only after exact package and installed-payload verification.
    // Never reset an active transaction, retry its failed target, or lower
    // the consumed sequence floor. Preserve the old encrypted journal.
    internal static bool CanReseedAfterManualUpgrade(Record old,
        Version installedVersion, long installedSequence, string pinnedKey) =>
        old.Schema == 3 &&
        old.State is (Phase.ManualRecovery or Phase.Seeded or Phase.Healthy or Phase.Restored) &&
        Version.TryParse(old.TargetVersion, out var oldTarget) &&
        installedVersion > oldTarget &&
        installedSequence > old.TargetSequence &&
        string.Equals(old.ManifestPublicKeySha256, pinnedKey, StringComparison.Ordinal);

    internal static Record SeedInitialLastKnownGoodCore(
        string privateRoot, StableUpdateManifestVerifier.VerifiedRelease release,
        string signedInstaller, string pinnedManifestPublicKeySha256, Version runningVersion,
        string installedApplicationPath, string installedNativeHostPath,
        string installedRendererPath, string installedSupervisorPath,
        DateTimeOffset now,
        Action<string, StableUpdateManifestVerifier.VerifiedRelease> verify,
        Func<string, string, bool> payloadMatches)
    {
        RequireWindows();
        if (release is null || release.Version != runningVersion ||
            release.Sequence <= 0 || release.RollbackFrom != null ||
            release.PackageSize is < 10_000 or > 125_000_000 ||
            !ValidSha(release.Sha256) || !ValidSha(pinnedManifestPublicKeySha256) ||
            !ValidSha(release.ApplicationSha256) ||
            !ValidSha(release.NativeHostSha256) ||
            !ValidSha(release.RendererSha256) ||
            !ValidSha(release.SupervisorSha256) ||
            release.PackageUri is null ||
            release.PackageUri.Scheme != Uri.UriSchemeHttps ||
            release.PackageUri.UserInfo.Length != 0 ||
            release.PackageUri.Query.Length != 0 ||
            release.PackageUri.Fragment.Length != 0 ||
            !string.Equals(release.PackageUri.AbsolutePath,
                "/CELIKOM/Windows/Updates/stable/" + release.Version.ToString(3) +
                "/CELIKOM-Windows-" + release.Version.ToString(3) + ".exe",
                StringComparison.Ordinal))
            throw new IOException("STABLE_ROLLBACK_BOOTSTRAP_PLAN_INVALID");

        verify(signedInstaller, release);
        if (!payloadMatches(installedApplicationPath, release.ApplicationSha256) ||
            !payloadMatches(installedNativeHostPath, release.NativeHostSha256) ||
            !payloadMatches(installedRendererPath, release.RendererSha256) ||
            !payloadMatches(installedSupervisorPath, release.SupervisorSha256))
            throw new IOException("STABLE_ROLLBACK_BOOTSTRAP_PAYLOAD_MISMATCH");

        var root = FullRoot(privateRoot);
        Directory.CreateDirectory(root);
        using var exclusive = AcquireLock(root);
        Record? superseded = null;
        if (File.Exists(JournalPath(root)))
        {
            var old = ReadRecord(root);
            if (!CanReseedAfterManualUpgrade(old, release.Version, release.Sequence,
                    pinnedManifestPublicKeySha256))
                throw new IOException("STABLE_ROLLBACK_BOOTSTRAP_ALREADY_INITIALIZED");
            superseded = old;
        }

        var identifier = Guid.NewGuid();
        var snapshot = Path.Combine(root, identifier.ToString("N"));
        Directory.CreateDirectory(snapshot);
        var copiedTarget = Path.Combine(snapshot, TargetName);
        try
        {
            CopyVerifiedImage(signedInstaller, copiedTarget, release.PackageSize, release.Sha256);
            verify(copiedTarget, release);
            if (!payloadMatches(installedApplicationPath, release.ApplicationSha256) ||
                !payloadMatches(installedNativeHostPath, release.NativeHostSha256) ||
                !payloadMatches(installedRendererPath, release.RendererSha256) ||
                !payloadMatches(installedSupervisorPath, release.SupervisorSha256))
                throw new IOException("STABLE_ROLLBACK_BOOTSTRAP_PAYLOAD_CHANGED");

            // Seeded is deliberately not an update transaction. Previous*
            // fields are a strict 0.0.0.0/sequence-0 sentinel; the target image
            // is the exact currently installed signed release.
            var record = new Record(3, identifier, Phase.Seeded,
                "0.0.0.0", release.Version.ToString(4),
                release.Sha256, release.Sha256, pinnedManifestPublicKeySha256,
                release.PackageSize, 0, release.Sequence,
                now.AddYears(10).ToUnixTimeSeconds(), 0,
                false, false, "",
                release.ApplicationSha256, release.ApplicationSha256,
                release.NativeHostSha256, release.NativeHostSha256,
                release.RendererSha256, release.RendererSha256,
                release.SupervisorSha256, release.SupervisorSha256,
                TargetSize: release.PackageSize);
            if (superseded is not null)
            {
                // Keep the original encrypted evidence and snapshot. The
                // current record is replaced atomically only after the new
                // installer and installed payloads have been re-verified.
                File.Copy(JournalPath(root),
                    Path.Combine(snapshot, "superseded-rollback.dpapi"), overwrite: false);
            }
            WriteRecord(root, record);
            return record;
        }
        catch
        {
            try { Directory.Delete(snapshot, recursive: true); } catch { }
            throw;
        }
    }

    public sealed record CachedVerifiedPackage(
        string InstallerPath, StableUpdateManifestVerifier.VerifiedRelease Release,
        long LastAcceptedSequence = 0);

    /// <summary>
    /// Returns the currently accepted manifest-verified installer for the next update's
    /// rollback base. Healthy means the target is current; Restored means the
    /// previous package was successfully restored. In-progress or failed
    /// transactions never seed a future rollback.
    /// </summary>
    public static CachedVerifiedPackage GetLastKnownGood(
        string privateRoot, string pinnedManifestPublicKeySha256) =>
        GetLastKnownGoodCore(privateRoot, pinnedManifestPublicKeySha256,
            StableUpdatePackageStager.VerifyInstaller);

    internal static CachedVerifiedPackage GetLastKnownGoodCore(
        string privateRoot, string pinnedManifestPublicKeySha256,
        Action<string, StableUpdateManifestVerifier.VerifiedRelease> verify)
    {
        RequireWindows();
        if (!ValidSha(pinnedManifestPublicKeySha256))
            throw new IOException("STABLE_ROLLBACK_SIGNER_UNPINNED");
        var root = FullRoot(privateRoot);
        using var exclusive = AcquireLock(root);
        var state = ReadRecord(root);
        if (state.Schema != 3 || state.RollbackAttempts is < 0 or > 1 ||
            (state.State is Phase.Seeded or Phase.Healthy) && state.RollbackAttempts != 0 ||
            state.State == Phase.Restored && state.RollbackAttempts != 1 ||
            !string.Equals(state.ManifestPublicKeySha256, pinnedManifestPublicKeySha256,
                StringComparison.OrdinalIgnoreCase) ||
            state.State is not (Phase.Seeded or Phase.Healthy or Phase.Restored))
            throw new IOException("STABLE_ROLLBACK_LAST_KNOWN_GOOD_NOT_READY");

        var useTarget = state.State is Phase.Seeded or Phase.Healthy;
        var versionText = useTarget ? state.TargetVersion : state.PreviousVersion;
        var sequence = useTarget ? state.TargetSequence : state.PreviousSequence;
        var packageSize = useTarget ? state.TargetSize : state.PreviousSize;
        var packageHash = useTarget ? state.TargetSha256 : state.PreviousSha256;
        var applicationHash = useTarget ? state.TargetApplicationSha256 : state.PreviousApplicationSha256;
        var nativeHostHash = useTarget ? state.TargetNativeHostSha256 : state.PreviousNativeHostSha256;
        var rendererHash = useTarget ? state.TargetRendererSha256 : state.PreviousRendererSha256;
        var supervisorHash = useTarget ? state.TargetSupervisorSha256 : state.PreviousSupervisorSha256;
        if (!Version.TryParse(versionText, out var version) ||
            sequence <= 0 || packageSize is < 10_000 or > 125_000_000 ||
            !ValidSha(packageHash) || !ValidSha(applicationHash) ||
            !ValidSha(nativeHostHash) || !ValidSha(rendererHash) ||
            !ValidSha(supervisorHash))
            throw new IOException("STABLE_ROLLBACK_LAST_KNOWN_GOOD_IDENTITY_INVALID");

        var packageName = useTarget ? TargetName : PreviousName;
        var installer = Path.Combine(root, state.Id.ToString("N"), packageName);
        var info = new FileInfo(installer);
        if (!info.Exists || info.Attributes.HasFlag(FileAttributes.ReparsePoint) ||
            info.Length != packageSize)
            throw new IOException("STABLE_ROLLBACK_LAST_KNOWN_GOOD_IMAGE_MISSING");
        var release = new StableUpdateManifestVerifier.VerifiedRelease(
            version, sequence,
            new Uri("https://celikom.invalid/CELIKOM/Windows/Updates/stable/" +
                version.ToString(3) + "/cached.exe"),
            packageSize, packageHash, DateTimeOffset.MaxValue, false, "",
            ApplicationSha256: applicationHash,
            NativeHostSha256: nativeHostHash,
            RendererSha256: rendererHash,
            SupervisorSha256: supervisorHash);
        verify(installer, release);
        // The target sequence remains consumed after a successful rollback.
        // Returning the previous package as LKG must not make the failed
        // signed target eligible for an endless reinstall/rollback cycle.
        return new CachedVerifiedPackage(installer, release, state.TargetSequence);
    }

    /// <summary>
    /// Allows another strictly newer signed OTA after an expired/failed update.
    /// Neither bridge availability nor VPN state determines version rollback.
    /// The installed current image was already checked against a signed manifest
    /// by FetchInstalledManifestReleaseAsync. Verify the retained EXE again here.
    /// </summary>
    public static CachedVerifiedPackage GetVerifiedManualRecoveryBase(
        string privateRoot, string pinnedManifestPublicKeySha256,
        StableUpdateManifestVerifier.VerifiedRelease installedRelease) =>
        GetVerifiedManualRecoveryBaseCore(privateRoot, pinnedManifestPublicKeySha256,
            installedRelease, StableUpdatePackageStager.VerifyInstaller);

    internal static CachedVerifiedPackage GetVerifiedManualRecoveryBaseCore(
        string privateRoot, string pinnedManifestPublicKeySha256,
        StableUpdateManifestVerifier.VerifiedRelease installedRelease,
        Action<string, StableUpdateManifestVerifier.VerifiedRelease> verify)
    {
        RequireWindows();
        var root = FullRoot(privateRoot);
        using var exclusive = AcquireLock(root);
        var state = ReadRecord(root);
        if (!IsVerifiedRecoveryImage(state, installedRelease, pinnedManifestPublicKeySha256))
            throw new IOException("STABLE_UPDATE_RECOVERY_IMAGE_NOT_VERIFIED");
        var useTarget = Version.Parse(state.TargetVersion) == installedRelease.Version;
        var installer = Path.Combine(root, state.Id.ToString("N"),
            useTarget ? TargetName : PreviousName);
        var info = new FileInfo(installer);
        if (!info.Exists || info.Attributes.HasFlag(FileAttributes.ReparsePoint) ||
            info.Length != installedRelease.PackageSize)
            throw new IOException("STABLE_UPDATE_RECOVERY_INSTALLER_MISSING");
        verify(installer, installedRelease);
        return new CachedVerifiedPackage(installer, installedRelease, state.TargetSequence);
    }

    internal static bool IsVerifiedRecoveryImage(Record state,
        StableUpdateManifestVerifier.VerifiedRelease installedRelease, string pinnedKey) =>
        state.State == Phase.ManualRecovery &&
        MatchesSignedInstalledImage(state, installedRelease, pinnedKey);

    private static bool MatchesSignedInstalledImage(Record state,
        StableUpdateManifestVerifier.VerifiedRelease installedRelease, string pinnedKey)
    {
        if (state.Schema != 3 || state.RollbackAttempts is < 0 or > 1 ||
            !ValidSha(pinnedKey) || installedRelease is null ||
            installedRelease.RollbackFrom is not null ||
            !string.Equals(state.ManifestPublicKeySha256, pinnedKey, StringComparison.OrdinalIgnoreCase))
            return false;
        var target = Version.TryParse(state.TargetVersion, out var targetVersion) &&
            installedRelease.Version == targetVersion;
        var previous = Version.TryParse(state.PreviousVersion, out var previousVersion) &&
            installedRelease.Version == previousVersion;
        if (!target && !previous) return false;
        return installedRelease.Sequence == (target ? state.TargetSequence : state.PreviousSequence) &&
            installedRelease.PackageSize == (target ? state.TargetSize : state.PreviousSize) &&
            string.Equals(installedRelease.Sha256, target ? state.TargetSha256 : state.PreviousSha256, StringComparison.OrdinalIgnoreCase) &&
            string.Equals(installedRelease.ApplicationSha256, target ? state.TargetApplicationSha256 : state.PreviousApplicationSha256, StringComparison.OrdinalIgnoreCase) &&
            string.Equals(installedRelease.NativeHostSha256, target ? state.TargetNativeHostSha256 : state.PreviousNativeHostSha256, StringComparison.OrdinalIgnoreCase) &&
            string.Equals(installedRelease.RendererSha256, target ? state.TargetRendererSha256 : state.PreviousRendererSha256, StringComparison.OrdinalIgnoreCase) &&
            string.Equals(installedRelease.SupervisorSha256, target ? state.TargetSupervisorSha256 : state.PreviousSupervisorSha256, StringComparison.OrdinalIgnoreCase);
    }

    /// <summary>
    /// The external Supervisor can crash after a signed installer attempt.
    /// Only after its deadline, and only while the actually installed image
    /// matches an original authenticated transaction image, terminate the
    /// stale journal. Never run or select any older installer here.
    /// </summary>
    public static bool TryExpireStaleWithoutDowngrade(
        string privateRoot, string pinnedKey,
        StableUpdateManifestVerifier.VerifiedRelease installedRelease,
        DateTimeOffset now)
    {
        RequireWindows();
        var root = FullRoot(privateRoot);
        using var exclusive = AcquireLock(root);
        var state = ReadRecord(root);
        if (state.State is not (Phase.Prepared or Phase.InstallerStarted or
                Phase.NewAppObserved or Phase.RollbackNeeded) ||
            now.ToUnixTimeSeconds() < state.DeadlineUnix ||
            !MatchesSignedInstalledImage(state, installedRelease, pinnedKey) ||
            !Allowed(state.State, Phase.ManualRecovery))
            return false;
        WriteRecord(root, state with { State = Phase.ManualRecovery });
        return true;
    }

    /// <summary>
    /// Every phase change is an atomic DPAPI-protected journal rewrite.
    /// Unexpected transition, replayed phase or a second rollback is denied.
    /// </summary>
    public static Record Advance(string privateRoot, Guid expectedId,
        Phase expectedPhase, Phase nextPhase)
    {
        RequireWindows();
        var root = FullRoot(privateRoot);
        using var exclusive = AcquireLock(root);
        var current = ReadRecord(root);
        if (current.Schema != 3 || current.Id != expectedId ||
            current.State != expectedPhase || !Allowed(expectedPhase, nextPhase))
            throw new IOException("STABLE_ROLLBACK_TRANSITION_DENIED");
        var attempts = current.RollbackAttempts +
            (nextPhase == Phase.RollbackStarted ? 1 : 0);
        if (attempts > 1)
            throw new IOException("STABLE_ROLLBACK_ATTEMPT_LIMIT");
        var next = current with { State = nextPhase, RollbackAttempts = attempts };
        WriteRecord(root, next);
        return next;
    }

    /// <summary>
    /// W110: mark the ONLY automatic rollback attempt before launching the
    /// prior manifest-verified installer. Restarting this helper cannot grant a second
    /// attempt. The old-version health timeout starts at rollback launch,
    /// not at the original update's preparation time.
    /// </summary>
    public static Record BeginRollback(string privateRoot, Guid id, DateTimeOffset now)
    {
        RequireWindows();
        var root = FullRoot(privateRoot);
        using var exclusive = AcquireLock(root);
        var state = ReadRecord(root);
        if (state.Schema != 3 || state.Id != id ||
            state.State != Phase.RollbackNeeded || state.RollbackAttempts != 0)
            throw new IOException("STABLE_ROLLBACK_ALREADY_ATTEMPTED");
        var next = state with
        {
            State = Phase.RollbackStarted,
            RollbackAttempts = 1,
            DeadlineUnix = now.AddMinutes(10).ToUnixTimeSeconds()
        };
        WriteRecord(root, next);
        return next;
    }

    /// <summary>Health success is NOT an arbitrary phase transition.</summary>
    public static Record ConfirmNewAppHealthy(string privateRoot, Guid id,
        HealthEvidence evidence, DateTimeOffset now)
    {
        RequireWindows();
        var root = FullRoot(privateRoot);
        using var exclusive = AcquireLock(root);
        var state = ReadRecord(root);
        if (state.Id != id || state.State != Phase.NewAppObserved ||
            Decide(state, evidence, now) != Decision.AcceptNewVersion)
            throw new IOException("STABLE_ROLLBACK_HEALTH_NOT_PROVEN");
        var next = state with { State = Phase.Healthy };
        WriteRecord(root, next);
        return next;
    }

    /// <summary>Restoring the old installer is not proof it booted correctly.</summary>
    public static Record ConfirmPreviousRestored(string privateRoot, Guid id,
        HealthEvidence evidence)
    {
        RequireWindows();
        var root = FullRoot(privateRoot);
        using var exclusive = AcquireLock(root);
        var state = ReadRecord(root);
        if (state.Schema != 3 || state.Id != id ||
            state.State != Phase.RollbackStarted || state.RollbackAttempts != 1 ||
            !evidence.ExactVerifiedNewExe || !evidence.BridgeResponds ||
            (state.ExpectedSession && !evidence.SessionPreserved) ||
            (state.NativeWasInstalled && !evidence.NativeIntegrationConsistent))
            throw new IOException("STABLE_ROLLBACK_RESTORE_NOT_PROVEN");
        var next = state with { State = Phase.Restored };
        WriteRecord(root, next);
        return next;
    }

    // W224: a supervisor timeout may mark ManualRecovery even though the
    // previous signed application was successfully restored. Reopen ONLY that
    // exact previous image after a fresh bridge/session/native witness. Never
    // retry the failed target or decrease the consumed target sequence.
    public static bool TryConfirmLatePreviousRestored(
        string privateRoot, StableUpdateManifestVerifier.VerifiedRelease installedRelease,
        string pinnedKey, HealthEvidence evidence)
    {
        var paths = StableUpdateBootstrapper.InstalledPayloadPaths.CurrentProcess();
        return TryConfirmLatePreviousRestoredCore(privateRoot, installedRelease,
            pinnedKey, AppUpdateManager.RunningVersion, paths.Application,
            paths.NativeHost, paths.Renderer, paths.Supervisor, evidence,
            StableUpdatePackageStager.VerifyInstaller,
            (path, hash) => StableUpdatePayloadVerifier.MatchesFile(path, hash));
    }

    internal static bool TryConfirmLatePreviousRestoredCore(
        string privateRoot, StableUpdateManifestVerifier.VerifiedRelease installedRelease,
        string pinnedKey, Version runningVersion, string applicationPath,
        string nativeHostPath, string rendererPath, string supervisorPath,
        HealthEvidence evidence,
        Action<string, StableUpdateManifestVerifier.VerifiedRelease> verify,
        Func<string, string, bool> payloadMatches)
    {
        RequireWindows();
        if (!ValidSha(pinnedKey) || installedRelease is null ||
            !evidence.ExactVerifiedNewExe || !evidence.BridgeResponds ||
            installedRelease.Version != runningVersion) return false;
        var root = FullRoot(privateRoot);
        using var exclusive = AcquireLock(root);
        var old = ReadRecord(root);
        if (old.Schema != 3 || old.State != Phase.ManualRecovery ||
            old.RollbackAttempts != 1 ||
            !string.Equals(old.ManifestPublicKeySha256, pinnedKey,
                StringComparison.OrdinalIgnoreCase) ||
            !Version.TryParse(old.PreviousVersion, out var previousVersion) ||
            previousVersion != installedRelease.Version ||
            old.PreviousSequence <= 0 || old.PreviousSequence != installedRelease.Sequence ||
            old.PreviousSequence >= old.TargetSequence ||
            old.PreviousSize != installedRelease.PackageSize ||
            !string.Equals(old.PreviousSha256, installedRelease.Sha256,
                StringComparison.OrdinalIgnoreCase) ||
            !string.Equals(old.PreviousApplicationSha256, installedRelease.ApplicationSha256,
                StringComparison.OrdinalIgnoreCase) ||
            !string.Equals(old.PreviousNativeHostSha256, installedRelease.NativeHostSha256,
                StringComparison.OrdinalIgnoreCase) ||
            !string.Equals(old.PreviousRendererSha256, installedRelease.RendererSha256,
                StringComparison.OrdinalIgnoreCase) ||
            !string.Equals(old.PreviousSupervisorSha256, installedRelease.SupervisorSha256,
                StringComparison.OrdinalIgnoreCase) ||
            (old.ExpectedSession && !evidence.SessionPreserved) ||
            (old.NativeWasInstalled && !evidence.NativeIntegrationConsistent))
            return false;
        var snapshot = GetSnapshotDirectory(root, old.Id);
        var installer = Path.Combine(snapshot, PreviousName);
        if (!Directory.Exists(snapshot) ||
            (File.GetAttributes(snapshot) & FileAttributes.ReparsePoint) != 0 ||
            !File.Exists(installer) ||
            (File.GetAttributes(installer) & FileAttributes.ReparsePoint) != 0)
            return false;
        // Both immutable signed release and retained cached package must match;
        // the complete installed payload set is rechecked immediately before use.
        verify(installer, installedRelease);
        if (!payloadMatches(applicationPath, installedRelease.ApplicationSha256) ||
            !payloadMatches(nativeHostPath, installedRelease.NativeHostSha256) ||
            !payloadMatches(rendererPath, installedRelease.RendererSha256) ||
            !payloadMatches(supervisorPath, installedRelease.SupervisorSha256))
            return false;
        var evidenceFile = Path.Combine(snapshot, "late-restoration-original.dpapi");
        if (File.Exists(evidenceFile))
        {
            var archived = File.ReadAllBytes(evidenceFile);
            var current = File.ReadAllBytes(JournalPath(root));
            if (!CryptographicOperations.FixedTimeEquals(archived, current))
                throw new IOException("STABLE_ROLLBACK_LATE_EVIDENCE_CHANGED");
        }
        else File.Copy(JournalPath(root), evidenceFile, overwrite: false);
        WriteRecord(root, old with { State = Phase.Restored });
        return true;
    }

    public static Decision Decide(Record record, HealthEvidence evidence,
        DateTimeOffset now)
    {
        if (record.Schema != 3 || record.Id == Guid.Empty ||
            record.RollbackAttempts is < 0 or > 1)
            return Decision.ManualRecovery;
        if (record.State is Phase.Healthy or Phase.Restored)
            return Decision.Wait;
        if (record.State is Phase.RollbackStarted or Phase.ManualRecovery)
            return Decision.ManualRecovery; // no automatic loop
        if (record.State == Phase.RollbackNeeded)
            return record.RollbackAttempts == 0
                ? Decision.RequestRollback : Decision.ManualRecovery;
        if (record.State == Phase.Prepared) return Decision.Wait;
        var allHealthy = evidence.ExactVerifiedNewExe && evidence.BridgeResponds &&
            (!record.ExpectedSession || evidence.SessionPreserved) &&
            (!record.NativeWasInstalled || evidence.NativeIntegrationConsistent);
        // Never certify an update from an installer launch alone: a separate
        // new-process/version observation must have been recorded first.
        if (record.State == Phase.NewAppObserved && allHealthy)
            return Decision.AcceptNewVersion;
        return now.ToUnixTimeSeconds() >= record.DeadlineUnix
            ? Decision.RequestRollback : Decision.Wait;
    }

    /// <summary>
    /// Re-verify the locally cached LAST KNOWN GOOD manifest-verified installer at the
    /// moment an eventual supervisor requests rollback. It must not execute
    /// stale, substituted, unsigned or wrong-version bytes.
    /// </summary>
    public static string VerifiedPreviousInstaller(
        string privateRoot, Guid transaction, string pinnedManifestPublicKeySha256)
    {
        return VerifiedPreviousInstallerCore(privateRoot, transaction,
            pinnedManifestPublicKeySha256, StableUpdatePackageStager.VerifyInstaller);
    }

    internal static string VerifiedPreviousInstallerCore(
        string privateRoot, Guid transaction, string pinnedManifestPublicKeySha256,
        Action<string, StableUpdateManifestVerifier.VerifiedRelease> verify)
    {
        RequireWindows();
        var root = FullRoot(privateRoot);
        using var exclusive = AcquireLock(root);
        var state = ReadRecord(root);
        if (state.Schema != 3 || state.Id != transaction ||
            state.State != Phase.RollbackNeeded || state.RollbackAttempts != 0 ||
            !string.Equals(state.ManifestPublicKeySha256, pinnedManifestPublicKeySha256,
                StringComparison.OrdinalIgnoreCase) ||
            !Version.TryParse(state.PreviousVersion, out var version) ||
            !ValidSha(state.PreviousSha256))
            throw new IOException("STABLE_ROLLBACK_NOT_AUTHORIZED");
        var previous = Path.Combine(root, state.Id.ToString("N"), PreviousName);
        if (!File.Exists(previous) ||
            new FileInfo(previous).Attributes.HasFlag(FileAttributes.ReparsePoint))
            throw new IOException("STABLE_ROLLBACK_IMAGE_MISSING");
        // All fields here came from a previously P-256-signature-checked release
        // and a user-scoped DPAPI-protected record. Recheck bytes on every use.
        var release = new StableUpdateManifestVerifier.VerifiedRelease(
            version, state.PreviousSequence,
            new Uri("https://celikom.invalid/CELIKOM/Windows/Updates/stable/" +
                    version.ToString(3) + "/previous.exe"),
            state.PreviousSize, state.PreviousSha256,
            DateTimeOffset.MaxValue, false, "",
            ApplicationSha256: state.PreviousApplicationSha256,
            NativeHostSha256: state.PreviousNativeHostSha256,
            RendererSha256: state.PreviousRendererSha256,
            SupervisorSha256: state.PreviousSupervisorSha256);
        verify(previous, release);
        return previous;
    }

    private static bool Allowed(Phase from, Phase to) => (from, to) switch
    {
        (Phase.Prepared, Phase.InstallerStarted) => true,
        (Phase.Prepared, Phase.ManualRecovery) => true,
        (Phase.InstallerStarted, Phase.ManualRecovery) => true,
        (Phase.InstallerStarted, Phase.NewAppObserved) => true,
        (Phase.InstallerStarted, Phase.RollbackNeeded) => true,

        (Phase.NewAppObserved, Phase.RollbackNeeded) => true,
        (Phase.NewAppObserved, Phase.ManualRecovery) => true,
        (Phase.RollbackNeeded, Phase.RollbackStarted) => true,
        (Phase.RollbackStarted, Phase.ManualRecovery) => true,
        (Phase.RollbackNeeded, Phase.ManualRecovery) => true,
        _ => false
    };

    private static void RequireWindows()
    {
        if (!OperatingSystem.IsWindows())
            throw new IOException("STABLE_ROLLBACK_WINDOWS_ONLY");
    }

    private static bool ValidSha(string? hash) =>
        hash is { Length: 64 } &&
        hash.All(c => c is >= '0' and <= '9' or >= 'a' and <= 'f');

    private static string FullRoot(string root)
    {
        if (string.IsNullOrWhiteSpace(root))
            throw new IOException("STABLE_ROLLBACK_ROOT_INVALID");
        var path = Path.GetFullPath(root);
        if (!Path.IsPathFullyQualified(path))
            throw new IOException("STABLE_ROLLBACK_ROOT_INVALID");
        EnsureNoReparseAncestors(path);
        return path;
    }

    private static void EnsureNoReparseAncestors(string path)
    {
        var current = Path.GetPathRoot(path);
        if (string.IsNullOrWhiteSpace(current))
            throw new IOException("STABLE_ROLLBACK_ROOT_INVALID");
        foreach (var segment in path[current.Length..].Split(
            new[] { Path.DirectorySeparatorChar, Path.AltDirectorySeparatorChar },
            StringSplitOptions.RemoveEmptyEntries))
        {
            current = Path.Combine(current, segment);
            if ((Directory.Exists(current) || File.Exists(current)) &&
                (File.GetAttributes(current) & FileAttributes.ReparsePoint) != 0)
                throw new IOException("STABLE_ROLLBACK_REPARSE_POINT");
        }
    }

    private static string JournalPath(string root) => Path.Combine(root, TicketName);

    private static FileStream AcquireLock(string root)
    {
        Directory.CreateDirectory(root);
        EnsureNoReparseAncestors(root);
        var lockPath = Path.Combine(root, ".stable-update-lock");
        var lockInfo = new FileInfo(lockPath);
        if (lockInfo.LinkTarget is not null ||
            lockInfo.Exists && lockInfo.Attributes.HasFlag(FileAttributes.ReparsePoint))
            throw new IOException("STABLE_ROLLBACK_LOCK_REPARSE_POINT");
        return new FileStream(lockPath, FileMode.OpenOrCreate,
            FileAccess.ReadWrite, FileShare.None);
    }

    private static Record ReadRecord(string root)
    {
        try
        {
            var file = JournalPath(root);
            var info = new FileInfo(file);
            info.Refresh();
            if (info.LinkTarget is not null || Directory.Exists(file))
                throw new IOException("STABLE_ROLLBACK_RECORD_INVALID");
            if (!info.Exists)
                throw new IOException("STABLE_ROLLBACK_RECORD_MISSING");
            if (info.Attributes.HasFlag(FileAttributes.ReparsePoint) ||
                info.Length is < 32 or > 8192)
                throw new IOException("STABLE_ROLLBACK_RECORD_INVALID");

            byte[] protectedBytes;
            using (var input = new FileStream(file, FileMode.Open, FileAccess.Read,
                FileShare.Read | FileShare.Delete, 4096, FileOptions.SequentialScan))
            {
                if ((File.GetAttributes(file) & FileAttributes.ReparsePoint) != 0 ||
                    input.Length is < 32 or > 8192)
                    throw new IOException("STABLE_ROLLBACK_RECORD_INVALID");
                protectedBytes = new byte[checked((int)input.Length)];
                input.ReadExactly(protectedBytes);
            }
            var plain = ProtectedData.Unprotect(protectedBytes, Purpose,
                DataProtectionScope.CurrentUser);
            Record? record;
            try { record = JsonSerializer.Deserialize<Record>(plain); }
            finally { CryptographicOperations.ZeroMemory(plain); }
            if (record is null || record.Schema != 3 || record.Id == Guid.Empty ||
                !ValidSha(record.PreviousSha256) || !ValidSha(record.TargetSha256) ||
                !ValidSha(record.ManifestPublicKeySha256) ||
                (record.ExpectedSession && !ValidSha(record.SessionIdentitySha256) ||
                 !record.ExpectedSession && record.SessionIdentitySha256 != "") ||
                (record.Schema == 3 &&
                 (!ValidSha(record.PreviousApplicationSha256) ||
                  !ValidSha(record.TargetApplicationSha256) ||
                  !ValidSha(record.PreviousNativeHostSha256) ||
                  !ValidSha(record.TargetNativeHostSha256) ||
                  !ValidSha(record.PreviousRendererSha256) ||
                  !ValidSha(record.TargetRendererSha256) ||
                  !ValidSha(record.PreviousSupervisorSha256) ||
                  !ValidSha(record.TargetSupervisorSha256))) ||
                !Version.TryParse(record.PreviousVersion, out var previous) ||
                !Version.TryParse(record.TargetVersion, out var target) ||
                previous >= target || record.PreviousSequence < 0 ||
                record.TargetSequence <= 0 ||
                record.PreviousSequence >= record.TargetSequence ||
                record.RollbackAttempts is < 0 or > 1 ||
                record.PreviousSize is < 10_000 or > 125_000_000 ||
                record.TargetSize is < 10_000 or > 125_000_000 ||
                record.DeadlineUnix <= 0 ||
                !Enum.IsDefined(record.State) ||
                record.State == Phase.Seeded &&
                    (record.RollbackAttempts != 0 ||
                     record.PreviousVersion != "0.0.0.0" ||
                     record.PreviousSequence != 0 ||
                     record.TargetSize != record.PreviousSize ||
                     !string.Equals(record.PreviousSha256, record.TargetSha256, StringComparison.Ordinal) ||
                     !string.Equals(record.PreviousApplicationSha256, record.TargetApplicationSha256, StringComparison.Ordinal) ||
                     !string.Equals(record.PreviousNativeHostSha256, record.TargetNativeHostSha256, StringComparison.Ordinal) ||
                     !string.Equals(record.PreviousRendererSha256, record.TargetRendererSha256, StringComparison.Ordinal) ||
                     !string.Equals(record.PreviousSupervisorSha256, record.TargetSupervisorSha256, StringComparison.Ordinal)))
                throw new IOException("STABLE_ROLLBACK_RECORD_INVALID");
            return record;
        }
        catch (Exception e) when (e is CryptographicException or JsonException)
        {
            throw new IOException("STABLE_ROLLBACK_RECORD_UNTRUSTED", e);
        }
    }

    private static void CopyVerifiedImage(string sourcePath, string destinationPath,
        long expectedSize, string expectedSha256)
    {
        var sourceInfo = new FileInfo(sourcePath);
        if (!sourceInfo.Exists || sourceInfo.LinkTarget is not null ||
            sourceInfo.Attributes.HasFlag(FileAttributes.ReparsePoint) ||
            sourceInfo.Length != expectedSize || !ValidSha(expectedSha256))
            throw new IOException("STABLE_ROLLBACK_IMAGE_INVALID");

        var expected = Convert.FromHexString(expectedSha256);
        using (var source = new FileStream(sourcePath, FileMode.Open,
            FileAccess.Read, FileShare.Read, 65536, FileOptions.SequentialScan))
        using (var output = new FileStream(destinationPath, FileMode.CreateNew,
            FileAccess.Write, FileShare.None, 65536, FileOptions.WriteThrough))
        using (var hasher = IncrementalHash.CreateHash(HashAlgorithmName.SHA256))
        {
            if (source.Length != expectedSize)
                throw new IOException("STABLE_ROLLBACK_IMAGE_INVALID");
            var buffer = ArrayPool<byte>.Shared.Rent(64 * 1024);
            long total = 0;
            try
            {
                int read;
                while ((read = source.Read(buffer, 0, buffer.Length)) > 0)
                {
                    total += read;
                    if (total > expectedSize)
                        throw new IOException("STABLE_ROLLBACK_IMAGE_COPY_SIZE_MISMATCH");
                    output.Write(buffer, 0, read);
                    hasher.AppendData(buffer, 0, read);
                }
                if (total != expectedSize ||
                    !CryptographicOperations.FixedTimeEquals(
                        expected, hasher.GetHashAndReset()))
                    throw new IOException("STABLE_ROLLBACK_IMAGE_COPY_HASH_MISMATCH");
                output.Flush(flushToDisk: true);
            }
            finally { ArrayPool<byte>.Shared.Return(buffer, clearArray: true); }
        }

        var copied = new FileInfo(destinationPath);
        if (!copied.Exists || copied.LinkTarget is not null ||
            copied.Length != expectedSize ||
            copied.Attributes.HasFlag(FileAttributes.ReparsePoint))
            throw new IOException("STABLE_ROLLBACK_IMAGE_COPY_INVALID");
        using var copy = new FileStream(destinationPath, FileMode.Open,
            FileAccess.Read, FileShare.Read, 65536, FileOptions.SequentialScan);
        if (!CryptographicOperations.FixedTimeEquals(expected, SHA256.HashData(copy)))
            throw new IOException("STABLE_ROLLBACK_IMAGE_COPY_HASH_MISMATCH");
    }

    private static void WriteRecord(string root, Record record)
    {
        var data = JsonSerializer.SerializeToUtf8Bytes(record);
        var protectedBytes = ProtectedData.Protect(data, Purpose,
            DataProtectionScope.CurrentUser);
        CryptographicOperations.ZeroMemory(data);
        var temp = Path.Combine(root, ".stable-journal-" + Guid.NewGuid().ToString("N"));
        try
        {
            using (var file = new FileStream(temp, FileMode.CreateNew,
                FileAccess.Write, FileShare.None, 4096, FileOptions.WriteThrough))
            {
                file.Write(protectedBytes);
                file.Flush(flushToDisk: true);
            }
            File.Move(temp, JournalPath(root), overwrite: true);
        }
        finally { try { if (File.Exists(temp)) File.Delete(temp); } catch { } }
    }
}
