using System.Diagnostics;
using System.Drawing;
using System.Net.NetworkInformation;
using Celikom.NativeInstaller;

namespace Celikom.Companion;

/// <summary>
/// One native CELIKOM window, never a media player. Yandex remains the
/// only source of media keys, queue, pause and seek.
/// </summary>
public sealed partial class MainWindow : Form
{
    // Windows presentation follows the actual shipped Chrome extension popup.css.
    // Keep these colors synchronized with extension/popup/popup.css (W59).
    private static readonly Color Ink = ColorTranslator.FromHtml("#F4F7F8");
    private static readonly Color Paper = ColorTranslator.FromHtml("#0B1013");
    private static readonly Color Surface = ColorTranslator.FromHtml("#141B1F");
    private static readonly Color Secondary = ColorTranslator.FromHtml("#AAB8BE");
    private static readonly Color Accent = ColorTranslator.FromHtml("#66E0BF");
    private static readonly Color AccentInk = ColorTranslator.FromHtml("#07110E");
    private static readonly Color Border = ColorTranslator.FromHtml("#2A3439");
    private static readonly Color Danger = ColorTranslator.FromHtml("#F05A69");
    private const string DefaultApiOrigin = CelikomApi.ProductionOrigin;

    private readonly SessionStore _store = new();
    private NativeTokenPublisher? _nativeToken;
    private readonly CelikomApi _api;
    private readonly BridgeServer _bridge;
    private readonly TextBox _origin = new();
    private readonly TextBox _email = new();
    private readonly TextBox _password = new();
    private readonly TextBox _code = new();
    private readonly Label _status = new TypographyLabel();
    private readonly Label _song = new TypographyLabel();
    private readonly Label _hostStatus = new TypographyLabel();
    private readonly Label _versionFooter = new TypographyLabel();
    private readonly PopupButton _updateApplication = new();
    private NativeModuleIdentity _installedModule = NativeModuleIdentity.Unknown;
    private bool _updatingApplication;
    private readonly bool _finishApplicationUpdate;
    private readonly bool _backgroundStartup;
    private bool _autoReconnectBusy;
    private DateTimeOffset _autoReconnectLastAttempt;
    private readonly PopupButton _connectYandex = new();
    private readonly PopupButton _restoreYandex = new();
    private NativeInstallState _nativeInstallState = NativeInstallState.NotInstalled;
    private bool _integrationBusy;
    private YandexHostResult? _hostReport;
    private bool _hostProbeBusy;
    private Task? _hostProbeTask; // shared by startup and background inspection
    private readonly YandexFailureRecheckGate _failureRecheckGate = new();
    private DateTimeOffset _lastHostProbe;
    private readonly Label _accountStatus = new TypographyLabel();
    private readonly PopupButton _login = new();
    private readonly PopupButton _logout = new();
    private readonly PopupButton _start = new();
    private readonly PopupButton _stop = new();
    private readonly Label _connectionState = new TypographyLabel();
    private readonly Panel _connectionMark = new(); // exact 7px indicator; Label enforces 10px minimum on Windows
    private readonly Label _switchHint = new TypographyLabel();
    private readonly PopupButton _rotate = new();
    private readonly PopupButton _copy = new();
    private readonly NotifyIcon _tray;
    private bool _ownerExitRequested;
    public bool OwnerExitRequested => _ownerExitRequested;
    private readonly Panel _pages = new();
    private readonly Panel _homePanel = new();
    private readonly Panel _accountPanel = new();
    private readonly PopupButton _homeTab = new();
    private readonly PopupButton _accountTab = new();
    private readonly Panel _accountSignedOut = new();
    private readonly Panel _accountSignedIn = new();
    private readonly Label _signedInIdentity = new TypographyLabel();
    private readonly Panel _staffPanel = new();
    private readonly PopupButton _diagnosticsButton = new();
    private bool _diagnosticsAllowed;
    private int _diagnosticsEpoch;
    private string _diagnosticsVerifiedOrigin = "";
    private string _diagnosticsVerifiedInstallation = "";
    private string _diagnosticsVerifiedEmail = "";

    private bool DiagnosticsVerificationStillCurrent()
    {
        var session = _api.Settings;
        return _api.IsLoggedIn && _diagnosticsAllowed &&
            string.Equals(_diagnosticsVerifiedOrigin, session.Origin, StringComparison.Ordinal) &&
            string.Equals(_diagnosticsVerifiedInstallation, session.InstallationId, StringComparison.Ordinal) &&
            string.Equals(_diagnosticsVerifiedEmail, session.Email, StringComparison.OrdinalIgnoreCase);
    }

    private void RevokeDiagnosticsVisibility()
    {
        _diagnosticsAllowed = false;
        _staffPanel.Visible = false;
        _diagnosticsVerifiedOrigin = "";
        _diagnosticsVerifiedInstallation = "";
        _diagnosticsVerifiedEmail = "";
    }
    private bool _bridgeStarted;
    // A brief server outage may suspend music. Never auto-start without a new,
    // positive authenticated entitlement and the user's original Start intent.
    private bool _resumeAfterNetworkFailure;
    // Last fresh player state captured before a transient entitlement suspension clears the bridge lease.
    // Presentation only: this snapshot never grants playback or proves the decoder source.
    private string _networkRecoveryPlaybackState = "UNKNOWN";
    private volatile bool _autorunAwaitingNativePlayer;
    private DateTimeOffset _lastNetworkRecheckHint;
    private DateTimeOffset _lastNetworkRouteLoggedAt;
    private CancellationTokenSource? _compactAccessRequestCancellation;
    private bool _networkRouteRecheckPending;
    private bool _networkRouteValidationInProgress;
    private CancellationTokenSource? _networkRouteCancelledRequest;
    private int _networkRouteEpoch;
    private bool _closing;
    private bool _loggingIn;
    // Server is the authority; this periodic check only updates UI/state
    // after a subscription expires or the network becomes unavailable.
    private readonly System.Windows.Forms.Timer _entitlementPulse = new()
        { Interval = 15000 };
    // Track changes are event-driven; this pulse only expires a lost 12-second UI lease.
    private readonly System.Windows.Forms.Timer _playbackUiPulse = new()
        { Interval = 1000 };
    private readonly System.Windows.Forms.Timer _yandexProcessPulse = new()
        { Interval = 1000 };
    private readonly YandexProcessLifecycleTracker _yandexProcessLifecycle = new();
    private bool _lastPlaybackUiHeartbeatFresh;
    // Passive UI/heartbeat transitions for pause provenance; never control playback.
    private string _lastObservedPlaybackState = "";
    private string _lastObservedPlaybackTrack = "";
    private DateTimeOffset _lastObservedTrackChange;
    private readonly System.Windows.Forms.Timer _yandexVersionDebounce = new()
        { Interval = 1500 };
    private FileSystemWatcher? _yandexInstallWatcher;

    public MainWindow(bool finishApplicationUpdate = false, bool startBackground = false)
    {
        _finishApplicationUpdate = finishApplicationUpdate;
        _backgroundStartup = startBackground;
        // Build and measure the full compact popup before the user can see
        // any empty WinForms rectangles during the first HandleCreated paint.
        Opacity = 0;
        if (startBackground) ShowInTaskbar = false;
        _api = new CelikomApi(_store);
        _bridge = new BridgeServer(_api, _store);
        _bridge.Changed += () =>
        {
            if (_autorunAwaitingNativePlayer &&
                CompactPlaybackPresentation.AutorunNativeConnected(
                    _bridge.Enabled, _bridge.HasFreshHeartbeat,
                    _bridge.PlayerUnavailable, _bridge.LastStatus))
            {
                _autorunAwaitingNativePlayer = false;
                DiagnosticLog.Record("WIN_AUTORUN_CONNECTED_IN_TRAY");
            }
            RefreshPlaybackUi();
            if (_bridge.Enabled &&
                YandexFailureRecheckGate.IsNativeHandshakePresent(_bridge.LastStatus))
                _failureRecheckGate.ConfirmNativeHealthy();
            // A native HOST_ERROR is explicit; track source failures are not
            // evidence of a Yandex update. Never reload the player here.
            if (!_bridge.Enabled ||
                !YandexFailureRecheckGate.IsNativeHostFailure(_bridge.LastStatus) ||
                !IsHandleCreated || IsDisposed) return;
            try
            {
                BeginInvoke(new Action(() =>
                    _ = RecheckYandexAfterNativeFailureAsync("YANDEX_NATIVE_HOST_ERROR")));
            }
            catch (InvalidOperationException) { /* Window is shutting down. */ }
        };
        NetworkChange.NetworkAddressChanged += OnNetworkAddressChanged;
        InitializeStableUpdateScheduler();
        _updateDeliveryPulse.Tick += async (_, _) => await UpdateDeliveryTickAsync();

        Text = "CELIKOM"; // version is shown in the compact popup footer, not clipped in titlebar
        // ApplicationIcon is built from the SAME official extension "C" mark.
        // The PE resource survives installation, so it also brands the taskbar.
        try { Icon = Icon.ExtractAssociatedIcon(Application.ExecutablePath) ?? SystemIcons.Application; }
        catch { Icon = SystemIcons.Application; }
        ClientSize = new Size(462, 570);
        MinimumSize = new Size(430, 540);
        StartPosition = FormStartPosition.CenterScreen;
        Font = new Font("Segoe UI", 10F);
        BackColor = Paper;
        ForeColor = Ink;
        AutoScaleMode = AutoScaleMode.Dpi;
        KeyPreview = true;
        KeyDown += (_, key) =>
        {
            // Staff-only offline update. Ordinary users see no developer tools.
            if (_diagnosticsAllowed && key.Control && key.Shift && key.KeyCode == Keys.U)
            {
                key.Handled = true;
                UpdateApplicationAsync(this, EventArgs.Empty);
            }
            if (_diagnosticsAllowed && key.Control && key.Shift && key.KeyCode == Keys.D)
            {
                key.Handled = true;
                SaveDiagnosticsAuthorized(this, EventArgs.Empty);
            }
        };

        // One compact popup sourced from the actual Chrome extension layout.
        BuildCompactPopup();

        // Turn on Windows-login startup on the first app launch ONLY.
        // This creates a one-time preference marker so a user who disables
        // autostart will never be silently re-enrolled by an app update.
        WindowsLaunchSettings.EnsureFirstLaunchDefault(Application.ExecutablePath);
        var menu = new ContextMenuStrip();
        menu.Items.Add("Открыть CELIKOM", null, (_, _) => ShowMain());
        menu.Items.Add("Остановить подмену", null, (_, _) =>
        {
            DiagnosticLog.Record("STOP_TRAY_MENU_EVENT");
            StopPlaybackExplicitly();
        });
        menu.Items.Add(new ToolStripSeparator());
        var launchWithWindows = new ToolStripMenuItem();
        void SyncAutorunMenu()
        {
            var enabled = WindowsLaunchSettings.IsRunAtLoginEnabled(Application.ExecutablePath);
            launchWithWindows.Checked = enabled;
            launchWithWindows.Text = enabled
                ? "Отключить запуск с Windows"
                : "Включить запуск с Windows";
        }
        SyncAutorunMenu();
        menu.Opening += (_, _) => SyncAutorunMenu();
        launchWithWindows.Click += (_, _) =>
        {
            var enable = !WindowsLaunchSettings.IsRunAtLoginEnabled(Application.ExecutablePath);
            if (WindowsLaunchSettings.TrySetRunAtLogin(Application.ExecutablePath, enable))
            {
                SyncAutorunMenu();
                DiagnosticLog.Record(enable ? "WIN_AUTORUN_ENABLED_BY_OWNER" :
                    "WIN_AUTORUN_DISABLED_BY_OWNER");
                if (enable && !_bridge.Enabled)
                {
                    DiagnosticLog.Record("AUTO_RESUME_OWNER_ENABLED");
                    _ = ResumeSavedPlaybackAsync();
                }
            }
            else
                MessageBox.Show(this, "Не удалось изменить автозапуск Windows. Проверь разрешения учётной записи.",
                    "CELIKOM", MessageBoxButtons.OK, MessageBoxIcon.Warning);
        };
        menu.Items.Add(launchWithWindows);
        menu.Items.Add("Выход", null, (_, _) => RequestExit());
        _tray = new NotifyIcon
        {
            Icon = Icon, ContextMenuStrip = menu,
            Visible = true, Text = "CELIKOM — выключено"
        };
        _tray.DoubleClick += (_, _) => ShowMain();
        Resize += (_, _) => { if (WindowState == FormWindowState.Minimized) Hide(); };
        _entitlementPulse.Tick += (_, _) =>
        {
            // Entitlement revalidation cadence is independent of the current-player UI lease.
            if (!_closing && _api.IsLoggedIn)
                _ = RefreshCompactAccountBackgroundAsync();
            // Yandex's own updater can replace an ACTIVE native pair while
            // CELIKOM stays in the tray. Detect it without touching vendor files.
            if (!_closing && !_integrationBusy && !_hostProbeBusy &&
                (DateTimeOffset.UtcNow - _lastHostProbe > TimeSpan.FromMinutes(2) ||
                 DateTimeOffset.UtcNow >= _yandexUpdateNextCheck))
                _ = RefreshHostAsync();
            // Background reconnect only if the owner previously requested
            // playback, opted into autorun and has fresh server entitlement.
            if (!_closing && PlaybackStartGate.CanBackgroundAutoResume(_backgroundStartup) &&
                !_integrationBusy && !_autoReconnectBusy &&
                !_bridge.Enabled && _api.IsLoggedIn &&
                DateTimeOffset.UtcNow - _autoReconnectLastAttempt > TimeSpan.FromMinutes(2) &&
                WindowsLaunchSettings.MayResume(_api.Settings, Application.ExecutablePath))
                _ = ResumeSavedPlaybackAsync();
        };
        _playbackUiPulse.Tick += (_, _) =>
        {
            RefreshPendingCompactPresence();
            var fresh = _bridge.HasFreshHeartbeat;
            if (fresh != _lastPlaybackUiHeartbeatFresh || _resumeAfterNetworkFailure)
                RefreshPlaybackUi();
        };
        _yandexProcessPulse.Tick += (_, _) =>
        {
            var running = TryGetYandexProcessRunning();
            if (!running.HasValue) return;
            if (_yandexProcessLifecycle.Observe(running.Value) &&
                (_bridge.Enabled || _resumeAfterNetworkFailure))
            {
                ++_compactStartEpoch;
                _compactStarting = false;
                _compactStartupText = "";
                _bridge.MarkPlayerUnavailable(retireNativeHostInstance: true);
            }
        };
        _yandexVersionDebounce.Tick += async (_, _) =>
        {
            _yandexVersionDebounce.Stop();
            if (!_closing && !_integrationBusy)
                await RefreshHostAsync();
        };
        FormClosing += ClosingAsync;
        FormClosed += (_, _) =>
        {
            _playbackUiPulse.Stop();
            _playbackUiPulse.Dispose();
            _yandexProcessPulse.Stop();
            _yandexProcessPulse.Dispose();
            _stableUpdatePulse.Stop();
            _stableUpdatePulse.Dispose();
            _updateDeliveryPulse.Stop();
            _updateDeliveryPulse.Dispose();
        };
        Shown += async (_, _) =>
        {
            RenderCompact();
            LayoutCompact();
            InitializeYandexInstallWatcher();
            if (_backgroundStartup)
            {
                // Zero visible loading window on OS sign-in; the tray still
                // initializes and handles remote Yandex launch later.
                Hide();
                Opacity = 1;
            }
            else
            {
                // Reveal only after a complete first layout; prevents the
                // owner-observed flash of empty unpainted UI squares.
                BeginInvoke(new Action(() => { if (!IsDisposed) Opacity = 1; }));
            }
            // W117: seed the signed last-known-good package only when the
            // production trust tuple is pinned and Yandex is safely idle.
            _ = Task.Run(StableUpdateSupervisorLauncher.StartTargetHealthConfirmation);
            // The updater scheduler owns LKG bootstrap; do not double-download on startup.
            await StartBridgeAsync();
            _entitlementPulse.Start();
            _updateDeliveryPulse.Start();
            _playbackUiPulse.Start();
            _yandexProcessPulse.Start();
            await RefreshHostAsync();
            if (_finishApplicationUpdate) await CompleteApplicationUpdateAsync();
            if (_api.IsLoggedIn)
            {
                await RefreshDiagnosticsAccessAsync();
                await RefreshCompactAccessAsync(force: true);
                _ = RefreshCompactBenefitsAsync();
            }
            if (_backgroundStartup)
                await ResumeSavedPlaybackAsync();

            // The stable updater remains dormant until the release build embeds
            // the approved P-256 public key and fixed HTTPS origin.
            if (StableUpdateTrustConfiguration.TryGetProduction(out _))
            {
                _stableUpdatePulse.Start(); // initial background check is deferred until UI settles
            }
        };
        Activated += (_, _) =>
        {
            if (DateTimeOffset.UtcNow - _lastHostProbe > TimeSpan.FromMinutes(2))
                _ = RefreshHostAsync();
            if (_api.IsLoggedIn) _ = RefreshCompactAccessAsync();
        };
        UpdateSafe();
    }

    private void NavigateAccount(bool account)
    {
        if (_compactReady)
        {
            _compactAccountOpen = account;
            LayoutCompact();
            return;
        }
        _accountPanel.Visible = account;
        _homePanel.Visible = !account;
        if (account) _accountPanel.BringToFront();
        else _homePanel.BringToFront();
        UpdateNavigation(account);
    }

    private void UpdateNavigation(bool account)
    {
        _accountTab.BackColor = !_api.IsLoggedIn ? Danger : (account ? Accent : Surface);
        _accountTab.ForeColor = !_api.IsLoggedIn ? Color.White : (account ? AccentInk : Ink);
        _homeTab.BackColor = account ? Surface : Accent;
        _homeTab.ForeColor = account ? Ink : AccentInk;
        _accountTab.Invalidate();
        _homeTab.Invalidate();
    }

    private static TableLayoutPanel PageLayout(Control page)
    {
        var root = new TableLayoutPanel
        {
            Dock = DockStyle.Fill,
            ColumnCount = 1,
            RowCount = 0,
            Padding = new Padding(18, 18, 18, 9),
            BackColor = Paper,
            AutoScroll = false
        };
        root.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 100));
        page.Controls.Add(root);
        return root;
    }

    private static void Add(TableLayoutPanel layout, Control control, int height)
    {
        layout.RowStyles.Add(new RowStyle(SizeType.Absolute, height));
        layout.RowCount++;
        control.Dock = DockStyle.Fill;
        control.Margin = new Padding(0, 2, 0, 3);
        layout.Controls.Add(control, 0, layout.RowCount - 1);
    }

    private static Label Label(string text, int font = 10, bool bold = false, Color? color = null) =>
        new TypographyLabel()
        {
            Text = text, TextAlign = ContentAlignment.MiddleLeft,
            Font = new Font("Segoe UI", font, bold ? FontStyle.Bold : FontStyle.Regular),
            ForeColor = color ?? Ink,
            BackColor = Paper,
            AutoEllipsis = true
        };

    private static Button Button(string caption, bool primary)
    {
        var btn = new PopupButton
        {
            Text = caption, FlatStyle = FlatStyle.Flat,
            Font = new Font("Segoe UI", 10F, FontStyle.Bold),
            BackColor = primary ? Accent : Surface,
            ForeColor = primary ? AccentInk : Ink,
            Cursor = Cursors.Hand, UseVisualStyleBackColor = false
        };
        btn.FlatAppearance.BorderSize = 1;
        btn.FlatAppearance.BorderColor = primary ? Accent : Border;
        return btn;
    }

    private void BuildHome(Control page)
    {
        var layout = PageLayout(page);
        Add(layout, Label("Управление музыкой", 12, true), 42);
        _status.ForeColor = Secondary;
        _status.Font = new Font("Segoe UI", 10F);
        _status.AutoEllipsis = false;
        Add(layout, _status, 49);

        var actions = new TableLayoutPanel
        {
            ColumnCount = 2, RowCount = 1, Dock = DockStyle.Fill,
            Margin = Padding.Empty
        };
        actions.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 50));
        actions.ColumnStyles.Add(new ColumnStyle(SizeType.Percent, 50));
        ConfigureAuthButton(_start, true, "Старт");
        ConfigureAuthButton(_stop, false, "Стоп");
        _start.Margin = new Padding(0, 2, 5, 2);
        _stop.Margin = new Padding(5, 2, 0, 2);
        _start.Click += StartAction;
        _stop.Click += (_, _) =>
        {
            DiagnosticLog.Record("STOP_BUTTON_CLICK_EVENT");
            StopPlaybackExplicitly();
        };
        actions.Controls.Add(_start, 0, 0);
        actions.Controls.Add(_stop, 1, 0);
        Add(layout, actions, 54);

        _switchHint.ForeColor = Secondary;
        _switchHint.Font = new Font("Segoe UI", 9F);
        _switchHint.AutoEllipsis = false;
        Add(layout, _switchHint, 54);
        _song.ForeColor = Secondary;
        _song.Font = new Font("Segoe UI", 9F);
        _song.AutoEllipsis = false;
        Add(layout, _song, 52);

        // Only a verified developer identity sees a diagnostic export button.
        _staffPanel.Dock = DockStyle.Bottom;
        _staffPanel.Height = 57;
        _staffPanel.Padding = new Padding(18, 4, 18, 4);
        _staffPanel.BackColor = Paper;
        _staffPanel.Visible = false;
        ConfigureAuthButton(_diagnosticsButton, false, "Диагностика");
        _diagnosticsButton.Click += SaveDiagnosticsAuthorized;
        _staffPanel.Controls.Add(_diagnosticsButton);
        page.Controls.Add(_staffPanel);
        _staffPanel.BringToFront();
    }

    private void BuildAccount(Control page)
    {
        _accountSignedOut.Dock = DockStyle.Fill;
        _accountSignedIn.Dock = DockStyle.Fill;
        _accountSignedOut.BackColor = Paper;
        _accountSignedIn.BackColor = Paper;
        page.Controls.Add(_accountSignedIn);
        page.Controls.Add(_accountSignedOut);

        var layout = PageLayout(_accountSignedOut);
        Add(layout, Label("Войти в CELIKOM", 13, true), 48);
        Add(layout, Label("Email", 9, false, Secondary), 30);
        _email.Text = _api.Email;
        _email.PlaceholderText = "Электронная почта";
        Add(layout, new PopupInput(_email), 51);
        Add(layout, new Panel { BackColor = Paper }, 13);
        Add(layout, Label("Пароль", 9, false, Secondary), 30);
        _password.UseSystemPasswordChar = true;
        _password.PlaceholderText = "Пароль";
        Add(layout, new PopupInput(_password), 51);
        Add(layout, new Panel { BackColor = Paper }, 18);
        ConfigureAuthButton(_login, true, "Войти");
        _login.Click += LoginAsync;
        Add(layout, _login, 52);
        _accountStatus.ForeColor = Danger;
        _accountStatus.Font = new Font("Segoe UI", 9F);
        _accountStatus.AutoEllipsis = false;
        _accountStatus.Text = "Войди в аккаунт, чтобы включить CELIKOM.";
        Add(layout, _accountStatus, 64);

        var signed = PageLayout(_accountSignedIn);
        Add(signed, Label("Аккаунт CELIKOM", 13, true), 49);
        _signedInIdentity.ForeColor = Accent;
        _signedInIdentity.Font = new Font("Segoe UI", 10F);
        _signedInIdentity.AutoEllipsis = true;
        Add(signed, _signedInIdentity, 49);
        Add(signed, new Panel { BackColor = Paper }, 18);
        ConfigureAuthButton(_logout, false, "Выйти из аккаунта");
        _logout.Click += LogoutAsync;
        Add(signed, _logout, 51);

        // Preserve encrypted origin for upgrades; default to shipped service.
        _origin.Text = string.IsNullOrWhiteSpace(_api.Origin) ? DefaultApiOrigin : _api.Origin;
        _accountSignedOut.Visible = !_api.IsLoggedIn;
        _accountSignedIn.Visible = _api.IsLoggedIn;
    }

    // Connectivity signals are hints only. Revalidate suspended music after
    // a VPN/adapter change, but never enable playback from an online event.
    private void OnNetworkAddressChanged(object? sender, EventArgs e)
    {
        if (_closing || !IsHandleCreated) return;
        try
        {
            BeginInvoke(new Action(() =>
            {
                // Detect route changes while CELIKOM is still playing, not
                // only AFTER the old VPN's 9s timeout suspended the bridge.
                if (_closing || IsDisposed || !_api.IsLoggedIn ||
                    !(_bridge.Enabled || _resumeAfterNetworkFailure)) return;
                var now = DateTimeOffset.UtcNow;
                // An address notification is not a failed entitlement check.
                // Coalesce the burst; keep the healthy player and its metadata live.
                var shouldLog = NetworkRouteBurstPolicy.LogDue(now, _lastNetworkRouteLoggedAt);
                _lastNetworkRecheckHint = now;
                if (shouldLog)
                {
                    _lastNetworkRouteLoggedAt = now;
                    DiagnosticLog.Record("ACTIVE_ENTITLEMENT_ROUTE_CHANGED");
                }
                if (_networkRouteRecheckPending) return;
                // A route switch invalidates pending reload work, not the
                // authenticated access. Hold source-retry QUALITY_CHANGE until
                // the route settles; leave CELIKOM/Yandex playback enabled.
                _bridge.SetNativeNetworkRecoveryPending(true);
                DiagnosticLog.Record("ACTIVE_ENTITLEMENT_ROUTE_SOURCE_HOLD");
                _networkRouteRecheckPending = true;
                var routeEpoch = _networkRouteEpoch =
                    NetworkRouteBurstPolicy.NextEpoch(_networkRouteEpoch);
                // Only cancel a pre-existing poll once; never repeatedly cancel
                // the fresh check as additional adapter notifications arrive.
                if (NetworkRouteBurstPolicy.ShouldCancelOldRequest(_networkRouteValidationInProgress))
                {
                    _networkRouteCancelledRequest = _compactAccessRequestCancellation;
                    _networkRouteCancelledRequest?.Cancel();
                }
                _ = RecheckAfterRouteSettledAsync(routeEpoch);
            }));
        }
        catch (InvalidOperationException) { } // includes disposed handle
    }

    private async Task RecheckAfterRouteSettledAsync(int epoch)
    {
        // Windows often reports more route changes AFTER the first 3 seconds.
        // Observe the last address notification before contacting entitlement:
        // probing the retired VPN route needlessly suspends a healthy player.
        for (var checks = 0; checks < 8; checks++)
        {
            var remaining = NetworkRouteBurstPolicy.RemainingQuietPeriod(
                DateTimeOffset.UtcNow, _lastNetworkRecheckHint);
            if (remaining == TimeSpan.Zero) break;
            await Task.Delay(remaining);
            if (!NetworkRouteBurstPolicy.Latest(epoch, _networkRouteEpoch) ||
                _closing || IsDisposed) return;
        }
        if (NetworkRouteBurstPolicy.RemainingQuietPeriod(
                DateTimeOffset.UtcNow, _lastNetworkRecheckHint) != TimeSpan.Zero)
        {
            DiagnosticLog.Record("ACTIVE_ENTITLEMENT_ROUTE_UNSTABLE");
            // Do not induce a fresh failure against a still-changing route.
            // The existing entitlement pulse handles genuine expiry/failure.
            _networkRouteRecheckPending = false;
            if (_bridge.Enabled && !_resumeAfterNetworkFailure)
                _bridge.SetNativeNetworkRecoveryPending(false);
            return;
        }
        if (!NetworkRouteBurstPolicy.Latest(epoch, _networkRouteEpoch) ||
            _closing || IsDisposed) return;
        DiagnosticLog.Record("ACTIVE_ENTITLEMENT_ROUTE_SETTLED");
        if (!_api.IsLoggedIn || !(_bridge.Enabled || _resumeAfterNetworkFailure))
        {
            _networkRouteRecheckPending = false;
            _bridge.SetNativeNetworkRecoveryPending(false);
            return;
        }
        if (_compactAccessBusy) return; // in-flight finally will retry
        if (!_networkRouteRecheckPending) return;
        _networkRouteRecheckPending = false;
        _networkRouteValidationInProgress = true;
        try { await RefreshCompactAccessAsync(force: true); }
        finally { _networkRouteValidationInProgress = false; }
    }

    private void StopPlaybackExplicitly()
    {
        // User Stop ALWAYS overrides any automatic reconnect intent.
        _networkRouteRecheckPending = false;
        _networkRouteEpoch = NetworkRouteBurstPolicy.NextEpoch(_networkRouteEpoch);
        _compactAccessRequestCancellation?.Cancel();
        _resumeAfterNetworkFailure = false;
        _autorunAwaitingNativePlayer = false;
        _bridge.SetNativeNetworkRecoveryPending(false);
        ++_compactAccessGeneration; // discard a just-finished stale pulse
        ++_compactStartEpoch;
        _compactStarting = false;
        _bridge.SetEnabled(false);
        WindowsLaunchSettings.RememberPlayback(_api.Settings, enabled: false);
        DiagnosticLog.Record("ACTIVE_ENTITLEMENT_MANUAL_STOP");
        DiagnosticLog.Record("STOP_EXPLICIT_HANDLED");
    }

    private async void StartAction(object? sender, EventArgs e)
    {
        // Records the UI Click handler, not a physical input-device proof.
        DiagnosticLog.Record("START_BUTTON_CLICK_EVENT");
        var switchAvailable = _bridgeStarted && _api.IsLoggedIn &&
            _nativeInstallState == NativeInstallState.Active &&
            _installedModule.MatchesApplication;
        if (!PlaybackStartGate.CanAcceptStart(
            _bridgeStarted, _integrationBusy, _updatingApplication,
            _compactStarting, switchAvailable, _bridge.Enabled, _closing,
            _resumeAfterNetworkFailure))
        {
            DiagnosticLog.Record("START_BUTTON_REJECTED");
            return;
        }
        if (!_api.IsLoggedIn)
        {
            _compactAccountOpen = true;
            _compactAccountMessage.Text = "Войди в аккаунт, чтобы включить CELIKOM.";
            LayoutCompact();
            ScrollCompactTo(_compactAccountTrigger);
            return;
        }
        _resumeAfterNetworkFailure = false;
        _autorunAwaitingNativePlayer = false;
        _bridge.SetNativeNetworkRecoveryPending(false);
        ++_compactAccessGeneration; // user action wins over any outstanding poll
        // Every Start, including a later reinstall or expired subscription,
        // requires live server authority. Never infer playback entitlement
        // from the presence of stored DPAPI tokens or the account UI.
        var generation = ++_compactStartEpoch;
        var account = _api.Settings;
        bool StillSameStart() => generation == _compactStartEpoch && !_closing &&
            !IsDisposed && _api.IsLoggedIn &&
            _api.Settings.InstallationId == account.InstallationId &&
            _api.Settings.Email == account.Email;
        DiagnosticLog.Record("START_BUTTON_CHECK_BEGIN");
        _compactStarting = true;
        _compactSeenTrackSinceStart = false;
        _compactNoTrackSince = DateTimeOffset.MinValue;
        _compactStartupText = CompactPlaybackPresentation.ConnectingMessage;
        RenderCompact();
        LayoutCompact();
        UpdateSafe(); // disable duplicate Start clicks while host/entitlement checks are pending
        try
        {
            // Shown/Activated may still be scanning Yandex. Join that exact
            // in-flight check before deciding "unsupported" or calling the API.
            if (_hostReport is null || _hostProbeBusy ||
                DateTimeOffset.UtcNow - _lastHostProbe > TimeSpan.FromMinutes(2))
            {
                await RefreshHostAsync();
                if (!StillSameStart()) return;
            }
            if (StartupHostPreflight.BlockReason(_nativeInstallState, _hostReport) is
                { } hostProblem)
            {
                _compactStarting = false;
                _compactStartupText = hostProblem;
                DiagnosticLog.Record("START_HOST_PREFLIGHT_BLOCKED");
                return;
            }

            if (_nativeInstallState != NativeInstallState.Active ||
                !_installedModule.MatchesApplication)
            {
                // Keep the immediate green Start banner active through the
                // existing native-module validation/upgrade operation.
                await ConnectYandexAsync(sender, e);
                return;
            }
            // Keep the normal connection banner throughout entitlement checks.
            var access = await StartupActivationRecovery.ActivateAsync(
                ct => _api.ActivatePlaybackAsync(ct), StillSameStart,
                code => DiagnosticLog.Record(code));
            if (!StillSameStart()) return;
            ++_compactAccessGeneration; // invalidate an older read-only preview
            _compactAccessConfirmedInstallation = account.InstallationId;
            _compactAccessConfirmedEmail = account.Email;
            SetCompactAccessText(AccessLabel(access));
            _compactAccessChecked = DateTimeOffset.UtcNow;
            if (!PlaybackEntitlement.Allowed(access, DateTimeOffset.UtcNow))
            {
                _bridge.SetEnabled(false);
                _compactStarting = false;
                _compactStartupText = "Доступ завершён. Активируй промокод или подписку.";
                DiagnosticLog.Record("START_ENTITLEMENT_DENIED");
                return;
            }
            if (!OpenYandexIfNeeded())
            {
                _compactStarting = false;
                _compactStartupText = "";
                return;
            }
            _bridge.SetEnabled(true);
            DiagnosticLog.Record("START_BUTTON_BRIDGE_ENABLED");
            WindowsLaunchSettings.RememberPlayback(account, enabled: true);
            _compactStarting = true;
            _compactStartupText = CompactPlaybackPresentation.ConnectingMessage;
            _ = MonitorStartupAsync(generation);
        }
        catch (Exception error)
        {
            if (!StillSameStart()) return;
            _bridge.SetEnabled(false);
            _compactStarting = false;
            // A failed transport/timeout is NOT evidence that the user's
            // subscription was denied or that the server is down.
            _compactStartupText = error switch
            {
                ApiFailure { HttpStatus: 401 } => "Сессия устарела. Войди в аккаунт повторно.",
                ApiFailure { HttpStatus: 403 } => "Сервер не разрешил доступ. Проверь подписку.",
                ApiFailure { HttpStatus: 429 } => "Слишком много запросов. Повтори чуть позже.",
                _ when EntitlementCheckRecovery.IsTransient(error) =>
                    "Не удалось установить связь. Подмена выключена — повтори «Старт».",
                _ => "Не удалось подтвердить доступ. Подмена выключена."
            };
            DiagnosticLog.Record(EntitlementCheckRecovery.FailureCode(error));
            DiagnosticLog.Record("START_ENTITLEMENT_UNAVAILABLE");
        }
        finally
        {
            if (generation == _compactStartEpoch && !_closing && !IsDisposed)
            {
                RenderCompact();
                LayoutCompact();
                UpdateSafe();
            }
        }
    }

    private static bool? TryGetYandexProcessRunning()
    {
        try
        {
            var processes = Process.GetProcessesByName("Яндекс Музыка");
            try { return processes.Length != 0; }
            finally
            {
                foreach (var process in processes) process.Dispose();
            }
        }
        catch { return null; }
    }

    private bool OpenYandexIfNeeded()
    {
        if (TryGetYandexProcessRunning() == true)
        {
            _yandexProcessLifecycle.Observe(true);
            return true;
        }

        // A manual Start is already explicit consent to open the normal
        // official Yandex window after a successful entitlement check.
        try
        {
            var exe = Path.Combine(NativeIntegrationManager.DefaultYandexDirectory,
                "Яндекс Музыка.exe");
            if (File.Exists(exe))
            {
                using var launched = Process.Start(new ProcessStartInfo(exe)
                    { UseShellExecute = true });
                if (launched is not null) _yandexProcessLifecycle.Observe(true);
            }
            else
                Process.Start(new ProcessStartInfo("yandexmusic://") { UseShellExecute = true });
            return true;
        }
        catch
        {
            _compactStartupText = "Не удалось открыть Яндекс. Попробуй запустить его вручную.";
            RenderCompact();
            LayoutCompact();
            return false;
        }
    }

    private async Task MonitorStartupAsync(int generation)
    {
        // The current player may already be running. Wait for its native
        // heartbeat, then report missing data without assuming Yandex is launching.
        await Task.Delay(TimeSpan.FromSeconds(22));
        if (generation != _compactStartEpoch || _closing || !_compactStarting ||
            !_bridge.Enabled || IsDisposed) return;
        _compactStarting = false;
        _compactStartupText = CompactPlaybackPresentation.StartupTimeoutMessage;
        DiagnosticLog.Record("START_BUTTON_NATIVE_TIMEOUT");
        // Only a missing native handshake merits a forced Yandex version
        // recheck. Normal original playback and per-track source errors do not.
        if (YandexFailureRecheckGate.IsMissingStartupHandshake(_bridge.LastStatus))
            _ = RecheckYandexAfterNativeFailureAsync("YANDEX_NATIVE_START_TIMEOUT");
        RenderCompact();
        LayoutCompact();
    }

    private async Task RefreshDiagnosticsAccessAsync()
    {
        var generation = ++_diagnosticsEpoch;
        var account = _api.Settings;
        if (!_api.IsLoggedIn)
        {
            RevokeDiagnosticsVisibility();
            LayoutCompact();
            return;
        }
        // Do not hide an already authenticated owner's button just because
        // a new permission check is still in flight (VPN reconnect race).
        if (!DiagnosticsVerificationStillCurrent()) RevokeDiagnosticsVisibility();
        bool allowed;
        try { allowed = await _api.CanExportDiagnosticsAsync(); }
        catch (Exception error)
        {
            if (generation != _diagnosticsEpoch || !_api.IsLoggedIn ||
                _api.Settings.InstallationId != account.InstallationId ||
                _api.Settings.Origin != account.Origin ||
                !string.Equals(_api.Settings.Email, account.Email, StringComparison.OrdinalIgnoreCase))
                return;
            if (DiagnosticsAccessRecovery.KeepButtonOnFailure(
                _diagnosticsAllowed, _api.IsLoggedIn,
                _diagnosticsVerifiedOrigin, _diagnosticsVerifiedInstallation,
                _diagnosticsVerifiedEmail,
                account.Origin, account.InstallationId, account.Email, error))
            {
                // This preserves only UI visibility. Export still requires a
                // successful fresh online identity check on each click.
                DiagnosticLog.Record("DIAGNOSTICS_ACCESS_CHECK_DEFERRED");
                return;
            }
            allowed = false;
        }
        if (generation != _diagnosticsEpoch || !_api.IsLoggedIn ||
            _api.Settings.InstallationId != account.InstallationId ||
            _api.Settings.Origin != account.Origin ||
            !string.Equals(_api.Settings.Email, account.Email, StringComparison.OrdinalIgnoreCase))
            return;
        if (allowed)
        {
            _diagnosticsAllowed = true;
            _diagnosticsVerifiedOrigin = account.Origin;
            _diagnosticsVerifiedInstallation = account.InstallationId;
            _diagnosticsVerifiedEmail = account.Email;
            _staffPanel.Visible = true;
        }
        else RevokeDiagnosticsVisibility(); // genuine server rejection
        LayoutCompact();
    }

    private async void SaveDiagnosticsAuthorized(object? sender, EventArgs e)
    {
        // Owner shortcut: never export using a stale local grant.
        if (!DiagnosticsVerificationStillCurrent()) return;
        var account = _api.Settings;
        bool allowed;
        try { allowed = await _api.CanExportDiagnosticsAsync(); }
        catch (Exception error)
        {
            if (DiagnosticsAccessRecovery.KeepButtonOnFailure(
                DiagnosticsVerificationStillCurrent(), _api.IsLoggedIn,
                _diagnosticsVerifiedOrigin, _diagnosticsVerifiedInstallation,
                _diagnosticsVerifiedEmail,
                account.Origin, account.InstallationId, account.Email, error))
            {
                DiagnosticLog.Record("DIAGNOSTICS_EXPORT_CHECK_DEFERRED");
                return;
            }
            allowed = false;
        }
        if (!DiagnosticsVerificationStillCurrent() ||
            _api.Settings.InstallationId != account.InstallationId ||
            _api.Settings.Origin != account.Origin ||
            !string.Equals(_api.Settings.Email, account.Email, StringComparison.OrdinalIgnoreCase))
            return;
        if (!allowed)
        {
            RevokeDiagnosticsVisibility();
            LayoutCompact();
            return;
        }
        SaveDiagnostics();
    }

    private async void CopyDiagnosticsAuthorized(object? sender, EventArgs e)
    {
        // Only the same previously verified owner may attempt a new check.
        if (!DiagnosticsVerificationStillCurrent()) return;
        var account = _api.Settings;
        bool allowed;
        try { allowed = await _api.CanExportDiagnosticsAsync(); }
        catch (Exception error)
        {
            if (DiagnosticsAccessRecovery.KeepButtonOnFailure(
                DiagnosticsVerificationStillCurrent(), _api.IsLoggedIn,
                _diagnosticsVerifiedOrigin, _diagnosticsVerifiedInstallation,
                _diagnosticsVerifiedEmail,
                account.Origin, account.InstallationId, account.Email, error))
            {
                DiagnosticLog.Record("DIAGNOSTICS_EXPORT_CHECK_DEFERRED");
                _diagnosticsButton.Text = "Нет связи · повтори";
                await Task.Delay(1600);
                if (DiagnosticsVerificationStillCurrent() && !_diagnosticsButton.IsDisposed)
                    _diagnosticsButton.Text = "Скопировать диагностику";
                return;
            }
            allowed = false;
        }
        if (!DiagnosticsVerificationStillCurrent() ||
            _api.Settings.InstallationId != account.InstallationId ||
            _api.Settings.Origin != account.Origin ||
            !string.Equals(_api.Settings.Email, account.Email, StringComparison.OrdinalIgnoreCase))
            return;
        if (!allowed)
        {
            RevokeDiagnosticsVisibility(); // genuine revoked role / invalid account
            LayoutCompact();
            return;
        }
        try
        {
            var report = DiagnosticLog.ExportText(_hostReport?.Version,
                _nativeInstallState.ToString().ToUpperInvariant(), _bridgeStarted,
                _bridge.Enabled, _api.IsLoggedIn, _installedModule.Version,
                _nativeInstallState == NativeInstallState.Active ?
                    _installedModule.MatchesApplication : null);
            Clipboard.SetText(report);
            _diagnosticsButton.Text = "Скопировано";
            await Task.Delay(1200);
        }
        catch
        {
            _diagnosticsButton.Text = "Не удалось скопировать";
            await Task.Delay(1200);
        }
        finally
        {
            if (!_closing && !_diagnosticsButton.IsDisposed)
                _diagnosticsButton.Text = "Скопировать диагностику";
        }
    }

    private static void ConfigureAuthButton(Button button, bool primary, string text)
    {
        button.Text = text;
        button.Dock = DockStyle.Fill;
        button.Font = new Font("Segoe UI", 10F, FontStyle.Bold);
        button.FlatStyle = FlatStyle.Flat;
        button.FlatAppearance.BorderSize = 1;
        button.FlatAppearance.BorderColor = primary ? Accent : Border;
        button.BackColor = primary ? Accent : Surface;
        button.ForeColor = primary ? AccentInk : Ink;
    }

    private Task RefreshHostAsync()
    {
        if (_closing) return Task.CompletedTask;
        if (_hostProbeTask is { IsCompleted: false } active) return active;
        _hostProbeTask = RefreshHostCoreAsync();
        return _hostProbeTask;
    }

    private async Task RecheckYandexAfterNativeFailureAsync(string reason)
    {
        // One bounded, read-only compatibility lookup. HOST_ERROR and startup
        // silence can have other causes; this does not authorize a new build,
        // restart Yandex, re-enable playback or bypass server entitlement.
        if (_closing || _integrationBusy ||
            !_failureRecheckGate.TryStart(DateTimeOffset.UtcNow)) return;
        DiagnosticLog.Record(reason);
        try
        {
            // Do not let an earlier probe overwrite the result of this forced
            // catalog refresh. The regular 5-minute feed cache is bypassed.
            if (_hostProbeTask is { IsCompleted: false } current)
                await current;
            if (_closing || IsDisposed) return;
            await OfficialYandexCatalog.RefreshAsync(force: true);
            if (_closing || IsDisposed) return;
            await RefreshHostAsync();
            DiagnosticLog.Record("YANDEX_FAILURE_COMPATIBILITY_RECHECK_COMPLETE");
        }
        catch
        {
            // Offline or local inspection failure: keep last verified pins and
            // existing fail-closed state; never turn a probe into an app crash.
            DiagnosticLog.Record("YANDEX_FAILURE_COMPATIBILITY_RECHECK_UNAVAILABLE");
        }
        finally { _failureRecheckGate.Finish(); }
    }

    private void InitializeYandexInstallWatcher()
    {
        var root = YandexHostProbe.DefaultInstallationRoot;
        if (!Directory.Exists(root)) return;
        try
        {
            var watcher = new FileSystemWatcher(root)
            {
                IncludeSubdirectories = true,
                NotifyFilter = NotifyFilters.FileName | NotifyFilters.LastWrite | NotifyFilters.Size,
                Filter = "*",
                EnableRaisingEvents = false
            };
            FileSystemEventHandler changed = (_, e) => QueueYandexVersionProbe(e.FullPath);
            RenamedEventHandler renamed = (_, e) => QueueYandexVersionProbe(e.FullPath);
            watcher.Changed += changed;
            watcher.Created += changed;
            watcher.Deleted += changed;
            watcher.Renamed += renamed;
            watcher.EnableRaisingEvents = true;
            _yandexInstallWatcher = watcher;
        }
        catch (Exception ex) when (ex is IOException or UnauthorizedAccessException or ArgumentException)
        {
            // The existing two-minute host probe remains the safe fallback.
        }
    }

    private void QueueYandexVersionProbe(string changedPath)
    {
        try
        {
            var path = Path.GetFullPath(changedPath);
            var root = YandexHostProbe.DefaultInstallationRoot;
            var executable = Path.Combine(root, "Яндекс Музыка.exe");
            var asar = Path.Combine(root, "resources", "app.asar");
            if (!string.Equals(path, executable, StringComparison.OrdinalIgnoreCase) &&
                !string.Equals(path, asar, StringComparison.OrdinalIgnoreCase))
                return;
            if (IsDisposed || !IsHandleCreated) return;
            BeginInvoke(new Action(() =>
            {
                if (_closing || _integrationBusy) return;
                _yandexVersionDebounce.Stop();
                _yandexVersionDebounce.Start();
            }));
        }
        catch (Exception ex) when (ex is ArgumentException or IOException or InvalidOperationException)
        {
        }
    }

    private async Task RefreshHostCoreAsync()
    {
        _hostProbeBusy = true;
        try
        {
            var previousVersion = _hostReport?.Version ?? "";
            // A reviewed build can become supported without a CELIKOM EXE
            // update; offline failure leaves the shipped 5.127 pins intact.
            await Task.WhenAll(OfficialYandexCatalog.RefreshAsync(), RefreshYandexUpdateStatusAsync());
            var wasPlaying = _bridge.Enabled;
            var inspected = await Task.Run(() =>
            {
                var nativeState = NativeIntegrationManager.Inspect();
                return (YandexHostProbe.Inspect(), nativeState,
                    NativeModuleIdentity.Inspect(nativeState));
            });
            if (!string.IsNullOrWhiteSpace(previousVersion) &&
                !string.IsNullOrWhiteSpace(inspected.Item1.Version) &&
                !string.Equals(previousVersion, inspected.Item1.Version, StringComparison.Ordinal))
            {
                // The normal feed cache is 5 minutes; a detected vendor update
                // bypasses it immediately so the exact new EXE/ASAR pair is checked.
                await OfficialYandexCatalog.RefreshAsync(force: true);
                var refreshedHost = await Task.Run(() => YandexHostProbe.Inspect());
                inspected = (refreshedHost, inspected.Item2, inspected.Item3);
            }
            _hostReport = inspected.Item1;
            _nativeInstallState = inspected.Item2;
            _installedModule = inspected.Item3;
            if (wasPlaying && (inspected.Item2 != NativeInstallState.Active ||
                !inspected.Item3.MatchesApplication))
            {
                // Never claim connected when Yandex replaced the native host.
                // A verified vendor update discovered while the owner is already
                // pressing Start is handed to that same Start flow: keep the
                // normal connection banner and let ConnectYandexAsync stage the
                // verified pair. Do not invalidate the user's click.
                _bridge.SetEnabled(false);
                _resumeAfterNetworkFailure = false;
                var continuePendingStart =
                    StartupHostPreflight.ShouldContinuePendingStartOnVerifiedVendorUpdate(
                        _compactStarting, inspected.Item2);
                if (continuePendingStart)
                {
                    _compactStartupText = CompactPlaybackPresentation.ConnectingMessage;
                    DiagnosticLog.Record("YANDEX_VENDOR_UPDATE_DURING_START");
                }
                else
                {
                    _compactStarting = false;
                    ++_compactStartEpoch; // retire any stale playback monitor
                    // A reviewed update is an internal reconnect detail, not
                    // a separate user-facing status. The next Start shows the
                    // ordinary connection message immediately.
                    _compactStartupText = inspected.Item2 == NativeInstallState.VerifiedVendorUpdate
                        ? ""
                        : "Яндекс изменился. Подключение остановлено, оригиналы сохранены.";
                    RenderCompact();
                    LayoutCompact();
                }
                DiagnosticLog.Record("YANDEX_VENDOR_UPDATE_DETECTED");
            }
        }
        catch
        {
            _hostReport = new(YandexHostStatus.InspectionUnavailable, "");
            _nativeInstallState = NativeInstallState.Changed;
            _installedModule = NativeModuleIdentity.Unknown;
        }
        finally
        {
            ObserveYandexDelivery();
            _lastHostProbe = DateTimeOffset.UtcNow;
            _hostProbeBusy = false;
            UpdateSafe();
        }
    }

    private async Task ConnectYandexAsync(object? sender, EventArgs e)
    {
        _resumeAfterNetworkFailure = false;
        if (_integrationBusy) return;
        var upgrading = _nativeInstallState == NativeInstallState.Active;
        var nativeIntegrationFailed = false;
        // Defense-in-depth: no "unsupported version" modal based on a null or
        // temporarily unavailable scan. StartAction already awaited the probe.
        if (StartupHostPreflight.BlockReason(_nativeInstallState, _hostReport) is
            { } hostProblem)
        {
            _compactStarting = false;
            _compactStartupText = hostProblem;
            RenderCompact();
            LayoutCompact();
            DiagnosticLog.Record("START_HOST_PREFLIGHT_BLOCKED");
            return;
        }
        // Start is the explicit user action. Previously ACTIVE native users
        // can rejoin a newly reviewed official vendor build without being
        // forced through a second modal. RESTORED users still consent once.
        var previouslyApproved = _nativeInstallState == NativeInstallState.VerifiedVendorUpdate &&
            NativeIntegrationManager.IsPreviouslyApprovedVendorUpdate();
        // Manual Start is already consent to refresh a module the same
        // owner previously installed. First installation still asks once.
        if (!previouslyApproved && !upgrading)
        {
            var answer = MessageBox.Show(this,
                "Подключить CELIKOM к Яндекс.Музыке? Оригинальные файлы будут сохранены, Яндекс перезапустится.",
                "Подключение CELIKOM", MessageBoxButtons.YesNo, MessageBoxIcon.Question);
            if (answer != DialogResult.Yes)
            {
                _compactStarting = false;
                _compactStartupText = "";
                return;
            }
        }
        else DiagnosticLog.Record("YANDEX_UPDATE_RECONNECT_PRIOR_CONSENT");
        _integrationBusy = true;
        var generation = ++_compactStartEpoch;
        var account = _api.Settings;
        bool StillSameConnection() => generation == _compactStartEpoch &&
            !_closing && !IsDisposed && _api.IsLoggedIn &&
            _api.Settings.InstallationId == account.InstallationId &&
            string.Equals(_api.Settings.Email, account.Email, StringComparison.OrdinalIgnoreCase);
        // The normal connection banner remains visible during the internal
        // entitlement check and native image preparation.
        UpdateSafe();
        try
        {
            var access = await StartupActivationRecovery.ActivateAsync(
                ct => _api.ActivatePlaybackAsync(ct), StillSameConnection,
                code => DiagnosticLog.Record(code));
            if (!StillSameConnection()) return;
            ++_compactAccessGeneration; // this fresh activation supersedes any read-only preview
            _compactAccessConfirmedInstallation = account.InstallationId;
            _compactAccessConfirmedEmail = account.Email;
            SetCompactAccessText(AccessLabel(access));
            _compactAccessChecked = DateTimeOffset.UtcNow;
            if (!PlaybackEntitlement.Allowed(access, DateTimeOffset.UtcNow))
            {
                _bridge.SetEnabled(false);
                _compactStarting = false;
                _compactStartupText = "Нет действующей подписки или пробного периода.";
                DiagnosticLog.Record("NATIVE_INSTALL_ENTITLEMENT_DENIED");
                return;
            }
            DiagnosticLog.Record(upgrading ? "NATIVE_UPGRADE_REQUEST" : "NATIVE_INSTALL_REQUEST");
            _bridge.SetEnabled(false);
            if (upgrading)
            {
                // Do not remove the still-working native pair before verifying
                // the complete replacement and its recoverable previous image.
                await Task.Run(() => NativeIntegrationManager.Upgrade());
                DiagnosticLog.Record("NATIVE_UPGRADE_OK");
            }
            else
            {
                await Task.Run(() => NativeIntegrationManager.Install());
                DiagnosticLog.Record("NATIVE_INSTALL_OK");
            }
            // Verify again after a long native install. Expiry, logout, Stop,
            // account switch or network failure must not enable playback.
            var allowedNow = false;
            if (generation == _compactStartEpoch && !_closing && _api.IsLoggedIn &&
                _api.Settings.InstallationId == account.InstallationId &&
                _api.Settings.Email == account.Email)
            {
                try {
                    var refreshed = await _api.GetEntitlementAsync();
                    allowedNow = PlaybackEntitlement.Allowed(refreshed, DateTimeOffset.UtcNow);
                } catch { DiagnosticLog.Record("NATIVE_INSTALL_ENTITLEMENT_RECHECK_FAILED"); }
            }
            _bridge.SetEnabled(allowedNow);
            if (allowedNow) WindowsLaunchSettings.RememberPlayback(account, enabled: true);
            _compactStartupText = allowedNow
                ? CompactPlaybackPresentation.ConnectingMessage
                : "Доступ не подтверждён. Нажми «Старт» после проверки подписки.";
            _compactStarting = allowedNow;
            if (allowedNow) _ = MonitorStartupAsync(generation);
            _hostStatus.Text = "CELIKOM подключён к Яндексу.";
            if (!allowedNow) return;
            try
            {
                var exe = Path.Combine(NativeIntegrationManager.DefaultYandexDirectory,
                    "Яндекс Музыка.exe");
                Process.Start(new ProcessStartInfo(exe) { UseShellExecute = true });
            }
            catch { /* Connected files verified; user may open Yandex normally. */ }
        }
        catch (ApiFailure error)
        {
            _bridge.SetEnabled(false);
            _compactStarting = false;
            _compactStartupText = "Не удалось проверить доступ. Яндекс не изменён.";
            DiagnosticLog.Record(EntitlementCheckRecovery.FailureCode(error));
            DiagnosticLog.Record("NATIVE_INSTALL_ENTITLEMENT_UNAVAILABLE");
        }
        catch (Exception error) when (EntitlementCheckRecovery.IsTransient(error))
        {
            // A failed bounded activation retry is a network/access problem,
            // not evidence that the native Yandex integration is damaged.
            _bridge.SetEnabled(false);
            _compactStarting = false;
            _compactStartupText = "Не удалось установить связь. Яндекс не изменён.";
            DiagnosticLog.Record(EntitlementCheckRecovery.FailureCode(error));
            DiagnosticLog.Record("NATIVE_INSTALL_ENTITLEMENT_UNAVAILABLE");
        }
        catch (Exception error)
        {
            DiagnosticLog.Record(upgrading ? "NATIVE_UPGRADE_FAILED" : "NATIVE_INSTALL_FAILED");
            nativeIntegrationFailed = true;
            ++_compactStartEpoch;
            _compactStarting = false;
            _compactStartupText = "Не удалось подключить Яндекс.Музыку.";
            MessageBox.Show(this, DescribeIntegrationFailure(error), "CELIKOM",
                MessageBoxButtons.OK, MessageBoxIcon.Warning);
        }
        finally
        {
            _integrationBusy = false;
            RenderCompact();
            LayoutCompact();
            await RefreshHostAsync();
            // Native image/bridge failure may follow an unexpected Yandex
            // update. Recheck verified catalog pins, but NEVER retry patching.
            if (nativeIntegrationFailed && !_closing)
                _ = RecheckYandexAfterNativeFailureAsync("YANDEX_NATIVE_INTEGRATION_FAILED");
            UpdateSafe();
        }
    }

    private async void RestoreYandexAsync(object? sender, EventArgs e)
    {
        if (_integrationBusy) return;
        var answer = MessageBox.Show(this,
            "Отключить CELIKOM и вернуть оригинальные файлы Яндекс.Музыки?",
            "Восстановить Яндекс", MessageBoxButtons.YesNo, MessageBoxIcon.Question);
        if (answer != DialogResult.Yes) return;
        _integrationBusy = true;
        _bridge.SetEnabled(false);
        UpdateSafe();
        try
        {
            DiagnosticLog.Record("NATIVE_RESTORE_REQUEST");
            await Task.Run(() => NativeIntegrationManager.Restore());
            DiagnosticLog.Record("NATIVE_RESTORE_OK");
            WindowsLaunchSettings.RememberPlayback(_api.Settings, enabled: false);
            _hostStatus.Text = "Оригинальная Яндекс.Музыка восстановлена.";
        }
        catch (Exception error)
        {
            MessageBox.Show(this, DescribeIntegrationFailure(error), "CELIKOM",
                MessageBoxButtons.OK, MessageBoxIcon.Warning);
        }
        finally
        {
            _integrationBusy = false;
            await RefreshHostAsync();
            UpdateSafe();
        }
    }

    private void SaveDiagnostics()
    {
        DiagnosticLog.Record("EXPORT_REQUEST");
        using var save = new SaveFileDialog
        {
            Title = "Скачать диагностику CELIKOM",
            Filter = "Текстовый файл (*.txt)|*.txt",
            FileName = "CELIKOM-diagnostics-" + DateTime.Now.ToString("yyyyMMdd-HHmmss") + ".txt",
            AddExtension = true,
            DefaultExt = "txt",
            OverwritePrompt = true,
            RestoreDirectory = true
        };
        if (save.ShowDialog(this) != DialogResult.OK) return;
        try
        {
            var snapshot = DiagnosticLog.ExportText(_hostReport?.Version,
                _nativeInstallState.ToString().ToUpperInvariant(), _bridgeStarted,
                _bridge.Enabled, _api.IsLoggedIn, _installedModule.Version,
                _nativeInstallState == NativeInstallState.Active ? _installedModule.MatchesApplication : null);
            File.WriteAllText(save.FileName, snapshot, System.Text.Encoding.UTF8);
            DiagnosticLog.Record("EXPORT_SAVED");
            MessageBox.Show(this, "Диагностика сохранена. Пришли этот TXT в чат.", "CELIKOM");
        }
        catch (Exception ex) when (ex is IOException or UnauthorizedAccessException)
        {
            DiagnosticLog.Record("EXPORT_FAILED");
            MessageBox.Show(this, "Не удалось сохранить файл. Выбери другую папку.", "CELIKOM");
        }
    }

    private async void UpdateApplicationAsync(object? sender, EventArgs e)
    {
        if (_updatingApplication || _integrationBusy) return;
        using var picker = new OpenFileDialog
        {
            Title = "Выбери скачанный ZIP CELIKOM (или установщик EXE)",
            Filter = "Обновление CELIKOM (*.zip;*.exe)|*.zip;*.exe",
            Multiselect = false,
            CheckFileExists = true,
            RestoreDirectory = true
        };
        if (picker.ShowDialog(this) != DialogResult.OK) return;

        _updatingApplication = true;
        UpdateSafe();
        AppUpdateManager.StagedInstaller? staged = null;
        var installerLaunched = false;
        try
        {
            DiagnosticLog.Record("APP_UPDATE_FILE_SELECTED");
            staged = await Task.Run(() =>
                AppUpdateManager.Stage(picker.FileName, AppUpdateManager.RunningVersion));
            var agree = MessageBox.Show(this,
                "CELIKOM " + AppUpdateManager.RunningVersion.ToString(3) +
                " → " + staged.Version.ToString(3) + "\n\n" +
                "Обновим ЭТО ЖЕ приложение в Windows, без удаления и нового входа. " +
                "Затем проверим и при необходимости обновим модуль внутри Яндекса. " +
                "Воспроизведение не будет прервано: обновление начнётся только после закрытия Яндекса.\n\n" +
                "Используй только ZIP, скачанный из нашего GitHub (сборки пока без цифровой подписи).",
                "Обновить CELIKOM",
                MessageBoxButtons.YesNo, MessageBoxIcon.Question);
            if (agree != DialogResult.Yes) return;
            if (!AppUpdateManager.CanLaunchWithoutPlaybackInterrupt(_bridge.Enabled))
                throw new IOException("UPDATE_DEFER_YANDEX_RUNNING");
            AppUpdateManager.MarkPending(staged.Version);
            AppUpdateManager.Launch(staged);
            installerLaunched = true;
            DiagnosticLog.Record("APP_UPDATE_INSTALLER_LAUNCHED");
            RequestExit();
        }
        catch (Exception ex) when (ex is IOException or UnauthorizedAccessException or
            System.IO.InvalidDataException or System.ComponentModel.Win32Exception or
            InvalidOperationException or ArgumentException)
        {
            // Do not revoke a valid ticket if the installer is already running:
            // only clear a ticket when the launch itself was refused.
            if (!installerLaunched) AppUpdateManager.ClearPending();
            DiagnosticLog.Record("APP_UPDATE_FAILED");
            var message = ex.Message switch
            {
                "UPDATE_DEFER_YANDEX_RUNNING" =>
                    "Обновление не запускалось. Останови CELIKOM и закрой Яндекс.Музыку после прослушивания, затем повтори.",
                "UPDATE_NOT_NEWER" => "Этот ZIP содержит старую или уже установленную версию. Скачай более новую.",
                "UPDATE_NOT_CELIKOM" => "Файл не похож на подходящий установщик CELIKOM. Обновление остановлено.",
                "UPDATE_PACKAGE_INVALID" or "UPDATE_FILE_INVALID" =>
                    "Выбери ZIP с одним установщиком CELIKOM, скачанный из нашего GitHub.",
                _ => "Обновление не запустилось. CELIKOM остался без изменений."
            };
            MessageBox.Show(this, message, "CELIKOM", MessageBoxButtons.OK, MessageBoxIcon.Warning);
        }
        finally
        {
            _updatingApplication = false;
            if (!_closing) UpdateSafe();
        }
    }

    // This path is authorized ONLY by a 20-minute, one-use ticket from the
    // previous running CELIKOM that launched the installer after owner consent.
    private async Task CompleteApplicationUpdateAsync()
    {
        if (!AppUpdateManager.TryConsumePending(AppUpdateManager.RunningVersion)) return;
        // A ticket proves only that the new executable relaunched. It does
        // NOT prove signed-install health, native bridge/audio or rollback.
        DiagnosticLog.Record("APP_UPDATE_NEW_EXE_STARTED");
        if (!_bridgeStarted)
        {
            DiagnosticLog.Record("APP_UPDATE_LOCAL_BRIDGE_UNAVAILABLE");
            return;
        }
        if (_nativeInstallState != NativeInstallState.Active)
        {
            DiagnosticLog.Record("APP_UPDATE_NATIVE_CHECK_PENDING");
            return;
        }
        if (_installedModule.MatchesApplication)
        {
            DiagnosticLog.Record("APP_UPDATE_NATIVE_VERSION_MATCHED");
            return;
        }
        if (!AppUpdateManager.CanLaunchWithoutPlaybackInterrupt(_bridge.Enabled))
        {
            DiagnosticLog.Record("APP_UPDATE_NATIVE_REFRESH_DEFERRED");
            return;
        }
        _integrationBusy = true;
        UpdateSafe();
        try
        {
            _bridge.SetEnabled(false);
            await Task.Run(() =>
            {
                NativeIntegrationManager.Upgrade(allowCloseYandex: false);
            });
            DiagnosticLog.Record("APP_UPDATE_NATIVE_REFRESH_OK");
            // An app update must not launch Yandex or restart music.
            // The owner presses Start later for a fresh entitlement check.
            _bridge.SetEnabled(false);
        }
        catch (IOException error) when (error.Message == "YANDEX_RUNNING_NATIVE_UPGRADE_DEFERRED")
        {
            DiagnosticLog.Record("APP_UPDATE_NATIVE_REFRESH_DEFERRED");
        }
        catch (Exception error)
        {
            DiagnosticLog.Record("APP_UPDATE_NATIVE_REFRESH_FAILED");
            MessageBox.Show(this,
                "CELIKOM обновился, но подключение к Яндексу нужно завершить. " +
                DescribeIntegrationFailure(error) + "\nНажми «Старт», чтобы повторить.",
                "Обновление CELIKOM", MessageBoxButtons.OK, MessageBoxIcon.Warning);
        }
        finally
        {
            _integrationBusy = false;
            await RefreshHostAsync();
            DiagnosticLog.Record(_bridgeStarted &&
                _nativeInstallState == NativeInstallState.Active &&
                _installedModule.MatchesApplication
                ? "APP_UPDATE_NATIVE_VERSION_MATCHED"
                : "APP_UPDATE_NATIVE_CHECK_PENDING");
            UpdateSafe();
        }
    }

    private async Task BootstrapStableRollbackIfConfiguredAsync()
    {
        if (!StableUpdateTrustConfiguration.TryGetProduction(out var trust) ||
            trust is null ||
            !AppUpdateManager.CanLaunchWithoutPlaybackInterrupt(_bridge.Enabled))
            return;

        try
        {
            await StableUpdateBootstrapper.EnsureInitialLastKnownGoodAsync(
                trust.OfficialOrigin, trust.ManifestPublicKeyDer,
                trust.ManifestPublicKeySha256).ConfigureAwait(false);
            DiagnosticLog.Record("STABLE_ROLLBACK_BOOTSTRAP_READY");
        }
        catch
        {
            // Keep startup and playback unaffected. Exported diagnostics get
            // only this fixed allowlisted code, never exception text or URLs.
            DiagnosticLog.Record("STABLE_ROLLBACK_BOOTSTRAP_UNAVAILABLE");
        }
    }

    private static string DescribeIntegrationFailure(Exception error) => error.Message switch
    {
        "CLOSE_YANDEX_AND_TRY_AGAIN" => "Закрой Яндекс.Музыку и повтори действие.",
        "UNSUPPORTED_YANDEX_VERSION" or "UNSUPPORTED_ASAR_VERSION" or
        "UNSUPPORTED_YANDEX_BUILD" =>
            "Текущая сборка Яндекс.Музыки не совпадает с проверенной официальной версией.",
        "CELIKOM_NATIVE_MODULE_NOT_INSTALLED" =>
            "Модуль интеграции не найден. Установи полную сборку CELIKOM.",
        "YANDEX_UPDATED_OR_BACKUP_CHANGED" or "YANDEX_FILES_DIFFER_FROM_KNOWN_BACKUP" =>
            "Файлы Яндекс.Музыки изменились. CELIKOM не будет перезаписывать их вслепую.",
        "PREVIOUS_INSTALL_INTERRUPTED_RESTORE_FIRST" =>
            "Предыдущая установка прервалась. Сначала восстанови оригинал.",
        "UPGRADE_REQUIRES_ACTIVE_PATCH" or "YANDEX_CHANGED_DURING_UPGRADE_PREFLIGHT" or
        "HOST_UPDATED_DURING_UPGRADE_NO_AUTOREPAIR" =>
            "Яндекс обновился или изменил файлы. Сохранённые копии не тронуты; автоматическое восстановление остановлено.",
        _ => "Подключение не завершено. Файлы Яндекса не следует менять вручную."
    };

    private async Task StartBridgeAsync()
    {
        try
        {
            DiagnosticLog.Record("GUI_STARTED");
            await _bridge.StartAsync();
            _nativeToken = new NativeTokenPublisher();
            _nativeToken.Publish(_api.Settings.BridgeToken);
            _bridgeStarted = true;
            UpdateSafe();
        }
        catch
        {
            _bridgeStarted = false;
            _nativeToken?.Dispose();
            _nativeToken = null;
            _status.Text = "Локальная служба недоступна. Закрой другие копии CELIKOM.";
            _accountStatus.Text = "Не удалось запустить службу CELIKOM.";
            _start.Enabled = false;
            _stop.Enabled = false;
        }
    }

    private async void LoginAsync(object? sender, EventArgs e)
    {
        if (_loggingIn) return;
        _autorunAwaitingNativePlayer = false;
        _resumeAfterNetworkFailure = false;
        _bridge.SetNativeNetworkRecoveryPending(false);
        ++_compactAccessGeneration;
        ClearCompactAccessConfirmation();
        _loggingIn = true;
        ++_compactStartEpoch;
        _compactStarting = false;
        _login.Enabled = false;
        _bridge.SetEnabled(false);
        try
        {
            await _api.LoginAsync(_origin.Text.Trim(), _email.Text.Trim(), _password.Text);
            DiagnosticLog.Record("LOGIN_OK");
            _password.Clear();
            _accountStatus.Text = "";
            NavigateAccount(false);
            await RefreshDiagnosticsAccessAsync();
        }
        catch (ApiFailure e2)
        {
            DiagnosticLog.Record("LOGIN_FAILED");
            _accountStatus.Text = e2.Category switch
            {
                "INVALID_CREDENTIALS" => "Неверная почта или пароль.",
                "EMAIL_VERIFICATION_REQUIRED" => "Сначала подтверди почту в CELIKOM.",
                "RATE_LIMITED" => "Слишком много попыток входа.",
                _ => "Не удалось войти. Проверь подключение к интернету."
            };
        }
        catch (Exception) { _accountStatus.Text = "Не удалось войти. Проверь интернет."; }
        finally
        {
            _loggingIn = false;
            UpdateSafe(preserveAccountStatus: true);
        }
    }

    private async void LogoutAsync(object? sender, EventArgs e)
    {
        _autorunAwaitingNativePlayer = false;
        _resumeAfterNetworkFailure = false;
        _bridge.SetNativeNetworkRecoveryPending(false);
        ++_compactStartEpoch;
        _compactStarting = false;
        _bridge.SetEnabled(false);
        WindowsLaunchSettings.RememberPlayback(_api.Settings, enabled: false);
        ++_diagnosticsEpoch;
        RevokeDiagnosticsVisibility();
        _logout.Enabled = false;
        try { await _api.LogoutAsync(); DiagnosticLog.Record("LOGOUT_OK"); _accountStatus.Text = ""; }
        catch { _accountStatus.Text = "Не удалось завершить выход. Проверь подключение."; }
        finally
        {
            ++_compactAccessGeneration;
            ClearCompactAccessConfirmation();
            SetCompactAccessText("Войдите в аккаунт, чтобы начать");
            _compactPromoOpen = false;
            ResetCompactBenefits();
            _compactAccountMode = "login";
            UpdateSafe(preserveAccountStatus: true);
            NavigateAccount(true);
        }
    }

    // Bridge heartbeats arrive on the local HTTP worker. Marshal accepted
    // current-player state to the UI and refresh both surfaces from one lease.
    private void RefreshPlaybackUi()
    {
        if (_closing || IsDisposed || !IsHandleCreated) return;
        if (InvokeRequired)
        {
            try { BeginInvoke(new Action(RefreshPlaybackUi)); }
            catch (InvalidOperationException) { /* Window is shutting down. */ }
            return;
        }

        var playback = _bridge.GetPlaybackSnapshot();
        if (playback.HeartbeatFresh && !playback.PlayerUnavailable &&
            GrantValidator.IsTrackId(playback.TrackId))
        {
            var now = DateTimeOffset.UtcNow;
            if (!string.Equals(_lastObservedPlaybackTrack, playback.TrackId, StringComparison.Ordinal))
            {
                _lastObservedPlaybackTrack = playback.TrackId;
                _lastObservedTrackChange = now;
            }
            if (_lastObservedPlaybackState == "PLAYING" && playback.PlaybackState == "PAUSED")
            {
                var causeWindow = _networkRouteRecheckPending || _resumeAfterNetworkFailure ||
                    playback.NativeNetworkRecoveryPending ? "PLAYER_PAUSE_ROUTE_WINDOW" :
                    now - _lastObservedTrackChange <= TimeSpan.FromSeconds(4) ?
                    "PLAYER_PAUSE_TRACK_WINDOW" : "PLAYER_PAUSE_CAUSE_UNKNOWN";
                // Correlation only: a normal Yandex user Pause cannot be ruled out.
                DiagnosticLog.Record(causeWindow, playback.TrackId);
            }
            _lastObservedPlaybackState = playback.PlaybackState;
        }
        else
        {
            _lastObservedPlaybackState = "";
            _lastObservedPlaybackTrack = "";
        }
        if (playback.PlayerUnavailable && _compactStarting)
        {
            ++_compactStartEpoch;
            _compactStarting = false;
            _compactStartupText = "";
        }
        _lastPlaybackUiHeartbeatFresh = playback.HeartbeatFresh;
        if (playback.Enabled && _lastPlaybackUiHeartbeatFresh)
            _networkRecoveryPlaybackState = playback.PlaybackState;
        if (_compactReady)
        {
            RenderCompact(playback);
            LayoutCompact();
        }
        UpdateSafe(playbackSnapshot: playback);
    }

    private void UpdateSafe(bool preserveAccountStatus = false,
        BridgeServer.PlaybackSnapshot? playbackSnapshot = null)
    {
        if (_closing || IsDisposed) return;
        if (InvokeRequired)
        {
            if (IsHandleCreated) BeginInvoke(new Action(() => UpdateSafe(preserveAccountStatus)));
            return;
        }

        var playback = playbackSnapshot ?? _bridge.GetPlaybackSnapshot();

        // Match the extension's prompt recovery without polling the healthy
        // service more often. Network outages never grant offline playback.
        var pollInterval = EntitlementCheckRecovery.PollIntervalMs(
            _resumeAfterNetworkFailure);
        if (_entitlementPulse.Interval != pollInterval)
            _entitlementPulse.Interval = pollInterval;
        var connected = _bridgeStarted && _api.IsLoggedIn;
        _login.Enabled = !_loggingIn;
        _logout.Enabled = !_loggingIn && _api.IsLoggedIn;
        var state = playback.Status;
        var sourcePresence = (state is "SDK_MAPPING_ACCEPTED" or "NATIVE_MAPPING_ACCEPTED" or "NATIVE_SOURCE_VERIFIED")
            ? "approved" : "none";
        var switchAvailable = connected && _nativeInstallState == NativeInstallState.Active &&
            _installedModule.MatchesApplication;
        var heartbeatFresh = playback.HeartbeatFresh;
        var serviceConnected = CompactPlaybackPresentation.ServiceConnected(
            switchAvailable && playback.Enabled, heartbeatFresh, playback.PlayerUnavailable);
        var sourceVerified = CompactPlaybackPresentation.ActiveReplacementStatusIsGreen(
            switchAvailable && playback.Enabled, heartbeatFresh, playback.Source,
            playback.PlaybackState, state, sourcePresence);
        var originalPlaying = heartbeatFresh &&
            PlaybackSourceEvidence.OriginalVerified(playback.Enabled, state, playback.Source) &&
            playback.PlaybackState == "PLAYING";
        var playbackState = playback.PlaybackState;
        var paused = heartbeatFresh && playback.Enabled && playbackState == "PAUSED";
        var stopped = heartbeatFresh && playback.Enabled && playbackState == "STOPPED";
        var mappingAvailable = heartbeatFresh && playbackState == "PLAYING" &&
            PlaybackSourceEvidence.MappedButUnverified(switchAvailable && playback.Enabled, state, sourcePresence);
        _start.Enabled = PlaybackStartGate.CanAcceptStart(
            _bridgeStarted, _integrationBusy, _updatingApplication,
            _compactStarting, switchAvailable, playback.Enabled, _closing,
            _resumeAfterNetworkFailure);
        _stop.Enabled = switchAvailable && (playback.Enabled || _resumeAfterNetworkFailure);
        _connectionMark.ForeColor = serviceConnected
            ? Accent : ColorTranslator.FromHtml("#858B8E");
        // Keep the header label fixed; detailed state is shown in the row below.
        // This prevents the short/long recovery copy from changing its baseline.
        _connectionState.Text = "Связь";
        _connectionState.ForeColor = serviceConnected ? Accent : Secondary;
        _switchHint.Text = _compactStarting ? CompactPlaybackPresentation.ConnectingMessage :
            !_api.IsLoggedIn ? "Войди в аккаунт, чтобы начать." :
            !switchAvailable ? "Нажмите «Старт», чтобы подключиться к Яндекс Музыке" :
            playback.PlayerUnavailable ? "Подключитесь к Яндекс Музыке" :
            (_resumeAfterNetworkFailure || playback.NativeNetworkRecoveryPending)
                ? CompactPlaybackPresentation.NetworkRecoveryMessage :
            !playback.Enabled ? "Подмена выключена. Нажмите «Старт», чтобы подключиться к Яндекс Музыке" :
            !heartbeatFresh ? (_autorunAwaitingNativePlayer
                ? "Открой Яндекс Музыку — CELIKOM подключится автоматически."
                : CompactPlaybackPresentation.StaleHeartbeatMessage(_networkRecoveryPlaybackState)) :
            sourceVerified ? CompactPlaybackPresentation.ActiveVersionMessage :
            originalPlaying ? "Играет оригинал" :
            paused ? "Пауза" :
            stopped ? "Воспроизведение остановлено." :
            mappingAvailable ? CompactPlaybackPresentation.VersionAvailableMessage :
            "";
        _switchHint.ForeColor = CompactPlaybackPresentation.StatusIsGreen(
            _switchHint.Text, playback.Enabled, heartbeatFresh,
            playback.PlayerUnavailable, mappingAvailable, sourceVerified, originalPlaying)
            ? Accent : Secondary;
        if (_bridge.PairCode.Length == 6 && _api.IsLoggedIn &&
            _bridge.CodeExpires > DateTimeOffset.UtcNow)
        {
            _code.Text = _bridge.PairCode;
            _copy.Enabled = true;
            _rotate.Enabled = true;
        }
        else
        {
            _code.Text = "—";
            _copy.Enabled = false;
            _rotate.Enabled = _api.IsLoggedIn;
        }
        if (_bridgeStarted)
        {
            try { _nativeToken?.Publish(_api.Settings.BridgeToken); }
            catch { _status.Text = "Ошибка локального подключения CELIKOM."; }
        }
        // Source labels in both GUI surfaces must be derived from the SAME
        // current-player lease, NOT an old file-info/renderer transition.
        _song.Text = playback.PlayerUnavailable
            ? "Подключитесь к Яндекс Музыке"
            : !playback.Enabled
                ? (_resumeAfterNetworkFailure
                    ? CompactPlaybackPresentation.NetworkRecoveryPlaybackMessage(_networkRecoveryPlaybackState)
                    : "Подмена выключена. Нажмите «Старт», чтобы подключиться к Яндекс Музыке")
            : !heartbeatFresh
                ? (_autorunAwaitingNativePlayer ? "Открой Яндекс Музыку — CELIKOM подключится автоматически." :
                    CompactPlaybackPresentation.StaleHeartbeatMessage(_networkRecoveryPlaybackState))
            : paused ? "Пауза"
            : stopped ? "Воспроизведение остановлено."
            : sourceVerified ? CompactPlaybackPresentation.ActiveVersionMessage
            : originalPlaying ? "Играет оригинал"
            : mappingAvailable ? CompactPlaybackPresentation.VersionAvailableMessage
            : playbackState == "PLAYING"
                ? ""
            : state switch
            {
                "HOST_ERROR" => "Ошибка подключения к модулю Яндекса.",
                "NATIVE_SOURCE_FAILED" => "Не удалось подтвердить источник воспроизведения.",
                _ => ""
            };
        _song.ForeColor = state == "NATIVE_SOURCE_FAILED"
            ? ColorTranslator.FromHtml("#D36A6A")
            : CompactPlaybackPresentation.StatusIsGreen(
                _song.Text, playback.Enabled, heartbeatFresh,
                playback.PlayerUnavailable, mappingAvailable, sourceVerified, originalPlaying)
                ? Accent : Secondary;
        _status.Text = !_bridgeStarted ? "Не удалось запустить CELIKOM"
            : !_api.IsLoggedIn ? "Для начала войди в аккаунт."
            : !switchAvailable ? "Подключение к Яндексу требуется один раз."
            : playback.PlayerUnavailable ? "Подключитесь к Яндекс Музыке"
            : !playback.Enabled ?
                (_resumeAfterNetworkFailure ? CompactPlaybackPresentation.NetworkRecoveryMessage : "Готов к работе")
            : serviceConnected ? CompactPlaybackPresentation.ServiceEnabledMessage
            : !heartbeatFresh ? CompactPlaybackPresentation.StaleHeartbeatMessage(_networkRecoveryPlaybackState)
            : sourceVerified ? CompactPlaybackPresentation.ActiveVersionMessage
            : paused ? "Пауза"
            : stopped ? "Воспроизведение остановлено."
            : mappingAvailable ? CompactPlaybackPresentation.VersionAvailableMessage
            : "";
        _hostStatus.Text = _hostReport?.Status switch
        {
            YandexHostStatus.NotInstalled => "Яндекс Музыка не найдена. Установите официальное приложение.",
            YandexHostStatus.IncompleteInstallation => "Яндекс установлен неполностью. Его файлы не изменялись.",
            YandexHostStatus.UnsupportedVersion => "Версия Яндекса не проверена: " + _hostReport.Version,
            YandexHostStatus.UntrustedExecutable => "Цифровая подпись Яндекса не прошла проверку. Ничего не меняем.",
            YandexHostStatus.UnknownAsar => "Файлы Яндекса отличаются от проверенного оригинала.",
            YandexHostStatus.OfficialBaselineVerified => "Оригинальная Яндекс.Музыка проверена. Можно подключать CELIKOM.",
            YandexHostStatus.InspectionUnavailable => "Не удалось безопасно проверить Яндекс. Файлы не менялись.",
            _ => "Проверяем совместимость установленной Яндекс.Музыки…"
        };
        _accountSignedIn.Visible = _api.IsLoggedIn;
        _accountSignedOut.Visible = !_api.IsLoggedIn;
        _signedInIdentity.Text = _api.Email;
        if (!preserveAccountStatus && !_api.IsLoggedIn && string.IsNullOrWhiteSpace(_accountStatus.Text))
            _accountStatus.Text = "Войди в аккаунт, чтобы начать.";
        UpdateNavigation(_accountPanel.Visible);
        _connectYandex.Text = _nativeInstallState == NativeInstallState.Active
            ? "Обновить модуль" : "Подключить CELIKOM";
        _connectYandex.Enabled = !_integrationBusy &&
            (_nativeInstallState == NativeInstallState.Active ||
             _hostReport?.Status == YandexHostStatus.OfficialBaselineVerified);
        _restoreYandex.Enabled = !_integrationBusy &&
            _nativeInstallState is NativeInstallState.Active or NativeInstallState.Interrupted;
        _updateApplication.Enabled = !_integrationBusy && !_updatingApplication;
        if (_nativeInstallState == NativeInstallState.Active)
            _hostStatus.Text = _installedModule.MatchesApplication
                ? "Модуль Яндекса подключён и совпадает с версией CELIKOM."
                : "Нажми «Старт», чтобы обновить модуль CELIKOM.";
        else if (_nativeInstallState == NativeInstallState.Interrupted)
            _hostStatus.Text = "Подключение прервалось. Доступно восстановление оригинала.";
        else if (_nativeInstallState == NativeInstallState.VerifiedVendorUpdate)
            _hostStatus.Text = "Обновление Яндекса проверено. Нажми «Старт» — CELIKOM переподключится без переустановки.";
        else if (_nativeInstallState == NativeInstallState.Changed)
            _hostStatus.Text = "Яндекс обновился или изменён. Автоматических изменений не будет.";
        _versionFooter.Text = "CELIKOM " + AppUpdateManager.RunningVersion.ToString(3);
        _tray.Text = connected && _resumeAfterNetworkFailure
            ? "CELIKOM — проверяет связь"
            : connected && playback.Enabled
                ? !heartbeatFresh || playback.PlayerUnavailable ? "CELIKOM — проверяет состояние"
                    : sourceVerified ? "CELIKOM — источник выбран" : "CELIKOM — сервис включён"
                : "CELIKOM — выключен";
    }

    public void RestoreWindowFromSecondLaunch() => ShowMain();

    private void ShowMain()
    {
        RenderCompact();
        LayoutCompact();
        Opacity = 1;
        ShowInTaskbar = true;
        Show();
        WindowState = FormWindowState.Normal;
        Activate();
    }

    private void RequestExit()
    {
        _ownerExitRequested = true;
        Close();
    }

    private async void ClosingAsync(object? sender, FormClosingEventArgs e)
    {
        if (WindowClosePolicy.HideToTray(e.CloseReason, _ownerExitRequested))
        {
            e.Cancel = true;
            ShowInTaskbar = false;
            Hide();
            DiagnosticLog.Record("WIN_CLOSE_HIDDEN_IN_TRAY");
            return;
        }
        if (_closing) return;
        // Windows logoff/shutdown must never be cancelled to hide the window.
        // Cleanup is best-effort; the OS owns final process termination.
        var systemClosing = e.CloseReason is CloseReason.WindowsShutDown or
            CloseReason.TaskManagerClosing;
        e.Cancel = !systemClosing;
        _closing = true;
        _stableUpdateCheckCancellation?.Cancel();
        _autorunAwaitingNativePlayer = false;
        _resumeAfterNetworkFailure = false;
        NetworkChange.NetworkAddressChanged -= OnNetworkAddressChanged;
        _yandexInstallWatcher?.Dispose();
        _yandexInstallWatcher = null;
        _yandexVersionDebounce.Stop();
        _yandexVersionDebounce.Dispose();
        _playbackUiPulse.Stop();
        _yandexProcessPulse.Stop();
        _entitlementPulse.Stop();
        _entitlementPulse.Dispose();
        _tray.Visible = false;
        try { await _bridge.DisposeAsync(); }
        finally
        {
            _nativeToken?.Dispose();
            _api.Dispose();
            _tray.Dispose();
            if (!systemClosing) Close();
        }
    }
}


internal static class WindowClosePolicy
{
    // Only the titlebar X is converted to hide. Exit, OS logoff and
    // installer-directed shutdown must remain genuine termination paths.
    internal static bool HideToTray(CloseReason reason, bool ownerExitRequested) =>
        reason == CloseReason.UserClosing && !ownerExitRequested;
}
