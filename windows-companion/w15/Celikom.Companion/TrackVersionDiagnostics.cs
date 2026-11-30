namespace Celikom.Companion;

/// <summary>
/// Privacy-safe, bounded evidence for whether an active/pending replacement is
/// present in the authenticated server catalog. This does NOT prove that the
/// native Yandex decoder played a replacement, or that a catalog row never existed.
/// </summary>
public static class TrackVersionDiagnostics
{
    private static readonly object Gate = new();
    private static readonly Dictionary<string, (string Code, DateTimeOffset At)> Last =
        new(StringComparer.Ordinal);
    private static readonly TimeSpan RepeatInterval = TimeSpan.FromMinutes(10);
    private static readonly Dictionary<string, DateTimeOffset> OriginalWithActive =
        new(StringComparer.Ordinal);

    public static string Classify(string? state) => state switch
    {
        "approved" => "TRACK_VERSION_ACTIVE",
        "pending" => "TRACK_VERSION_PENDING",
        "requested" => "TRACK_VERSION_REQUESTED",
        "reviewed" => "TRACK_VERSION_REVIEWED",
        "none" => "TRACK_VERSION_NO_ACTIVE",
        _ => "TRACK_VERSION_UNKNOWN"
    };

    // Called after an authenticated, strictly parsed version-status response.
    // Throttle duplicates: a 15-second UI poll must not drown out incidents.
    // A verified ORIGINAL playback state alongside an active catalog version
    // needs later investigation. It is not automatically a playback defect:
    // signed file validation or per-request entitlement could differ.
    public static bool RecordActiveOriginal(string trackId, DateTimeOffset? asOf = null)
    {
        if (!GrantValidator.IsTrackId(trackId)) return false;
        var now = asOf ?? DateTimeOffset.UtcNow;
        lock (Gate)
        {
            if (OriginalWithActive.TryGetValue(trackId, out var previous) &&
                now >= previous && now - previous < RepeatInterval)
                return false;
            if (!OriginalWithActive.ContainsKey(trackId) &&
                OriginalWithActive.Count >= 128)
                OriginalWithActive.Remove(OriginalWithActive.MinBy(item => item.Value).Key);
            OriginalWithActive[trackId] = now;
        }
        DiagnosticLog.Record("TRACK_VERSION_ACTIVE_ORIGINAL", trackId);
        return true;
    }

    public static bool Record(string trackId, string? state,
        DateTimeOffset? asOf = null)
    {
        if (!GrantValidator.IsTrackId(trackId)) return false;
        var code = Classify(state);
        var now = asOf ?? DateTimeOffset.UtcNow;
        lock (Gate)
        {
            if (Last.TryGetValue(trackId, out var previous) &&
                previous.Code == code && now >= previous.At &&
                now - previous.At < RepeatInterval)
                return false;
            if (!Last.ContainsKey(trackId) && Last.Count >= 256)
                Last.Remove(Last.MinBy(item => item.Value.At).Key);
            Last[trackId] = (code, now);
        }
        DiagnosticLog.Record(code, trackId);
        return true;
    }
}
