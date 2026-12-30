using System.Text;
using System.Text.Json;
using System.Text.Json.Nodes;

namespace Celikom.Companion;

// A frozen request, not a second transport or an authorization credential.
public sealed class SupportSubmission
{
    public JsonElement Payload { get; }
    public SupportSubmission(object body)
    {
        var node = JsonSerializer.SerializeToNode(body)!.AsObject();
        var diagnostics = node["kind"]!.GetValue<string>() == "song"
            ? node["report"]?["diagnostics"]?["windows"] : node["diagnostics"];
        while (Encoding.UTF8.GetByteCount(node.ToJsonString()) > 15872)
        {
            var history = diagnostics?["history"] as JsonArray;
            var events = diagnostics?["events"] as JsonArray;
            if (history is { Count: > 0 }) history.RemoveAt(0);
            else if (events is { Count: > 0 }) events.RemoveAt(0);
            else if (node["report"]?["track"] is JsonObject track &&
                new[] { "album", "artist", "title" }.FirstOrDefault(k => track[k]?.GetValue<string>().Length > 0) is { } field)
                track[field] = TrackText(track[field]!.GetValue<string>()[..^1]);
            else throw new ApiFailure(400, "INVALID_REQUEST");
        }
        Payload = JsonSerializer.SerializeToElement(node);
    }
    public static string TrackText(string? value)
    {
        var clean = new string((value ?? "").Where(c => !char.IsControl(c)).ToArray()).Trim();
        while (Encoding.UTF8.GetByteCount(clean) > 512) clean = clean[..^1];
        if (clean.Length > 0 && char.IsHighSurrogate(clean[^1])) clean = clean[..^1];
        return clean;
    }
}

public sealed class SupportRequestCache
{
    private string? _binding, _message, _kind, _category;
    private SupportSubmission? _pending;
    public SupportSubmission Get(string binding, string message, string kind, string category,
        Func<SupportSubmission> capture)
    {
        if (_pending is not null && _binding == binding && _message == message &&
            _kind == kind && _category == category) return _pending;
        var next = capture();
        _binding = binding; _message = message; _kind = kind; _category = category;
        return _pending = next;
    }
    public bool Matches(string binding, string message, string kind, string category) =>
        _pending is not null && _binding == binding && _message == message && _kind == kind && _category == category;
    public void Complete(SupportSubmission request)
    {
        if (ReferenceEquals(_pending, request)) { _pending = null; _binding = null; }
    }
}
