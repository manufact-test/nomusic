using System.Security.Cryptography;
using System.Text;
using System.Text.Json;
using Celikom.NativeInstaller;

namespace Celikom.Companion;

public sealed partial class MainWindow
{
    private readonly System.Windows.Forms.Timer _updateDeliveryPulse = new() { Interval = 30_000 };
    private UpdateDeliveryJournal? _deliveryJournal;
    private string _deliveryBinding = "";
    private bool _deliveryBusy;
    private DateTimeOffset _deliveryNextSend;
    private DateTimeOffset _deliveryNextStableCheck;
    private StableUpdateManifestVerifier.VerifiedRelease? _deliveryStableRelease;
    private static string DeliveryHash(string value) => Convert.ToHexString(
        SHA256.HashData(Encoding.UTF8.GetBytes(value))).ToLowerInvariant();

    private UpdateDeliveryJournal? CurrentDeliveryJournal()
    {
        if (!_api.IsLoggedIn) return null;
        var session = _api.Settings;
        var binding = session.Origin + "|" + session.InstallationId + "|" + session.Email.ToLowerInvariant();
        if (binding == _deliveryBinding) return _deliveryJournal;
        _deliveryJournal = null;
        _deliveryBinding = binding;
        _deliveryNextSend = DateTimeOffset.MinValue;
        _deliveryNextInstalledVerification = DateTimeOffset.MinValue;
        try { _deliveryJournal = new UpdateDeliveryJournal(binding); }
        catch { DiagnosticLog.Record("UPDATE_DELIVERY_JOURNAL_UNAVAILABLE"); }
        return _deliveryJournal;
    }

    private static void BeginStableDeliveryAttempt(UpdateDeliveryJournal? journal)
    {
        try
        {
            var pending = journal?.Snapshot().Where(e => e.Kind == "celikom" && e.Stage == "failed" &&
                Version.TryParse(e.Target, out var version) && version > AppUpdateManager.RunningVersion)
                .OrderByDescending(e => e.StartedAt).FirstOrDefault();
            if (pending is not null)
                journal!.Observe(pending.Kind, pending.Target, pending.Identity,
                    AppUpdateManager.RunningVersion.ToString(), "pending", newAttempt: true);
        }
        catch { DiagnosticLog.Record("UPDATE_DELIVERY_JOURNAL_UNAVAILABLE"); }
    }

    private void ObserveStableDelivery(StableUpdateManifestVerifier.VerifiedRelease release,
        UpdateDeliveryJournal? journal)
    {
        _deliveryStableRelease = release;
        try
        {
            var previous = journal?.Snapshot().FirstOrDefault(e => e.Kind == "celikom" && e.Identity == release.Sha256);
            journal?.Observe("celikom", release.Version.ToString(), release.Sha256,
                AppUpdateManager.RunningVersion.ToString(), "downloading", newAttempt: previous?.Stage == "failed");
        }
        catch { DiagnosticLog.Record("UPDATE_DELIVERY_JOURNAL_UNAVAILABLE"); }
    }

    private void RecordStableDelivery(string stage, string reason = "", UpdateDeliveryJournal? journal = null)
    {
        try
        {
            var release = _deliveryStableRelease;
            journal ??= CurrentDeliveryJournal();
            if (release is not null)
                journal?.Observe("celikom", release.Version.ToString(), release.Sha256,
                    AppUpdateManager.RunningVersion.ToString(), stage, reason);
            else if (journal?.Snapshot().Where(e => e.Kind == "celikom" && e.Stage != "success")
                .OrderByDescending(e => e.StartedAt).FirstOrDefault() is { } pending)
                journal.Observe("celikom", pending.Target, pending.Identity,
                    AppUpdateManager.RunningVersion.ToString(), stage, reason);
        }
        catch { DiagnosticLog.Record("UPDATE_DELIVERY_JOURNAL_UNAVAILABLE"); }
    }

    private string? _deliveryModuleFingerprint;
    private string YandexDeliveryIdentity(string version)
    {
        if (_deliveryModuleFingerprint is null)
        {
            var assets = NativeIntegrationManager.DefaultIntegrationAssets;
            using var host = File.OpenRead(Path.Combine(assets, "host.cjs"));
            using var renderer = File.OpenRead(Path.Combine(assets, "renderer.js"));
            _deliveryModuleFingerprint = Convert.ToHexString(SHA256.HashData(host)) + Convert.ToHexString(SHA256.HashData(renderer));
        }
        return DeliveryHash(version + "|" + _deliveryModuleFingerprint);
    }

    private bool YandexDeliveryFailed()
    {
        string identity;
        try { identity = YandexDeliveryIdentity(_hostReport?.Version ?? ""); }
        catch { return false; }
        return _deliveryJournal?.Snapshot().Any(e => e.Kind == "yandex" && e.Identity == identity &&
            e.Stage is "failed" or "blocked") == true;
    }

    private void ObserveYandexDelivery()
    {
        try
        {
            var version = _hostReport?.Version ?? "";
            if (YandexUpdatePresentation.ShortVersion(version).Length == 0) return;
            var applied = _nativeInstallState == NativeInstallState.Active && _installedModule.MatchesApplication;
            // Metadata receipt and exact native application are distinct outcomes.
            var stage = applied ? "success" : _nativeInstallState == NativeInstallState.Interrupted ? "blocked" :
                _nativeInstallState is NativeInstallState.VerifiedVendorUpdate or NativeInstallState.Active ? "waiting" : "preparing";
            var identity = YandexDeliveryIdentity(version);
            var journal = CurrentDeliveryJournal();
            var old = journal?.Snapshot().FirstOrDefault(e => e.Kind == "yandex" && e.Identity == identity);
            if ((old?.Stage is "failed" or "blocked") && !applied) return;
            if (_nativeInstallState == NativeInstallState.Prepared &&
                UpdateDeliveryJournal.MayResumeNativePreparation(old)) return;
            journal?.Observe("yandex", version, identity, version, stage,
                stage == "blocked" ? "NATIVE_UPDATE_REQUIRES_RECOVERY" : "");
        }
        catch { DiagnosticLog.Record("UPDATE_DELIVERY_JOURNAL_UNAVAILABLE"); }
    }

    private bool? ConfirmStableDeliveryHealth(UpdateDeliveryJournal journal)
    {
        try
        {
            var state = StableUpdateRollbackJournal.ReadSnapshot(StableUpdateRollbackJournal.DefaultPrivateRoot);
            var versionMatches = Version.TryParse(state.TargetVersion, out var version) &&
                version is not null && version.Major == AppUpdateManager.RunningVersion.Major &&
                version.Minor == AppUpdateManager.RunningVersion.Minor && version.Build == AppUpdateManager.RunningVersion.Build &&
                Math.Max(0, version.Revision) == Math.Max(0, AppUpdateManager.RunningVersion.Revision);
            var stage = state.State == StableUpdateRollbackJournal.Phase.Healthy && versionMatches ? "success" :
                state.State == StableUpdateRollbackJournal.Phase.ManualRecovery ? "blocked" : "verifying";
            // Only the existing Supervisor's authenticated Healthy outcome confirms
            // success. Starting setup, mapping or a new process alone never does.
            var pending = journal.Snapshot().FirstOrDefault(e => e.Kind == "celikom" && e.Identity == state.TargetSha256);
            if ((pending is not null && pending.Stage != "success") || (pending is null && stage == "success"))
                journal.Observe("celikom", state.TargetVersion, state.TargetSha256,
                    AppUpdateManager.RunningVersion.ToString(), stage,
                    stage == "blocked" ? "MANUAL_RECOVERY_CONSUMED_TARGET" : "");
            return versionMatches; // this exact target remains Supervisor-owned
        }
        catch (IOException ex) when (ex.Message == "STABLE_ROLLBACK_RECORD_MISSING") { return false; }
        catch (Exception ex) when (ex is IOException or InvalidOperationException or CryptographicException) { return null; }
    }

    private DateTimeOffset _deliveryNextInstalledVerification;
    private async Task ConfirmManualStableDeliveryAsync(UpdateDeliveryJournal journal, bool includeCurrent)
    {
        if (_closing || _stableUpdateCheckBusy || _integrationBusy || _updatingApplication ||
            DateTimeOffset.UtcNow < _deliveryNextInstalledVerification ||
            !journal.Snapshot().Any(e => StableUpdateDeliveryReconciliation.Eligible(
                e, AppUpdateManager.RunningVersion, includeCurrent)) ||
            !StableUpdateTrustConfiguration.TryGetProduction(out var trust) || trust is null) return;
        _deliveryNextInstalledVerification = DateTimeOffset.UtcNow.AddMinutes(2);
        try
        {
            await StableUpdateDeliveryReconciliation.ReconcileAsync(journal, AppUpdateManager.RunningVersion,
                includeCurrent,
                () => Task.Run(() => StableUpdateBootstrapper.FetchInstalledManifestReleaseAsync(
                    trust.OfficialOrigin, trust.ManifestPublicKeyDer)),
                () => !_closing && CurrentDeliveryJournal() == journal &&
                    !_stableUpdateCheckBusy && !_integrationBusy && !_updatingApplication);
        }
        catch { DiagnosticLog.Record("UPDATE_DELIVERY_IDENTITY_CHECK_DEFERRED"); }
    }

    private async Task UpdateDeliveryTickAsync()
    {
        if (_deliveryBusy || _closing) return;
        _deliveryBusy = true;
        try
        {
            var journal = CurrentDeliveryJournal();
            if (journal is null) return;
            var binding = _deliveryBinding;
            ObserveYandexDelivery();
            var supervisorOwnsCurrent = ConfirmStableDeliveryHealth(journal);
            if (supervisorOwnsCurrent.HasValue)
                await ConfirmManualStableDeliveryAsync(journal, includeCurrent: !supervisorOwnsCurrent.Value);
            if (_deliveryBinding != binding || _closing) return;
            var now = DateTimeOffset.UtcNow;
            var pending = journal.Snapshot().Where(e => e.Kind == "celikom" &&
                e.Stage is not ("success" or "blocked" or "verifying" or "installing") &&
                Version.TryParse(e.Target, out var targetVersion) && targetVersion > AppUpdateManager.RunningVersion)
                .OrderByDescending(e => e.StartedAt).FirstOrDefault();
            if (!_stableUpdateCheckBusy && pending is not null &&
                pending.RetryAt <= now && now >= _deliveryNextStableCheck)
            {
                _deliveryNextStableCheck = now.AddSeconds(30);
                if (pending.Stage == "waiting")
                {
                    var context = GetStableUpdateInstallContext();
                    if (StableUpdateInstallSafety.CanInstall(context.BridgeEnabled, context.YandexProcessRunning,
                        context.PlaybackStateKnown, context.InstallerBusy))
                        await InstallStableUpdateAsync();
                    else _deliveryNextStableCheck = now.AddSeconds(30);
                }
                else await CheckStableUpdateIfSafeAsync();
            }
            if (_deliveryBinding != binding || _closing) return;
            await RetryYandexDeliveryAsync(journal);
            if (_deliveryBinding != binding || _closing || now < _deliveryNextSend) return;
            _deliveryNextSend = now.AddMinutes(5);
            // Resend current acknowledgements as heartbeats, so the admin can
            // distinguish a failed device still retrying from one that is offline.
            foreach (var entry in journal.Snapshot().OrderByDescending(e => e.Dirty).ThenByDescending(e => e.UpdatedAt).Take(16))
            {
                if (_closing || CurrentDeliveryJournal() != journal) return;
                try
                {
                    using var timeout = new CancellationTokenSource(TimeSpan.FromSeconds(4));
                    var ack = await _api.ReportUpdateAsync(entry, timeout.Token);
                    if (CurrentDeliveryJournal() != journal) return;
                    if (ack.TryGetProperty("ack", out var identity) && identity.GetString() == entry.Identity &&
                        ack.TryGetProperty("revision", out var revision) && revision.GetInt64() == entry.Revision)
                        journal.Acknowledge(entry.Kind, entry.Identity, entry.Revision);
                }
                catch { _deliveryNextSend = now.AddSeconds(30); break; }
            }
        }
        catch { DiagnosticLog.Record("UPDATE_DELIVERY_RETRY_DEFERRED"); }
        finally { _deliveryBusy = false; }
    }

    private async Task RetryYandexDeliveryAsync(UpdateDeliveryJournal journal)
    {
        if (_integrationBusy || _stableUpdateCheckBusy || _hostProbeBusy || _closing) return;
        var version = _hostReport?.Version ?? "";
        var identity = YandexDeliveryIdentity(version);
        var entry = journal.Snapshot().FirstOrDefault(e => e.Kind == "yandex" && e.Identity == identity);
        if (entry is null || entry.Stage is "success" or "blocked" || entry.RetryAt > DateTimeOffset.UtcNow) return;
        var resumePrepared = _nativeInstallState == NativeInstallState.Prepared &&
            UpdateDeliveryJournal.MayResumeNativePreparation(entry);
        if (!(_nativeInstallState == NativeInstallState.VerifiedVendorUpdate || resumePrepared ||
            _nativeInstallState == NativeInstallState.Active && !_installedModule.MatchesApplication)) return;
        // Never call the interactive Start path: it may launch Yandex. Previously
        // approved exact pairs alone can be applied here, only after a normal exit.
        if (_bridge.HasFreshHeartbeat || TryGetYandexProcessRunning() != false ||
            (_nativeInstallState != NativeInstallState.Active && !resumePrepared &&
                !NativeIntegrationManager.IsPreviouslyApprovedVendorUpdate())) return;
        _integrationBusy = true;
        try
        {
            if (CurrentDeliveryJournal() != journal) return;
            journal.Observe("yandex", version, identity, version, "installing", newAttempt: entry.Stage is "failed" or "installing");
            using var timeout = new CancellationTokenSource(TimeSpan.FromSeconds(5));
            var entitlement = await _api.GetEntitlementAsync(timeout.Token);
            if (CurrentDeliveryJournal() != journal) return;
            if (!PlaybackEntitlement.Allowed(entitlement, DateTimeOffset.UtcNow))
            {
                journal.Observe("yandex", version, identity, version, "failed", "ENTITLEMENT_NOT_CONFIRMED");
                return;
            }
            if (_bridge.HasFreshHeartbeat || TryGetYandexProcessRunning() != false) return;
            var upgrade = _nativeInstallState == NativeInstallState.Active;
            await Task.Run(() => upgrade ? NativeIntegrationManager.Upgrade(allowCloseYandex: false) :
                NativeIntegrationManager.Install(allowCloseYandex: false));
        }
        catch
        {
            journal.Observe("yandex", version, identity, version, "failed", "NATIVE_UPDATE_APPLY_FAILED");
        }
        finally
        {
            _integrationBusy = false;
            await RefreshHostAsync(); // Exact native inspection, not metadata receipt, confirms success.
        }
    }
}
