using System.Drawing;
using System.Text.Json;
using System.Windows.Forms;

namespace Celikom.Companion;

/// <summary>Real benefits / referrals popup parity; never auto-creates a code.</summary>
public sealed partial class MainWindow
{
    private readonly PopupButton _compactBenefitsToggle = new();
    private readonly Label _compactBenefitsProgress = new TypographyLabel();
    private readonly Label _compactBenefitsRewards = new TypographyLabel();
    private readonly Label _compactBenefitsFriends = new TypographyLabel();
    private readonly Label _compactBenefitsTotal = new TypographyLabel();
    private readonly Label _compactBenefitsCode = new TypographyLabel();
    private readonly Label _compactBenefitsMessage = new TypographyLabel();
    private readonly PopupButton _compactBenefitsAction = new();
    private bool _compactBenefitsAvailable;
    private bool _compactBenefitsOpen;
    private bool _compactBenefitsLoaded;
    private DateTimeOffset _compactBenefitsCheckedAt;
    private bool _compactBenefitsBusy;
    private int _compactBenefitsEpoch;
    private string _compactBenefitsCodeValue = "";
    private bool _compactReferralsEnabled;

    private void BuildCompactBenefits()
    {
        SetupMainButton(_compactBenefitsToggle, "▸ Бонусы и друзья", (_, _) =>
        {
            if (!_compactBenefitsAvailable) return;
            _compactBenefitsOpen = !_compactBenefitsOpen;
            _compactBenefitsToggle.Text = (_compactBenefitsOpen ? "▾" : "▸") + " Бонусы и друзья";
            LayoutCompact();
            if (_compactBenefitsOpen) ScrollCompactTo(_compactAccountFrame);
        });
        _compactBenefitsToggle.Borderless = true;
        _compactBenefitsToggle.TextAlign = ContentAlignment.MiddleLeft;
        _compactBenefitsToggle.ForeColor = Secondary;
        _compactBenefitsToggle.BackColor = Paper;
        _compactBenefitsToggle.Font = new Font("Segoe UI", 8.5F);
        foreach (var label in new[]
        {
            _compactBenefitsProgress, _compactBenefitsRewards, _compactBenefitsFriends, _compactBenefitsTotal,
            _compactBenefitsCode, _compactBenefitsMessage
        })
        {
            label.BackColor = Paper;
            label.ForeColor = Secondary;
            label.Font = new Font("Segoe UI", 8.5F);
            label.AutoEllipsis = false;
        }
        _compactBenefitsCode.ForeColor = Accent;
        _compactBenefitsMessage.ForeColor = Accent;
        SetupMainButton(_compactBenefitsAction, "Создать код приглашения", CompactBenefitsActionAsync);
        foreach (Control child in new Control[] {
            _compactBenefitsToggle, _compactBenefitsProgress, _compactBenefitsRewards, _compactBenefitsFriends, _compactBenefitsTotal,
            _compactBenefitsCode, _compactBenefitsMessage, _compactBenefitsAction
        }) _compactAccountBody.Controls.Add(child);
    }

    private static bool ReadFlag(JsonElement parent, string key)
        => parent.ValueKind == JsonValueKind.Object &&
           parent.TryGetProperty(key, out var prop) && prop.ValueKind == JsonValueKind.True;
    private static int ReadCount(JsonElement parent, string key)
        => parent.ValueKind == JsonValueKind.Object &&
           parent.TryGetProperty(key, out var prop) &&
           prop.ValueKind == JsonValueKind.Number && prop.TryGetInt32(out var n)
           ? Math.Max(0, n) : 0;

    private async Task RefreshCompactAccountBackgroundAsync()
    {
        if (_closing || !_api.IsLoggedIn || _compactAccessBusy) return;
        await RefreshCompactAccessAsync(force: _bridge.Enabled || _resumeAfterNetworkFailure);
        if (!_closing && !_resumeAfterNetworkFailure && !_bridge.NativeNetworkRecoveryPending)
            await RefreshCompactBenefitsAsync();
    }

    private async Task RefreshCompactBenefitsAsync()
    {
        if (_closing || !_api.IsLoggedIn || _compactBenefitsBusy ||
            DateTimeOffset.UtcNow - _compactBenefitsCheckedAt <
                (_compactBenefitsLoaded ? TimeSpan.FromMinutes(2) : TimeSpan.FromSeconds(30))) return;
        _compactBenefitsCheckedAt = DateTimeOffset.UtcNow;
        var epoch = ++_compactBenefitsEpoch;
        var account = _api.Settings;
        bool SameAccount() => epoch == _compactBenefitsEpoch && _api.IsLoggedIn && !_closing &&
            _api.Settings.Origin == account.Origin &&
            _api.Settings.InstallationId == account.InstallationId &&
            string.Equals(_api.Email, account.Email, StringComparison.OrdinalIgnoreCase);
        _compactBenefitsBusy = true;
        try
        {
            var config = await _api.GetConfigAsync();
            var features = config.ValueKind == JsonValueKind.Object &&
                config.TryGetProperty("features", out var f) ? f : default;
            var referralsAvailable = ReadFlag(features, "referrals");
            var rewardsAvailable = ReadFlag(features, "rewards");
            if (!SameAccount()) return;
            JsonElement refs = default, rewards = default;
            if (referralsAvailable) refs = await _api.GetReferralsAsync();
            if (rewardsAvailable) rewards = await _api.GetRewardsAsync();
            if (!SameAccount()) return;
            // Validate and prepare before changing any visible account data.
            var bonusView = rewardsAvailable ? AccountBonusPresentation.Build(rewards) : new AccountBonusView("", "", "");
            _compactBenefitsAvailable = referralsAvailable || rewardsAvailable;
            _compactReferralsEnabled = referralsAvailable;
            _compactBenefitsCodeValue = JsonText(refs, "code");
            if (_compactBenefitsCodeValue.Length != 0 &&
                !System.Text.RegularExpressions.Regex.IsMatch(
                    _compactBenefitsCodeValue, "^[A-F0-9]{32}$"))
                _compactBenefitsCodeValue = "";
            _compactBenefitsProgress.Text = referralsAvailable
                ? "Зарегистрировались по коду: " + ReadCount(refs, "registered_count") + "."
                : "";
            _compactBenefitsRewards.Text = bonusView.Songs;
            _compactBenefitsFriends.Text = bonusView.Friends;
            _compactBenefitsTotal.Text = bonusView.Total;
            _compactBenefitsCode.Text = _compactBenefitsCodeValue.Length > 0
                ? _compactBenefitsCodeValue : "";
            _compactBenefitsAction.Text = _compactBenefitsCodeValue.Length > 0
                ? "Скопировать код" : "Создать код приглашения";
            _compactBenefitsMessage.Text = "";
            _compactBenefitsLoaded = true;
        }
        catch
        {
            // Keep the last confirmed display for this account on a temporary
            // read failure; this never grants any benefits or playback access.
            if (SameAccount() && !_compactBenefitsLoaded)
                _compactBenefitsAvailable = false;
        }
        finally
        {
            if (epoch == _compactBenefitsEpoch)
            {
                _compactBenefitsBusy = false;
                if (!_closing) LayoutCompact();
            }
        }
    }

    private async void CompactBenefitsActionAsync(object? sender, EventArgs e)
    {
        if (!_api.IsLoggedIn || !_compactReferralsEnabled || _compactBenefitsBusy) return;
        if (_compactBenefitsCodeValue.Length != 0)
        {
            try
            {
                Clipboard.SetText(_compactBenefitsCodeValue);
                _compactBenefitsMessage.Text = "Код скопирован.";
            }
            catch { _compactBenefitsMessage.Text = "Скопировать не удалось."; }
            LayoutCompact();
            return;
        }
        _compactBenefitsBusy = true;
        _compactBenefitsAction.Enabled = false;
        _compactBenefitsMessage.Text = "Создаём код…";
        var epoch = ++_compactBenefitsEpoch;
        try
        {
            var result = await _api.CreateReferralCodeAsync();
            if (epoch != _compactBenefitsEpoch || !_api.IsLoggedIn || _closing) return;
            var code = JsonText(result, "code");
            if (!System.Text.RegularExpressions.Regex.IsMatch(code, "^[A-F0-9]{32}$"))
                throw new InvalidOperationException("Invalid referral code");
            _compactBenefitsCodeValue = code;
            _compactBenefitsCode.Text = code;
            _compactBenefitsAction.Text = "Скопировать код";
            _compactBenefitsMessage.Text = "Код готов.";
        }
        catch { if (epoch == _compactBenefitsEpoch) _compactBenefitsMessage.Text = "Не удалось создать код."; }
        finally
        {
            if (epoch == _compactBenefitsEpoch)
            {
                _compactBenefitsBusy = false;
                _compactBenefitsAction.Enabled = true;
                if (!_closing) LayoutCompact();
            }
        }
    }

    private void ResetCompactBenefits()
    {
        ++_compactBenefitsEpoch;
        _compactBenefitsLoaded = false;
        _compactBenefitsCheckedAt = DateTimeOffset.MinValue;
        _compactBenefitsBusy = false;
        _compactBenefitsOpen = false;
        _compactBenefitsAvailable = false;
        _compactReferralsEnabled = false;
        _compactBenefitsCodeValue = "";
        _compactBenefitsAction.Enabled = true;
        _compactBenefitsProgress.Text = "";
        _compactBenefitsRewards.Text = "";
        _compactBenefitsFriends.Text = "";
        _compactBenefitsTotal.Text = "";
        _compactBenefitsCode.Text = "";
        _compactBenefitsMessage.Text = "";
        _compactBenefitsToggle.Text = "▸ Бонусы и друзья";
    }

    private void HideCompactBenefits()
    {
        foreach (var control in new Control[] {
            _compactBenefitsToggle, _compactBenefitsProgress, _compactBenefitsRewards, _compactBenefitsFriends, _compactBenefitsTotal,
            _compactBenefitsCode, _compactBenefitsMessage, _compactBenefitsAction
        }) control.Visible = false;
    }

    private Label[] BonusLabels() => new[] { _compactBenefitsRewards, _compactBenefitsFriends,
        _compactBenefitsTotal, _compactBenefitsProgress };

    private static int BonusLabelHeight(Label label, int width) => Math.Max(22,
        TextRenderer.MeasureText(label.Text, label.Font, new Size(Math.Max(110, width), int.MaxValue),
            TextFormatFlags.WordBreak | TextFormatFlags.NoPadding).Height + 6);

    private int CompactBenefitsHeight()
    {
        if (!_compactBenefitsAvailable) return 0;
        int height = 36;
        if (!_compactBenefitsOpen) return height;
        var width = Math.Max(190, _compactScroll.ClientSize.Width - 36) - 24;
        foreach (var label in BonusLabels())
            if (label.Text.Length != 0) height += BonusLabelHeight(label, width) + 8;
        if (_compactBenefitsCodeValue.Length != 0) height += 30;
        if (_compactReferralsEnabled) height += 46;
        if (_compactBenefitsMessage.Text.Length != 0) height += 38;
        return height;
    }

    private void LayoutCompactBenefits(int width, ref int y)
    {
        HideCompactBenefits();
        if (!_compactBenefitsAvailable) return;
        Place(_compactBenefitsToggle, _compactAccountBody, 0, y, width, 33);
        y += 36;
        if (!_compactBenefitsOpen) return;
        foreach (var label in BonusLabels())
        {
            if (label.Text.Length == 0) continue;
            var height = BonusLabelHeight(label, width);
            Place(label, _compactAccountBody, 0, y, width, height);
            y += height + 8;
        }
        if (_compactBenefitsCodeValue.Length != 0)
        {
            Place(_compactBenefitsCode, _compactAccountBody, 0, y, width, 27);
            y += 30;
        }
        if (_compactReferralsEnabled)
        {
            Place(_compactBenefitsAction, _compactAccountBody, 0, y, width, 40);
            y += 46;
        }
        if (_compactBenefitsMessage.Text.Length != 0)
        {
            Place(_compactBenefitsMessage, _compactAccountBody, 0, y, width, 35);
            y += 38;
        }
    }
}
