using Celikom.Companion;
using Celikom.UpdateSupervisor;

var checks = 0;
void Check(bool condition, string why)
{
    checks++;
    if (!condition) throw new Exception("W110_SUPERVISOR_FAILED: " + why);
}
// W222: reproduce the exact installed 0.24.64 Supervisor size reported
// by the owner. The former 50 MB limit rejected it before process launch.
var largeSupervisor = Path.Combine(Path.GetTempPath(), "celikom-supervisor-size-" + Guid.NewGuid().ToString("N") + ".exe");
try
{
    const long observedSupervisorSize = 144449730;
    using (var file = File.Create(largeSupervisor))
        file.SetLength(observedSupervisorSize);
    string expectedHash;
    using (var file = File.OpenRead(largeSupervisor))
        expectedHash = Convert.ToHexString(System.Security.Cryptography.SHA256.HashData(file)).ToLowerInvariant();
    Check(!StableUpdatePayloadVerifier.MatchesFile(largeSupervisor, expectedHash, 50_000_000),
        "reproduces old limit on actual owner-observed image size");
    Check(StableUpdatePayloadVerifier.MatchesSupervisorImage(largeSupervisor, expectedHash),
        "both launcher and Supervisor self-check accept the exact verified large image");
    using (var image = StableUpdatePayloadVerifier.OpenVerifiedSupervisorImage(largeSupervisor, expectedHash))
        Check(image.Length == observedSupervisorSize && image.Position == 0,
            "execution-boundary verification retains a readable verified large image");
    var wrongHash = (expectedHash[0] == '0' ? "1" : "0") + expectedHash[1..];
    Check(!StableUpdatePayloadVerifier.MatchesSupervisorImage(largeSupervisor, wrongHash),
        "large-image acceptance does not relax SHA-256");
    using (var file = File.OpenWrite(largeSupervisor))
        file.SetLength(250_000_001);
    Check(!StableUpdatePayloadVerifier.MatchesSupervisorImage(largeSupervisor, expectedHash),
        "appending bytes invalidates the signed hash");
    using (var file = File.OpenRead(largeSupervisor))
        expectedHash = Convert.ToHexString(System.Security.Cryptography.SHA256.HashData(file)).ToLowerInvariant();
    Check(StableUpdatePayloadVerifier.MatchesSupervisorImage(largeSupervisor, expectedHash),
        "future signed images exceeding the former 250 MB ceiling are accepted");
    using (var image = StableUpdatePayloadVerifier.OpenVerifiedSupervisorImage(largeSupervisor, expectedHash))
        Check(image.Length == 250_000_001 && image.Position == 0,
            "execution-boundary check also has no guessed size ceiling");
}
finally { File.Delete(largeSupervisor); }

var start = new DateTimeOffset(2026, 11, 14, 8, 0, 0, TimeSpan.Zero);
var guid = Guid.NewGuid();

StableUpdateRollbackJournal.Record NewRecord(
    StableUpdateRollbackJournal.Phase phase) =>
    new(3, guid, phase, "0.24.36.0", "0.24.37.0",
        new string('a', 64), new string('b', 64),
        new string('c', 64), 40_000, 42, 43,
        start.AddMinutes(10).ToUnixTimeSeconds(), 0,
        ExpectedSession: true, NativeWasInstalled: true,
        SessionIdentitySha256: new string('d', 64),
        PreviousApplicationSha256: new string('1', 64),
        TargetApplicationSha256: new string('2', 64),
        PreviousNativeHostSha256: new string('3', 64),
        TargetNativeHostSha256: new string('4', 64),
        PreviousRendererSha256: new string('5', 64),
        TargetRendererSha256: new string('6', 64),
        PreviousSupervisorSha256: new string('7', 64),
        TargetSupervisorSha256: new string('8', 64));

var valid = new StableUpdateRollbackJournal.HealthEvidence(true, true, true, true);
var notReady = new StableUpdateRollbackJournal.HealthEvidence(false, false, false, false);
var signedNoNative = new StableUpdateRollbackJournal.HealthEvidence(true, true, true, false);
var signedNoBridge = new StableUpdateRollbackJournal.HealthEvidence(true, false, true, true);

// W226: independent Supervisor records an unverified update, never installs old bytes.
var journal = new FakeJournal(NewRecord(StableUpdateRollbackJournal.Phase.Prepared));
var probe = new FakeProbe { Evidence = notReady };
var engine = new UpdateSupervisorEngine(guid, journal, probe);
Check(await engine.TickAsync(start) == UpdateSupervisorEngine.Step.Waiting &&
      journal.Current.State == StableUpdateRollbackJournal.Phase.Prepared,
      "signed installation remains untouched until its explicit launch");
var abandoned = new FakeJournal(NewRecord(StableUpdateRollbackJournal.Phase.Prepared));
Check(await new UpdateSupervisorEngine(guid, abandoned, probe).TickAsync(start.AddMinutes(11)) ==
      UpdateSupervisorEngine.Step.ManualRecovery &&
      abandoned.Current.State == StableUpdateRollbackJournal.Phase.ManualRecovery,
      "an abandoned installation is recorded without any downgrade");
journal.Current = journal.Current with { State = StableUpdateRollbackJournal.Phase.InstallerStarted };
Check(await engine.TickAsync(start.AddMinutes(1)) == UpdateSupervisorEngine.Step.Waiting,
      "unconfirmed new process stays pending during installation window");
Check(await engine.TickAsync(start.AddMinutes(11)) == UpdateSupervisorEngine.Step.ManualRecovery &&
      journal.Current.State == StableUpdateRollbackJournal.Phase.ManualRecovery &&
      journal.Current.RollbackAttempts == 0 && journal.VerifyCount == 0,
      "expired target is diagnostic-only; previous installer is never touched");
Check(await engine.TickAsync(start.AddMinutes(12)) == UpdateSupervisorEngine.Step.ManualRecovery,
      "expired transaction never restarts a previous installer");
var unpaired = new FakeJournal(NewRecord(StableUpdateRollbackJournal.Phase.NewAppObserved));
Check(await new UpdateSupervisorEngine(guid, unpaired,
      new FakeProbe { Evidence = signedNoBridge }).TickAsync(start.AddMinutes(11)) ==
      UpdateSupervisorEngine.Step.ManualRecovery &&
      unpaired.Current.RollbackAttempts == 0 && unpaired.VerifyCount == 0,
      "VPN or bridge failure cannot cause an automatic downgrade");

// Successful signed new app must first be detected by the external process.
var goodStore = new FakeJournal(NewRecord(StableUpdateRollbackJournal.Phase.InstallerStarted));
var goodProbe = new FakeProbe { Evidence = valid };
var good = new UpdateSupervisorEngine(guid, goodStore, goodProbe);
Check(await good.TickAsync(start.AddSeconds(5)) ==
        UpdateSupervisorEngine.Step.NewApplicationSeen &&
      goodStore.Current.State == StableUpdateRollbackJournal.Phase.NewAppObserved,
      "actual signed running target EXE is observed before any success marking");
goodProbe.Evidence = signedNoNative;
Check(await good.TickAsync(start.AddSeconds(6)) == UpdateSupervisorEngine.Step.Waiting,
      "running manifest-verified target without native module is NOT healthy");
goodProbe.Evidence = signedNoBridge;
Check(await good.TickAsync(start.AddSeconds(7)) == UpdateSupervisorEngine.Step.Waiting,
      "running manifest-verified target without authenticated local bridge is NOT healthy");
goodProbe.Evidence = valid;
goodProbe.ObservedNativeHostSha256 = new string('f', 64);
Check(await good.TickAsync(start.AddSeconds(8)) == UpdateSupervisorEngine.Step.Waiting,
      "W112 a mismatched installed native host is not healthy");
goodProbe.ObservedNativeHostSha256 = new string('4', 64);
goodProbe.ObservedRendererSha256 = new string('f', 64);
Check(await good.TickAsync(start.AddSeconds(8)) == UpdateSupervisorEngine.Step.Waiting,
      "W112 a mismatched installed renderer is not healthy");
goodProbe.ObservedRendererSha256 = new string('6', 64);
goodProbe.ObservedSupervisorSha256 = new string('f', 64);
Check(await good.TickAsync(start.AddSeconds(8)) == UpdateSupervisorEngine.Step.Waiting,
      "W114 a mismatched installed supervisor is not healthy");
goodProbe.ObservedSupervisorSha256 = new string('8', 64);
goodProbe.ObservedApplicationSha256 = new string('f', 64);
Check(await good.TickAsync(start.AddSeconds(8)) == UpdateSupervisorEngine.Step.Waiting,
      "W112 a mismatched installed executable is not healthy");
goodProbe.ObservedApplicationSha256 = new string('2', 64);
goodProbe.ObservedSessionFingerprint = new string('e', 64);
Check(await good.TickAsync(start.AddSeconds(8)) == UpdateSupervisorEngine.Step.Waiting,
      "a new readable account is not the original DPAPI login");
goodProbe.ObservedSessionFingerprint = new string('d', 64);
Check(await good.TickAsync(start.AddSeconds(9)) ==
        UpdateSupervisorEngine.Step.NewApplicationHealthy &&
      goodStore.Current.State == StableUpdateRollbackJournal.Phase.Healthy &&
      goodStore.Current.RollbackAttempts == 0,
      "fully checked target app stays installed and old setup never runs");

// W225: target helper may rescue an orphan InstallerStarted only after the
// exact verified new process and every original health witness are present.
var orphan = new FakeJournal(NewRecord(StableUpdateRollbackJournal.Phase.InstallerStarted));
var orphanProbe = new FakeProbe { Evidence = notReady };
Check(!await TargetHealthConfirmation.TryConfirmAsync(orphan, orphanProbe, start.AddSeconds(1)) &&
      orphan.Current.State == StableUpdateRollbackJournal.Phase.InstallerStarted,
      "missing signed target never advances an orphan launch");
orphanProbe.Evidence = signedNoBridge;
Check(!await TargetHealthConfirmation.TryConfirmAsync(orphan, orphanProbe, start.AddSeconds(2)) &&
      orphan.Current.State == StableUpdateRollbackJournal.Phase.NewAppObserved,
      "verified running target may be observed but not certified without bridge");
orphanProbe.Evidence = valid;
Check(await TargetHealthConfirmation.TryConfirmAsync(orphan, orphanProbe, start.AddSeconds(3)) &&
      orphan.Current.State == StableUpdateRollbackJournal.Phase.Healthy,
      "fully verified orphan transaction reaches Healthy without repeating installer");
var expiredOrphan = new FakeJournal(NewRecord(StableUpdateRollbackJournal.Phase.InstallerStarted));
Check(!await TargetHealthConfirmation.TryConfirmAsync(expiredOrphan,
      new FakeProbe { Evidence = valid }, start.AddMinutes(11)) &&
      expiredOrphan.Current.State == StableUpdateRollbackJournal.Phase.InstallerStarted,
      "expired orphan cannot be certified or rearmed");

// A 66/67 snapshot cannot locate installed native assets; the verified target
// helper may confirm an already observed target, but cannot request rollback.
var compatibility = new FakeJournal(NewRecord(StableUpdateRollbackJournal.Phase.NewAppObserved));
var compatibilityProbe = new FakeProbe { Evidence = signedNoNative };
Check(!await TargetHealthConfirmation.TryConfirmAsync(compatibility, compatibilityProbe, start.AddSeconds(10)) &&
      compatibility.Current.State == StableUpdateRollbackJournal.Phase.NewAppObserved,
      "target witness never accepts missing native proof");
compatibilityProbe.Evidence = valid;
Check(!await TargetHealthConfirmation.TryConfirmAsync(compatibility, compatibilityProbe, start.AddMinutes(11)),
      "target witness cannot override the old supervisor after deadline");
Check(await TargetHealthConfirmation.TryConfirmAsync(compatibility, compatibilityProbe, start.AddSeconds(11)) &&
      compatibility.Current.State == StableUpdateRollbackJournal.Phase.Healthy,
      "independent target witness durably completes an observed signed target");
Check(!await TargetHealthConfirmation.TryConfirmAsync(compatibility, compatibilityProbe, start.AddSeconds(12)),
      "target witness cannot re-confirm a terminal transaction");

// Attempt to swap journal transaction ID must be rejected before any effect.
bool wrongTransactionRejected = false;
try
{
    var wrong = new UpdateSupervisorEngine(Guid.NewGuid(), goodStore, goodProbe);
    await wrong.TickAsync(start.AddSeconds(9));
}
catch (IOException e) when (e.Message == "SUPERVISOR_TRANSACTION_MISMATCH")
{ wrongTransactionRejected = true; }
Check(wrongTransactionRejected, "wrong/replayed transaction cannot be supervised");

var boundRecord = DurableSupervisorJournal.ValidateTrustBinding(
    NewRecord(StableUpdateRollbackJournal.Phase.Prepared), guid, new string('c', 64));
Check(boundRecord.Id == guid && boundRecord.ManifestPublicKeySha256 == new string('c', 64),
    "W155 independent Supervisor binds its journal to the exact pinned manifest key");
bool wrongManifestKeyRejected = false;
try
{
    DurableSupervisorJournal.ValidateTrustBinding(
        NewRecord(StableUpdateRollbackJournal.Phase.Prepared) with
        { ManifestPublicKeySha256 = new string('f', 64) },
        guid, new string('c', 64));
}
catch (IOException e) when (e.Message == "SUPERVISOR_MANIFEST_KEY_MISMATCH")
{ wrongManifestKeyRejected = true; }
Check(wrongManifestKeyRejected,
    "W155 a DPAPI journal from another manifest key cannot pass Supervisor READY");

bool wrongBoundTransactionRejected = false;
try
{
    DurableSupervisorJournal.ValidateTrustBinding(
        NewRecord(StableUpdateRollbackJournal.Phase.Prepared),
        Guid.NewGuid(), new string('c', 64));
}
catch (IOException e) when (e.Message == "SUPERVISOR_TRANSACTION_MISMATCH")
{ wrongBoundTransactionRejected = true; }
Check(wrongBoundTransactionRejected,
    "W155 Supervisor trust binding rejects a different transaction before health checks");

// Legacy RollbackNeeded tickets must also be terminal: a new Supervisor never launches old bytes.
var legacyRollback = new FakeJournal(NewRecord(StableUpdateRollbackJournal.Phase.RollbackNeeded));
Check(await new UpdateSupervisorEngine(guid, legacyRollback, new FakeProbe()).TickAsync(start.AddMinutes(12)) ==
      UpdateSupervisorEngine.Step.ManualRecovery &&
      legacyRollback.Current.State == StableUpdateRollbackJournal.Phase.ManualRecovery &&
      legacyRollback.Current.RollbackAttempts == 0 && legacyRollback.VerifyCount == 0,
      "older RollbackNeeded phase is suppressed without executing any old installer");
// W112 legacy schema-1 records have no signed payload witness and are
// never eligible for unattended install or rollback.
var legacy = NewRecord(StableUpdateRollbackJournal.Phase.RollbackNeeded) with
{
    Schema = 1,
    PreviousApplicationSha256 = "",
    TargetApplicationSha256 = "",
    PreviousNativeHostSha256 = "",
    TargetNativeHostSha256 = "",
    PreviousRendererSha256 = "",
    TargetRendererSha256 = "",
    PreviousSupervisorSha256 = "",
    TargetSupervisorSha256 = ""
};
bool legacyDenied = false;
try
{
    await new UpdateSupervisorEngine(guid, new FakeJournal(legacy),
        new FakeProbe { Safe = true }).TickAsync(start.AddMinutes(12));
}
catch (IOException e) when (e.Message == "SUPERVISOR_TRANSACTION_SCHEMA_UNSUPPORTED")
{ legacyDenied = true; }
Check(legacyDenied, "W112 legacy journal without exact installed-payload hashes is never auto-executed");

// Failed restoration must not claim success and stops after health timeout.
var incomplete = new FakeJournal(NewRecord(StableUpdateRollbackJournal.Phase.RollbackStarted)
    with { RollbackAttempts = 1, DeadlineUnix = start.AddMinutes(20).ToUnixTimeSeconds() });
var incompleteEngine = new UpdateSupervisorEngine(guid, incomplete,
    new FakeProbe { Evidence = notReady });
Check(await incompleteEngine.TickAsync(start.AddMinutes(21)) ==
        UpdateSupervisorEngine.Step.ManualRecovery &&
      incomplete.VerifyCount == 0,
      "failed restore health never triggers another install loop");

if (OperatingSystem.IsWindows())
{
    var handshakeId = Guid.NewGuid();
    await using var readyPipe = StableUpdateSupervisorHandshake.CreateServer(handshakeId);
    using var handshakeTimeout = new CancellationTokenSource(TimeSpan.FromSeconds(5));
    var signal = StableUpdateSupervisorHandshake.SignalReadyAsync(
        handshakeId, handshakeTimeout.Token);
    var ready = await StableUpdateSupervisorHandshake.WaitForReadyAsync(
        readyPipe, Environment.ProcessId, handshakeTimeout.Token);
    await signal;
    Check(ready, "W122 READY is accepted only from the exact launched Supervisor process");

    var spoofId = Guid.NewGuid();
    await using var spoofPipe = StableUpdateSupervisorHandshake.CreateServer(spoofId);
    using var spoofTimeout = new CancellationTokenSource(TimeSpan.FromSeconds(5));
    var spoofSignal = StableUpdateSupervisorHandshake.SignalReadyAsync(
        spoofId, spoofTimeout.Token);
    var spoofReady = await StableUpdateSupervisorHandshake.WaitForReadyAsync(
        spoofPipe, Environment.ProcessId + 1, spoofTimeout.Token);
    await spoofSignal;
    Check(!spoofReady, "W155 a different same-user process cannot spoof Supervisor READY");

}
Console.WriteLine("W110_INDEPENDENT_SUPERVISOR_CONTRACT_PASS " + checks);

sealed class FakeJournal(StableUpdateRollbackJournal.Record initial) : ISupervisorJournal
{
    public StableUpdateRollbackJournal.Record Current { get; set; } = initial;
    public bool VerifiedPackageAvailable { get; set; } = true;
    public int VerifyCount { get; private set; }

    public StableUpdateRollbackJournal.Record Read() => Current;

    public void Advance(StableUpdateRollbackJournal.Phase expected,
        StableUpdateRollbackJournal.Phase next)
    {
        if (Current.State != expected) throw new IOException("INVALID_TEST_JOURNAL_STATE");
        Current = Current with { State = next };
    }

    public void BeginRollback(DateTimeOffset now)
    {
        if (Current.State != StableUpdateRollbackJournal.Phase.RollbackNeeded ||
            Current.RollbackAttempts != 0) throw new IOException("REPEATED_ROLLBACK");
        Current = Current with
        {
            State = StableUpdateRollbackJournal.Phase.RollbackStarted,
            RollbackAttempts = 1,
            DeadlineUnix = now.AddMinutes(10).ToUnixTimeSeconds()
        };
    }

    public void ConfirmNewHealthy(StableUpdateRollbackJournal.HealthEvidence evidence,
        DateTimeOffset now)
    {
        if (StableUpdateRollbackJournal.Decide(Current, evidence, now) !=
            StableUpdateRollbackJournal.Decision.AcceptNewVersion)
            throw new IOException("NEW_APP_NOT_HEALTHY");
        Current = Current with { State = StableUpdateRollbackJournal.Phase.Healthy };
    }

    public void ConfirmPreviousHealthy(StableUpdateRollbackJournal.HealthEvidence evidence)
    {
        if (!evidence.ExactVerifiedNewExe || !evidence.BridgeResponds ||
            !evidence.SessionPreserved || !evidence.NativeIntegrationConsistent)
            throw new IOException("OLD_APP_NOT_HEALTHY");
        Current = Current with { State = StableUpdateRollbackJournal.Phase.Restored };
    }

    public string VerifiedPreviousInstaller()
    {
        VerifyCount++;
        if (!VerifiedPackageAvailable) throw new IOException("INVALID_ROLLBACK_PACKAGE");
        return "C:\\verified-old-setup.exe";
    }
}

sealed class FakeProbe : ISupervisorHealthProbe
{
    public StableUpdateRollbackJournal.HealthEvidence Evidence { get; set; } =
        new(false, false, false, false);
    public bool Safe { get; set; }
    public string ObservedSessionFingerprint { get; set; } = new string('d', 64);
    public string ObservedApplicationSha256 { get; set; } = new string('2', 64);
    public string ObservedNativeHostSha256 { get; set; } = new string('4', 64);
    public string ObservedRendererSha256 { get; set; } = new string('6', 64);
    public string ObservedSupervisorSha256 { get; set; } = new string('8', 64);

    public Task<StableUpdateRollbackJournal.HealthEvidence> CheckAsync(
        Version expected, string originalSessionFingerprint,
        string expectedApplicationSha256, string expectedNativeHostSha256,
        string expectedRendererSha256, string expectedSupervisorSha256,
        CancellationToken cancellationToken) =>
        Task.FromResult(Evidence with
        {
            ExactVerifiedNewExe = Evidence.ExactVerifiedNewExe &&
                string.Equals(ObservedSupervisorSha256, expectedSupervisorSha256,
                    StringComparison.Ordinal) &&
                string.Equals(ObservedApplicationSha256, expectedApplicationSha256,
                    StringComparison.Ordinal) &&
                string.Equals(ObservedNativeHostSha256, expectedNativeHostSha256,
                    StringComparison.Ordinal) &&
                string.Equals(ObservedRendererSha256, expectedRendererSha256,
                    StringComparison.Ordinal),
            SessionPreserved = Evidence.SessionPreserved &&
                string.Equals(ObservedSessionFingerprint, originalSessionFingerprint,
                    StringComparison.Ordinal)
        });

    public bool SafeForRollback() => Safe;
}
