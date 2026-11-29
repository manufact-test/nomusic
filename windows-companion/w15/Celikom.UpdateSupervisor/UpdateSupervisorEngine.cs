using Celikom.Companion;
using System.Runtime.CompilerServices;

[assembly: InternalsVisibleTo("Celikom.UpdateSupervisor.Tests")]

namespace Celikom.UpdateSupervisor;

/// <summary>
/// W110 crash-independent coordinator. Production release pin must be embedded
/// in a signed binary before the outer executable can start this engine.
/// The GUI never supplies health results, signer keys or rollback paths.
/// </summary>
public sealed class UpdateSupervisorEngine(
    Guid expectedTransaction, ISupervisorJournal journal,
    ISupervisorHealthProbe probe, ISupervisorRollbackLauncher launcher)
{
    public enum Step { Waiting, NewApplicationSeen, NewApplicationHealthy,
        RollbackQueued, RollbackLaunched, PreviousVersionRestored,
        ManualRecovery, Completed }

    public async Task<Step> TickAsync(DateTimeOffset now, CancellationToken ct = default)
    {
        var state = journal.Read();
        if (state.Id != expectedTransaction)
            throw new IOException("SUPERVISOR_TRANSACTION_MISMATCH");
        if (state.Schema != 3)
            throw new IOException("SUPERVISOR_TRANSACTION_SCHEMA_UNSUPPORTED");
        if (!ValidSha(state.TargetApplicationSha256) ||
            !ValidSha(state.TargetNativeHostSha256) ||
            !ValidSha(state.TargetRendererSha256) ||
            !ValidSha(state.PreviousApplicationSha256) ||
            !ValidSha(state.PreviousNativeHostSha256) ||
            !ValidSha(state.PreviousRendererSha256) ||
            !ValidSha(state.TargetSupervisorSha256) ||
            !ValidSha(state.PreviousSupervisorSha256))
            throw new IOException("SUPERVISOR_PAYLOAD_WITNESS_MISSING");
        if (state.ExpectedSession && (state.SessionIdentitySha256 is not { Length: 64 } ||
            state.SessionIdentitySha256.Any(c => c is not
                (>= '0' and <= '9' or >= 'a' and <= 'f'))))
            throw new IOException("SUPERVISOR_SESSION_WITNESS_MISSING");

        switch (state.State)
        {
            case StableUpdateRollbackJournal.Phase.Seeded:
            case StableUpdateRollbackJournal.Phase.Healthy:
            case StableUpdateRollbackJournal.Phase.Restored:
                return Step.Completed;
            case StableUpdateRollbackJournal.Phase.ManualRecovery:
                return Step.ManualRecovery;
            case StableUpdateRollbackJournal.Phase.Prepared:
                if (now.ToUnixTimeSeconds() >= state.DeadlineUnix)
                {
                    journal.Advance(state.State, StableUpdateRollbackJournal.Phase.ManualRecovery);
                    return Step.ManualRecovery;
                }
                return Step.Waiting;
            case StableUpdateRollbackJournal.Phase.InstallerStarted:
            {
                var health = await probe.CheckAsync(Version.Parse(state.TargetVersion),
                    state.SessionIdentitySha256, state.TargetApplicationSha256,
                    state.TargetNativeHostSha256, state.TargetRendererSha256,
                    state.TargetSupervisorSha256, ct);
                if (health.ExactVerifiedNewExe)
                {
                    journal.Advance(state.State, StableUpdateRollbackJournal.Phase.NewAppObserved);
                    return Step.NewApplicationSeen;
                }
                if (now.ToUnixTimeSeconds() >= state.DeadlineUnix)
                {
                    journal.Advance(state.State, StableUpdateRollbackJournal.Phase.RollbackNeeded);
                    DiagnosticLog.Record("SUPERVISOR_ROLLBACK_QUEUED");
                    return Step.RollbackQueued;
                }
                return Step.Waiting;
            }
            case StableUpdateRollbackJournal.Phase.NewAppObserved:
            {
                var health = await probe.CheckAsync(Version.Parse(state.TargetVersion),
                    state.SessionIdentitySha256, state.TargetApplicationSha256,
                    state.TargetNativeHostSha256, state.TargetRendererSha256,
                    state.TargetSupervisorSha256, ct);
                var decision = StableUpdateRollbackJournal.Decide(state, health, now);
                if (decision == StableUpdateRollbackJournal.Decision.AcceptNewVersion)
                {
                    journal.ConfirmNewHealthy(health, now);
                    DiagnosticLog.Record("SUPERVISOR_TARGET_HEALTHY");
                    return Step.NewApplicationHealthy;
                }
                if (decision == StableUpdateRollbackJournal.Decision.RequestRollback)
                {
                    journal.Advance(state.State, StableUpdateRollbackJournal.Phase.RollbackNeeded);
                    DiagnosticLog.Record("SUPERVISOR_ROLLBACK_QUEUED");
                    return Step.RollbackQueued;
                }
                return Step.Waiting;
            }
            case StableUpdateRollbackJournal.Phase.RollbackNeeded:
            {
                // If Yandex or CELIKOM is running, NEVER interrupt music or
                // terminate applications to force the version downgrade.
                if (!probe.SafeForRollback())
                {
                    if (now.ToUnixTimeSeconds() >= state.DeadlineUnix + 15 * 60L)
                    {
                        journal.Advance(state.State, StableUpdateRollbackJournal.Phase.ManualRecovery);
                        return Step.ManualRecovery;
                    }
                    return Step.Waiting;
                }

                // Re-check signed cached EXE immediately before arming one-shot
                // recovery. A missing/bad package is a hard stop, not a
                // reason to download/execute untrusted code.
                string previousInstaller;
                try { previousInstaller = journal.VerifiedPreviousInstaller(); }
                catch (Exception e) when (e is IOException or UnauthorizedAccessException or
                    System.Security.Cryptography.CryptographicException)
                {
                    journal.Advance(state.State, StableUpdateRollbackJournal.Phase.ManualRecovery);
                    return Step.ManualRecovery;
                }
                if (!probe.SafeForRollback())
                    return Step.Waiting;

                // Persist the attempt BEFORE invoking the installer. A crash of
                // this supervisor can never spawn a second rollback installer.
                journal.BeginRollback(now);
                try
                {
                    launcher.Launch(previousInstaller, state.PreviousSha256, state.PreviousSize);
                    DiagnosticLog.Record("SUPERVISOR_ROLLBACK_LAUNCHED");
                    return Step.RollbackLaunched;
                }
                catch (Exception e) when (e is IOException or UnauthorizedAccessException or
                    System.ComponentModel.Win32Exception or InvalidOperationException)
                {
                    journal.Advance(StableUpdateRollbackJournal.Phase.RollbackStarted,
                        StableUpdateRollbackJournal.Phase.ManualRecovery);
                    return Step.ManualRecovery;
                }
            }
            case StableUpdateRollbackJournal.Phase.RollbackStarted:
            {
                var health = await probe.CheckAsync(Version.Parse(state.PreviousVersion),
                    state.SessionIdentitySha256, state.PreviousApplicationSha256,
                    state.PreviousNativeHostSha256, state.PreviousRendererSha256,
                    state.PreviousSupervisorSha256, ct);
                if (health.ExactVerifiedNewExe && health.BridgeResponds &&
                    (!state.ExpectedSession || health.SessionPreserved) &&
                    (!state.NativeWasInstalled || health.NativeIntegrationConsistent))
                {
                    journal.ConfirmPreviousHealthy(health);
                    DiagnosticLog.Record("SUPERVISOR_PREVIOUS_RESTORED");
                    return Step.PreviousVersionRestored;
                }
                if (now.ToUnixTimeSeconds() >= state.DeadlineUnix)
                {
                    journal.Advance(state.State, StableUpdateRollbackJournal.Phase.ManualRecovery);
                    return Step.ManualRecovery;
                }
                return Step.Waiting;
            }
            default: return Step.ManualRecovery;
        }
    }

    private static bool ValidSha(string? value) =>
        value is { Length: 64 } &&
        value.All(c => c is >= '0' and <= '9' or >= 'a' and <= 'f');
}

/// <summary>Compatibility witness for transactions started by an older snapshot
/// supervisor. It can only confirm an independently observed, fully healthy
/// target before its deadline. It cannot queue or execute any installer.</summary>
public static class TargetHealthConfirmation
{
    public static async Task<bool> TryConfirmAsync(ISupervisorJournal journal,
        ISupervisorHealthProbe probe, DateTimeOffset now, CancellationToken ct = default)
    {
        var state = journal.Read();
        if (state.State is not (StableUpdateRollbackJournal.Phase.InstallerStarted or
                StableUpdateRollbackJournal.Phase.NewAppObserved) ||
            state.Schema != 3 || state.RollbackAttempts != 0 ||
            now.ToUnixTimeSeconds() >= state.DeadlineUnix)
            return false;
        var started = System.Diagnostics.Stopwatch.GetTimestamp();
        var evidence = await probe.CheckAsync(Version.Parse(state.TargetVersion),
            state.SessionIdentitySha256, state.TargetApplicationSha256,
            state.TargetNativeHostSha256, state.TargetRendererSha256,
            state.TargetSupervisorSha256, ct);
        now += System.Diagnostics.Stopwatch.GetElapsedTime(started);
        if (now.ToUnixTimeSeconds() >= state.DeadlineUnix) return false;
        if (state.State == StableUpdateRollbackJournal.Phase.InstallerStarted)
        {
            // The old snapshot Supervisor may have died before observing the
            // new process. Target helper is itself exact-hash verified and may
            // record observation ONLY after the same independent four-payload,
            // running-process witness; this does not certify health on its own.
            if (!evidence.ExactVerifiedNewExe) return false;
            journal.Advance(StableUpdateRollbackJournal.Phase.InstallerStarted,
                StableUpdateRollbackJournal.Phase.NewAppObserved);
            state = journal.Read();
        }
        if (StableUpdateRollbackJournal.Decide(state, evidence, now) !=
            StableUpdateRollbackJournal.Decision.AcceptNewVersion)
            return false;
        journal.ConfirmNewHealthy(evidence, now);
        return true;
    }
}

public interface ISupervisorJournal
{
    StableUpdateRollbackJournal.Record Read();
    void Advance(StableUpdateRollbackJournal.Phase expected,
        StableUpdateRollbackJournal.Phase next);
    void BeginRollback(DateTimeOffset now);
    void ConfirmNewHealthy(StableUpdateRollbackJournal.HealthEvidence evidence,
        DateTimeOffset now);
    void ConfirmPreviousHealthy(StableUpdateRollbackJournal.HealthEvidence evidence);
    string VerifiedPreviousInstaller();
}

public interface ISupervisorHealthProbe
{
    Task<StableUpdateRollbackJournal.HealthEvidence> CheckAsync(
        Version expected, string originalSessionFingerprint,
        string expectedApplicationSha256, string expectedNativeHostSha256,
        string expectedRendererSha256, string expectedSupervisorSha256,
        CancellationToken cancellationToken);
    bool SafeForRollback();
}

public interface ISupervisorRollbackLauncher
{
    void Launch(string verifiedPreviousInstaller, string expectedSha256, long expectedSize);
}

public sealed class DurableSupervisorJournal(
    string privateRoot, Guid expectedId, string pinnedManifestPublicKeySha256, bool snapshotReads = false)
    : ISupervisorJournal
{
    private static bool ValidSha(string? value) =>
        value is { Length: 64 } &&
        value.All(c => c is >= '0' and <= '9' or >= 'a' and <= 'f');

    public StableUpdateRollbackJournal.Record Read()
    {
        var record = snapshotReads ? StableUpdateRollbackJournal.ReadSnapshot(privateRoot) :
            StableUpdateRollbackJournal.Read(privateRoot);
        return ValidateTrustBinding(record, expectedId, pinnedManifestPublicKeySha256);
    }

    internal static StableUpdateRollbackJournal.Record ValidateTrustBinding(
        StableUpdateRollbackJournal.Record record, Guid expectedId,
        string pinnedManifestPublicKeySha256)
    {
        if (record.Id != expectedId)
            throw new IOException("SUPERVISOR_TRANSACTION_MISMATCH");
        if (!ValidSha(pinnedManifestPublicKeySha256) ||
            !string.Equals(record.ManifestPublicKeySha256,
                pinnedManifestPublicKeySha256, StringComparison.OrdinalIgnoreCase))
            throw new IOException("SUPERVISOR_MANIFEST_KEY_MISMATCH");
        return record;
    }

    public void Advance(StableUpdateRollbackJournal.Phase expected,
        StableUpdateRollbackJournal.Phase next) =>
        StableUpdateRollbackJournal.Advance(privateRoot, expectedId, expected, next);

    public void BeginRollback(DateTimeOffset now) =>
        StableUpdateRollbackJournal.BeginRollback(privateRoot, expectedId, now);

    public void ConfirmNewHealthy(StableUpdateRollbackJournal.HealthEvidence evidence,
        DateTimeOffset now) =>
        StableUpdateRollbackJournal.ConfirmNewAppHealthy(
            privateRoot, expectedId, evidence, now);

    public void ConfirmPreviousHealthy(StableUpdateRollbackJournal.HealthEvidence evidence) =>
        StableUpdateRollbackJournal.ConfirmPreviousRestored(
            privateRoot, expectedId, evidence);

    public string VerifiedPreviousInstaller() =>
        StableUpdateRollbackJournal.VerifiedPreviousInstaller(
            privateRoot, expectedId, pinnedManifestPublicKeySha256);
}
