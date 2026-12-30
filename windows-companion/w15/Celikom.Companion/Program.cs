using Celikom.NativeInstaller;

namespace Celikom.Companion;

internal static class Program
{
    private const string MutexName = @"Local\CELIKOM.Windows.Companion.SingleInstance";
    private const string SignalName = @"Local\CELIKOM.Windows.Companion.Show";

    [STAThread]
    static int Main(string[] args)
    {
        if (args.Length == 1 && args[0] == "--restore-native")
        {
            try
            {
                NativeIntegrationManager.Restore();
                return 0;
            }
            catch { return 2; }
        }

        var background = args.Contains("--background");
        var completedUpdate = args.Contains("--complete-update");
        using var mutex = new Mutex(true, MutexName, out var firstInstance);
        if (!firstInstance)
        {
            DiagnosticLog.Record(background ? "APP_SECONDARY_BACKGROUND" : "APP_SECONDARY_MANUAL");
            // Opening the app manually while it runs in the tray brings up
            // the existing popup, rather than starting competing bridges.
            if (!background)
            {
                try
                {
                    using var other = EventWaitHandle.OpenExisting(SignalName);
                    other.Set();
                }
                catch (WaitHandleCannotBeOpenedException) { }
                catch (UnauthorizedAccessException) { }
            }
            return 0;
        }
        DiagnosticLog.Record(completedUpdate ? "APP_LAUNCH_POST_UPDATE" :
            background ? "APP_LAUNCH_BACKGROUND" : "APP_LAUNCH_MANUAL");
        // Only a genuinely new launch may install an already staged release.
        // Never install on a tray activation or on the installer's own relaunch.
        if (StableUpdateLaunchPolicy.ShouldTryPendingInstall(completedUpdate,
                StableUpdatePackageStager.HasPendingPackage(),
                !AppUpdateManager.CanLaunchWithoutPlaybackInterrupt(false)) &&
            TryInstallPendingAtLaunch(background))
            return 0;
        ApplicationConfiguration.Initialize();
        using var signal = new EventWaitHandle(false,
            EventResetMode.AutoReset, SignalName);
        using var app = new MainWindow(completedUpdate, background);
        var registration = ThreadPool.RegisterWaitForSingleObject(signal,
            (_, _) =>
            {
                if (!app.IsDisposed && app.IsHandleCreated)
                {
                    try { app.BeginInvoke(new Action(app.RestoreWindowFromSecondLaunch)); }
                    catch (InvalidOperationException) { }
                }
            }, null, Timeout.Infinite, executeOnlyOnce: false);
        try { Application.Run(app); }
        finally { registration.Unregister(null); }
        return 0;
    }

    private static bool TryInstallPendingAtLaunch(bool background)
    {
        try
        {
            if (!StableUpdateTrustConfiguration.TryGetProduction(out _)) return false;
            var nativeState = NativeIntegrationManager.Inspect();
            var session = SignedUpdateSessionIdentity.ReadExisting();
            if (session is null) return false;
            using var timeout = new CancellationTokenSource(
                StableUpdateLaunchPolicy.PendingCheckTimeout);
            var result = StableUpdateInstallCoordinator.CheckAndInstallAsync(
                () => new StableUpdateInstallCoordinator.Context(false,
                    !AppUpdateManager.CanLaunchWithoutPlaybackInterrupt(false),
                    nativeState is NativeInstallState.Active or NativeInstallState.NotInstalled,
                    false, !string.IsNullOrWhiteSpace(session.Email),
                    nativeState == NativeInstallState.Active),
                timeout.Token, installRequested: true, pendingOnly: true,
                backgroundStartup: background).GetAwaiter().GetResult();
            if (!string.IsNullOrWhiteSpace(result.DiagnosticCode))
                DiagnosticLog.Record(result.DiagnosticCode);
            return result.Outcome == StableUpdateInstallCoordinator.Outcome.InstallerStarted;
        }
        catch { return false; }
    }
}

internal static class StableUpdateLaunchPolicy
{
    // Bounded only for signed pending-package revalidation at a safe launch.
    // The slow previous-version setup is always warmed in background, never
    // downloaded from this startup path when the base cache is missing.
    internal static readonly TimeSpan PendingCheckTimeout = TimeSpan.FromSeconds(25);

    internal static bool ShouldTryPendingInstall(bool completedUpdate, bool pendingPackage,
        bool yandexRunning) => !completedUpdate && pendingPackage && !yandexRunning;
}
