using System.Text.Json;

namespace Celikom.Companion;

// Display-only, account-scoped memory. Mutation endpoints still perform their
// existing authenticated preflight and server checks. Proposal and upload are
// distinct operations; a proposal is not evidence that an audio file exists.
public sealed class CompactContributionMemory
{
    private (string Origin, string Installation, string Email)? _account;
    private readonly Dictionary<string, (string Status, DateTimeOffset CheckedAt)> _versions =
        new(StringComparer.Ordinal);
    public int Generation { get; private set; }

    public bool BindAccount(bool signedIn, string origin, string installation, string email)
    {
        (string Origin, string Installation, string Email)? next = signedIn
            ? (origin, installation, email.ToLowerInvariant()) : null;
        if (_account == next) return false;
        Reset();
        _account = next;
        return true;
    }

    public void Reset()
    {
        _account = null;
        _versions.Clear();
        ++Generation;
    }

    public bool IsCurrent(int generation) => _account.HasValue && Generation == generation;

    public bool TryGetVersion(string track, out (string Status, DateTimeOffset CheckedAt) value) =>
        _versions.TryGetValue(track, out value);

    public void RememberVersion(string track, string status, DateTimeOffset checkedAt)
    {
        if (!_account.HasValue || !GrantValidator.IsTrackId(track) ||
            !CompactPlaybackPresentation.HasConfirmedPresence(status)) return;
        // Bound display history; all mutations still check live server state.
        if (!_versions.ContainsKey(track) && _versions.Count >= 128)
            _versions.Remove(_versions.MinBy(pair => pair.Value.CheckedAt).Key);
        _versions[track] = (status, checkedAt);
    }

    // Validate the entire v2 contract; unknown is never permission.
    public static string ParseState(JsonElement data)
    {
        if (data.ValueKind != JsonValueKind.Object) return "error";
        string Read(string key) => data.TryGetProperty(key, out var value) &&
            value.ValueKind == JsonValueKind.String ? value.GetString() ?? "" : "";
        var audio = Read("status");
        var request = Read("request_status");
        if (audio is not ("none" or "pending" or "approved") ||
            request is not ("none" or "pending" or "reviewed" or "rejected")) return "error";
        var expected = audio != "none" ? audio : request == "pending" ? "requested" : request;
        if (Read("state") != expected ||
            !data.TryGetProperty("can_suggest", out var suggest) ||
            !data.TryGetProperty("can_upload", out var upload) ||
            suggest.ValueKind != (CanSuggest(expected) ? JsonValueKind.True : JsonValueKind.False) ||
            upload.ValueKind != (CanUpload(expected) ? JsonValueKind.True : JsonValueKind.False))
            return "error";
        return expected;
    }
    public static string ParseSuggestionResult(JsonElement data) =>
        data.ValueKind == JsonValueKind.Object && data.TryGetProperty("track_state", out var state)
            ? ParseState(state) : "error";
    public static bool CanSuggest(string? state) => state == "none";
    public static bool CanUpload(string? state) => state is "none" or "requested" or "reviewed" or "rejected";
    public static string AudioStatus(string? state) => state is "approved" or "pending" ? state :
        CanUpload(state) ? "none" : "error";
    public static string BlockTitle(string state) => state switch
    {
        "approved" => "Версия уже доступна",
        "pending" => "Версия уже на проверке",
        "requested" => "Песня уже предложена",
        "reviewed" => "Предложение рассмотрено",
        "rejected" => "Предложение отклонено",
        _ => "Не удалось проверить статус"
    };
    public static string BlockNote(string state) => state switch
    {
        "approved" or "pending" => "Повторная отправка не требуется.",
        "requested" or "reviewed" or "rejected" =>
            "Повторное предложение недоступно. Можно загрузить свою версию.",
        _ => "Не удалось получить состояние песни. Проверь интернет и повтори."
    };
}
