using System.Security.Cryptography;
using System.Text;
using System.Text.Json;

namespace Celikom.Companion;

// A durable per-account/device outbox, separate from the security transaction.
// This journal cannot authorize installs, replay consumed sequences or grant audio access.
public sealed class UpdateDeliveryJournal
{
    public sealed record Entry(string Kind, string Target, string Identity, string Current,
        Guid AttemptId, int Attempts, int Failures, string Stage, string Reason,
        string LastFailure, long Revision, DateTimeOffset StartedAt, DateTimeOffset UpdatedAt,
        DateTimeOffset RetryAt, bool Dirty = true);
    private readonly object _gate = new();
    private readonly string _path;
    private List<Entry> _entries = [];
    public UpdateDeliveryJournal(string binding, string? directory = null)
    {
        var root = directory ?? Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
            "CELIKOM", "Windows", "UpdateDelivery");
        Directory.CreateDirectory(root);
        _path = Path.Combine(root, Convert.ToHexString(SHA256.HashData(Encoding.UTF8.GetBytes(binding))) + ".dpapi");
        if (!File.Exists(_path)) return;
        var encrypted = File.ReadAllBytes(_path);
        if (encrypted.Length > 256 * 1024) throw new InvalidDataException("UPDATE_REPORT_TOO_LARGE");
        var bytes = ProtectedData.Unprotect(encrypted, null, DataProtectionScope.CurrentUser);
        try { _entries = JsonSerializer.Deserialize<List<Entry>>(bytes) ?? []; }
        finally { CryptographicOperations.ZeroMemory(bytes); }
        if (_entries.Count > 128) throw new InvalidDataException("UPDATE_REPORT_TOO_LARGE");
    }
    public Entry[] Snapshot() { lock (_gate) return _entries.ToArray(); }
    public static bool MayResumeNativePreparation(Entry? entry) =>
        entry is { Kind: "yandex", Stage: "failed" or "installing" };
    public static TimeSpan Backoff(int failures) => TimeSpan.FromSeconds(Math.Min(1800, 30 * Math.Pow(2, Math.Clamp(failures - 1, 0, 6))));
    public Entry Observe(string kind, string target, string identity, string current,
        string stage, string reason = "", bool newAttempt = false)
    {
        lock (_gate)
        {
            var now = DateTimeOffset.UtcNow;
            var old = _entries.Find(e => e.Kind == kind && e.Identity == identity);
            // Success is terminal for this exact target; a fresh observation cannot
            // erase a confirmed outcome. New releases have independent identities.
            if (old?.Stage == "success" || old?.Stage == "blocked" && stage != "success") return old;
            var failure = stage is "failed" or "blocked";
            var failures = (old?.Failures ?? 0) + (failure && (newAttempt || old?.Stage != stage) ? 1 : 0);
            var next = new Entry(kind, target, identity, current,
                old is null || newAttempt ? Guid.NewGuid() : old.AttemptId,
                (old?.Attempts ?? 0) + (old is null || newAttempt ? 1 : 0), failures,
                stage, reason, failure ? reason : old?.LastFailure ?? "", (old?.Revision ?? 0) + 1,
                old?.StartedAt ?? now, now, failure ? now + Backoff(failures) : DateTimeOffset.MinValue);
            if (old is not null && old.Stage == stage && old.Reason == reason && old.Current == current && !newAttempt)
                return old;
            if (old is not null) _entries.Remove(old);
            _entries.Add(next);
            // Retain every unfinished target; only old acknowledged successes may be pruned.
            while (_entries.Count > 128)
            {
                var discard = _entries.Find(e => e.Stage == "success" && !e.Dirty);
                if (discard is null) throw new IOException("UPDATE_REPORT_QUEUE_FULL");
                _entries.Remove(discard);
            }
            Save();
            return next;
        }
    }
    public void Acknowledge(string kind, string identity, long revision)
    {
        lock (_gate)
        {
            var index = _entries.FindIndex(e => e.Kind == kind && e.Identity == identity && e.Revision == revision);
            if (index < 0) return; // A late HTTP acknowledgement cannot drop a newer failure.
            _entries[index] = _entries[index] with { Dirty = false };
            Save();
        }
    }
    private void Save()
    {
        var bytes = JsonSerializer.SerializeToUtf8Bytes(_entries);
        byte[] encrypted;
        try { encrypted = ProtectedData.Protect(bytes, null, DataProtectionScope.CurrentUser); }
        finally { CryptographicOperations.ZeroMemory(bytes); }
        var temporary = _path + ".tmp";
        File.WriteAllBytes(temporary, encrypted);
        File.Move(temporary, _path, true);
    }
}
