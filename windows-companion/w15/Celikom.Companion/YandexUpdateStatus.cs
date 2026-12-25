using System.Net;
using System.Text.Json;
using System.Text.RegularExpressions;

namespace Celikom.Companion;

// Informational only: this feed can never grant native installation permission.
// The independently validated exact vendor catalog remains authoritative.
public sealed record YandexUpdateStatus(int Schema, string VendorVersion, string State,
    DateTimeOffset UpdatedAt, DateTimeOffset StartedAt, DateTimeOffset RetryAt,
    string ReasonCode)
{
    public const string FeedUrl = "https://raw.githubusercontent.com/manufact-test/nomusic/windows-yandex-status/status.json";
    public static YandexUpdateStatus Parse(byte[] bytes, DateTimeOffset now)
    {
        if (bytes.Length is < 30 or > 16384) throw new InvalidDataException();
        var value = JsonSerializer.Deserialize<YandexUpdateStatus>(bytes,
            new JsonSerializerOptions { PropertyNameCaseInsensitive = true });
        if (value is null || value.Schema != 1 ||
            !Regex.IsMatch(value.VendorVersion ?? "", @"^5\.[0-9]{1,4}\.[0-9]{1,3}$") ||
            value.State is not ("discovered" or "downloading" or "checking" or "publishing" or "ready" or "failed") ||
            value.UpdatedAt > now.AddMinutes(2) || value.UpdatedAt < now.AddDays(-7) ||
            value.StartedAt > value.UpdatedAt || value.StartedAt < value.UpdatedAt.AddHours(-2) ||
            !Regex.IsMatch(value.ReasonCode ?? "", @"^[A-Z0-9_]{0,80}$"))
            throw new InvalidDataException();
        return value;
    }

    public static async Task<string?> FetchLatestVendorAsync()
    {
        try
        {
            using var timeout = new CancellationTokenSource(TimeSpan.FromSeconds(4));
            using var client = new HttpClient(new HttpClientHandler { AllowAutoRedirect = false });
            using var response = await client.GetAsync("https://music-desktop-application.s3.yandex.net/stable/latest.yml",
                HttpCompletionOption.ResponseHeadersRead, timeout.Token);
            if (response.StatusCode != HttpStatusCode.OK || response.Content.Headers.ContentLength > 16384) return null;
            await using var stream = await response.Content.ReadAsStreamAsync(timeout.Token);
            using var buffer = new MemoryStream();
            var bytes = new byte[4096]; int read;
            while ((read = await stream.ReadAsync(bytes, timeout.Token)) > 0)
            {
                if (buffer.Length + read > 16384) return null;
                buffer.Write(bytes, 0, read);
            }
            var match = Regex.Match(System.Text.Encoding.UTF8.GetString(buffer.ToArray()),
                @"(?m)^version:\s*(5\.[0-9]{1,4}\.[0-9]{1,3})[ \t]*\r?$");
            return match.Success ? match.Groups[1].Value : null;
        }
        catch (Exception ex) when (ex is HttpRequestException or IOException or TaskCanceledException) { return null; }
    }

    public static async Task<YandexUpdateStatus?> FetchAsync()
    {
        try
        {
            using var timeout = new CancellationTokenSource(TimeSpan.FromSeconds(4));
            using var handler = new HttpClientHandler { AllowAutoRedirect = false };
            using var client = new HttpClient(handler) { Timeout = TimeSpan.FromSeconds(4) };
            using var response = await client.GetAsync(FeedUrl, HttpCompletionOption.ResponseHeadersRead, timeout.Token);
            if (response.StatusCode != HttpStatusCode.OK || response.Content.Headers.ContentLength > 16384)
                return null;
            await using var stream = await response.Content.ReadAsStreamAsync(timeout.Token);
            using var memory = new MemoryStream();
            var buffer = new byte[4096];
            int read;
            while ((read = await stream.ReadAsync(buffer, timeout.Token)) > 0)
            {
                if (memory.Length + read > 16384) return null;
                memory.Write(buffer, 0, read);
            }
            return Parse(memory.ToArray(), DateTimeOffset.UtcNow);
        }
        catch (Exception ex) when (ex is HttpRequestException or IOException or
            TaskCanceledException or JsonException or InvalidDataException) { return null; }
    }
}

public sealed record YandexUpdateView(string Summary, string Details, int Stage, bool Failed);
public static class YandexUpdatePresentation
{
    public const string Latest = "Установлена последняя версия Яндекса. Новых обновлений нет.";
    public const string Preparing = "Яндекс обновился. Подготавливаем обновление CELIKOM. Ничего делать не нужно.";
    public const string Downloading = "Загружаем обновление.";
    public const string Retry = "Не удалось завершить обновление. Повторим автоматически.";
    public const string CompatibilityReview = "Подготовка обновления остановлена. Проверяем совместимость с Яндексом.";

    public static string ShortVersion(string? value) =>
        Regex.Match(value ?? "", @"^[0-9]+\.[0-9]+\.[0-9]+(?=\.|$)").Value;

    public static YandexUpdateView Present(string? installedVersion, bool trusted,
        bool connected, bool installing, YandexUpdateStatus? status, bool fetchFailed,
        DateTimeOffset now, string? latestVendor = null, bool localDownload = false)
    {
        var shortVersion = ShortVersion(installedVersion);
        var version = shortVersion.Length == 0 ? "" : "Версия " + shortVersion;
        // Remote CI downloads a vendor test archive, not an update to this PC.
        // Never show that work as local download progress or a completed green bar.
        // A pin proves compatibility only; it cannot prove the newest vendor version.
        if (localDownload) return new(Downloading, version, 1, false);
        var isLatest = trusted && connected && (latestVendor is not null ? shortVersion == latestVendor :
                status is { State: "ready" } && !fetchFailed &&
                status.UpdatedAt >= now.AddMinutes(-15) && shortVersion == status.VendorVersion);
        if (isLatest && !installing) return new(Latest, version, 0, false);
        if (!installing && !fetchFailed && status is { State: "failed" } &&
            (latestVendor is null || latestVendor == status.VendorVersion) &&
            status.ReasonCode is "PLAYER_LAYOUT_CHANGED" or "RUNTIME_CONTRACT_CHANGED" or "VENDOR_SMOKE_FAILED")
            return new(CompatibilityReview, "Версия " + status.VendorVersion, 0, true);
        var failed = fetchFailed || status is null || status.State == "failed" ||
            status.UpdatedAt < now.AddMinutes(-15);
        if (failed && !installing) return new(Retry, version, 0, true);
        return new(Preparing, version, 0, false);
    }
}
