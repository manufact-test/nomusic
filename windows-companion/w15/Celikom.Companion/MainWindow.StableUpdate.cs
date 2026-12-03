using System.Windows.Forms;
using Celikom.NativeInstaller;

namespace Celikom.Companion;

public partial class MainWindow
{
    private readonly System.Windows.Forms.Timer _stableUpdatePulse = new()
        { Interval = StableUpdatePendingPollPolicy.StartupDelayMs };
    private bool _stableUpdateCheckBusy;
    private CancellationTokenSource? _stableUpdateCheckCancellation;

    private void InitializeStableUpdateScheduler()
    {
        _stableUpdatePulse.Tick += async (_, _) =>
        {
            _stableUpdatePulse.Interval = StableUpdatePendingPollPolicy.NormalIntervalMs;
            await CheckStableUpdateIfSafeAsync();
        };
    }

    private async Task CheckStableUpdateIfSafeAsync(bool manual = false)
    {
        if (_stableUpdateCheckBusy || _closing) return;
        if (!StableUpdateTrustConfiguration.TryGetProduction(out _))
        {
            if (manual) SetStableUpdateUiState(StableUpdateUiState.Failed, clearProgress: true);
            return;
        }

        _stableUpdateCheckBusy = true;
        _stableUpdateCheckCancellation?.Dispose();
        _stableUpdateCheckCancellation = new CancellationTokenSource();
        var cancellationToken = _stableUpdateCheckCancellation.Token;
        DiagnosticLog.Record(manual
            ? "STABLE_UPDATE_MANUAL_CHECK_STARTED"
            : "STABLE_UPDATE_BACKGROUND_CHECK_STARTED");
        SetStableUpdateUiState(StableUpdateUiState.Checking, clearProgress: true);
        var progress = new Progress<StableUpdateDownloadProgress>(OnStableUpdateDownloadProgress);
        var deliveryJournal = CurrentDeliveryJournal();
        BeginStableDeliveryAttempt(deliveryJournal);
        var deliveryFailureCode = "STABLE_UPDATE_ATTEMPT_FAILED";

        try
        {
            // Discovery and verified download never stop the live bridge.
            // The coordinator receives progress from both the target package
            // and the separately verified recovery image.
            var result = await Task.Run(() =>
                StableUpdateInstallCoordinator.CheckAndInstallAsync(
                    () => (StableUpdateInstallCoordinator.Context)Invoke(
                        new Func<StableUpdateInstallCoordinator.Context>(GetStableUpdateInstallContext))!,
                    cancellationToken,
                    installRequested: false,
                    downloadProgress: progress,
                    releaseObserved: release => ObserveStableDelivery(release, deliveryJournal)), cancellationToken);

            if (!string.IsNullOrWhiteSpace(result.DiagnosticCode))
            {
                DiagnosticLog.Record(result.DiagnosticCode);
                deliveryFailureCode = result.DiagnosticCode;
            }

            switch (result.Outcome)
            {
                case StableUpdateInstallCoordinator.Outcome.NoUpdate:
                    SetStableUpdateUiState(StableUpdateUiState.Latest, clearProgress: true);
                    break;
                case StableUpdateInstallCoordinator.Outcome.DownloadedWaitingForSafePoint:
                    SetStableUpdateUiState(StableUpdateUiState.Ready, result.TargetVersion);
                    break;
                case StableUpdateInstallCoordinator.Outcome.TrustNotConfigured:
                case StableUpdateInstallCoordinator.Outcome.Deferred:
                case StableUpdateInstallCoordinator.Outcome.PendingTransaction:
                case StableUpdateInstallCoordinator.Outcome.SupervisorNotReady:
                case StableUpdateInstallCoordinator.Outcome.InstallerLaunchFailed:
                case StableUpdateInstallCoordinator.Outcome.Failed:
                    if (manual || result.Outcome != StableUpdateInstallCoordinator.Outcome.Deferred)
                    {
                        if (manual) DiagnosticLog.Record("STABLE_UPDATE_MANUAL_CHECK_FAILED");
                        SetStableUpdateUiState(StableUpdateUiState.Failed, result.TargetVersion);
                    }
                    else
                    {
                        SetStableUpdateUiState(StableUpdateUiState.Idle, clearProgress: true);
                    }
                    break;
                case StableUpdateInstallCoordinator.Outcome.InstallerStarted:
                    // Background discovery is never allowed to install.
                    SetStableUpdateUiState(StableUpdateUiState.Failed, result.TargetVersion);
                    break;
            }
        }
        catch (OperationCanceledException) when (cancellationToken.IsCancellationRequested)
        {
            // Closing CELIKOM preserves the verified partial download for the next run.
        }
        catch
        {
            if (manual) DiagnosticLog.Record("STABLE_UPDATE_MANUAL_CHECK_FAILED");
            SetStableUpdateUiState(StableUpdateUiState.Failed);
        }
        finally
        {
            RecordStableDelivery(_stableUpdateUiState switch {
                StableUpdateUiState.Ready or StableUpdateUiState.InstallBlocked or StableUpdateUiState.InstallWaitingForBridgeIdle => "waiting",
                StableUpdateUiState.Installing => "installing",
                StableUpdateUiState.Failed => "failed",
                _ => "pending"
            }, _stableUpdateUiState == StableUpdateUiState.Failed ? deliveryFailureCode : "", deliveryJournal);
            _stableUpdateCheckBusy = false;
            _stableUpdateCheckCancellation?.Dispose();
            _stableUpdateCheckCancellation = null;
            if (!_closing) RenderCompactUpdate();
        }
    }

    private async void StableUpdateUiActionAsync(object? sender, EventArgs e)
    {
        if (StableUpdateUiPresentation.ActionRequestsInstall(_stableUpdateUiState))
        {
            await InstallStableUpdateAsync();
            return;
        }
        await CheckStableUpdateIfSafeAsync(manual: true);
    }

    private async Task InstallStableUpdateAsync()
    {
        if (_stableUpdateCheckBusy || _closing) return;
        var initial = GetStableUpdateInstallContext();
        if (initial.YandexProcessRunning)
        {
            DiagnosticLog.Record("STABLE_UPDATE_MANUAL_INSTALL_BLOCKED_YANDEX");
            SetStableUpdateUiState(StableUpdateUiState.InstallBlocked);
            return;
        }
        if (initial.BridgeEnabled)
        {
            SetStableUpdateUiState(StableUpdateUiState.InstallWaitingForBridgeIdle);
            return;
        }
        if (!StableUpdateInstallSafety.CanInstall(
            initial.BridgeEnabled, initial.YandexProcessRunning,
            initial.PlaybackStateKnown, initial.InstallerBusy))
        {
            SetStableUpdateUiState(StableUpdateUiState.InstallUnavailable);
            return;
        }
        if (!StableUpdateTrustConfiguration.TryGetProduction(out _))
        {
            SetStableUpdateUiState(StableUpdateUiState.Failed);
            return;
        }

        _stableUpdateCheckBusy = true;
        _stableUpdateCheckCancellation?.Dispose();
        _stableUpdateCheckCancellation = new CancellationTokenSource();
        var cancellationToken = _stableUpdateCheckCancellation.Token;
        RecordStableDelivery("installing");
        SetStableUpdateUiState(StableUpdateUiState.Installing, clearProgress: true);
        var progress = new Progress<StableUpdateDownloadProgress>(OnStableUpdateDownloadProgress);
        var deliveryJournal = CurrentDeliveryJournal();
        BeginStableDeliveryAttempt(deliveryJournal);
        var deliveryFailureCode = "STABLE_UPDATE_ATTEMPT_FAILED";

        try
        {
            // The signed feed and pending bytes are revalidated immediately
            // before launch. The coordinator retains the strict safe-point
            // gate; only after it starts the installer do we close CELIKOM.
            var result = await Task.Run(() =>
                StableUpdateInstallCoordinator.CheckAndInstallAsync(
                    () => (StableUpdateInstallCoordinator.Context)Invoke(
                        new Func<StableUpdateInstallCoordinator.Context>(GetStableUpdateInstallContext))!,
                    cancellationToken,
                    installRequested: true,
                    pendingOnly: false,
                    backgroundStartup: false,
                    downloadProgress: progress,
                    releaseObserved: release => ObserveStableDelivery(release, deliveryJournal)), cancellationToken);

            if (!string.IsNullOrWhiteSpace(result.DiagnosticCode))
            {
                DiagnosticLog.Record(result.DiagnosticCode);
                deliveryFailureCode = result.DiagnosticCode;
            }

            if (result.Outcome == StableUpdateInstallCoordinator.Outcome.InstallerStarted)
            {
                DiagnosticLog.Record("STABLE_UPDATE_MANUAL_INSTALL_STARTED");
                RecordStableDelivery("installing", journal: deliveryJournal);
                RequestExit();
                return;
            }

            var current = GetStableUpdateInstallContext();
            if (current.YandexProcessRunning)
            {
                SetStableUpdateUiState(StableUpdateUiState.InstallBlocked,
                    result.TargetVersion);
                return;
            }
            if (current.BridgeEnabled)
            {
                SetStableUpdateUiState(StableUpdateUiState.InstallWaitingForBridgeIdle,
                    result.TargetVersion);
                return;
            }
            if (!StableUpdateInstallSafety.CanInstall(current.BridgeEnabled,
                    current.YandexProcessRunning, current.PlaybackStateKnown,
                    current.InstallerBusy))
            {
                SetStableUpdateUiState(StableUpdateUiState.InstallUnavailable,
                    result.TargetVersion);
                return;
            }

            switch (result.Outcome)
            {
                case StableUpdateInstallCoordinator.Outcome.NoUpdate:
                    SetStableUpdateUiState(StableUpdateUiState.Latest, clearProgress: true);
                    break;
                case StableUpdateInstallCoordinator.Outcome.DownloadedWaitingForSafePoint:
                    SetStableUpdateUiState(StableUpdateUiState.Ready, result.TargetVersion);
                    break;
                default:
                    SetStableUpdateUiState(StableUpdateUiState.Failed, result.TargetVersion);
                    break;
            }
        }
        catch (OperationCanceledException) when (cancellationToken.IsCancellationRequested)
        {
            // The partial file remains available for a future retry.
        }
        catch
        {
            SetStableUpdateUiState(StableUpdateUiState.Failed);
        }
        finally
        {
            RecordStableDelivery(_stableUpdateUiState switch {
                StableUpdateUiState.Ready or StableUpdateUiState.InstallBlocked or StableUpdateUiState.InstallWaitingForBridgeIdle => "waiting",
                StableUpdateUiState.Installing => "installing",
                StableUpdateUiState.Failed => "failed",
                _ => "pending"
            }, _stableUpdateUiState == StableUpdateUiState.Failed ? deliveryFailureCode : "", deliveryJournal);
            _stableUpdateCheckBusy = false;
            _stableUpdateCheckCancellation?.Dispose();
            _stableUpdateCheckCancellation = null;
            if (!_closing) RenderCompactUpdate();
        }
    }

    private void OnStableUpdateDownloadProgress(StableUpdateDownloadProgress progress)
    {
        if (_closing || IsDisposed ||
            _stableUpdateUiState is StableUpdateUiState.Ready or
                StableUpdateUiState.Latest or StableUpdateUiState.Failed or
                StableUpdateUiState.InstallBlocked or StableUpdateUiState.InstallUnavailable)
            return;

        _stableUpdateDownloadedBytes = progress.BytesReceived;
        _stableUpdateTotalBytes = progress.TotalBytes;
        SetStableUpdateUiState(
            progress.Purpose == StableUpdateDownloadPurpose.RecoveryPackage
                ? StableUpdateUiState.PreparingRecovery
                : StableUpdateUiState.Downloading,
            progress.Version);
    }

    private StableUpdateInstallCoordinator.Context GetStableUpdateInstallContext()
    {
        var yandexRunning = !AppUpdateManager.CanLaunchWithoutPlaybackInterrupt(
            bridgeEnabled: false);
        var nativeStateKnown = _nativeInstallState is
            NativeInstallState.Active or NativeInstallState.NotInstalled;
        return new StableUpdateInstallCoordinator.Context(
            // The configured bridge may remain enabled while Yandex is closed.
            // Only a live Yandex process or its fresh native heartbeat blocks install;
            // the owner must not need to press Stop just to apply an update.
            BridgeEnabled: StableUpdateInstallContextPolicy.BridgeBlocksInstall(
                _bridge.Enabled, yandexRunning, _bridge.HasFreshHeartbeat),
            YandexProcessRunning: yandexRunning,
            PlaybackStateKnown: StableUpdateInstallContextPolicy.PlaybackStateKnown(
                yandexRunning, nativeStateKnown),
            InstallerBusy: _integrationBusy || _updatingApplication ||
                _closing || _hostProbeBusy,
            HasSession: _api.IsLoggedIn,
            NativeWasInstalled: _nativeInstallState == NativeInstallState.Active &&
                _installedModule.MatchesApplication,
            BridgeResponds: _bridgeStarted && _bridge.HasFreshHeartbeat &&
                !_bridge.PlayerUnavailable);
    }

    private void SetStableUpdateUiState(
        StableUpdateUiState state, Version? targetVersion = null, bool clearProgress = false)
    {
        _stableUpdateUiState = state;
        if (targetVersion is not null) _stableUpdateTargetVersion = targetVersion;
        if (clearProgress)
        {
            _stableUpdateDownloadedBytes = 0;
            _stableUpdateTotalBytes = 0;
        }
        RenderCompactUpdate();
        if (_compactReady) LayoutCompact();
    }
}

/// <summary>
/// W145: a verified pending update switches to cheap 30-second safe-point
/// checks. No repeated network discovery is made while Yandex is still in use.
/// </summary>
public static class StableUpdatePendingPollPolicy
{
    public const int StartupDelayMs = 2 * 60 * 1000;
    public const int NormalIntervalMs = 30 * 60 * 1000;
    public const int WaitingIntervalMs = 30 * 1000;

    public static int IntervalMs(bool waitingForSafePoint) =>
        waitingForSafePoint ? WaitingIntervalMs : NormalIntervalMs;

    public static bool ShouldInspectFeed(bool waitingForSafePoint, bool safeNow) =>
        !waitingForSafePoint || safeNow;
}
