namespace Celikom.Companion;

// Display-only, account-scoped memory. Mutation endpoints still perform their
// existing authenticated preflight and server checks. Proposal and upload are
// distinct operations; a proposal is not evidence that an audio file exists.
public sealed class CompactContributionMemory
{
    private (string Origin, string Installation, string Email)? _account;
    private readonly Dictionary<string, (string Status, DateTimeOffset CheckedAt)> _versions =
        new(StringComparer.Ordinal);
    private readonly HashSet<string> _proposed = new(StringComparer.Ordinal);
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
        _proposed.Clear();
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

    public bool WasProposed(string track) => _account.HasValue && _proposed.Contains(track);

    public void RememberProposal(string track)
    {
        if (_account.HasValue && GrantValidator.IsTrackId(track)) _proposed.Add(track);
    }
}
