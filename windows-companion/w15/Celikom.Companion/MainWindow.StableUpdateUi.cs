using System.Drawing;
using System.Globalization;
using System.Windows.Forms;

namespace Celikom.Companion;

public sealed partial class MainWindow
{
    private readonly PopupSectionPanel _compactUpdateFrame = new();
    private readonly PopupButton _compactUpdateTrigger = new();
    private readonly Panel _compactCelikomUpdateBody = new();
    private readonly Label _compactUpdateStatus = Tiny("", 8);
    private readonly Label _compactUpdateProgressText = Tiny("", 8);
    private readonly ProgressBar _compactUpdateProgress = new();
    private readonly PopupButton _compactUpdateAction = new();
    private bool _compactUpdateOpen;
    private readonly Panel _compactUpdateBody = new();
    private readonly PopupButton _compactCelikomUpdateTrigger = new();
    private readonly PopupButton _compactYandexUpdateTrigger = new();
    private readonly Panel _compactYandexUpdateBody = new();
    private readonly Label _compactYandexUpdateStatus = Tiny("", 8);
    private readonly ProgressBar _compactYandexUpdateProgress = new();
    private bool _compactCelikomUpdateOpen;
    private bool _compactYandexUpdateOpen;
    private YandexUpdateStatus? _yandexUpdateStatus;
    private string? _latestVendorVersion;
    private bool _yandexUpdateStatusFetchFailed;
    private DateTimeOffset _yandexUpdateNextCheck;

    private YandexUpdateView CurrentYandexUpdateView() => YandexUpdatePresentation.Present(
        _hostReport?.Version,
        _hostReport?.Status == Celikom.Companion.YandexHostStatus.OfficialBaselineVerified ||
            _nativeInstallState is Celikom.NativeInstaller.NativeInstallState.Active or
                Celikom.NativeInstaller.NativeInstallState.VerifiedVendorUpdate,
        _nativeInstallState == Celikom.NativeInstaller.NativeInstallState.Active && _installedModule.MatchesApplication,
        _integrationBusy, _yandexUpdateStatus, _yandexUpdateStatusFetchFailed || YandexDeliveryFailed(), DateTimeOffset.UtcNow, _latestVendorVersion);

    private async Task RefreshYandexUpdateStatusAsync()
    {
        if (DateTimeOffset.UtcNow < _yandexUpdateNextCheck) return;
        _yandexUpdateNextCheck = DateTimeOffset.UtcNow.AddMinutes(5);
        var statusTask = YandexUpdateStatus.FetchAsync();
        var latestTask = YandexUpdateStatus.FetchLatestVendorAsync();
        await Task.WhenAll(statusTask, latestTask);
        var status = await statusTask;
        _latestVendorVersion = await latestTask;
        _yandexUpdateStatusFetchFailed = status is null;
        if (status is not null) _yandexUpdateStatus = status;
    }


    private StableUpdateUiState _stableUpdateUiState = StableUpdateUiState.Idle;
    private Version? _stableUpdateTargetVersion;
    private long _stableUpdateDownloadedBytes;
    private long _stableUpdateTotalBytes;

    private void BuildCompactUpdateSection()
    {
        _compactUpdateFrame.BackColor = Paper;
        _compactUpdateFrame.OutlineColor = Border;
        _compactUpdateTrigger.Borderless = true;
        _compactUpdateTrigger.BackColor = Paper;
        _compactUpdateTrigger.ForeColor = Secondary;
        _compactUpdateTrigger.TextAlign = ContentAlignment.MiddleLeft;
        _compactUpdateTrigger.Font = new Font("Segoe UI", 9F);
        SetupMainButton(_compactUpdateTrigger, "▸ Обновление", (_, _) =>
        {
            _compactUpdateOpen = !_compactUpdateOpen;
            RenderCompactUpdate();
            LayoutCompact();
            if (_compactUpdateOpen) ScrollCompactTo(_compactUpdateFrame);
        });
        _compactUpdateBody.BackColor = Paper;
        foreach (var trigger in new[] { _compactCelikomUpdateTrigger, _compactYandexUpdateTrigger })
        {
            trigger.Borderless = true;
            trigger.BackColor = Paper;
            trigger.ForeColor = Secondary;
            trigger.TextAlign = ContentAlignment.MiddleLeft;
            trigger.Font = new Font("Segoe UI", 9F);
        }
        SetupMainButton(_compactCelikomUpdateTrigger, "▸ CELIKOM", (_, _) =>
        {
            _compactCelikomUpdateOpen = !_compactCelikomUpdateOpen;
            RenderCompactUpdate(); LayoutCompact();
        });
        SetupMainButton(_compactYandexUpdateTrigger, "▸ Яндекс Музыка", (_, _) =>
        {
            _compactYandexUpdateOpen = !_compactYandexUpdateOpen;
            RenderCompactUpdate(); LayoutCompact();
        });
        _compactYandexUpdateBody.BackColor = Paper;
        _compactYandexUpdateStatus.BackColor = Paper;
        _compactYandexUpdateStatus.AutoSize = false;
        _compactYandexUpdateStatus.Font = new Font("Segoe UI", 8.5F);
        _compactYandexUpdateStatus.TextAlign = ContentAlignment.MiddleLeft;
        _compactYandexUpdateProgress.Style = ProgressBarStyle.Marquee;
        _compactYandexUpdateProgress.Maximum = 4;
        _compactYandexUpdateBody.Controls.Add(_compactYandexUpdateStatus);
        _compactYandexUpdateBody.Controls.Add(_compactYandexUpdateProgress);
        _compactUpdateBody.Controls.Add(_compactCelikomUpdateTrigger);
        _compactUpdateBody.Controls.Add(_compactCelikomUpdateBody);
        _compactUpdateBody.Controls.Add(_compactYandexUpdateTrigger);
        _compactUpdateBody.Controls.Add(_compactYandexUpdateBody);
        _compactCelikomUpdateBody.BackColor = Paper;

        _compactUpdateStatus.BackColor = Paper;
        _compactUpdateStatus.AutoSize = false;
        _compactUpdateStatus.AutoEllipsis = false;
        _compactUpdateStatus.TextAlign = ContentAlignment.MiddleLeft;
        _compactUpdateStatus.Font = new Font("Segoe UI", 8.5F);

        _compactUpdateProgressText.BackColor = Paper;
        _compactUpdateProgressText.AutoSize = false;
        _compactUpdateProgressText.AutoEllipsis = false;
        _compactUpdateProgressText.TextAlign = ContentAlignment.MiddleLeft;
        _compactUpdateProgressText.Font = new Font("Segoe UI", 8F);
        _compactUpdateProgressText.ForeColor = Secondary;

        _compactUpdateProgress.Style = ProgressBarStyle.Continuous;
        _compactUpdateProgress.Minimum = 0;
        _compactUpdateProgress.Maximum = 100;
        _compactUpdateProgress.Value = 0;
        _compactUpdateProgress.Visible = false;

        SetupMainButton(_compactUpdateAction, "Проверить обновления",
            StableUpdateUiActionAsync);
        _compactCelikomUpdateBody.Controls.Add(_compactUpdateStatus);
        _compactCelikomUpdateBody.Controls.Add(_compactUpdateProgressText);
        _compactCelikomUpdateBody.Controls.Add(_compactUpdateProgress);
        _compactCelikomUpdateBody.Controls.Add(_compactUpdateAction);
        _compactUpdateFrame.Controls.Add(_compactUpdateTrigger);
        _compactUpdateFrame.Controls.Add(_compactUpdateBody);
        RenderCompactUpdate();
    }

    private void RenderCompactUpdate()
    {
        if (_compactUpdateTrigger.IsDisposed) return;
        var available = StableUpdateUiPresentation.ActionRequestsInstall(_stableUpdateUiState);
        _compactUpdateTrigger.Text =
            (_compactUpdateOpen ? "▾" : "▸") + " Обновление" +
            (available ? " · доступно" : "");
        _compactUpdateTrigger.ForeColor = available ? Accent : Secondary;
        _compactUpdateFrame.OutlineColor = available ? Accent : Border;

        _compactUpdateStatus.Text = UpdateMessageTypography.Format(StableUpdateUiPresentation.Status(
            _stableUpdateUiState, _stableUpdateTargetVersion));
        _compactUpdateStatus.ForeColor = _stableUpdateUiState switch
        {
            StableUpdateUiState.Ready => Accent,
            StableUpdateUiState.Failed or StableUpdateUiState.InstallBlocked or
                StableUpdateUiState.InstallUnavailable => ColorTranslator.FromHtml("#B84B4B"),
            _ => Secondary
        };

        _compactUpdateAction.Text =
            StableUpdateUiPresentation.ActionCaption(_stableUpdateUiState);
        _compactUpdateAction.Enabled = !_stableUpdateCheckBusy &&
            StableUpdateUiPresentation.ActionEnabled(_stableUpdateUiState);

        var showProgress = StableUpdateUiPresentation.ShowsProgress(
            _stableUpdateUiState, _stableUpdateTotalBytes);
        _compactUpdateProgress.Visible = showProgress;
        _compactUpdateProgressText.Visible = showProgress;
        if (showProgress)
        {
            var total = Math.Max(1, _stableUpdateTotalBytes);
            var received = Math.Clamp(_stableUpdateDownloadedBytes, 0, total);
            var percent = (int)Math.Clamp(received * 100 / total, 0, 100);
            _compactUpdateProgress.Value = percent;
            _compactUpdateProgressText.Text = string.Format(
                CultureInfo.CurrentCulture, "{0:0.0} / {1:0.0} МБ · {2}%",
                received / (1024d * 1024d), total / (1024d * 1024d), percent);
        }
        else
        {
            _compactUpdateProgress.Value = 0;
            _compactUpdateProgressText.Text = "";
        }
        _compactCelikomUpdateTrigger.Text = (_compactCelikomUpdateOpen ? "▾" : "▸") + " CELIKOM";
        var yandex = CurrentYandexUpdateView();
        _compactYandexUpdateTrigger.Text = (_compactYandexUpdateOpen ? "▾" : "▸") + " Яндекс Музыка";
        _compactYandexUpdateStatus.Text = UpdateMessageTypography.Format(yandex.Summary + "\n" + yandex.Details);
        _compactYandexUpdateStatus.ForeColor = yandex.Failed ? Danger : Secondary;
        _compactYandexUpdateProgress.Value = Math.Clamp(yandex.Stage, 0, 4);
        _compactYandexUpdateProgress.Visible = yandex.Stage > 0;
        _compactUpdateFrame.Invalidate();
        _compactUpdateTrigger.Invalidate();
    }

    private int CompactUpdateStatusHeight(int width)
    {
        var measured = TextRenderer.MeasureText(
            _compactUpdateStatus.Text,
            _compactUpdateStatus.Font,
            new Size(Math.Max(110, width), 80),
            TextFormatFlags.WordBreak | TextFormatFlags.NoPadding);
        return Math.Clamp(measured.Height + 4, 22, 58);
    }

    private int CompactCelikomUpdateBodyHeight()
    {
        var width = Math.Max(110, _compactScroll.ClientSize.Width - 60);
        var height = 10 + CompactUpdateStatusHeight(width) + 8;
        if (StableUpdateUiPresentation.ShowsProgress(
            _stableUpdateUiState, _stableUpdateTotalBytes))
            height += 18 + 6 + 12 + 8;
        height += 40 + 12;
        return height;
    }

    private int CompactYandexUpdateBodyHeight()
    {
        var width = Math.Max(110, _compactScroll.ClientSize.Width - 60);
        var measured = TextRenderer.MeasureText(_compactYandexUpdateStatus.Text,
            _compactYandexUpdateStatus.Font, new Size(width, 500),
            TextFormatFlags.WordBreak | TextFormatFlags.NoPadding);
        return measured.Height + 20 + (CurrentYandexUpdateView().Stage > 0 ? 20 : 0);
    }

    private int CompactUpdateBodyHeight() => 72 +
        (_compactCelikomUpdateOpen ? CompactCelikomUpdateBodyHeight() : 0) +
        (_compactYandexUpdateOpen ? CompactYandexUpdateBodyHeight() : 0);

    private void LayoutCompactUpdate(int width)
    {
        Place(_compactUpdateTrigger, _compactUpdateFrame, 10, 2,
            Math.Max(100, width - 20), 31);
        _compactUpdateBody.Visible = _compactUpdateOpen;
        if (!_compactUpdateOpen) return;
        Place(_compactUpdateBody, _compactUpdateFrame, 12, 40, width, CompactUpdateBodyHeight());
        Place(_compactCelikomUpdateTrigger, _compactUpdateBody, 0, 0, width, 32);
        var nestedY = 36;
        _compactCelikomUpdateBody.Visible = _compactCelikomUpdateOpen;
        if (_compactCelikomUpdateOpen)
        {
            Place(_compactCelikomUpdateBody, _compactUpdateBody, 0, nestedY, width, CompactCelikomUpdateBodyHeight());
            nestedY += CompactCelikomUpdateBodyHeight();
        }
        Place(_compactYandexUpdateTrigger, _compactUpdateBody, 0, nestedY, width, 32);
        nestedY += 36;
        _compactYandexUpdateBody.Visible = _compactYandexUpdateOpen;
        if (_compactYandexUpdateOpen)
        {
            var height = CompactYandexUpdateBodyHeight();
            Place(_compactYandexUpdateBody, _compactUpdateBody, 0, nestedY, width, height);
            Place(_compactYandexUpdateStatus, _compactYandexUpdateBody, 0, 8, width, height - 20);
            if (CurrentYandexUpdateView().Stage > 0)
            {
                _compactYandexUpdateStatus.Height = height - 40;
                Place(_compactYandexUpdateProgress, _compactYandexUpdateBody, 0, height - 20, width, 12);
            }
        }
        if (!_compactCelikomUpdateOpen) return;
        var y = 10;
        var statusHeight = CompactUpdateStatusHeight(width);
        Place(_compactUpdateStatus, _compactCelikomUpdateBody, 0, y, width, statusHeight);
        y += statusHeight + 8;

        var showProgress = StableUpdateUiPresentation.ShowsProgress(
            _stableUpdateUiState, _stableUpdateTotalBytes);
        _compactUpdateProgressText.Visible = showProgress;
        _compactUpdateProgress.Visible = showProgress;
        if (showProgress)
        {
            Place(_compactUpdateProgressText, _compactCelikomUpdateBody, 0, y, width, 18);
            y += 24;
            Place(_compactUpdateProgress, _compactCelikomUpdateBody, 0, y, width, 12);
            y += 20;
        }
        Place(_compactUpdateAction, _compactCelikomUpdateBody, 0, y, width, 40);
    }

}
