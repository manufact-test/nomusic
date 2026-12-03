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
    public static YandexUpdateView Present(string? installedVersion, bool trusted,
        bool connected, bool installing, YandexUpdateStatus? status, bool fetchFailed,
        DateTimeOffset now)
    {
        var version = string.IsNullOrWhiteSpace(installedVersion) ? "Версия ещё не определена" : "Версия " + installedVersion;
        if (installing) return new("Подключение", version + "\nПодключаем модуль CELIKOM.", 4, false);
        if (trusted) return new(connected ? "Подключено" : "Готово", version +
            (connected ? "\nСовместимость подтверждена. Подключение активно." : "\nСовместимость подтверждена. Для подключения нажмите «Старт»."), 4, false);
        if (string.IsNullOrWhiteSpace(installedVersion))
            return new("Ожидание", version + "\nОткройте установленную Яндекс Музыку.", 0, false);
        if (fetchFailed || status is null)
            return new("Нет связи", version + "\nНе удалось получить состояние обновления. Повторим автоматически в течение 5 минут.", 0, true);
        if (!installedVersion.StartsWith(status.VendorVersion + ".", StringComparison.Ordinal))
            return new("Ожидание обнаружения", version + "\nЭта сборка пока не проверена. Проверка новых версий запланирована каждые 5 минут. Срок готовности пока неизвестен.", 0, false);
        var age = Math.Max(0, (int)(now - status.UpdatedAt).TotalMinutes);
        if (age >= 15)
            return new("Проверка задерживается", version + $"\nНет свежего статуса {age} мин. Проверим автоматически в течение 5 минут. Срок готовности пока неизвестен.", 0, true);
        var (summary, detail, stage) = status.State switch
        {
            "discovered" => ("Новая версия обнаружена", "Ожидаем автоматическую проверку.", 1),
            "downloading" => ("Загрузка для проверки", "Скачиваем официальную сборку во временную среду проверки.", 1),
            "checking" => ("Проверка совместимости", "Проверяем файлы, модуль и восстановление оригиналов.", 2),
            "publishing" => ("Подготовка обновления", "Проверки пройдены. Публикуем данные совместимости.", 3),
            "ready" => ("Получение обновления", "Проверки пройдены. Ожидаем получения проверенных данных совместимости.", 3),
            _ => ("Автоматическая проверка не пройдена", "Подключение пока недоступно. Срок готовности неизвестен.", 0)
        };
        var retry = status.State == "failed" ?
            (status.RetryAt > now ? $" Следующая попытка примерно через {Math.Max(1, (int)Math.Ceiling((status.RetryAt - now).TotalMinutes))} мин." : " Ожидаем повторную попытку.") : "";
        var reason = status.State == "failed" ? status.ReasonCode switch
        {
            "RUNTIME_CONTRACT_CHANGED" => " Новая сборка отличается от проверенной. Автоматически подтвердить совместимость не удалось.",
            "AUTOMATIC_CHECK_FAILED" => " Не удалось завершить проверки совместимости.",
            _ => " Не удалось получить или проверить новую сборку."
        } : "";
        return new(summary, version + "\n" + detail + reason + retry +
            $"\nСтатус получен {age} мин. назад. Обновляется автоматически.", stage, status.State == "failed");
    }
}
