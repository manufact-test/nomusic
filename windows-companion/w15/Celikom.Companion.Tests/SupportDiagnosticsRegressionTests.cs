using System.Net;
using System.Text;
using System.Text.Json;
using Celikom.Companion;

internal static class SupportDiagnosticsRegressionTests
{
    public static void Run(Action<bool, string> test)
    {
        var root = Path.Combine(Path.GetTempPath(), "celikom-support-" + Guid.NewGuid().ToString("N"));
        Directory.CreateDirectory(root);
        try
        {
            var version = "5.133.2.858726efdc041e764f22fd8895e6e5b1e40b0e1b";
            var stamp = DateTimeOffset.UtcNow.AddDays(-2).ToString("yyyy-MM-ddTHH:mm:ss.fffZ");
            File.WriteAllText(Path.Combine(root, "native-events.log"), stamp + "|LOGIN_TIMEOUT\n");
            var diagnostic = DiagnosticLog.ExportSupportSnapshot(version, "ACTIVE", true, true,
                "0.24.99", true, "123", root, new { celikom = new { state = "Failed", lastError = "DOWNLOAD_FAILED" } });
            var parsed = JsonSerializer.SerializeToElement(diagnostic);
            test(parsed.GetProperty("yandexVersion").GetString() == version &&
                DiagnosticLog.ExportText(version, "ACTIVE", true, true, true, diagnosticDirectory: root).Contains("YandexVersion=" + version),
                "W228 automatic and manual diagnostics preserve the actual signed vendor version");
            test(parsed.GetProperty("history").EnumerateArray().Any(e => e.GetProperty("code").GetString() == "LOGIN_TIMEOUT") &&
                parsed.GetProperty("updates").GetProperty("celikom").GetProperty("state").GetString() == "Failed",
                "W228 older bounded incidents and current update state accompany support");
            test(SupportDiagnosticVersions.Safe("https://example.invalid/?token=SECRET") == "unknown",
                "W228 version accepts a bounded version, never a URL");
            var cache = new SupportRequestCache();
            var track = "123"; var enabled = true; var captures = 0;
            SupportSubmission Capture()
            {
                captures++;
                return CelikomApi.PrepareSongSupport("Проверка", Guid.NewGuid(), track, "audio_issue", true, enabled,
                    diagnostic, "Название песни", "Исполнитель");
            }
            var first = cache.Get("account-a", "Проверка", "song", "audio_issue", Capture);
            track = "456"; enabled = false;
            var retry = cache.Get("account-a", "Проверка", "song", "audio_issue", Capture);
            test(ReferenceEquals(first, retry) && captures == 1 &&
                retry.Payload.GetProperty("report").GetProperty("track").GetProperty("id").GetString() == "123" &&
                retry.Payload.GetProperty("report").GetProperty("track").GetProperty("title").GetString() == "Название песни",
                "W228 track changes and pause/stop after a lost response cannot mutate a retry");
            var changed = cache.Get("account-a", "Исправленный текст", "song", "audio_issue", Capture);
            test(changed.Payload.GetProperty("request_key").GetString() != first.Payload.GetProperty("request_key").GetString(),
                "W228 explicitly edited message starts a new request");
            var other = cache.Get("account-b", "Исправленный текст", "song", "audio_issue", Capture);
            test(!ReferenceEquals(other, changed), "W228 account switch cannot send an old account snapshot");
            cache.Complete(changed);
            test(cache.Matches("account-b", "Исправленный текст", "song", "audio_issue"), "W228 late completion cannot clear a newer request");
            cache.Complete(other);
            test(!cache.Matches("account-b", "Исправленный текст", "song", "audio_issue"), "W228 accepted request releases its snapshot");

            var noisy = new { platform = "windows", schemaVersion = 2, events = Enumerable.Range(0, 64).Select(i =>
                new { ageSeconds = i, code = "STABLE_UPDATE_DOWNLOADED_WAITING_FOR_SAFE_POINT", trackId = "123456789012345678" }),
                history = Enumerable.Range(0, 12).Select(i => new { ageSeconds = 1000 + i, code = "LOGIN_TIMEOUT" }) };
            var longText = new string('я', 2000);
            var big = CelikomApi.PrepareSupport(longText, Guid.NewGuid(), noisy);
            var song = CelikomApi.PrepareSongSupport(longText, Guid.NewGuid(), "123", "audio_issue", true, true, noisy,
                new string('я', 512), new string('я', 512), new string('я', 512));
            foreach (var request in new[] { big, song })
                test(JsonSerializer.SerializeToUtf8Bytes(request.Payload).Length <= 15872 &&
                    request.Payload.GetProperty("message").GetString() == longText,
                    "W228 maximal Cyrillic message and diagnostic data respect the server byte limit without losing the message");
            var store = new SessionStore(Path.Combine(root, "session"));
            store.Save(new SecretRecord(Guid.NewGuid().ToString("D"), CelikomApi.ProductionOrigin, "fixture@example.invalid",
                new string('a',64), new string('b',64), new string('c',64)));
            var handler = new SupportHandler(); using var api = new CelikomApi(store, handler);
            api.SendSupportSubmissionAsync(first).GetAwaiter().GetResult();
            api.SendSupportSubmissionAsync(retry).GetAwaiter().GetResult();
            api.SendSupportSubmissionAsync(big).GetAwaiter().GetResult();
            test(handler.Bodies[0] == handler.Bodies[1] && handler.Bodies.All(s => !s.Contains("access_token") && !s.Contains("refresh_token") && !s.Contains("fixture@example.invalid")),
                "W228 actual HTTP transport repeats identical song JSON and never puts account credentials in either report");
        }
        finally { Directory.Delete(root, true); }
    }
    private sealed class SupportHandler : HttpMessageHandler
    {
        public List<string> Bodies { get; } = [];
        protected override async Task<HttpResponseMessage> SendAsync(HttpRequestMessage request, CancellationToken ct)
        {
            if (request.RequestUri?.Scheme != "https" || request.Headers.Authorization?.Scheme != "Bearer")
                throw new Exception("W228_SUPPORT_TRANSPORT_NOT_AUTHENTICATED_HTTPS");
            var text = await request.Content!.ReadAsStringAsync(ct);
            if (Encoding.UTF8.GetByteCount(text) > 16000) throw new Exception("W228_SUPPORT_TOO_LARGE");
            Bodies.Add(text);
            return new(HttpStatusCode.OK) { Content = new StringContent("{\"ticket_id\":123}", Encoding.UTF8, "application/json") };
        }
    }
}
