using System.Windows.Forms;
using Celikom.NativeInstaller;

namespace Celikom.Companion;

public partial class MainWindow
{
    private readonly System.Windows.Forms.Timer _stableUpdatePulse = new()
        { Interval = StableUpdatePendingPollPolicy.StartupDelayMs };
    private bool _stableUpdateCheckBusy;

    private void InitializeStableUpdateScheduler()
    {
        _stableUpdatePulse.Tick += async (_, _) =>
        {
            _stableUpdatePulse.Interval = StableUpdatePendingPollPolicy.NormalIntervalMs;
            await CheckStableUpdateIfSafeAsync();
        };
    }

    private async Task CheckStableUpdateIfSafeAsync()
    {
        if (_stableUpdateCheckBusy || _closing ||
            !StableUpdateTrustConfiguration.TryGetProduction(out _))
            return;

        _stableUpdateCheckBusy = true;
        DiagnosticLog.Record("STABLE_UPDATE_BACKGROUND_CHECK_STARTED");
        try
        {
            // Periodic work only stages verified bytes; never restarts a live UI.
            var result = await Task.Run(() =>
                StableUpdateInstallCoordinator.CheckAndInstallAsync(
                    () => (StableUpdateInstallCoordinator.Context)Invoke(
                        new Func<StableUpdateInstallCoordinator.Context>(GetStableUpdateInstallContext))!,
                    installRequested: false));
            if (!string.IsNullOrWhiteSpace(result.DiagnosticCode))
                DiagnosticLog.Record(result.DiagnosticCode);
        }
        catch
        {
            DiagnosticLog.Record("STABLE_UPDATE_CHECK_FAILED");
        }
        finally
        {
            _stableUpdateCheckBusy = false;
        }
    }

    private StableUpdateInstallCoordinator.Context GetStableUpdateInstallContext()
    {
        var yandexRunning = !AppUpdateManager.CanLaunchWithoutPlaybackInterrupt(
            bridgeEnabled: false);
        var nativeStateKnown = _nativeInstallState is
            NativeInstallState.Active or NativeInstallState.NotInstalled;
        return new StableUpdateInstallCoordinator.Context(
            BridgeEnabled: _bridge.Enabled,
            YandexProcessRunning: yandexRunning,
            PlaybackStateKnown: _bridgeStarted && nativeStateKnown,
            InstallerBusy: _integrationBusy || _updatingApplication ||
                _closing || _hostProbeBusy,
            HasSession: _api.IsLoggedIn,
            NativeWasInstalled: _nativeInstallState == NativeInstallState.Active &&
                _installedModule.MatchesApplication,
            BridgeResponds: _bridgeStarted && _bridge.HasFreshHeartbeat &&
                !_bridge.PlayerUnavailable);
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
