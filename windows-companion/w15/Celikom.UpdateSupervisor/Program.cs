using System.Security.Cryptography;
using Celikom.Companion;
using Celikom.UpdateSupervisor;

internal static class Program
{
    private static async Task<int> Main(string[] args)
    {
        if (!OperatingSystem.IsWindows() || args.Length != 2 ||
            args[0] is not ("--supervise" or "--confirm-target") ||
            !Guid.TryParseExact(args[1], "N", out var transaction))
            return 2;
        // Shared immutable build-pinned trust. Missing or malformed production
        // values keep the independent helper unable to read a journal or run
        // any installer. CLI, environment and mutable config cannot override it.
        if (!StableUpdateTrustConfiguration.TryGetProduction(out var trust) ||
            trust is null)
            return 3;
        var productionManifestPublicKeySha256 = trust.ManifestPublicKeySha256;

        var confirmOnly = args[0] == "--confirm-target";
        using var mutex = new Mutex(true,
            (confirmOnly ? "Local\\CELIKOM.Windows.TargetHealth." :
                "Local\\CELIKOM.Windows.SignedUpdate.") + transaction.ToString("N"),
            out bool firstInstance);
        if (!firstInstance) return 4;
        var root = Path.Combine(
            Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
            "CELIKOM", "Windows", "StableRollback");
        var journal = new DurableSupervisorJournal(root, transaction,
            productionManifestPublicKeySha256, snapshotReads: confirmOnly);
        var journalState = journal.Read();
        var runningImage = Environment.ProcessPath;
        if (string.IsNullOrWhiteSpace(runningImage) ||
            !IsTrustedRunningImage(runningImage, confirmOnly
                ? journalState.TargetSupervisorSha256 : journalState.PreviousSupervisorSha256))
            return 8;
        if (confirmOnly)
            return await ConfirmTargetAsync(journal);

        var engine = new UpdateSupervisorEngine(transaction, journal,
            new WindowsSupervisorHealthProbe(),
            new WindowsVerifiedRollbackLauncher());

        // Validate that the engine can read and classify the durable ticket
        // before acknowledging readiness to the GUI launcher.
        using var timeout = new CancellationTokenSource(TimeSpan.FromMinutes(35));
        try
        {
            var first = await engine.TickAsync(DateTimeOffset.UtcNow, timeout.Token);
            if (first is UpdateSupervisorEngine.Step.Completed or
                UpdateSupervisorEngine.Step.NewApplicationHealthy or
                UpdateSupervisorEngine.Step.PreviousVersionRestored)
                return 0;
            if (first == UpdateSupervisorEngine.Step.ManualRecovery)
                return 5;
            if (first is not (UpdateSupervisorEngine.Step.Waiting or
                UpdateSupervisorEngine.Step.NewApplicationSeen))
                return 7;

            // The same-user main app waits for this signal before it advances
            // Prepared -> InstallerStarted and launches the signed installer.
            using var readyTimeout = CancellationTokenSource.CreateLinkedTokenSource(timeout.Token);
            readyTimeout.CancelAfter(TimeSpan.FromSeconds(5));
            if (!await StableUpdateSupervisorHandshake.SignalReadyAsync(
                transaction, readyTimeout.Token))
                return 9;

            // Independent of the GUI: this process remains alive while the
            // original CELIKOM executable is replaced or crashes.
            while (!timeout.Token.IsCancellationRequested)
            {
                await Task.Delay(TimeSpan.FromSeconds(2), timeout.Token);
                var result = await engine.TickAsync(DateTimeOffset.UtcNow, timeout.Token);
                if (result is UpdateSupervisorEngine.Step.Completed or
                    UpdateSupervisorEngine.Step.NewApplicationHealthy or
                    UpdateSupervisorEngine.Step.PreviousVersionRestored)
                    return 0;
                if (result == UpdateSupervisorEngine.Step.ManualRecovery)
                    return 5;
            }
            return 6; // unresolved transaction kept for explicit recovery
        }
        catch (OperationCanceledException) { return 6; }
        catch (Exception e) when (e is IOException or UnauthorizedAccessException or
            System.Security.Cryptography.CryptographicException or
            InvalidOperationException or ArgumentException)
        {
            // Fail closed. Never invent a new rollback ticket or run an
            // unverified setup in response to journal/OS errors.
            return 7;
        }
    }
    private static async Task<int> ConfirmTargetAsync(DurableSupervisorJournal journal)
    {
        var probe = new WindowsSupervisorHealthProbe();
        using var timeout = new CancellationTokenSource(TimeSpan.FromMinutes(10));
        try
        {
            while (!timeout.IsCancellationRequested)
            {
                var state = journal.Read();
                var now = DateTimeOffset.UtcNow;
                if (state.State == StableUpdateRollbackJournal.Phase.Healthy) return 0;
                if (state.State is not (StableUpdateRollbackJournal.Phase.InstallerStarted or
                    StableUpdateRollbackJournal.Phase.NewAppObserved) ||
                    now.ToUnixTimeSeconds() >= state.DeadlineUnix)
                    return 5;
                try
                {
                    if (await TargetHealthConfirmation.TryConfirmAsync(journal, probe, now, timeout.Token))
                    {
                        DiagnosticLog.Record("SUPERVISOR_TARGET_HEALTHY");
                        return 0;
                    }
                }
                catch (IOException)
                {
                    // The older supervisor may concurrently advance the
                    // same journal. Re-read it; never overwrite a later phase.
                }
                await Task.Delay(TimeSpan.FromSeconds(2), timeout.Token);
            }
        }
        catch (Exception e) when (e is IOException or OperationCanceledException or
            UnauthorizedAccessException or CryptographicException or InvalidOperationException or ArgumentException)
        { }
        DiagnosticLog.Record("SUPERVISOR_TARGET_CONFIRM_UNAVAILABLE");
        return 6;
    }

    private static bool IsTrustedRunningImage(string path, string expectedSha256)
    {
        return string.Equals(Path.GetFileName(path), "CELIKOM.UpdateSupervisor.exe",
                   StringComparison.OrdinalIgnoreCase) &&
            StableUpdatePayloadVerifier.MatchesSupervisorImage(path, expectedSha256);
    }
}
