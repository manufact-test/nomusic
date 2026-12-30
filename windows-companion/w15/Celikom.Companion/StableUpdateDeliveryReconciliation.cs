namespace Celikom.Companion;

// Reporting only. Never writes the rollback journal, grants access or launches setup.
internal static class StableUpdateDeliveryReconciliation
{
    private static Version Normalize(Version v) => new(v.Major, v.Minor,
        Math.Max(0, v.Build), Math.Max(0, v.Revision));

    internal static bool Eligible(UpdateDeliveryJournal.Entry entry, Version running,
        bool includeCurrent) => entry.Kind == "celikom" && entry.Stage != "success" &&
        Version.TryParse(entry.Target, out var target) &&
        (Normalize(target) < Normalize(running) ||
            includeCurrent && Normalize(target) == Normalize(running));

    // Production must supply the pinned-manifest + ALL installed payload verification,
    // not a version label or process-start observation. The test seam never authorizes setup.
    internal static async Task<int> ReconcileAsync(UpdateDeliveryJournal journal, Version running,
        bool includeCurrent,
        Func<Task<StableUpdateManifestVerifier.VerifiedRelease>> verifyInstalled,
        Func<bool> stillCurrent)
    {
        if (!journal.Snapshot().Any(e => Eligible(e, running, includeCurrent))) return 0;
        var verified = await verifyInstalled();
        if (Normalize(verified.Version) != Normalize(running) || !stillCurrent()) return 0;
        var count = 0;
        foreach (var entry in journal.Snapshot().Where(e => Eligible(e, running, includeCurrent)))
        {
            var same = Normalize(Version.Parse(entry.Target)) == Normalize(running);
            if (same && !string.Equals(entry.Identity, verified.Sha256, StringComparison.Ordinal)) continue;
            journal.Observe(entry.Kind, entry.Target, entry.Identity, running.ToString(), "success",
                same ? "MANUAL_INSTALL_VERIFIED" : "NEWER_VERSION_VERIFIED");
            count++;
        }
        return count;
    }
}
