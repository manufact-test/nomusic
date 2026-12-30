using System.Net;
using System.Security.Cryptography;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Text.Json;
using System.Text;

namespace Celikom.Companion;

public sealed class ApiFailure(int code, string category) : Exception(category)
{
    public int HttpStatus { get; } = code;
    public string Category { get; } = category;
}

/// <summary>Own CELIKOM login/refresh; never reads Yandex or browser sessions.</summary>
public sealed class CelikomApi : IDisposable
{
    private readonly HttpClient _http;
    private readonly HttpMessageHandler? _contributionHandler;
    private readonly SessionStore _store;
    private readonly SemaphoreSlim _refreshLock = new(1, 1);
    // Prevent an in-flight auth refresh (or login) from resurrecting a user
    // session after Logout, or overwriting a newer login in another window.
    private readonly object _sessionCommitLock = new();
    private SecretRecord _current;
    private const int MaxJsonBytes = 48 * 1024;
    public const string ProductionOrigin = "https://api.celikom.com";
    private const string LegacyProductionOrigin = "https://darkred-camel-588676.hostingersite.com";

    // Only the exact former first-party origin may carry its existing session
    // to the new first-party endpoint. Never migrate an arbitrary custom URL.
    public static SecretRecord MigrateProductionOrigin(SecretRecord session) =>
        string.Equals(session.Origin, LegacyProductionOrigin, StringComparison.Ordinal)
            ? session with { Origin = ProductionOrigin }
            : session;

    // This returns only an allowlisted class. Never write the supplied origin
    // or a URL to diagnostics.
    public static string GetLoginTargetClass(string origin)
    {
        try
        {
            var normalized = GrantValidator.NormalizeOrigin(origin).GetLeftPart(UriPartial.Authority);
            if (string.Equals(normalized, ProductionOrigin, StringComparison.Ordinal)) return "FLOKI";
            if (string.Equals(normalized, LegacyProductionOrigin, StringComparison.Ordinal)) return "LEGACY";
            return "CUSTOM";
        }
        catch { return "INVALID"; }
    }

    private static void RecordLoginApiFailure(ApiFailure failure)
    {
        if (failure.HttpStatus is >= 100 and <= 599)
            DiagnosticLog.Record($"LOGIN_HTTP_{failure.HttpStatus}");
        DiagnosticLog.Record(failure.Category switch
        {
            "INVALID_CREDENTIALS" => "LOGIN_ERROR_INVALID_CREDENTIALS",
            "INVALID_SESSION" => "LOGIN_ERROR_INVALID_SESSION",
            "ACCESS_DENIED" => "LOGIN_ERROR_ACCESS_DENIED",
            "RATE_LIMITED" => "LOGIN_ERROR_RATE_LIMITED",
            "EMAIL_VERIFICATION_REQUIRED" => "LOGIN_ERROR_EMAIL_UNVERIFIED",
            "INVALID_API_JSON" => "LOGIN_INVALID_JSON",
            "RESPONSE_TOO_LARGE" => "LOGIN_RESPONSE_TOO_LARGE",
            "REDIRECT_FORBIDDEN" => "LOGIN_REDIRECT_BLOCKED",
            _ => "LOGIN_API_FAILURE"
        });
    }

    public CelikomApi(SessionStore store, HttpMessageHandler? handler = null)
    {
        _store = store;
        var saved = store.LoadOrCreate();
        _current = MigrateProductionOrigin(saved);
        if (_current != saved) store.Save(_current);
        _http = handler is null
            ? new HttpClient(new HttpClientHandler { AllowAutoRedirect = false, UseCookies = false })
            : new HttpClient(handler);
        _http.Timeout = TimeSpan.FromSeconds(9);
        _http.DefaultRequestHeaders.UserAgent.ParseAdd("CELIKOM-WindowsCompanion/0.15");
        // Reuse the injected transport in contract tests; production keeps the
        // original fresh-per-upload client to avoid stale connections after VPN changes.
        _contributionHandler = handler;
    }

    public SecretRecord Settings => Volatile.Read(ref _current);
    public bool IsLoggedIn =>
        SessionStore.IsHexToken(Settings.AccessToken) && SessionStore.IsHexToken(Settings.RefreshToken);
    public string Origin => Settings.Origin;
    public string Email => Settings.Email;

    // Keep in sync with extension/src/auth/diagnostic-access.ts.
    // The local UI is not an authority: verify active user ID/status/email
    // against the signed-in CELIKOM backend on every diagnostic export.
    private static readonly HashSet<string> DiagnosticIdentityHashes =
        new(StringComparer.Ordinal)
        {
            "18e9af33bc55e691582e0495d6f9024611649a3342742ec7569cd565e28af572",
            "50bc7e488885f21b0af751f8e2ed3bc622d3bc097c6541817c9ef742cdf7777e"
        };

    public async Task<bool> CanExportDiagnosticsAsync(CancellationToken ct = default)
    {
        var session = Settings;
        if (!IsLoggedIn || string.IsNullOrWhiteSpace(session.Origin)) return false;
        JsonElement data;
        var endpoint = new Uri(session.Origin + "/api/v1/auth/me");
        try
        {
            data = await RequestAsync(endpoint, HttpMethod.Get, null, session.AccessToken, ct);
        }
        catch (ApiFailure ex) when (ex.HttpStatus == 401)
        {
            if (!await RefreshOnceAsync(session.AccessToken, ct)) return false;
            var latest = Settings;
            if (!IsLoggedIn || latest.InstallationId != session.InstallationId ||
                latest.Origin != session.Origin || latest.Email != session.Email) return false;
            data = await RequestAsync(endpoint, HttpMethod.Get, null, latest.AccessToken, ct);
        }
        if (!IsLoggedIn || Settings.Email != session.Email ||
            Settings.InstallationId != session.InstallationId ||
            Settings.Origin != session.Origin) return false;
        if (data.ValueKind != JsonValueKind.Object ||
            !data.TryGetProperty("user", out var user) ||
            user.ValueKind != JsonValueKind.Object ||
            !user.TryGetProperty("id", out var id) ||
            !id.TryGetInt64(out var userId) || userId < 1 ||
            !user.TryGetProperty("status", out var status) ||
            status.GetString() != "active" ||
            !user.TryGetProperty("email", out var emailValue) ||
            emailValue.ValueKind != JsonValueKind.String) return false;
        var email = emailValue.GetString()?.Trim().ToLowerInvariant() ?? "";
        if (!string.Equals(email, session.Email.Trim(), StringComparison.OrdinalIgnoreCase)) return false;
        var digest = Convert.ToHexString(
            SHA256.HashData(Encoding.UTF8.GetBytes(email))).ToLowerInvariant();
        return DiagnosticIdentityHashes.Contains(digest);
    }

    public async Task LoginAsync(string origin, string email, string password, CancellationToken ct = default)
    {
        var targetClass = GetLoginTargetClass(origin);
        DiagnosticLog.Record("LOGIN_TARGET_" + targetClass);
        var normalized = GrantValidator.NormalizeOrigin(origin).GetLeftPart(UriPartial.Authority);
        if (string.IsNullOrWhiteSpace(email) || password.Length == 0 || password.Length > 512)
        {
            DiagnosticLog.Record("LOGIN_ERROR_INVALID_CREDENTIALS");
            throw new ApiFailure(400, "INVALID_CREDENTIALS");
        }
        var previous = Settings;
        JsonElement response;
        try
        {
            response = await RequestAsync(
                new Uri(normalized + "/api/v1/auth/login"), HttpMethod.Post,
                new { email = email.Trim(), password, installation_id = previous.InstallationId }, null, ct);
        }
        catch (ApiFailure ex)
        {
            RecordLoginApiFailure(ex);
            throw;
        }
        catch (OperationCanceledException) when (!ct.IsCancellationRequested)
        {
            DiagnosticLog.Record("LOGIN_TIMEOUT");
            throw;
        }
        catch (OperationCanceledException)
        {
            DiagnosticLog.Record("LOGIN_CANCELLED");
            throw;
        }
        catch (HttpRequestException)
        {
            DiagnosticLog.Record("LOGIN_TRANSPORT_FAILURE");
            throw;
        }
        catch
        {
            // Deliberately omit exception messages and request/response data.
            DiagnosticLog.Record("LOGIN_UNEXPECTED_FAILURE");
            throw;
        }

        var tokens = ReadTokens(response);
        if (tokens is null)
        {
            DiagnosticLog.Record("LOGIN_ERROR_EMAIL_UNVERIFIED");
            throw new ApiFailure(403, "EMAIL_VERIFICATION_REQUIRED");
        }
        var next = previous with
        {
            Origin = normalized,
            Email = tokens.Value.email,
            AccessToken = tokens.Value.access,
            RefreshToken = tokens.Value.refresh,
            // A prior SDK pairing must not gain access to a newly signed-in account.
            BridgeToken = Convert.ToHexString(RandomNumberGenerator.GetBytes(32)).ToLowerInvariant()
        };
        lock (_sessionCommitLock)
        {
            if (!ReferenceEquals(Settings, previous))
            {
                DiagnosticLog.Record("LOGIN_ERROR_INVALID_SESSION");
                throw new ApiFailure(401, "INVALID_SESSION");
            }
            _store.Save(next);
            Volatile.Write(ref _current, next);
        }
        DiagnosticLog.Record("LOGIN_RESPONSE_ACCEPTED");
    }

    public async Task LogoutAsync(CancellationToken ct = default)
    {
        SecretRecord previous;
        lock (_sessionCommitLock)
        {
            previous = Settings;
            var cleaned = previous with
            {
                Email = "", AccessToken = "", RefreshToken = "",
                BridgeToken = Convert.ToHexString(RandomNumberGenerator.GetBytes(32)).ToLowerInvariant()
            };
            // Local logout takes priority over all pending GET and refresh tasks.
            Volatile.Write(ref _current, cleaned);
            _store.Save(cleaned);
        }
        if (!SessionStore.IsHexToken(previous.RefreshToken) || previous.Origin.Length == 0) return;
        try
        {
            await RequestAsync(
                new Uri(previous.Origin + "/api/v1/auth/logout"), HttpMethod.Post,
                new { refresh_token = previous.RefreshToken, installation_id = previous.InstallationId }, null, ct);
        }
        catch { /* Local logout must work offline. Never retry an old refresh. */ }
    }

    public async Task<SourceGrant?> ResolveAsync(string id, CancellationToken ct)
    {
        if (!GrantValidator.IsTrackId(id)) return null;
        var session = Settings;
        if (!SessionStore.IsHexToken(session.AccessToken) ||
            !SessionStore.IsHexToken(session.RefreshToken))
        {
            DiagnosticLog.Record("RESOLVE_LOCAL_SESSION_MISSING", id);
            return null;
        }

        Uri origin;
        try { origin = GrantValidator.NormalizeOrigin(session.Origin); }
        catch
        {
            DiagnosticLog.Record("RESOLVE_LOCAL_ORIGIN_INVALID", id);
            return null;
        }
        var target = new Uri(origin,
            "/api/v1/resolve?service=yandex&track_id=" + Uri.EscapeDataString(id) + "&audio_formats=mp3,m4a&audio_profile=windows_gain_v1");
        JsonElement result;
        try
        {
            result = await RequestAsync(target, HttpMethod.Get, null, session.AccessToken, ct);
        }
        catch (ApiFailure ex) when (ex.HttpStatus == 401)
        {
            bool refreshed;
            try { refreshed = await RefreshOnceAsync(session.AccessToken, ct); }
            catch (OperationCanceledException) when (ct.IsCancellationRequested) { throw; }
            catch
            {
                DiagnosticLog.Record("RESOLVE_SESSION_REFRESH_FAILED", id);
                return null;
            }
            if (!refreshed)
            {
                DiagnosticLog.Record("RESOLVE_SESSION_REFRESH_FAILED", id);
                return null;
            }
            var newer = Settings;
            if (!IsLoggedIn || newer.InstallationId != session.InstallationId ||
                newer.Origin != session.Origin || newer.Email != session.Email)
            {
                DiagnosticLog.Record("RESOLVE_SESSION_CHANGED", id);
                return null;
            }
            session = newer;
            result = await RequestAsync(target, HttpMethod.Get, null, session.AccessToken, ct);
        }

        // A logout or a new login during the request invalidates this result,
        // even when the new account happens to use the same API origin.
        if (!ReferenceEquals(Settings, session) || !IsLoggedIn)
        {
            DiagnosticLog.Record("RESOLVE_SESSION_CHANGED", id);
            return null;
        }
        if (result.ValueKind != JsonValueKind.Object ||
            !result.TryGetProperty("found", out var found) ||
            found.ValueKind != JsonValueKind.True)
        {
            DiagnosticLog.Record("RESOLVE_SERVER_NO_GRANT", id);
            return null;
        }
        var grant = GrantValidator.FromResolve(result, id, origin, DateTimeOffset.UtcNow);
        if (grant is null)
        {
            DiagnosticLog.Record("RESOLVE_GRANT_REJECTED", id);
            return null;
        }
        DiagnosticLog.Record("RESOLVE_GRANT_VALID", id);
        return grant;
    }

    private async Task<bool> RefreshOnceAsync(string failedAccess, CancellationToken ct)
    {
        await _refreshLock.WaitAsync(ct);
        try
        {
            var session = Settings;
            if (!SessionStore.IsHexToken(session.RefreshToken)) return false;
            if (session.AccessToken != failedAccess) return true; // another request rotated it
            JsonElement response;
            try
            {
                response = await RequestAsync(
                    new Uri(session.Origin + "/api/v1/auth/refresh"), HttpMethod.Post,
                    new { refresh_token = session.RefreshToken, installation_id = session.InstallationId }, null, ct);
            }
            catch (ApiFailure ex) when (ex.HttpStatus is 401 or 403)
            {
                return false;
            }
            var tokens = ReadTokens(response);
            if (tokens is null) return false;
            var updated = session with
            {
                Email = tokens.Value.email,
                AccessToken = tokens.Value.access,
                RefreshToken = tokens.Value.refresh
            };
            // A refresh response arriving after Logout or a newer Login MUST
            // NOT restore the old account. Mirror the extension session-version
            // guard, with an atomic comparison across all local token commits.
            lock (_sessionCommitLock)
            {
                if (!ReferenceEquals(Settings, session)) return false;
                _store.Save(updated);
                Volatile.Write(ref _current, updated);
            }
            return true;
        }
        finally { _refreshLock.Release(); }
    }

    private static (string email, string access, string refresh)? ReadTokens(JsonElement response)
    {
        if (response.ValueKind != JsonValueKind.Object ||
            !response.TryGetProperty("access_token", out var a) ||
            !response.TryGetProperty("refresh_token", out var r) ||
            !response.TryGetProperty("user", out var u) ||
            u.ValueKind != JsonValueKind.Object ||
            !u.TryGetProperty("email", out var e) ||
            a.ValueKind != JsonValueKind.String || r.ValueKind != JsonValueKind.String ||
            e.ValueKind != JsonValueKind.String) return null;
        var access = a.GetString() ?? "";
        var refresh = r.GetString() ?? "";
        var email = e.GetString() ?? "";
        return SessionStore.IsHexToken(access) && SessionStore.IsHexToken(refresh) &&
               email.Length is > 3 and < 255 ? (email, access, refresh) : null;
    }

    private async Task<JsonElement> RequestAsync(Uri endpoint, HttpMethod method,
        object? body, string? access, CancellationToken ct)
    {
        using var request = new HttpRequestMessage(method, endpoint);
        if (access is { Length: 64 }) request.Headers.Authorization =
            new AuthenticationHeaderValue("Bearer", access);
        if (method == HttpMethod.Get &&
            endpoint.AbsolutePath == "/api/v1/entitlement")
        {
            // The extension drops old GET transports after VPN changes.
            // A fresh entitlement connection avoids keeping a broken TCP
            // route alive across poll cycles; NEVER affects audio Range URLs.
            request.Headers.ConnectionClose = true;
            request.Headers.CacheControl = new CacheControlHeaderValue
                { NoCache = true, NoStore = true };
        }
        if (body != null) request.Content = JsonContent.Create(body);
        using var response = await _http.SendAsync(request, HttpCompletionOption.ResponseHeadersRead, ct);
        if ((int)response.StatusCode is >= 300 and < 400)
            throw new ApiFailure((int)response.StatusCode, "REDIRECT_FORBIDDEN");
        if (response.Content.Headers.ContentLength is > MaxJsonBytes)
            throw new ApiFailure(0, "RESPONSE_TOO_LARGE");
        using var stream = await response.Content.ReadAsStreamAsync(ct);
        using var memory = new MemoryStream();
        var buffer = new byte[4096];
        while (true)
        {
            var count = await stream.ReadAsync(buffer.AsMemory(), ct);
            if (count == 0) break;
            if (memory.Length + count > MaxJsonBytes)
                throw new ApiFailure(0, "RESPONSE_TOO_LARGE");
            memory.Write(buffer, 0, count);
        }
        JsonElement element;
        try
        {
            using var doc = JsonDocument.Parse(memory.ToArray());
            element = doc.RootElement.Clone();
        }
        catch (JsonException) { throw new ApiFailure(0, "INVALID_API_JSON"); }
        if (!response.IsSuccessStatusCode)
        {
            string category = "API_ERROR";
            if (element.ValueKind == JsonValueKind.Object &&
                element.TryGetProperty("error", out var err) &&
                err.ValueKind == JsonValueKind.String)
                category = (err.GetString() ?? "API_ERROR") switch
                {
                    "invalid_credentials" => "INVALID_CREDENTIALS",
                    "invalid_session" => "INVALID_SESSION",
                    "access_denied" => "ACCESS_DENIED",
                    "rate_limited" => "RATE_LIMITED",
                    "email_unverified" => "EMAIL_VERIFICATION_REQUIRED",
                    _ => "API_ERROR"
                };
            throw new ApiFailure((int)response.StatusCode, category);
        }
        return element;
    }

    // The popup uses the SAME CELIKOM endpoints as the browser extension.
    // UI previews never authorize playback; ResolveAsync is still the authority.
    private async Task<JsonElement> SignedRequestAsync(string route, HttpMethod method,
        object? body = null, CancellationToken ct = default)
    {
        var session = Settings;
        if (!IsLoggedIn) throw new ApiFailure(401, "INVALID_SESSION");
        var target = new Uri(session.Origin + "/api/v1/" + route);
        try { return await RequestAsync(target, method, body, session.AccessToken, ct); }
        catch (ApiFailure ex) when (ex.HttpStatus == 401)
        {
            if (!await RefreshOnceAsync(session.AccessToken, ct))
                throw new ApiFailure(401, "INVALID_SESSION");
            var current = Settings;
            if (!IsLoggedIn || current.Origin != session.Origin ||
                current.InstallationId != session.InstallationId ||
                current.Email != session.Email)
                throw new ApiFailure(401, "INVALID_SESSION");
            // Repeat only idempotent reads; never replay promo/support writes.
            // POST auth/activate is idempotent in MySQL. A 401 means the
            // expired access token could not start the trial; after rotating
            // the refresh token it is safe to retry this specific operation.
            // NEVER blindly replay promo, upload or support writes.
            if (method != HttpMethod.Get && !(route == "auth/activate" && method == HttpMethod.Post))
                throw new ApiFailure(401, "INVALID_SESSION");
            return await RequestAsync(target, method, body, current.AccessToken, ct);
        }
    }

    // Mirrors extension benefits-popup.ts: no referral code is created just
    // by opening the account. Only an explicit button performs the POST.
    public Task<JsonElement> ReportUpdateAsync(UpdateDeliveryJournal.Entry entry, CancellationToken ct = default) =>
        SignedRequestAsync("update-delivery", HttpMethod.Post, new {
            kind = entry.Kind, identity = entry.Identity, target = entry.Target, current = entry.Current,
            attempt_id = entry.AttemptId.ToString("D"), attempts = entry.Attempts, failures = entry.Failures,
            stage = entry.Stage, reason = entry.Reason, last_failure = entry.LastFailure,
            revision = entry.Revision, started_at = entry.StartedAt, updated_at = entry.UpdatedAt,
            retry_at = entry.RetryAt == DateTimeOffset.MinValue ? (DateTimeOffset?)null : entry.RetryAt
        }, ct);

    public Task<JsonElement> GetReferralsAsync(CancellationToken ct = default) =>
        SignedRequestAsync("referrals", HttpMethod.Get, ct: ct);

    public Task<JsonElement> GetRewardsAsync(CancellationToken ct = default) =>
        SignedRequestAsync("rewards", HttpMethod.Get, ct: ct);

    public Task<JsonElement> CreateReferralCodeAsync(CancellationToken ct = default) =>
        SignedRequestAsync("referrals/code", HttpMethod.Post, new { }, ct);


    public Task<JsonElement> GetEntitlementAsync(CancellationToken ct = default) =>
        SignedRequestAsync("entitlement", HttpMethod.Get, ct: ct);

    // Same explicit first-Start transaction as the browser extension.
    // Merely logging in, installing, showing the account or checking the
    // entitlement preview must NEVER start a trial.
    public async Task<JsonElement> ActivatePlaybackAsync(CancellationToken ct = default)
    {
        var response = await SignedRequestAsync("auth/activate", HttpMethod.Post, new { }, ct);
        if (response.ValueKind != JsonValueKind.Object ||
            !response.TryGetProperty("entitlement", out var entitlement) ||
            entitlement.ValueKind != JsonValueKind.Object)
            throw new ApiFailure(502, "ENTITLEMENT_REQUIRED");
        return entitlement.Clone();
    }

    public Task<JsonElement> RedeemPromoAsync(string rawCode, CancellationToken ct = default)
    {
        var code = rawCode.Trim();
        if (code.Length is < 8 or > 64 ||
            !System.Text.RegularExpressions.Regex.IsMatch(code, "^[A-Za-z0-9_-]+$"))
            throw new ApiFailure(400, "INVALID_PROMO");
        return SignedRequestAsync("promos/redeem", HttpMethod.Post, new { code }, ct);
    }

    public Task<JsonElement> SendSupportAsync(string message, Guid requestKey,
        CancellationToken ct = default, object? diagnostics = null) =>
        SendSupportSubmissionAsync(PrepareSupport(message, requestKey, diagnostics), ct);

    public static SupportSubmission PrepareSupport(string message, Guid requestKey, object? diagnostics)
    {
        if (message.Trim().Length is < 3 or > 2000) throw new ApiFailure(400, "INVALID_REQUEST");
        return new(new { message = message.Trim(), request_key = requestKey.ToString("D"),
            kind = "general", diagnostics,
            client = new { platform = "windows", version = AppUpdateManager.RunningVersion.ToString(3) } });
    }

    public Task<JsonElement> SendSongSupportAsync(string message, Guid requestKey,
        string trackId, string category, bool bridgeStarted, bool enabled,
        CancellationToken ct = default, object? windowsDiagnostics = null,
        string title = "", string artist = "", string album = "") =>
        SendSupportSubmissionAsync(PrepareSongSupport(message, requestKey, trackId, category,
            bridgeStarted, enabled, windowsDiagnostics, title, artist, album), ct);

    public static SupportSubmission PrepareSongSupport(string message, Guid requestKey,
        string trackId, string category, bool bridgeStarted, bool enabled, object? windowsDiagnostics,
        string title = "", string artist = "", string album = "")
    {
        if (!GrantValidator.IsTrackId(trackId) ||
            category is not ("not_replacing" or "wrong_version" or "audio_issue" or "other") ||
            message.Trim().Length > 2000) throw new ApiFailure(400, "INVALID_REQUEST");
        var client = new { platform = "windows", version = AppUpdateManager.RunningVersion.ToString(3) };
        return new(new { message = message.Trim(), request_key = requestKey.ToString("D"), kind = "song", client,
            report = new { category, version = client.version,
                track = new { id = trackId, title = SupportSubmission.TrackText(title),
                    artist = SupportSubmission.TrackText(artist), album = SupportSubmission.TrackText(album) },
                diagnostics = new { enabled, bridgeReady = bridgeStarted, windows = windowsDiagnostics } } });
    }

    public Task<JsonElement> SendSupportSubmissionAsync(SupportSubmission request, CancellationToken ct = default) =>
        SignedRequestAsync("support", HttpMethod.Post, request.Payload, ct);

    public async Task<JsonElement> RegisterAsync(string origin, string email, string password,
        CancellationToken ct = default)
    {
        var normalized = GrantValidator.NormalizeOrigin(origin).GetLeftPart(UriPartial.Authority);
        return await RequestAsync(new Uri(normalized + "/api/v1/auth/register"),
            HttpMethod.Post, new { email = email.Trim(), password,
                installation_id = Settings.InstallationId }, null, ct);
    }

    public async Task VerifyEmailAsync(string origin, string email, string code,
        CancellationToken ct = default)
    {
        if (!System.Text.RegularExpressions.Regex.IsMatch(code.Trim(), "^[0-9]{6}$"))
            throw new ApiFailure(400, "INVALID_CODE");
        var normalized = GrantValidator.NormalizeOrigin(origin).GetLeftPart(UriPartial.Authority);
        var previous = Settings;
        var result = await RequestAsync(new Uri(normalized + "/api/v1/auth/verify-email"),
            HttpMethod.Post,
            new { email = email.Trim(), code = code.Trim(),
                installation_id = previous.InstallationId }, null, ct);
        var tokens = ReadTokens(result);
        if (tokens is null) throw new ApiFailure(403, "EMAIL_VERIFICATION_REQUIRED");
        var next = previous with
        {
            Origin = normalized, Email = tokens.Value.email,
            AccessToken = tokens.Value.access, RefreshToken = tokens.Value.refresh,
            BridgeToken = Convert.ToHexString(RandomNumberGenerator.GetBytes(32)).ToLowerInvariant()
        };
        _store.Save(next);
        Volatile.Write(ref _current, next);
    }

    public async Task RequestPasswordResetAsync(string email, CancellationToken ct = default)
    {
        await RequestAsync(new Uri(GrantValidator.NormalizeOrigin(
            Settings.Origin.Length > 0 ? Settings.Origin :
                ProductionOrigin) + "api/v1/auth/request-reset"),
            HttpMethod.Post, new { email = email.Trim() }, null, ct);
    }

    public async Task ResetPasswordAsync(string email, string code, string newPassword,
        CancellationToken ct = default)
    {
        await RequestAsync(new Uri(GrantValidator.NormalizeOrigin(
            Settings.Origin.Length > 0 ? Settings.Origin :
                ProductionOrigin) + "api/v1/auth/reset-password"),
            HttpMethod.Post,
            new { email = email.Trim(), code = code.Trim(), new_password = newPassword }, null, ct);
    }

    public Task<JsonElement> GetConfigAsync(CancellationToken ct = default)
    {
        var origin = Settings.Origin.Length != 0 ? Settings.Origin :
            ProductionOrigin;
        return RequestAsync(new Uri(origin + "/api/v1/config"),
            HttpMethod.Get, null, null, ct);
    }

    public Task<JsonElement> GetTrackVersionStatusAsync(string id, CancellationToken ct = default)
    {
        if (!GrantValidator.IsTrackId(id)) throw new ApiFailure(400, "INVALID_TRACK");
        return SignedRequestAsync("tracks/version-status?service=yandex&track_id=" + id,
            HttpMethod.Get, ct: ct);
    }

    // The real server requires multipart/form-data. A POST must NOT be retried
    // automatically on 401/timeouts: its result could already have committed.
    private async Task<JsonElement> SendContributionAsync(string route, string trackId,
        Dictionary<string,string> fields, string? audioFile, CancellationToken ct,
        IProgress<int>? progress = null)
    {
        if (!GrantValidator.IsTrackId(trackId) || !IsLoggedIn)
            throw new ApiFailure(401, "INVALID_SESSION");
        var auth = Settings;
        using var http = _contributionHandler is null
            ? new HttpClient(new HttpClientHandler
                { AllowAutoRedirect = false, UseCookies = false })
                { Timeout = TimeSpan.FromMinutes(2) }
            : new HttpClient(_contributionHandler, disposeHandler: false)
                { Timeout = TimeSpan.FromMinutes(2) };
        http.DefaultRequestHeaders.UserAgent.ParseAdd("CELIKOM-WindowsCompanion/0.15");
        using var form = new MultipartFormDataContent();
        form.Add(new StringContent("yandex"), "service");
        form.Add(new StringContent(trackId), "track_id");
        foreach (var (key,value) in fields) form.Add(new StringContent(value), key);
        if (audioFile is not null)
        {
            var info = new FileInfo(audioFile);
            if (!info.Exists || info.Length is < 1024 or > 31_457_280 ||
                !(info.Extension.Equals(".mp3", StringComparison.OrdinalIgnoreCase) ||
                  info.Extension.Equals(".m4a", StringComparison.OrdinalIgnoreCase)))
                throw new ApiFailure(413, "INVALID_FILE");
            var input = new FileStream(audioFile, FileMode.Open, FileAccess.Read,
                FileShare.Read, 81920, FileOptions.Asynchronous);
            var file = new StreamContent(progress is null ? input :
                new ProgressReadStream(input, progress));
            file.Headers.ContentType = new MediaTypeHeaderValue(
                info.Extension.Equals(".m4a", StringComparison.OrdinalIgnoreCase) ?
                    "audio/mp4" : "audio/mpeg");
            form.Add(file, "file", info.Name);
        }
        using var request = new HttpRequestMessage(HttpMethod.Post,
            auth.Origin + "/api/v1/" + route);
        request.Headers.Authorization = new AuthenticationHeaderValue("Bearer", auth.AccessToken);
        request.Content = form;
        using var response = await http.SendAsync(request,
            HttpCompletionOption.ResponseHeadersRead, ct);
        if (Settings.AccessToken != auth.AccessToken || Settings.Origin != auth.Origin)
            throw new ApiFailure(401, "INVALID_SESSION");
        if ((int)response.StatusCode is >= 300 and < 400)
            throw new ApiFailure((int)response.StatusCode, "REDIRECT_FORBIDDEN");
        if (response.Content.Headers.ContentLength > 48_000)
            throw new ApiFailure(0, "RESPONSE_TOO_LARGE");
        var bytes = await response.Content.ReadAsByteArrayAsync(ct);
        if (bytes.Length > 48_000) throw new ApiFailure(0, "RESPONSE_TOO_LARGE");
        JsonElement result;
        try
        {
            using var document = JsonDocument.Parse(bytes);
            result = document.RootElement.Clone();
        }
        catch (JsonException) { throw new ApiFailure(0, "INVALID_API_JSON"); }
        if (!response.IsSuccessStatusCode)
        {
            var error = result.ValueKind == JsonValueKind.Object &&
                result.TryGetProperty("error", out var e) && e.ValueKind == JsonValueKind.String
                ? e.GetString() ?? "CONTRIBUTION_FAILED" : "CONTRIBUTION_FAILED";
            throw new ApiFailure((int)response.StatusCode, error);
        }
        if (audioFile is not null && response.StatusCode != HttpStatusCode.Accepted)
            throw new ApiFailure(502, "UPLOAD_NOT_CONFIRMED");
        return result;
    }

    public Task<JsonElement> SuggestTrackAsync(string id, string title = "",
        string artist = "", CancellationToken ct = default) =>
        SendContributionAsync("track-requests", id, new Dictionary<string,string>
        {
            ["title"] = SafeMetadata(title),
            ["artist"] = SafeMetadata(artist)
        }, null, ct);

    private static string SafeMetadata(string value) =>
        value is { Length: <= 240 } && !value.Any(char.IsControl) ? value.Trim() : "";

    public async Task<JsonElement> UploadTrackAsync(string id, string audioFile, long durationMs,
        string title, string artist, Guid requestKey, IProgress<int>? progress,
        CancellationToken ct = default)
    {
        if (durationMs is < 1000 or > 86_400_000)
            throw new ApiFailure(400, "INVALID_DURATION");
        var fields = new Dictionary<string,string>
        {
            ["declaration"] = "1",
            ["request_id"] = requestKey.ToString("D"),
            ["duration_ms"] = durationMs.ToString(System.Globalization.CultureInfo.InvariantCulture),
            ["title"] = SafeMetadata(title),
            ["artist"] = SafeMetadata(artist),
            ["album"] = ""
        };
        // Local preflight only inspects the selected file. Send its original bytes
        // unchanged; the shared server performs authoritative MP3 cleanup.
        var result = await SendContributionAsync("uploads", id, fields, audioFile, ct, progress);
        if (result.ValueKind != JsonValueKind.Object ||
            !result.TryGetProperty("status", out var status) ||
            status.ValueKind != JsonValueKind.String || status.GetString() != "pending" ||
            !result.TryGetProperty("replacement_id", out var replacementId) ||
            !replacementId.TryGetInt64(out var idValue) || idValue < 1)
            throw new ApiFailure(502, "UPLOAD_NOT_CONFIRMED");
        return result;
    }

    public void Dispose() { _http.Dispose(); _refreshLock.Dispose(); }
}
