using System.Diagnostics;
using System.Net;
using System.Net.Http.Json;
using System.Net.Http.Headers;
using System.Text;
using System.Text.Json;
using System.Security.Cryptography;
using Microsoft.Win32;
using Celikom.Companion;

int checks = 0;
void Test(bool condition, string message)
{
    checks++;
    if (!condition) throw new Exception("W15_TEST_FAILED: " + message);
}

AccountUiRegressionTests.Run(Test);
ContributionLayoutRegressionTests.Run(Test);
TypographyRegressionTests.Run(Test);
SupportDiagnosticsRegressionTests.Run(Test);

// Shared-account bonus contract: optional fields, independent carry, immutable server totals.
{
    JsonElement BonusJson(string json) => JsonSerializer.Deserialize<JsonElement>(json);
    var full = BonusJson("""
        {"earned_contributions":15,"earned_discount_percent":30,"available_discount_percent":20,
         "carried_discount_percent":10,"combined_available_discount_percent":40,"combined_monthly_cap_percent":40,
         "friend_rewards":{"qualified_count":6,"percent_per_friend":5,"earned_discount_percent":55,
         "available_discount_percent":20,"carried_discount_percent":35}}
        """);
    var view = AccountBonusPresentation.Build(full);
    Test(view.Songs.Contains("30\u202f%") && view.Songs.Contains("10\u202f%") &&
         !view.Songs.Contains("55\u202f%"), "W223 songs keep their own earned and carried balances");
    Test(view.Friends.Contains("55\u202f%") && view.Friends.Contains("35\u202f%") &&
         !view.Friends.Contains("30\u202f%"), "W223 friends use server historical totals, not count times current rate");
    Test(view.Total.Contains("40\u202f%") && view.Songs.Split('\n').Length == 4 &&
         view.Friends.Split('\n').Length == 4, "W223 separate month/carry rows and combined cap40");
    Test(view.Songs.Contains("Срок скидки начнётся с\u00a0оплаты") &&
         view.Friends.Contains("первой подтверждённой оплаты") &&
         view.Total.Contains("до\u00a020\u202f%") && view.Total.Contains("не\u00a0сгорает"),
         "W223 full extension-style explanation includes payment start, friend qualification, separate caps and indefinite carry");
    var zero = AccountBonusPresentation.Build(BonusJson("""
        {"earned_contributions":0,"earned_discount_percent":0,"available_discount_percent":0,
         "carried_discount_percent":0,"combined_available_discount_percent":0,"combined_monthly_cap_percent":40,
         "friend_rewards":{"earned_discount_percent":0,"available_discount_percent":0,"carried_discount_percent":0}}
        """));
    Test(zero.Songs.Contains("после одобрения") && zero.Friends.Contains("0\u202f%") &&
         zero.Total.Contains("0\u202f%"), "W223 confirmed empty balances display without phantom awards");
    var legacy = AccountBonusPresentation.Build(BonusJson("""
        {"earned_contributions":1,"earned_discount_percent":2,"available_discount_percent":2,"carried_discount_percent":0}
        """));
    Test(legacy.Friends.Contains("пока недоступны") && !legacy.Friends.Contains("0%") &&
         legacy.Total.Length == 0, "W223 legacy missing friend fields are unknown, not a confirmed zero");
    foreach (var bad in new[] {
        full.GetRawText().Replace("\"carried_discount_percent\":35", "\"carried_discount_percent\":34"),
        full.GetRawText().Replace("\"combined_available_discount_percent\":40", "\"combined_available_discount_percent\":39"),
        full.GetRawText().Replace("\"available_discount_percent\":20", "\"available_discount_percent\":21"),
        full.GetRawText().Replace("\"earned_discount_percent\":55", "\"earned_discount_percent\":-1") })
    {
        bool rejected = false;
        try { AccountBonusPresentation.Build(BonusJson(bad)); }
        catch (FormatException) { rejected = true; }
        Test(rejected, "W223 malformed totals/caps cannot replace a confirmed account display");
    }
}

byte[] Concat(params byte[][] parts)
{
    var result = new byte[parts.Sum(part => part.Length)];
    var offset = 0;
    foreach (var part in parts)
    {
        Buffer.BlockCopy(part, 0, result, offset, part.Length);
        offset += part.Length;
    }
    return result;
}

byte[] Id3v24(int bodyLength, bool footer = false)
{
    var tag = new byte[10 + bodyLength + (footer ? 10 : 0)];
    Encoding.ASCII.GetBytes("ID3").CopyTo(tag, 0);
    tag[3] = 4;
    tag[5] = footer ? (byte)16 : (byte)0;
    tag[6] = (byte)((bodyLength >> 21) & 127);
    tag[7] = (byte)((bodyLength >> 14) & 127);
    tag[8] = (byte)((bodyLength >> 7) & 127);
    tag[9] = (byte)(bodyLength & 127);
    if (footer)
    {
        var at = 10 + bodyLength;
        Encoding.ASCII.GetBytes("3DI").CopyTo(tag, at);
        tag[at + 3] = 4;
        tag[at + 5] = 16;
        Array.Copy(tag, 6, tag, at + 6, 4);
    }
    return tag;
}

void WriteLittleEndian(byte[] bytes, int offset, uint value)
{
    for (var i = 0; i < 4; i++) bytes[offset + i] = (byte)(value >> (i * 8));
}

Test(!StableUpdateTrustConfiguration.TryGetProduction(out _),
    "W117 production updater stays disabled until real owner-approved trust pins are embedded");
using (var trustKey = ECDsa.Create(ECCurve.NamedCurves.nistP256))
{
    var publicKeyDer = trustKey.ExportSubjectPublicKeyInfo();
    var publicKeyBase64 = Convert.ToBase64String(publicKeyDer);
    var keyFingerprint = Convert.ToHexString(SHA256.HashData(publicKeyDer)).ToLowerInvariant();
    Test(StableUpdateTrustConfiguration.TryCreate(
            "https://celikom.com/", publicKeyBase64, out var trust) &&
         trust is not null &&
         trust.OfficialOrigin.AbsoluteUri == "https://celikom.com/" &&
         trust.ManifestPublicKeySha256 == keyFingerprint &&
         trust.ManifestPublicKeyDer.SequenceEqual(publicKeyDer),
         "W117 accepts the fixed HTTPS origin and pinned P-256 manifest key");
    if (trust is not null)
    {
        var exposed = trust.ManifestPublicKeyDer;
        exposed[0] ^= 0xff;
        Test(trust.ManifestPublicKeyDer.SequenceEqual(publicKeyDer),
            "W117 callers cannot mutate the pinned public-key bytes");
    }
    Test(!StableUpdateTrustConfiguration.TryCreate(
            "http://celikom.com/", publicKeyBase64, out _) &&
         !StableUpdateTrustConfiguration.TryCreate(
            "https://celikom.com/feed/", publicKeyBase64, out _) &&
         !StableUpdateTrustConfiguration.TryCreate(
            "https://user@celikom.com/", publicKeyBase64, out _) &&
         !StableUpdateTrustConfiguration.TryCreate(
            "https://updates.celikom.com/", publicKeyBase64, out _) &&
         !StableUpdateTrustConfiguration.TryCreate(
            "https://celikom.com:8443/", publicKeyBase64, out _),
         "W117 rejects HTTP, subdomains, ports, paths and URL user-info");
    Test(!StableUpdateTrustConfiguration.TryCreate(
            "https://celikom.com/", "not-base64", out _) &&
         !StableUpdateTrustConfiguration.TryCreate(
            "https://celikom.com/", Convert.ToBase64String(new byte[80]), out _),
         "W117 rejects malformed/non-EC public-key material");
}
using (var nonP256 = ECDsa.Create(ECCurve.NamedCurves.nistP384))
{
    Test(!StableUpdateTrustConfiguration.TryCreate(
            "https://celikom.com/",
            Convert.ToBase64String(nonP256.ExportSubjectPublicKeyInfo()), out _),
         "W117 rejects a non-P-256 manifest public key");
}
var folder = Path.Combine(Path.GetTempPath(), "celikom-w15-contract-" + Guid.NewGuid().ToString("N"));
try
{
    Test(!AppUpdateManager.CanLaunchWithoutPlaybackInterrupt(bridgeEnabled: true),
        "W108 manual in-place update must not interrupt active CELIKOM playback");

    // W109: snapshot the exact previous manifest-verified installer and journal the
    // single rollback attempt before a new app can be accepted as healthy.
    // Test verifier is intentionally synthetic; PrepareManifestVerified in production
    // always requires the signed manifest hash + exact PE checks.
    var rollbackFixtureRoot = Path.Combine(Path.GetTempPath(),
        "celikom-w109-contract-" + Guid.NewGuid().ToString("N"));
    var rollbackRoot = Path.Combine(rollbackFixtureRoot, "rollback-vault");
    Directory.CreateDirectory(rollbackRoot);
    var previousSetup = Path.Combine(rollbackFixtureRoot, "previous-fixture.exe");
    var nextSetup = Path.Combine(rollbackFixtureRoot, "next-fixture.exe");
    var previousBytes = new byte[12_345];
    var nextBytes = new byte[12_678];
    for (var n = 0; n < previousBytes.Length; n++) previousBytes[n] = (byte)(n % 251);
    for (var n = 0; n < nextBytes.Length; n++) nextBytes[n] = (byte)(n % 239);
    File.WriteAllBytes(previousSetup, previousBytes);
    File.WriteAllBytes(nextSetup, nextBytes);
    var prevHash = Convert.ToHexString(SHA256.HashData(previousBytes)).ToLowerInvariant();
    var nextHash = Convert.ToHexString(SHA256.HashData(nextBytes)).ToLowerInvariant();
    var prevAppHash = new string('1', 64);
    var nextAppHash = new string('2', 64);
    var prevHostHash = new string('3', 64);
    var nextHostHash = new string('4', 64);
    var prevRendererHash = new string('5', 64);
    var nextRendererHash = new string('6', 64);
    var prevSupervisorHash = new string('7', 64);
    var nextSupervisorHash = new string('8', 64);
    var rollbackAt = new DateTimeOffset(2026, 11, 14, 9, 0, 0, TimeSpan.Zero);
    var previousRelease = new StableUpdateManifestVerifier.VerifiedRelease(
        new Version(0, 24, 36, 0), 40,
        new Uri("https://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.36/previous.exe"),
        previousBytes.Length, prevHash, rollbackAt.AddDays(7), false, "",
        ApplicationSha256: prevAppHash, NativeHostSha256: prevHostHash,
        RendererSha256: prevRendererHash, SupervisorSha256: prevSupervisorHash);
    var targetRelease = new StableUpdateManifestVerifier.VerifiedRelease(
        new Version(0, 24, 37, 0), 41,
        new Uri("https://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.37/new.exe"),
        nextBytes.Length, nextHash, rollbackAt.AddDays(7), false, "",
        ApplicationSha256: nextAppHash, NativeHostSha256: nextHostHash,
        RendererSha256: nextRendererHash, SupervisorSha256: nextSupervisorHash);
    var pendingCacheRoot = Path.Combine(rollbackFixtureRoot, "pending-cache");
    var pendingTargetPath = StableUpdatePackageStager.GetPendingPackagePath(
        pendingCacheRoot, targetRelease);
    var pendingDifferentHashPath = StableUpdatePackageStager.GetPendingPackagePath(
        pendingCacheRoot, targetRelease with { Sha256 = prevHash });
    Test(pendingTargetPath.StartsWith(
             Path.GetFullPath(pendingCacheRoot) + Path.DirectorySeparatorChar,
             StringComparison.OrdinalIgnoreCase) &&
         pendingTargetPath.EndsWith(
             $"CELIKOM-0.24.37-41-{nextHash}.exe", StringComparison.Ordinal) &&
         pendingTargetPath != pendingDifferentHashPath,
         "W140 pending package cache is bound to exact signed version, sequence and SHA-256");
    var testManifestPublicKeySha256 = new string('b', 64);
    var launchTransaction = Guid.NewGuid();
    var launchPath = Path.Combine(rollbackRoot, "target-verified-setup.exe");
    var launchRecord = new StableUpdateRollbackJournal.Record(
        3, launchTransaction, StableUpdateRollbackJournal.Phase.InstallerStarted,
        previousRelease.Version.ToString(4), targetRelease.Version.ToString(4),
        previousRelease.Sha256, targetRelease.Sha256, testManifestPublicKeySha256,
        previousRelease.PackageSize, previousRelease.Sequence, targetRelease.Sequence,
        rollbackAt.AddMinutes(10).ToUnixTimeSeconds(), 0, false, false, "",
        prevAppHash, nextAppHash, prevHostHash, nextHostHash,
        prevRendererHash, nextRendererHash, prevSupervisorHash, nextSupervisorHash,
        TargetSize: targetRelease.PackageSize);
    Test(AppUpdateManager.IsManifestLaunchRecordValid(
            launchRecord, launchTransaction, launchPath, launchPath,
            targetRelease, testManifestPublicKeySha256),
         "W155 final installer launch accepts only the exact journaled transaction and signed payload");
    Test(!AppUpdateManager.IsManifestLaunchRecordValid(
            launchRecord, Guid.NewGuid(), launchPath, launchPath,
            targetRelease, testManifestPublicKeySha256) &&
         !AppUpdateManager.IsManifestLaunchRecordValid(
            launchRecord with { TargetNativeHostSha256 = prevHostHash },
            launchTransaction, launchPath, launchPath,
            targetRelease, testManifestPublicKeySha256) &&
         !AppUpdateManager.IsManifestLaunchRecordValid(
            launchRecord with { ManifestPublicKeySha256 = new string('c', 64) },
            launchTransaction, launchPath, launchPath,
            targetRelease, testManifestPublicKeySha256),
         "W155 final installer launch rejects a different transaction, payload hash or signing key");

    var verifiedImages = 0;

    // W155: simulate replacement of the source after the caller's verifier
    // returns but before the durable rollback snapshot is copied.
    var racedPrevious = Path.Combine(rollbackFixtureRoot, "previous-race.exe");
    File.WriteAllBytes(racedPrevious, previousBytes);
    var raceRoot = Path.Combine(rollbackFixtureRoot, "rollback-copy-race");
    var racedCopyRejected = false;
    try
    {
        StableUpdateRollbackJournal.PrepareCore(
            raceRoot, previousRelease, racedPrevious, targetRelease, nextSetup,
            testManifestPublicKeySha256, previousRelease.Version, rollbackAt,
            hasSession: true, nativeWasInstalled: true,
            (file, expected) =>
            {
                if (string.Equals(Path.GetFullPath(file), Path.GetFullPath(racedPrevious),
                    StringComparison.OrdinalIgnoreCase))
                {
                    var changed = previousBytes.ToArray();
                    changed[0] ^= 0x5A;
                    File.WriteAllBytes(racedPrevious, changed);
                }
            }, sessionIdentitySha256: new string('d', 64));
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_IMAGE_COPY_HASH_MISMATCH")
    { racedCopyRejected = true; }
    Test(racedCopyRejected &&
         !File.Exists(Path.Combine(raceRoot, "stable-update-rollback.dpapi")),
         "W155 a source replaced after verification cannot enter the DPAPI rollback snapshot");

    var corruptJournalRoot = Path.Combine(rollbackFixtureRoot, "corrupt-journal");
    Directory.CreateDirectory(corruptJournalRoot);
    File.WriteAllBytes(Path.Combine(corruptJournalRoot, "stable-update-rollback.dpapi"),
        new byte[] { 0x01 });
    var corruptJournalRejected = false;
    try { StableUpdateRollbackJournal.Read(corruptJournalRoot); }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_RECORD_INVALID")
    { corruptJournalRejected = true; }
    Test(corruptJournalRejected,
        "W155 an existing truncated DPAPI journal is corruption, never an absent first-install record");
    void VerifySyntheticSetup(string file,
        StableUpdateManifestVerifier.VerifiedRelease expected)
    {
        Test(new FileInfo(file).Length == expected.PackageSize &&
             Convert.ToHexString(SHA256.HashData(File.ReadAllBytes(file)))
                .Equals(expected.Sha256, StringComparison.OrdinalIgnoreCase),
             "W109 verified rollback snapshot/installer matches signed manifest hash");
        Test(expected.ApplicationSha256.Length == 64 &&
             expected.NativeHostSha256.Length == 64 &&
             expected.RendererSha256.Length == 64 &&
             expected.SupervisorSha256.Length == 64,
             "W114 previous/target rollback release preserves all four signed payload hashes");
        verifiedImages++;
    }
    var tx = StableUpdateRollbackJournal.PrepareCore(
        rollbackRoot, previousRelease, previousSetup, targetRelease, nextSetup,
        testManifestPublicKeySha256, previousRelease.Version, rollbackAt,
        hasSession: true, nativeWasInstalled: true, VerifySyntheticSetup,
        sessionIdentitySha256: new string('d', 64));
    Test(tx.State == StableUpdateRollbackJournal.Phase.Prepared &&
         tx.RollbackAttempts == 0 && verifiedImages == 4 &&
         tx.SessionIdentitySha256 == new string('d', 64) && tx.Schema == 3 &&
         tx.PreviousApplicationSha256 == prevAppHash &&
         tx.TargetApplicationSha256 == nextAppHash &&
         tx.PreviousNativeHostSha256 == prevHostHash &&
         tx.TargetNativeHostSha256 == nextHostHash &&
         tx.PreviousRendererSha256 == prevRendererHash &&
         tx.TargetRendererSha256 == nextRendererHash &&
         tx.PreviousSupervisorSha256 == prevSupervisorHash &&
         tx.TargetSupervisorSha256 == nextSupervisorHash &&
         StableUpdateRollbackJournal.Read(rollbackRoot) == tx,
         "W115 DPAPI journal retains byte-identical previous and target signed installers");
    bool prematureLastKnownGoodDenied = false;
    try
    {
        StableUpdateRollbackJournal.GetLastKnownGoodCore(
            rollbackRoot, testManifestPublicKeySha256, VerifySyntheticSetup);
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_LAST_KNOWN_GOOD_NOT_READY")
    { prematureLastKnownGoodDenied = true; }
    Test(prematureLastKnownGoodDenied,
        "W115 prepared or in-progress update cannot seed the next rollback base");

    bool missingPayloadDenied = false;
    try
    {
        StableUpdateRollbackJournal.PrepareCore(
            Path.Combine(rollbackFixtureRoot, "missing-payload"),
            previousRelease with { ApplicationSha256 = "" }, previousSetup,
            targetRelease, nextSetup, testManifestPublicKeySha256, previousRelease.Version,
            rollbackAt, true, true, VerifySyntheticSetup,
            sessionIdentitySha256: new string('d', 64));
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_PLAN_INVALID")
    { missingPayloadDenied = true; }
    Test(missingPayloadDenied,
        "W112 rollback journal cannot be prepared from a release without signed payload identity");

    bool missingPreviousSupervisorDenied = false;
    try
    {
        StableUpdateRollbackJournal.PrepareCore(
            Path.Combine(rollbackFixtureRoot, "missing-previous-supervisor"),
            previousRelease with { SupervisorSha256 = "" }, previousSetup,
            targetRelease, nextSetup, testManifestPublicKeySha256, previousRelease.Version,
            rollbackAt, true, true, VerifySyntheticSetup,
            sessionIdentitySha256: new string('d', 64));
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_PLAN_INVALID")
    { missingPreviousSupervisorDenied = true; }
    Test(missingPreviousSupervisorDenied,
        "W114 previous rollback release without signed supervisor hash is refused");

    bool missingTargetSupervisorDenied = false;
    try
    {
        StableUpdateRollbackJournal.PrepareCore(
            Path.Combine(rollbackFixtureRoot, "missing-target-supervisor"),
            previousRelease, previousSetup,
            targetRelease with { SupervisorSha256 = "" }, nextSetup,
            testManifestPublicKeySha256, previousRelease.Version, rollbackAt, true, true,
            VerifySyntheticSetup,
            sessionIdentitySha256: new string('d', 64));
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_PLAN_INVALID")
    { missingTargetSupervisorDenied = true; }
    Test(missingTargetSupervisorDenied,
        "W114 target release without signed supervisor hash is refused");

    bool overlappingDenied = false;
    try
    {
        StableUpdateRollbackJournal.PrepareCore(rollbackRoot, previousRelease,
            previousSetup, targetRelease, nextSetup, testManifestPublicKeySha256,
            previousRelease.Version, rollbackAt, true, true, VerifySyntheticSetup,
            sessionIdentitySha256: new string('d', 64));
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_PENDING_EXISTS")
    { overlappingDenied = true; }
    Test(overlappingDenied, "W109 overlapping update cannot overwrite last-known-good snapshot");
    tx = StableUpdateRollbackJournal.Advance(rollbackRoot, tx.Id,
        StableUpdateRollbackJournal.Phase.Prepared,
        StableUpdateRollbackJournal.Phase.InstallerStarted);
    var noneHealthy = new StableUpdateRollbackJournal.HealthEvidence(
        ExactVerifiedNewExe: true, BridgeResponds: false,
        SessionPreserved: false, NativeIntegrationConsistent: false);
    Test(StableUpdateRollbackJournal.Decide(tx, noneHealthy, rollbackAt.AddMinutes(1)) ==
         StableUpdateRollbackJournal.Decision.Wait &&
         StableUpdateRollbackJournal.Decide(tx,
             new StableUpdateRollbackJournal.HealthEvidence(true, true, true, true),
             rollbackAt.AddMinutes(1)) == StableUpdateRollbackJournal.Decision.Wait,
         "W109 mere installer start is never enough even with optimistic health flags");
    tx = StableUpdateRollbackJournal.Advance(rollbackRoot, tx.Id,
        StableUpdateRollbackJournal.Phase.InstallerStarted,
        StableUpdateRollbackJournal.Phase.NewAppObserved);
    Test(StableUpdateRollbackJournal.Decide(tx,
        new StableUpdateRollbackJournal.HealthEvidence(true, true, true, false),
        rollbackAt.AddMinutes(2)) == StableUpdateRollbackJournal.Decision.Wait,
        "W109 native integration status must be verified before successful upgrade");
    Test(StableUpdateRollbackJournal.Decide(tx,
        new StableUpdateRollbackJournal.HealthEvidence(true, true, true, true),
        rollbackAt.AddMinutes(2)) == StableUpdateRollbackJournal.Decision.AcceptNewVersion,
        "W109 signed new EXE + bridge + DPAPI + native checks all required");
    bool fakeHealthBlocked = false;
    try
    {
        StableUpdateRollbackJournal.Advance(rollbackRoot, tx.Id,
            StableUpdateRollbackJournal.Phase.NewAppObserved,
            StableUpdateRollbackJournal.Phase.Healthy);
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_TRANSITION_DENIED")
    { fakeHealthBlocked = true; }
    Test(fakeHealthBlocked, "W109 generic phase change cannot forge health acceptance");
    bool deniedMissingNativeHealth = false;
    try
    {
        StableUpdateRollbackJournal.ConfirmNewAppHealthy(rollbackRoot, tx.Id,
            new StableUpdateRollbackJournal.HealthEvidence(true, true, true, false),
            rollbackAt.AddMinutes(2));
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_HEALTH_NOT_PROVEN")
    { deniedMissingNativeHealth = true; }
    Test(deniedMissingNativeHealth, "W109 health acceptance requires all prior-state evidence");
    var acceptedRoot = Path.Combine(rollbackFixtureRoot, "rollback-happy");
    var accepted = StableUpdateRollbackJournal.PrepareCore(
        acceptedRoot, previousRelease, previousSetup, targetRelease, nextSetup,
        testManifestPublicKeySha256, previousRelease.Version, rollbackAt,
        hasSession: true, nativeWasInstalled: true, VerifySyntheticSetup,
        sessionIdentitySha256: new string('d', 64));
    accepted = StableUpdateRollbackJournal.Advance(acceptedRoot, accepted.Id,
        StableUpdateRollbackJournal.Phase.Prepared,
        StableUpdateRollbackJournal.Phase.InstallerStarted);
    accepted = StableUpdateRollbackJournal.Advance(acceptedRoot, accepted.Id,
        StableUpdateRollbackJournal.Phase.InstallerStarted,
        StableUpdateRollbackJournal.Phase.NewAppObserved);
    accepted = StableUpdateRollbackJournal.ConfirmNewAppHealthy(acceptedRoot,
        accepted.Id,
        new StableUpdateRollbackJournal.HealthEvidence(true, true, true, true),
        rollbackAt.AddMinutes(2));
    var acceptedSnapshot = Path.Combine(acceptedRoot, accepted.Id.ToString("N"));
    Test(accepted.State == StableUpdateRollbackJournal.Phase.Healthy &&
         StableUpdateRollbackJournal.Read(acceptedRoot).State ==
             StableUpdateRollbackJournal.Phase.Healthy,
         "W109 only explicitly verified signed app health closes transaction");
    var cachedTarget = StableUpdateRollbackJournal.GetLastKnownGoodCore(
        acceptedRoot, testManifestPublicKeySha256, VerifySyntheticSetup);
    Test(cachedTarget.Release.Version == targetRelease.Version &&
         cachedTarget.Release.Sequence == targetRelease.Sequence &&
         cachedTarget.Release.PackageSize == targetRelease.PackageSize &&
         cachedTarget.Release.SupervisorSha256 == nextSupervisorHash &&
         cachedTarget.LastAcceptedSequence == targetRelease.Sequence &&
         Path.GetFileName(cachedTarget.InstallerPath) == "target-verified-setup.exe" &&
         File.ReadAllBytes(cachedTarget.InstallerPath).SequenceEqual(nextBytes),
         "W115 only a healthy update exposes its exact manifest-verified target installer as last known good");

    var cachedTargetBytes = File.ReadAllBytes(cachedTarget.InstallerPath);
    var damagedTargetBytes = cachedTargetBytes.ToArray();
    damagedTargetBytes[31] ^= 1;
    File.WriteAllBytes(cachedTarget.InstallerPath, damagedTargetBytes);
    bool damagedLastKnownGoodDenied = false;
    try
    {
        StableUpdateRollbackJournal.GetLastKnownGoodCore(
            acceptedRoot, testManifestPublicKeySha256, VerifySyntheticSetup);
    }
    catch (Exception e) when (e is IOException ||
        e.Message.StartsWith("W15_TEST_FAILED", StringComparison.Ordinal))
    { damagedLastKnownGoodDenied = true; }
    File.WriteAllBytes(cachedTarget.InstallerPath, cachedTargetBytes);
    Test(damagedLastKnownGoodDenied,
        "W115 a tampered cached current installer cannot seed a later rollback");

    var thirdRelease = new StableUpdateManifestVerifier.VerifiedRelease(
        new Version(0, 24, 38, 0), 42,
        new Uri("https://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.38/new.exe"),
        previousBytes.Length, prevHash, rollbackAt.AddDays(8), false, "",
        ApplicationSha256: new string('7', 64),
        NativeHostSha256: new string('8', 64),
        RendererSha256: new string('9', 64),
        SupervisorSha256: new string('a', 64));
    var nextTransaction = StableUpdateRollbackJournal.PrepareCore(
        acceptedRoot, cachedTarget.Release, cachedTarget.InstallerPath,
        thirdRelease, previousSetup,
        testManifestPublicKeySha256, targetRelease.Version, rollbackAt.AddHours(1),
        hasSession: true, nativeWasInstalled: true, VerifySyntheticSetup,
        sessionIdentitySha256: new string('d', 64));
    var nextSnapshot = Path.Combine(acceptedRoot, nextTransaction.Id.ToString("N"));
    Test(nextTransaction.State == StableUpdateRollbackJournal.Phase.Prepared &&
         nextTransaction.Id != accepted.Id &&
         StableUpdateRollbackJournal.Read(acceptedRoot).Id == nextTransaction.Id &&
         !Directory.Exists(acceptedSnapshot) &&
         Directory.Exists(nextSnapshot) &&
         File.Exists(Path.Combine(nextSnapshot, "previous-verified-setup.exe")) &&
         File.Exists(Path.Combine(nextSnapshot, "target-verified-setup.exe")),
         "W115 durable new transaction rotates the obsolete snapshot only after copying both verified installers");
    Test(StableUpdateRollbackJournal.Decide(tx, noneHealthy, rollbackAt.AddMinutes(11)) ==
         StableUpdateRollbackJournal.Decision.RequestRollback,
        "W109 timeout requests exact last-known-good package instead of fake success");
    tx = StableUpdateRollbackJournal.Advance(rollbackRoot, tx.Id,
        StableUpdateRollbackJournal.Phase.NewAppObserved,
        StableUpdateRollbackJournal.Phase.RollbackNeeded);
    var beforeReverify = verifiedImages;
    var retained = StableUpdateRollbackJournal.VerifiedPreviousInstallerCore(
        rollbackRoot, tx.Id, testManifestPublicKeySha256, VerifySyntheticSetup);
    Test(File.Exists(retained) && verifiedImages == beforeReverify + 1,
        "W109 previous installer re-verified immediately before rollback");
    var corrupted = File.ReadAllBytes(retained);
    corrupted[31] ^= 1;
    File.WriteAllBytes(retained, corrupted);
    bool corruptedRollbackRefused = false;
    try
    {
        StableUpdateRollbackJournal.VerifiedPreviousInstallerCore(
            rollbackRoot, tx.Id, testManifestPublicKeySha256, VerifySyntheticSetup);
    }
    catch (Exception e) when (e.Message.StartsWith("W15_TEST_FAILED",
        StringComparison.Ordinal) || e is IOException)
    { corruptedRollbackRefused = true; }
    Test(corruptedRollbackRefused, "W109 tampered retained rollback image cannot be used");
    tx = StableUpdateRollbackJournal.Advance(rollbackRoot, tx.Id,
        StableUpdateRollbackJournal.Phase.RollbackNeeded,
        StableUpdateRollbackJournal.Phase.RollbackStarted);
    Test(tx.RollbackAttempts == 1 &&
         StableUpdateRollbackJournal.Decide(tx, noneHealthy,
             rollbackAt.AddHours(1)) == StableUpdateRollbackJournal.Decision.ManualRecovery,
         "W109 rollback is at-most-once; never create an automatic install loop");
    bool replayDenied = false;
    try
    {
        StableUpdateRollbackJournal.Advance(rollbackRoot, tx.Id,
            StableUpdateRollbackJournal.Phase.RollbackNeeded,
            StableUpdateRollbackJournal.Phase.RollbackStarted);
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_TRANSITION_DENIED")
    { replayDenied = true; }
    Test(replayDenied, "W109 repeated rollback request is refused");
    bool fakeRestoreDenied = false;
    try
    {
        StableUpdateRollbackJournal.Advance(rollbackRoot, tx.Id,
            StableUpdateRollbackJournal.Phase.RollbackStarted,
            StableUpdateRollbackJournal.Phase.Restored);
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_TRANSITION_DENIED")
    { fakeRestoreDenied = true; }
    Test(fakeRestoreDenied, "W109 arbitrary phase transition cannot forge restored app health");
    bool missingSessionDenied = false;
    try
    {
        StableUpdateRollbackJournal.ConfirmPreviousRestored(rollbackRoot, tx.Id,
            new StableUpdateRollbackJournal.HealthEvidence(true, true, false, true));
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_RESTORE_NOT_PROVEN")
    { missingSessionDenied = true; }
    Test(missingSessionDenied, "W109 rollback confirmation must preserve encrypted login");
    tx = StableUpdateRollbackJournal.ConfirmPreviousRestored(rollbackRoot, tx.Id,
        new StableUpdateRollbackJournal.HealthEvidence(true, true, true, true));
    Test(tx.State == StableUpdateRollbackJournal.Phase.Restored,
        "W109 verified previous EXE, bridge, session and native state finish recovery");

    var restoredLkgRoot = Path.Combine(rollbackFixtureRoot, "rollback-restored-lkg");
    var restoredLkg = StableUpdateRollbackJournal.PrepareCore(
        restoredLkgRoot, previousRelease, previousSetup, targetRelease, nextSetup,
        testManifestPublicKeySha256, previousRelease.Version, rollbackAt,
        hasSession: true, nativeWasInstalled: true, VerifySyntheticSetup,
        sessionIdentitySha256: new string('d', 64));
    restoredLkg = StableUpdateRollbackJournal.Advance(restoredLkgRoot, restoredLkg.Id,
        StableUpdateRollbackJournal.Phase.Prepared,
        StableUpdateRollbackJournal.Phase.InstallerStarted);
    restoredLkg = StableUpdateRollbackJournal.Advance(restoredLkgRoot, restoredLkg.Id,
        StableUpdateRollbackJournal.Phase.InstallerStarted,
        StableUpdateRollbackJournal.Phase.RollbackNeeded);
    restoredLkg = StableUpdateRollbackJournal.BeginRollback(
        restoredLkgRoot, restoredLkg.Id, rollbackAt.AddMinutes(12));
    restoredLkg = StableUpdateRollbackJournal.ConfirmPreviousRestored(
        restoredLkgRoot, restoredLkg.Id,
        new StableUpdateRollbackJournal.HealthEvidence(true, true, true, true));
    var restoredPackage = StableUpdateRollbackJournal.GetLastKnownGoodCore(
        restoredLkgRoot, testManifestPublicKeySha256, VerifySyntheticSetup);
    Test(restoredLkg.State == StableUpdateRollbackJournal.Phase.Restored &&
         restoredPackage.Release.Version == previousRelease.Version &&
         restoredPackage.Release.Sequence == previousRelease.Sequence &&
         restoredPackage.LastAcceptedSequence == targetRelease.Sequence &&
         Path.GetFileName(restoredPackage.InstallerPath) == "previous-verified-setup.exe" &&
         File.ReadAllBytes(restoredPackage.InstallerPath).SequenceEqual(previousBytes),
         "W115 a verified rollback restores the previous package as the next last-known-good base");

    var bootstrapRoot = Path.Combine(rollbackFixtureRoot, "rollback-bootstrap");
    var bootstrapPayloadRoot = Path.Combine(rollbackFixtureRoot, "bootstrap-payload");
    Directory.CreateDirectory(bootstrapPayloadRoot);
    var bootstrapAppBytes = Encoding.UTF8.GetBytes("signed-celikom-app-payload");
    var bootstrapHostBytes = Encoding.UTF8.GetBytes("signed-native-host-payload");
    var bootstrapRendererBytes = Encoding.UTF8.GetBytes("signed-renderer-payload");
    var bootstrapSupervisorBytes = Encoding.UTF8.GetBytes("signed-supervisor-payload");
    var bootstrapApp = Path.Combine(bootstrapPayloadRoot, "CELIKOM.Companion.exe");
    var bootstrapHost = Path.Combine(bootstrapPayloadRoot, "host.cjs");
    var bootstrapRenderer = Path.Combine(bootstrapPayloadRoot, "renderer.js");
    var bootstrapSupervisor = Path.Combine(bootstrapPayloadRoot, "CELIKOM.UpdateSupervisor.exe");
    File.WriteAllBytes(bootstrapApp, bootstrapAppBytes);
    File.WriteAllBytes(bootstrapHost, bootstrapHostBytes);
    File.WriteAllBytes(bootstrapRenderer, bootstrapRendererBytes);
    File.WriteAllBytes(bootstrapSupervisor, bootstrapSupervisorBytes);
    string HashBytes(byte[] bytes) =>
        Convert.ToHexString(SHA256.HashData(bytes)).ToLowerInvariant();
    var seededRelease = new StableUpdateManifestVerifier.VerifiedRelease(
        new Version(0, 24, 36, 0), 40,
        new Uri("https://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.36/CELIKOM-Windows-0.24.36.exe"),
        previousBytes.Length, prevHash, rollbackAt.AddDays(-10), false, "",
        ApplicationSha256: HashBytes(bootstrapAppBytes),
        NativeHostSha256: HashBytes(bootstrapHostBytes),
        RendererSha256: HashBytes(bootstrapRendererBytes),
        SupervisorSha256: HashBytes(bootstrapSupervisorBytes));
    var seeded = StableUpdateRollbackJournal.SeedInitialLastKnownGoodCore(
        bootstrapRoot, seededRelease, previousSetup, testManifestPublicKeySha256,
        new Version(0, 24, 36, 0), bootstrapApp, bootstrapHost,
        bootstrapRenderer, bootstrapSupervisor, rollbackAt,
        VerifySyntheticSetup,
        (file, hash) => StableUpdatePayloadVerifier.MatchesFile(file, hash));
    var seededSnapshot = Path.Combine(bootstrapRoot, seeded.Id.ToString("N"));
    var seededPackage = StableUpdateRollbackJournal.GetLastKnownGoodCore(
        bootstrapRoot, testManifestPublicKeySha256, VerifySyntheticSetup);
    Test(seeded.State == StableUpdateRollbackJournal.Phase.Seeded &&
         seeded.RollbackAttempts == 0 &&
         seeded.PreviousVersion == "0.0.0.0" &&
         seeded.PreviousSequence == 0 &&
         seededPackage.Release.Version == seededRelease.Version &&
         seededPackage.Release.Sequence == seededRelease.Sequence &&
         Path.GetFileName(seededPackage.InstallerPath) == "target-verified-setup.exe" &&
         File.ReadAllBytes(seededPackage.InstallerPath).SequenceEqual(previousBytes),
         "W116 first signed install seeds an exact durable LKG package without inventing a previous release");

     bool bootstrapWrongPackageNameDenied = false;
     try
     {
         StableUpdateRollbackJournal.SeedInitialLastKnownGoodCore(
             Path.Combine(rollbackFixtureRoot, "rollback-bootstrap-wrong-name"),
             seededRelease with
             {
                 PackageUri = new Uri("https://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.36/wrong.exe")
             },
             previousSetup, testManifestPublicKeySha256,
             new Version(0, 24, 36, 0), bootstrapApp, bootstrapHost,
             bootstrapRenderer, bootstrapSupervisor, rollbackAt,
             VerifySyntheticSetup,
             (file, hash) => StableUpdatePayloadVerifier.MatchesFile(file, hash));
     }
     catch (IOException e) when (e.Message == "STABLE_ROLLBACK_BOOTSTRAP_PLAN_INVALID")
     { bootstrapWrongPackageNameDenied = true; }
     Test(bootstrapWrongPackageNameDenied,
         "W155 LKG bootstrap rejects any package name other than the exact CELIKOM versioned installer");

    bool bootstrapPayloadMismatchDenied = false;
    File.AppendAllText(bootstrapRenderer, "tampered");
    try
    {
        StableUpdateRollbackJournal.SeedInitialLastKnownGoodCore(
            Path.Combine(rollbackFixtureRoot, "rollback-bootstrap-tampered"),
            seededRelease, previousSetup, testManifestPublicKeySha256,
            new Version(0, 24, 36, 0), bootstrapApp, bootstrapHost,
            bootstrapRenderer, bootstrapSupervisor, rollbackAt,
            VerifySyntheticSetup,
            (file, hash) => StableUpdatePayloadVerifier.MatchesFile(file, hash));
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_BOOTSTRAP_PAYLOAD_MISMATCH")
    { bootstrapPayloadMismatchDenied = true; }
    File.WriteAllBytes(bootstrapRenderer, bootstrapRendererBytes);
    Test(bootstrapPayloadMismatchDenied,
        "W116 mismatched installed payload cannot seed an initial rollback package");

    bool bootstrapOverwriteDenied = false;
    try
    {
        StableUpdateRollbackJournal.SeedInitialLastKnownGoodCore(
            bootstrapRoot, seededRelease, previousSetup, testManifestPublicKeySha256,
            new Version(0, 24, 36, 0), bootstrapApp, bootstrapHost,
            bootstrapRenderer, bootstrapSupervisor, rollbackAt,
            VerifySyntheticSetup,
            (file, hash) => StableUpdatePayloadVerifier.MatchesFile(file, hash));
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_BOOTSTRAP_ALREADY_INITIALIZED")
    { bootstrapOverwriteDenied = true; }
    Test(bootstrapOverwriteDenied,
        "W116 bootstrap never overwrites an existing rollback journal");

    var seedNext = StableUpdateRollbackJournal.PrepareCore(
        bootstrapRoot, seededPackage.Release, seededPackage.InstallerPath,
        targetRelease, nextSetup, testManifestPublicKeySha256, seededRelease.Version,
        rollbackAt.AddHours(1), hasSession: false, nativeWasInstalled: false,
        VerifySyntheticSetup);
    Test(seedNext.State == StableUpdateRollbackJournal.Phase.Prepared &&
         !Directory.Exists(seededSnapshot) &&
         File.Exists(Path.Combine(bootstrapRoot, seedNext.Id.ToString("N"),
             "previous-verified-setup.exe")),
         "W116 first seeded package becomes the exact previous installer for the first signed update");

    // W222 manual repair after a failed Supervisor READY transaction.
    var repairRelease = seededRelease with
    {
        Version = new Version(0, 24, 38, 0),
        Sequence = targetRelease.Sequence + 1,
        PackageUri = new Uri("https://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.38/CELIKOM-Windows-0.24.38.exe")
    };
    bool CanRepair(StableUpdateRollbackJournal.Record old, long sequence, Version version) =>
        StableUpdateRollbackJournal.CanReseedAfterManualUpgrade(old, version, sequence,
            testManifestPublicKeySha256);
    Test(!CanRepair(seedNext, repairRelease.Sequence, repairRelease.Version),
        "W222 active Prepared transaction cannot be superseded by manual bootstrap");
    var failedUpdate = StableUpdateRollbackJournal.Advance(
        bootstrapRoot, seedNext.Id, StableUpdateRollbackJournal.Phase.Prepared,
        StableUpdateRollbackJournal.Phase.ManualRecovery);
    Test(!CanRepair(failedUpdate, repairRelease.Sequence, targetRelease.Version) &&
         !CanRepair(failedUpdate, targetRelease.Sequence, repairRelease.Version),
         "W222 failed version and consumed sequence cannot be replayed");
    var oldJournal = File.ReadAllBytes(Path.Combine(bootstrapRoot, "stable-update-rollback.dpapi"));
    var repairedSeed = StableUpdateRollbackJournal.SeedInitialLastKnownGoodCore(
        bootstrapRoot, repairRelease, previousSetup, testManifestPublicKeySha256,
        repairRelease.Version, bootstrapApp, bootstrapHost, bootstrapRenderer,
        bootstrapSupervisor, rollbackAt, VerifySyntheticSetup,
        (file, hash) => StableUpdatePayloadVerifier.MatchesFile(file, hash));
    var repairedLkg = StableUpdateRollbackJournal.GetLastKnownGoodCore(
        bootstrapRoot, testManifestPublicKeySha256, VerifySyntheticSetup);
    Test(repairedSeed.State == StableUpdateRollbackJournal.Phase.Seeded &&
         repairedLkg.Release.Version == repairRelease.Version &&
         repairedLkg.LastAcceptedSequence == repairRelease.Sequence &&
         File.ReadAllBytes(Path.Combine(bootstrapRoot, repairedSeed.Id.ToString("N"),
             "superseded-rollback.dpapi")).SequenceEqual(oldJournal),
         "W222 verified strictly newer manual repair seeds exact new LKG and preserves failed journal");


    // W226: a failed Supervisor health witness must not prevent a *later*,
    // strictly newer signed release. No old installer is executed or journal erased.
    var failedOnlyRoot = Path.Combine(rollbackFixtureRoot, "failed-no-downgrade");
    var failedOnly = StableUpdateRollbackJournal.PrepareCore(
        failedOnlyRoot, previousRelease, previousSetup, targetRelease, nextSetup,
        testManifestPublicKeySha256, previousRelease.Version, rollbackAt,
        hasSession: true, nativeWasInstalled: true, VerifySyntheticSetup,
        sessionIdentitySha256: new string('d', 64));
    failedOnly = StableUpdateRollbackJournal.Advance(failedOnlyRoot, failedOnly.Id,
        StableUpdateRollbackJournal.Phase.Prepared,
        StableUpdateRollbackJournal.Phase.InstallerStarted);
    Test(!StableUpdateRollbackJournal.TryExpireStaleWithoutDowngrade(
             failedOnlyRoot, testManifestPublicKeySha256, previousRelease,
             rollbackAt.AddMinutes(5)) &&
         !StableUpdateRollbackJournal.TryExpireStaleWithoutDowngrade(
             failedOnlyRoot, new string('f', 64), previousRelease,
             rollbackAt.AddMinutes(11)) &&
         !StableUpdateRollbackJournal.TryExpireStaleWithoutDowngrade(
             failedOnlyRoot, testManifestPublicKeySha256,
             previousRelease with { ApplicationSha256 = nextAppHash },
             rollbackAt.AddMinutes(11)) &&
         StableUpdateRollbackJournal.Read(failedOnlyRoot).State ==
             StableUpdateRollbackJournal.Phase.InstallerStarted,
         "W226 stale ticket cannot expire early or with wrong signer or installed payload");
    Test(StableUpdateRollbackJournal.TryExpireStaleWithoutDowngrade(
             failedOnlyRoot, testManifestPublicKeySha256, previousRelease,
             rollbackAt.AddMinutes(11)) &&
         !StableUpdateRollbackJournal.TryExpireStaleWithoutDowngrade(
             failedOnlyRoot, testManifestPublicKeySha256, previousRelease,
             rollbackAt.AddMinutes(12)),
         "W226 expired signed installation ticket becomes terminal without downgrade");
    failedOnly = StableUpdateRollbackJournal.Read(failedOnlyRoot);
    var failedCiphertext = File.ReadAllBytes(Path.Combine(failedOnlyRoot,
        "stable-update-rollback.dpapi"));
    Test(StableUpdateRollbackJournal.IsVerifiedRecoveryImage(
             failedOnly, previousRelease, testManifestPublicKeySha256) &&
         StableUpdateRollbackJournal.IsVerifiedRecoveryImage(
             failedOnly, targetRelease, testManifestPublicKeySha256) &&
         !StableUpdateRollbackJournal.IsVerifiedRecoveryImage(
             failedOnly, previousRelease with { Sequence = targetRelease.Sequence },
             testManifestPublicKeySha256) &&
         !StableUpdateRollbackJournal.IsVerifiedRecoveryImage(
             failedOnly, previousRelease with { ApplicationSha256 = nextAppHash },
             testManifestPublicKeySha256) &&
         !StableUpdateRollbackJournal.IsVerifiedRecoveryImage(
             failedOnly, previousRelease, new string('f', 64)),
         "W226 recovery accepts only current signed previous/target bytes and original signer");
    var recoveryBase = StableUpdateRollbackJournal.GetVerifiedManualRecoveryBaseCore(
        failedOnlyRoot, testManifestPublicKeySha256, previousRelease, VerifySyntheticSetup);
    Test(recoveryBase.Release.Version == previousRelease.Version &&
         recoveryBase.LastAcceptedSequence == targetRelease.Sequence,
         "W226 failed sequence stays consumed but exact installed image can be a new upgrade base");
    var afterFailure = targetRelease with
    {
        Version = new Version(0, 24, 38, 0),
        Sequence = targetRelease.Sequence + 1
    };
    var replayBlocked = false;
    try
    {
        StableUpdateRollbackJournal.PrepareCore(failedOnlyRoot,
            recoveryBase.Release, recoveryBase.InstallerPath,
            targetRelease, nextSetup, testManifestPublicKeySha256,
            previousRelease.Version, rollbackAt, true, true, VerifySyntheticSetup,
            sessionIdentitySha256: new string('d', 64));
    }
    catch (IOException e) when (e.Message == "STABLE_ROLLBACK_PENDING_EXISTS")
    { replayBlocked = true; }
    Test(replayBlocked, "W226 failed target cannot be retried under the same signed sequence");
    var followup = StableUpdateRollbackJournal.PrepareCore(failedOnlyRoot,
        recoveryBase.Release, recoveryBase.InstallerPath,
        afterFailure, nextSetup, testManifestPublicKeySha256,
        previousRelease.Version, rollbackAt, true, true, VerifySyntheticSetup,
        sessionIdentitySha256: new string('d', 64));
    Test(followup.State == StableUpdateRollbackJournal.Phase.Prepared &&
         followup.RollbackAttempts == 0 &&
         File.ReadAllBytes(Path.Combine(failedOnlyRoot,
             followup.Id.ToString("N"), "superseded-manual-recovery.dpapi"))
             .SequenceEqual(failedCiphertext),
         "W226 next higher signed OTA supersedes failed ticket but retains original encrypted evidence");

    // W224: the owner observed a completed rollback that timed out and then
    // remained in ManualRecovery. Never silently retry the failed target; a
    // newer OTA is allowed only after the exact previous signed release,
    // preserved session and live native bridge have all been confirmed.
    var lateRoot = Path.Combine(rollbackFixtureRoot, "late-restoration");
    var late = StableUpdateRollbackJournal.PrepareCore(
        lateRoot, previousRelease, previousSetup, targetRelease, nextSetup,
        testManifestPublicKeySha256, previousRelease.Version, rollbackAt,
        hasSession: true, nativeWasInstalled: true, VerifySyntheticSetup,
        sessionIdentitySha256: new string('d', 64));
    late = StableUpdateRollbackJournal.Advance(lateRoot, late.Id,
        StableUpdateRollbackJournal.Phase.Prepared,
        StableUpdateRollbackJournal.Phase.InstallerStarted);
    late = StableUpdateRollbackJournal.Advance(lateRoot, late.Id,
        StableUpdateRollbackJournal.Phase.InstallerStarted,
        StableUpdateRollbackJournal.Phase.RollbackNeeded);
    late = StableUpdateRollbackJournal.BeginRollback(lateRoot, late.Id, rollbackAt);
    late = StableUpdateRollbackJournal.Advance(lateRoot, late.Id,
        StableUpdateRollbackJournal.Phase.RollbackStarted,
        StableUpdateRollbackJournal.Phase.ManualRecovery);
    var lateRaw = File.ReadAllBytes(Path.Combine(lateRoot, "stable-update-rollback.dpapi"));
    bool LateRestore(StableUpdateManifestVerifier.VerifiedRelease signedRelease,
        StableUpdateRollbackJournal.HealthEvidence evidence,
        Func<string, string, bool>? payloadMatches = null) =>
        StableUpdateRollbackJournal.TryConfirmLatePreviousRestoredCore(
            lateRoot, signedRelease, testManifestPublicKeySha256,
            previousRelease.Version, "application", "host", "renderer", "supervisor",
            evidence, VerifySyntheticSetup, payloadMatches ?? ((_, _) => true));
    var allHealthy = new StableUpdateRollbackJournal.HealthEvidence(true, true, true, true);
    Test(!LateRestore(targetRelease, allHealthy) &&
         !LateRestore(previousRelease, new(true, false, true, true)) &&
         !LateRestore(previousRelease, new(true, true, false, true)) &&
         !LateRestore(previousRelease, new(true, true, true, false)) &&
         !LateRestore(previousRelease with { Sequence = targetRelease.Sequence }, allHealthy) &&
         !LateRestore(previousRelease with { ApplicationSha256 = nextAppHash }, allHealthy) &&
         !LateRestore(previousRelease, allHealthy, (_, _) => false) &&
         StableUpdateRollbackJournal.Read(lateRoot).State ==
             StableUpdateRollbackJournal.Phase.ManualRecovery,
         "W224 unsigned/wrong version, stale bridge, session, native, payload or sequence cannot clear ManualRecovery");
    Test(LateRestore(previousRelease, allHealthy) &&
         StableUpdateRollbackJournal.Read(lateRoot).State ==
             StableUpdateRollbackJournal.Phase.Restored,
         "W224 exact previous signed installer and restored live health clear stale ManualRecovery");
    var latePackage = StableUpdateRollbackJournal.GetLastKnownGoodCore(
        lateRoot, testManifestPublicKeySha256, VerifySyntheticSetup);
    Test(latePackage.Release.Version == previousRelease.Version &&
         latePackage.LastAcceptedSequence == targetRelease.Sequence &&
         File.ReadAllBytes(Path.Combine(lateRoot, late.Id.ToString("N"),
             "late-restoration-original.dpapi")).SequenceEqual(lateRaw),
         "W224 consumed failed target floor and original encrypted rollback evidence survive repair");
    var lateNext = targetRelease with {
        Version = new Version(0, 24, 38, 0), Sequence = targetRelease.Sequence + 1
    };
    var lateNextTx = StableUpdateRollbackJournal.PrepareCore(
        lateRoot, latePackage.Release, latePackage.InstallerPath,
        lateNext, nextSetup, testManifestPublicKeySha256, previousRelease.Version,
        rollbackAt.AddMinutes(2), true, true, VerifySyntheticSetup,
        sessionIdentitySha256: new string('d', 64));
    Test(lateNextTx.State == StableUpdateRollbackJournal.Phase.Prepared &&
         File.ReadAllBytes(Path.Combine(lateRoot, lateNextTx.Id.ToString("N"),
             "superseded-manual-recovery.dpapi")).SequenceEqual(lateRaw),
         "W224 only a STRICTLY newer signed target can proceed with retained incident evidence");

    var dpapiJournal = Path.Combine(rollbackRoot, "stable-update-rollback.dpapi");
    var ciphertext = File.ReadAllBytes(dpapiJournal);
    // Mutate the authenticated ciphertext tail, not merely a DPAPI header
    // byte that Windows may ignore during decryption.
    ciphertext[^16] ^= 1;
    File.WriteAllBytes(dpapiJournal, ciphertext);
    bool tamperedJournalDenied = false;
    try { StableUpdateRollbackJournal.Read(rollbackRoot); }
    catch (IOException e) when (e.Message is "STABLE_ROLLBACK_RECORD_UNTRUSTED"
        or "STABLE_ROLLBACK_RECORD_INVALID")
    { tamperedJournalDenied = true; }
    Test(tamperedJournalDenied, "W109 encrypted rollback transaction rejects modification");
    // Isolate all W109 fixtures from legacy W15 SessionStore tests that
    // explicitly require the account folder to contain only session.dpapi.
    Directory.Delete(rollbackFixtureRoot, recursive: true);

    // W105: exact byte stream, SHA256 and signature all have to succeed
    // before a staged installer may ever be considered executable.
    var updateBytes = new byte[32_768];
    for (var j = 0; j < updateBytes.Length; j++)
        updateBytes[j] = (byte)(j % 251);
    var updateHash = Convert.ToHexString(SHA256.HashData(updateBytes)).ToLowerInvariant();
    var updateRelease = new StableUpdateManifestVerifier.VerifiedRelease(
        new Version(0, 24, 37, 0), 47,
        new Uri("https://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.37/CELIKOM-Windows-0.24.37.exe"),
        updateBytes.Length, updateHash, DateTimeOffset.UtcNow.AddDays(1),
        false, "Safe updater test",
        ApplicationSha256: new string('a', 64),
        NativeHostSha256: new string('b', 64),
        RendererSha256: new string('c', 64),
        SupervisorSha256: new string('d', 64));
    // W112: exact installed payload bytes must match the signed feed,
    // independently of the installer package hash and PE version metadata.
    var payloadFolder = Path.Combine(folder, "payload-fixture");
    Directory.CreateDirectory(payloadFolder);
    var payloadExe = Path.Combine(payloadFolder, "CELIKOM.Companion.exe");
    var payloadHost = Path.Combine(payloadFolder, "host.cjs");
    var payloadRenderer = Path.Combine(payloadFolder, "renderer.js");
    var payloadSupervisor = Path.Combine(payloadFolder, "CELIKOM.UpdateSupervisor.exe");
    File.WriteAllText(payloadExe, "signed-exe-payload-fixture");
    File.WriteAllText(payloadHost, "native-host-payload-fixture");
    File.WriteAllText(payloadRenderer, "renderer-payload-fixture");
    File.WriteAllText(payloadSupervisor, "supervisor-payload-fixture");
    var payloadExeHash = Convert.ToHexString(SHA256.HashData(File.ReadAllBytes(payloadExe))).ToLowerInvariant();
    var payloadHostHash = Convert.ToHexString(SHA256.HashData(File.ReadAllBytes(payloadHost))).ToLowerInvariant();
    var payloadRendererHash = Convert.ToHexString(SHA256.HashData(File.ReadAllBytes(payloadRenderer))).ToLowerInvariant();
    var payloadSupervisorHash = Convert.ToHexString(SHA256.HashData(File.ReadAllBytes(payloadSupervisor))).ToLowerInvariant();
    Test(StableUpdatePayloadVerifier.MatchesFile(payloadExe, payloadExeHash) &&
         StableUpdatePayloadVerifier.MatchesFile(payloadHost, payloadHostHash, 32_000_000) &&
         StableUpdatePayloadVerifier.MatchesFile(payloadRenderer, payloadRendererHash, 32_000_000) &&
         StableUpdatePayloadVerifier.MatchesFile(payloadSupervisor, payloadSupervisorHash),
         "W114 exact signed manifest payload hashes accept all four installed files");

    var launchLockPath = Path.Combine(payloadFolder, "verified-launch-lock.exe");
    var launchLockBytes = new byte[12_000];
    Array.Fill(launchLockBytes, (byte)0x5A);
    File.WriteAllBytes(launchLockPath, launchLockBytes);
    var launchLockHash = Convert.ToHexString(
        SHA256.HashData(launchLockBytes)).ToLowerInvariant();
    var launchWriteBlocked = false;
    var launchRenameBlocked = false;
    using (StableUpdatePayloadVerifier.OpenVerifiedReadHandle(
        launchLockPath, launchLockHash, launchLockBytes.Length, 20_000))
    {
        try
        {
            using var writeAttempt = new FileStream(launchLockPath, FileMode.Open,
                FileAccess.Write, FileShare.ReadWrite);
        }
        catch (IOException) { launchWriteBlocked = true; }
        catch (UnauthorizedAccessException) { launchWriteBlocked = true; }
        try { File.Move(launchLockPath, launchLockPath + ".moved"); }
        catch (IOException) { launchRenameBlocked = true; }
        catch (UnauthorizedAccessException) { launchRenameBlocked = true; }
    }
    Test(launchWriteBlocked && launchRenameBlocked &&
         File.Exists(launchLockPath) && !File.Exists(launchLockPath + ".moved"),
         "W155 verified launch handle blocks replacement and deletion until process creation");
    var wrongLaunchHashRejected = false;
    try
    {
        using var invalidImage = StableUpdatePayloadVerifier.OpenVerifiedReadHandle(
            launchLockPath, new string('0', 64), launchLockBytes.Length, 20_000);
    }
    catch (IOException e) when (e.Message == "STABLE_UPDATE_LAUNCH_IMAGE_HASH_MISMATCH")
    { wrongLaunchHashRejected = true; }
    Test(wrongLaunchHashRejected,
        "W155 execution-boundary handle rejects a mismatched installer/helper hash");
    Test(!StableUpdatePayloadVerifier.MatchesFile(payloadExe, new string('0', 64)) &&
         !StableUpdatePayloadVerifier.MatchesFile(payloadHost, "not-a-hash") &&
         !StableUpdatePayloadVerifier.MatchesFile(Path.Combine(payloadFolder, "missing.cjs"),
             payloadHostHash),
         "W112 wrong hash, malformed hash and missing payload fail closed");
    File.AppendAllText(payloadHost, "tampered");
    File.AppendAllText(payloadExe, "tampered");
    Test(!StableUpdatePayloadVerifier.MatchesFile(payloadExe, payloadExeHash),
         "W112 executable tamper cannot be hidden by unchanged PE version");
    Test(!StableUpdatePayloadVerifier.MatchesFile(payloadHost, payloadHostHash, 32_000_000),
         "W112 native bridge tamper cannot be hidden by unchanged EXE version");
    File.AppendAllText(payloadRenderer, "tampered");
    Test(!StableUpdatePayloadVerifier.MatchesFile(payloadRenderer, payloadRendererHash, 32_000_000),
         "W112 renderer tamper cannot be hidden by unchanged EXE version");
    var updateStage = Path.Combine(folder, "stable-stage");
    using (var updateClient = new HttpClient(new FakeHandler(req =>
        new HttpResponseMessage(HttpStatusCode.OK)
            { RequestMessage = req, Content = new ByteArrayContent(updateBytes) })))
    {
        var untrusted = await StableUpdatePackageStager.DownloadUntrustedAsync(
            updateRelease, updateStage, updateClient);
        Test(File.Exists(untrusted) && File.ReadAllBytes(untrusted).SequenceEqual(updateBytes),
            "W105 bounded HTTP200 content and exact SHA256 stage without execution");
        bool missingPayloadRejected = false;
        try
        {
            StableUpdatePackageStager.VerifyInstallerCore(untrusted,
                updateRelease with { RendererSha256 = "" }, _ => (updateRelease.Version.ToString(), "CELIKOM", "CELIKOM"));
        }
        catch (IOException e) when (e.Message == "STABLE_UPDATE_PAYLOAD_IDENTITY_MISSING")
        { missingPayloadRejected = true; }
        Test(missingPayloadRejected,
            "W112 staged installer is never considered verified without all signed payload hashes");

        bool manifestPackageAccepted = false;
        try
        {
            StableUpdatePackageStager.VerifyInstallerCore(
                untrusted, updateRelease,
                _ => (updateRelease.Version.ToString(4), "CELIKOM", "CELIKOM"));
            manifestPackageAccepted = true;
        }
        catch (IOException) { }
        Test(manifestPackageAccepted,
            "W155 exact manifest SHA-256 + PE identity accepts package without Authenticode");
        bool wrongPeIdentityRejected = false;
        try
        {
            StableUpdatePackageStager.VerifyInstallerCore(
                untrusted, updateRelease,
                _ => ("9.9.9.9", "OTHER", "OTHER"));
        }
        catch (IOException e) when (e.Message == "STABLE_UPDATE_PE_IDENTITY_INVALID")
        { wrongPeIdentityRejected = true; }
        Test(wrongPeIdentityRejected,
            "W155 manifest hash cannot override a wrong PE product/version identity");
        var tamperedBytes = (byte[])updateBytes.Clone();
        tamperedBytes[3] ^= 1;
        File.WriteAllBytes(untrusted, tamperedBytes);
        bool tamperRejected = false;
        try { StableUpdatePackageStager.VerifyInstallerCore(
                untrusted, updateRelease, _ => (updateRelease.Version.ToString(), "CELIKOM", "CELIKOM")); }
        catch (IOException e) when (e.Message == "STABLE_UPDATE_SHA256_MISMATCH")
        { tamperRejected = true; }
        Test(tamperRejected, "W155 post-stage byte tamper is rejected before launch");
    }
    using (var badClient = new HttpClient(new FakeHandler(req =>
        new HttpResponseMessage(HttpStatusCode.OK)
            { RequestMessage = req, Content = new ByteArrayContent(updateBytes.AsSpan(0, 25_000).ToArray()) })))
    {
        bool shortRejected = false;
        try { await StableUpdatePackageStager.DownloadUntrustedAsync(
                updateRelease, updateStage, badClient); }
        catch (IOException e) when (e.Message is "STABLE_UPDATE_HTTP_INVALID" or
            "STABLE_UPDATE_HASH_OR_LENGTH") { shortRejected = true; }
        Test(shortRejected, "W105 interrupted transfer cannot leave an executable staged file");
    }
    using (var redirectClient = new HttpClient(new FakeHandler(req =>
        new HttpResponseMessage(HttpStatusCode.Redirect)
            { RequestMessage = req, Headers = { Location = new Uri("https://evil.example/install.exe") } })))
    {
        bool redirectRejected = false;
        try { await StableUpdatePackageStager.DownloadUntrustedAsync(
                updateRelease, updateStage, redirectClient); }
        catch (IOException e) when (e.Message == "STABLE_UPDATE_HTTP_INVALID")
        { redirectRejected = true; }
        Test(redirectRejected, "W105 no redirects permitted for signed release package");
    }
    var resumeRoot = Path.Combine(folder, "stable-resume");
    Directory.CreateDirectory(resumeRoot);
    var partialLength = updateBytes.Length / 2;
    using (var interruptedClient = new HttpClient(new FakeHandler(req =>
    {
        var content = new StreamContent(new MemoryStream(
            updateBytes.AsSpan(0, partialLength).ToArray()));
        // Headers promise the full signed size; the stream ends early as a
        // real interrupted TCP transfer can do after response headers arrive.
        content.Headers.ContentLength = updateBytes.Length;
        return new HttpResponseMessage(HttpStatusCode.OK)
            { RequestMessage = req, Content = content };
    })))
    {
        bool incompleteRetained = false;
        try
        {
            await StableUpdatePackageStager.DownloadUntrustedAsync(
                updateRelease, resumeRoot, interruptedClient);
        }
        catch (IOException e) when (e.Message == "STABLE_UPDATE_DOWNLOAD_INCOMPLETE")
        { incompleteRetained = true; }
        var part = StableUpdatePackageStager.GetPartialDownloadPath(
            resumeRoot, updateRelease);
        Test(incompleteRetained && File.Exists(part) &&
             new FileInfo(part).Length == partialLength,
            "W212 interrupted signed package keeps only a bounded non-executable partial file");
    }
    var resumedProgress = new CaptureProgress<StableUpdateDownloadProgress>();
    using (var resumeClient = new HttpClient(new FakeHandler(req =>
    {
        var requested = req.Headers.Range?.Ranges.SingleOrDefault();
        if (requested?.From != partialLength || requested.To is not null)
            throw new InvalidOperationException("W212_EXPECTED_EXACT_RESUME_RANGE");
        var remaining = updateBytes.AsSpan(partialLength).ToArray();
        var content = new ByteArrayContent(remaining);
        content.Headers.ContentRange = new ContentRangeHeaderValue(
            partialLength, updateBytes.Length - 1, updateBytes.Length);
        return new HttpResponseMessage(HttpStatusCode.PartialContent)
            { RequestMessage = req, Content = content };
    })))
    {
        var resumed = await StableUpdatePackageStager.DownloadUntrustedAsync(
            updateRelease, resumeRoot, resumeClient, default, resumedProgress);
        Test(File.ReadAllBytes(resumed).SequenceEqual(updateBytes) &&
             resumedProgress.Values.Last().BytesReceived == updateRelease.PackageSize &&
             resumedProgress.Values.Last().Percent == 100,
            "W212 HTTP Range resumes the exact partial bytes and reports verified download progress");
    }
    // A crash can leave ALL bytes in .part, before the final staging move.
    // Exercise real Windows sharing semantics rather than only HTTP Range.
    var completeRoot = Path.Combine(folder, "stable-complete-after-restart");
    Directory.CreateDirectory(completeRoot);
    var completePart = StableUpdatePackageStager.GetPartialDownloadPath(completeRoot, updateRelease);
    File.WriteAllBytes(completePart, updateBytes);
    using (var noNetworkClient = new HttpClient(new FakeHandler(_ =>
        throw new InvalidOperationException("W220_COMPLETE_PART_MUST_NOT_REDOWNLOAD"))))
    {
        var recoveredComplete = await StableUpdatePackageStager.DownloadUntrustedAsync(
            updateRelease, completeRoot, noNetworkClient);
        Test(!File.Exists(completePart) && File.ReadAllBytes(recoveredComplete).SequenceEqual(updateBytes),
            "W220 restart after last byte stages a complete verified partial without a Windows sharing deadlock");
    }
    var corruptComplete = (byte[])updateBytes.Clone();
    corruptComplete[3] ^= 1;
    File.WriteAllBytes(completePart, corruptComplete);
    var corruptRefetched = false;
    using (var replacementClient = new HttpClient(new FakeHandler(req =>
    {
        if (req.Headers.Range is not null)
            throw new InvalidOperationException("W220_CORRUPT_COMPLETE_MUST_RESTART_FROM_ZERO");
        corruptRefetched = true;
        return new HttpResponseMessage(HttpStatusCode.OK)
            { RequestMessage = req, Content = new ByteArrayContent(updateBytes) };
    })))
    {
        var replacement = await StableUpdatePackageStager.DownloadUntrustedAsync(
            updateRelease, completeRoot, replacementClient);
        Test(corruptRefetched && File.ReadAllBytes(replacement).SequenceEqual(updateBytes),
            "W220 corrupt complete partial is discarded and reacquired, never promoted on size alone");
    }
    File.WriteAllBytes(completePart, updateBytes.AsSpan(0, partialLength).ToArray());
    using (var ignoresRangeClient = new HttpClient(new FakeHandler(req =>
    {
        if (req.Headers.Range?.Ranges.SingleOrDefault()?.From != partialLength)
            throw new InvalidOperationException("W220_EXPECTED_RESUME_ATTEMPT");
        return new HttpResponseMessage(HttpStatusCode.OK)
            { RequestMessage = req, Content = new ByteArrayContent(updateBytes) };
    })))
    {
        var restarted = await StableUpdatePackageStager.DownloadUntrustedAsync(
            updateRelease, completeRoot, ignoresRangeClient);
        Test(File.ReadAllBytes(restarted).SequenceEqual(updateBytes),
            "W220 origin ignoring Range replaces the partial and verifies the whole image");
    }
    Test(StableUpdateUiPresentation.ActionCaption(StableUpdateUiState.Idle) ==
             "Проверить обновления" &&
         StableUpdateUiPresentation.ActionCaption(StableUpdateUiState.Ready) ==
             "Установить обновление" &&
         StableUpdateUiPresentation.ActionCaption(StableUpdateUiState.Failed) ==
             "Повторить загрузку" &&
         !StableUpdateUiPresentation.ActionEnabled(StableUpdateUiState.Downloading) &&
         StableUpdateUiPresentation.ActionRequestsInstall(StableUpdateUiState.InstallBlocked) &&
         StableUpdateUiPresentation.ActionRequestsInstall(StableUpdateUiState.InstallWaitingForBridgeIdle) &&
         StableUpdateUiPresentation.ActionCaption(StableUpdateUiState.InstallWaitingForBridgeIdle) ==
             "Установить обновление",
         "W212 updater UI exposes check/retry/install actions and disables duplicate work");
    Test(StableUpdateUiPresentation.Status(StableUpdateUiState.InstallBlocked) ==
             "Закройте Яндекс Музыку и попробуйте ещё раз." &&
         StableUpdateUiPresentation.ShowsProgress(StableUpdateUiState.Failed, 100_000) &&
         new StableUpdateDownloadProgress(new Version(0, 24, 88), 512, 1024,
             StableUpdateDownloadPurpose.UpdatePackage).Percent == 50,
         "W212 exact Yandex-safe install message and resumable download progress are user-visible");
    Test(StableUpdateInstallContextPolicy.BridgeBlocksInstall(true, true, false) &&
         StableUpdateInstallContextPolicy.BridgeBlocksInstall(true, false, true) &&
         !StableUpdateInstallContextPolicy.BridgeBlocksInstall(true, false, false) &&
         StableUpdateInstallContextPolicy.BridgeBlocksInstall(false, false, true) &&
         StableUpdateInstallContextPolicy.PlaybackStateKnown(false, true) &&
         !StableUpdateInstallContextPolicy.PlaybackStateKnown(true, true) &&
         StableUpdateInstallContextPolicy.PlaybackStateKnown(false, false) &&
         StableUpdateUiPresentation.Status(StableUpdateUiState.InstallWaitingForBridgeIdle)
             .Contains("Яндекс Музыка закрыта"),
         "W212 closing Yandex needs no manual Stop; only a live player/heartbeat blocks install");
    Test(StableUpdateInstallSafety.CanInstall(
            StableUpdateInstallContextPolicy.BridgeBlocksInstall(true, false, false), false,
            StableUpdateInstallContextPolicy.PlaybackStateKnown(false, false), false) &&
         !StableUpdateInstallSafety.CanInstall(
            StableUpdateInstallContextPolicy.BridgeBlocksInstall(true, false, true), false,
            StableUpdateInstallContextPolicy.PlaybackStateKnown(false, false), false) &&
         !StableUpdateInstallSafety.CanInstall(false, false,
            StableUpdateInstallContextPolicy.PlaybackStateKnown(false, false), true) &&
         !StableUpdateInstallSafety.CanInstall(false, true,
            StableUpdateInstallContextPolicy.PlaybackStateKnown(true, false), false),
         "W219 unknown vendor does not deadlock signed app update; running Yandex, fresh heartbeat and busy install still block");
    Test(StableUpdateInstallSafety.CanInstall(false, false, true, false) &&
         !StableUpdateInstallSafety.CanInstall(true, false, true, false) &&
         !StableUpdateInstallSafety.CanInstall(false, true, true, false) &&
         !StableUpdateInstallSafety.CanInstall(false, false, false, false) &&
         !StableUpdateInstallSafety.CanInstall(false, false, true, true),
         "W105 never interrupt Yandex audio or install with unknown playback state");
    Test(StableUpdateInstallSafety.CanDownload(installerBusy: false) &&
         !StableUpdateInstallSafety.CanDownload(installerBusy: true),
         "W140 signed feed discovery and package download remain available during playback, but defer during installer work");

    // W231: the owner manually installed signed 71 after 68→69 ManualRecovery.
    // Music and VPN may be active when 72 is discovered and downloaded;
    // only applying an already signed stage needs a safe playback-free launch.
    Test(StableUpdateManualRecoveryPolicy.Decide(pendingOnly: false, canInstall: false)
             == StableUpdateManualRecoveryPolicy.Decision.StageSignedUpdate &&
         StableUpdateManualRecoveryPolicy.Decide(pendingOnly: false, canInstall: true)
             == StableUpdateManualRecoveryPolicy.Decision.StageSignedUpdate &&
         StableUpdateManualRecoveryPolicy.Decide(pendingOnly: true, canInstall: true)
             == StableUpdateManualRecoveryPolicy.Decision.StageSignedUpdate &&
         StableUpdateManualRecoveryPolicy.Decide(pendingOnly: true, canInstall: false)
             == StableUpdateManualRecoveryPolicy.Decision.Defer,
         "W231/W232 stale ManualRecovery never blocks signed staging, but unsafe startup cannot install");

    // W232: a manually installed newer signed version must not inherit the
    // old LKG download as a prerequisite to discovering an even newer version.
    // A previous or equal signed sequence is still rejected, with no downgrade.
    Test(StableUpdateRecoveryPreparationPolicy.CanStageWithStaleBase(
             new Version(0, 24, 71, 0), 18, new Version(0, 24, 73, 0), 20) &&
         !StableUpdateRecoveryPreparationPolicy.CanStageWithStaleBase(
             new Version(0, 24, 73, 0), 20, new Version(0, 24, 73, 0), 20) &&
         !StableUpdateRecoveryPreparationPolicy.CanStageWithStaleBase(
             new Version(0, 24, 73, 0), 20, new Version(0, 24, 72, 0), 19) &&
         !StableUpdateRecoveryPreparationPolicy.CanStageWithStaleBase(
             new Version(0, 24, 71, 0), 21, new Version(0, 24, 73, 0), 20),
         "W232 newer manually installed signed image may stage during Yandex playback, older or consumed sequences cannot");
    Test(StableUpdateLaunchPolicy.PendingCheckTimeout >= TimeSpan.FromSeconds(20) &&
         StableUpdateLaunchPolicy.PendingCheckTimeout <= TimeSpan.FromSeconds(30) &&
         StableUpdateLaunchPolicy.ShouldTryPendingInstall(false, true, false) &&
         !StableUpdateLaunchPolicy.ShouldTryPendingInstall(false, true, true) &&
         !StableUpdateLaunchPolicy.ShouldTryPendingInstall(true, true, false),
         "W232 only a genuinely safe new process checks a cached signed update, with bounded startup");
    Test(DiagnosticLog.IsIncidentCode("STABLE_UPDATE_BACKGROUND_CHECK_STARTED") &&
         DiagnosticLog.IsIncidentCode("STABLE_UPDATE_MANUAL_CHECK_STARTED") &&
         DiagnosticLog.IsIncidentCode("STABLE_UPDATE_MANUAL_INSTALL_STARTED") &&
         DiagnosticLog.IsIncidentCode("STABLE_UPDATE_DOWNLOAD_RESUMED") &&
         DiagnosticLog.IsIncidentCode("STABLE_UPDATE_DOWNLOAD_STALLED") &&
         DiagnosticLog.IsIncidentCode("STABLE_UPDATE_DOWNLOAD_FAILED") &&
         DiagnosticLog.IsIncidentCode("STABLE_UPDATE_RECOVERY_DOWNLOAD_ALLOWED") &&
         DiagnosticLog.IsIncidentCode("STABLE_UPDATE_RECOVERY_BASE_READY") &&
         DiagnosticLog.IsIncidentCode("STABLE_UPDATE_STALE_BASE_ROLLBACK_REJECTED") &&
         DiagnosticLog.IsIncidentCode("STABLE_UPDATE_DOWNLOADED_WAITING_FOR_SAFE_POINT") &&
         DiagnosticLog.IsIncidentCode("STABLE_UPDATE_RECOVERY_BASE_DEFERRED"),
         "W231 no silent OTA deferrals: bounded privacy-safe timeline survives high frequency native events");

    // W101: signed stable update contracts are read-only and fail closed.
    // No unattended updater is enabled while signing/rollback gates are missing.
    using (var releaseKey = ECDsa.Create(ECCurve.NamedCurves.nistP256))
    {
        var signedFeedOrigin = new Uri("https://celikom.example.test");
        var signedFeedNow = new DateTimeOffset(2026, 11, 14, 0, 0, 0, TimeSpan.Zero);
        var pub = releaseKey.ExportSubjectPublicKeyInfo();
        byte[] ManifestBytes(string channel = "stable",
            string version = "0.24.37", long sequence = 42,
            string? url = null, int schema = 2,
            string? applicationHash = null, string? nativeHostHash = null,
            string? rendererHash = null, string? supervisorHash = null) =>
            JsonSerializer.SerializeToUtf8Bytes(new {
                schema, channel, version, sequence,
                packageUrl = url ?? "https://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.37/CELIKOM-Windows-0.24.37.exe",
                packageSize = 500000L,
                sha256 = new string('a', 64), publisher = "CELIKOM",
                applicationSha256 = applicationHash ?? new string('1', 64),
                nativeHostSha256 = nativeHostHash ?? new string('2', 64),
                rendererSha256 = rendererHash ?? new string('3', 64),
                supervisorSha256 = supervisorHash ?? new string('4', 64),
                publishedAt = "2026-11-14T00:00:00Z",
                expiresAt = "2026-11-20T00:00:00Z",
                minimumVersion = "0.24.20", mandatory = false, notes = "Safe update",
                rollback = (object?)null
            });
        StableUpdateManifestVerifier.VerifiedRelease VerifyManifest(byte[] bytes,
            byte[]? signature = null, long previousSequence = 41) =>
            StableUpdateManifestVerifier.Verify(bytes,
                signature ?? releaseKey.SignData(bytes, HashAlgorithmName.SHA256,
                    DSASignatureFormat.Rfc3279DerSequence),
                pub, signedFeedOrigin, new Version(0, 24, 36, 0), previousSequence, signedFeedNow);
        var signedDocument = ManifestBytes();
        var currentSequenceDocument = ManifestBytes(sequence: 41);
        var currentSequenceSignature = releaseKey.SignData(currentSequenceDocument,
            HashAlgorithmName.SHA256, DSASignatureFormat.Rfc3279DerSequence);
        // W155: after an update is rolled back, its signed sequence remains
        // consumed even though the previous version becomes the LKG package.
        // The exact failed release must not be offered again; a later sequence
        // remains eligible for the restored installation.
        var replayAfterRollbackDocument = ManifestBytes(
            version: "0.24.37", sequence: restoredPackage.LastAcceptedSequence);
        var replayAfterRollback = StableUpdateManifestVerifier.VerifyIfNewer(
            replayAfterRollbackDocument,
            releaseKey.SignData(replayAfterRollbackDocument, HashAlgorithmName.SHA256,
                DSASignatureFormat.Rfc3279DerSequence),
            pub, signedFeedOrigin, previousRelease.Version,
            restoredPackage.LastAcceptedSequence, signedFeedNow);
        var laterAfterRollbackDocument = ManifestBytes(
            version: "0.24.38", sequence: restoredPackage.LastAcceptedSequence + 1,
            url: "https://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.38/CELIKOM-Windows-0.24.38.exe");
        var laterAfterRollback = StableUpdateManifestVerifier.VerifyIfNewer(
            laterAfterRollbackDocument,
            releaseKey.SignData(laterAfterRollbackDocument, HashAlgorithmName.SHA256,
                DSASignatureFormat.Rfc3279DerSequence),
            pub, signedFeedOrigin, previousRelease.Version,
            restoredPackage.LastAcceptedSequence, signedFeedNow);
        Test(restoredPackage.Release.Sequence == previousRelease.Sequence &&
             restoredPackage.LastAcceptedSequence == targetRelease.Sequence &&
             replayAfterRollback is null &&
             laterAfterRollback?.Version == new Version(0, 24, 38, 0),
             "W155 a completed rollback consumes the failed sequence but still accepts a newer signed release");
        Test(StableUpdateManifestVerifier.VerifyIfNewer(
                currentSequenceDocument, currentSequenceSignature, pub, signedFeedOrigin,
                new Version(0, 24, 36, 0), 41, signedFeedNow) is null,
            "W123 authenticated equal sequence is a normal no-update result");
        bool stableUpdateContextRead = false;
        var stableUpdateDisabled = await StableUpdateInstallCoordinator.CheckAndInstallAsync(() =>
        {
            stableUpdateContextRead = true;
            return new StableUpdateInstallCoordinator.Context(
                BridgeEnabled: false, YandexProcessRunning: false,
                PlaybackStateKnown: true, InstallerBusy: false,
                HasSession: false, NativeWasInstalled: false);
        });
        Test(stableUpdateDisabled.Outcome == StableUpdateInstallCoordinator.Outcome.TrustNotConfigured &&
             !stableUpdateContextRead,
            "W124 production updater stays dormant and performs no work while trust pins are empty");
        Test(WindowClosePolicy.HideToTray(System.Windows.Forms.CloseReason.UserClosing, false) &&
             !WindowClosePolicy.HideToTray(System.Windows.Forms.CloseReason.UserClosing, true) &&
             !WindowClosePolicy.HideToTray(System.Windows.Forms.CloseReason.WindowsShutDown, false) &&
             !WindowClosePolicy.HideToTray(System.Windows.Forms.CloseReason.ApplicationExitCall, false) &&
             !WindowClosePolicy.HideToTray(System.Windows.Forms.CloseReason.TaskManagerClosing, false),
             "W225 X hides, tray Exit and system/update shutdown genuinely close");
        Test(StableUpdatePendingPollPolicy.StartupDelayMs >= 60000 &&
             StableUpdatePendingPollPolicy.StartupDelayMs < StableUpdatePendingPollPolicy.NormalIntervalMs,
             "W225 initial download/probe never synchronously blocks GUI startup");
        var signedSetup = AppUpdateManager.InstallerArguments(false, false);
        Test(signedSetup.Contains("/NOCLOSEAPPLICATIONS", StringComparison.Ordinal) &&
             !signedSetup.Contains(" /CLOSEAPPLICATIONS", StringComparison.Ordinal) &&
             signedSetup.Contains("/CELIKOMAPPUPDATE=1", StringComparison.Ordinal) &&
             AppUpdateManager.InstallerArguments(true, false).Contains("/CELIKOMBACKGROUND=1",
                 StringComparison.Ordinal),
             "W225 signed installer may not force-close CELIKOM/Yandex");
        Test(StableUpdateLaunchPolicy.ShouldTryPendingInstall(false, true, false) &&
             !StableUpdateLaunchPolicy.ShouldTryPendingInstall(true, true, false) &&
             !StableUpdateLaunchPolicy.ShouldTryPendingInstall(false, false, false) &&
             !StableUpdateLaunchPolicy.ShouldTryPendingInstall(false, true, true),
             "W68 only a new safe launch may install a staged update");
        Test(StableUpdateRollbackJournal.IsAllowedTransition(
                StableUpdateRollbackJournal.Phase.InstallerStarted,
                StableUpdateRollbackJournal.Phase.ManualRecovery),
            "W124 failed installer launch can move the supervisor journal to ManualRecovery");

        bool equalSequenceBadSignatureRejected = false;
        try
        {
            StableUpdateManifestVerifier.VerifyIfNewer(
                currentSequenceDocument, new byte[70], pub, signedFeedOrigin,
                new Version(0, 24, 36, 0), 41, signedFeedNow);
        }
        catch (InvalidDataException e) when (e.Message == "STABLE_MANIFEST_SIGNATURE_INVALID")
        { equalSequenceBadSignatureRejected = true; }
        Test(equalSequenceBadSignatureRejected,
            "W123 equal sequence cannot bypass detached signature verification");
        bool olderSequenceRejected = false;
        try
        {
            var older = ManifestBytes(sequence: 40);
            StableUpdateManifestVerifier.VerifyIfNewer(
                older, releaseKey.SignData(older, HashAlgorithmName.SHA256,
                    DSASignatureFormat.Rfc3279DerSequence),
                pub, signedFeedOrigin, new Version(0, 24, 36, 0), 41, signedFeedNow);
        }
        catch (InvalidDataException e) when (e.Message == "STABLE_MANIFEST_POLICY_INVALID")
        { olderSequenceRejected = true; }
        Test(olderSequenceRejected, "W123 older signed sequence is not mistaken for no update");

        using (var currentFeedHttp = new HttpClient(new FakeHandler(req =>
            new HttpResponseMessage(HttpStatusCode.OK)
            {
                RequestMessage = req,
                Content = new ByteArrayContent(req.RequestUri!.AbsolutePath.EndsWith(".sig",
                    StringComparison.Ordinal) ? currentSequenceSignature : currentSequenceDocument)
            })))
        {
            var noUpdate = await StableUpdateManifestFetcher.FetchSignedIfNewerWithClientAsync(
                signedFeedOrigin, pub, new Version(0, 24, 36, 0), 41,
                signedFeedNow, currentFeedHttp);
            Test(noUpdate is null,
                "W123 signed latest feed reports no update without treating it as an error");
        }
        // W107: do not trust TLS alone; both the JSON and its detached
        // signature must be fetched from the exact official HTTPS origin.
        var detachedSignature = releaseKey.SignData(signedDocument,
            HashAlgorithmName.SHA256, DSASignatureFormat.Rfc3279DerSequence);
        using (var feedHttp = new HttpClient(new FakeHandler(req =>
            new HttpResponseMessage(HttpStatusCode.OK)
            {
                RequestMessage = req,
                Content = new ByteArrayContent(req.RequestUri!.AbsolutePath.EndsWith(".sig",
                    StringComparison.Ordinal) ? detachedSignature : signedDocument)
            })))
        {
            var feed = await StableUpdateManifestFetcher.FetchSignedWithClientAsync(
                signedFeedOrigin, pub, new Version(0, 24, 36, 0), 41,
                signedFeedNow, feedHttp);
            Test(feed.Version == new Version(0, 24, 37, 0) &&
                 feed.Sequence == 42 && feed.RollbackFrom == null,
                 "W107 exact-origin signed feed is verified before displaying a version");
        }
        // W143: the immutable signed pair may be momentarily mixed while
        // latest.json and latest.json.sig are atomically promoted separately.
        // Retry is bounded, fetches both files, and never accepts the old sig.
        int mixedSignatures = 0, mixedManifests = 0;
        using (var mixedFeedHttp = new HttpClient(new FakeHandler(req =>
        {
            var isSignature = req.RequestUri!.AbsolutePath.EndsWith(".sig",
                StringComparison.Ordinal);
            var payload = isSignature
                ? ++mixedSignatures == 1 ? currentSequenceSignature : detachedSignature
                : signedDocument;
            if (!isSignature) mixedManifests++;
            return new HttpResponseMessage(HttpStatusCode.OK)
            {
                RequestMessage = req,
                Content = new ByteArrayContent(payload)
            };
        })))
        {
            var recovered = await StableUpdateManifestFetcher.FetchSignedIfNewerWithClientAsync(
                signedFeedOrigin, pub, new Version(0, 24, 36, 0), 41,
                signedFeedNow, mixedFeedHttp);
            Test(recovered?.Version == new Version(0, 24, 37, 0) &&
                 mixedSignatures == 2 && mixedManifests == 2,
                 "W143 publication signature race re-fetches both documents, verifies new pair");
        }
        int permanentlyInvalidReads = 0;
        using (var invalidFeedHttp = new HttpClient(new FakeHandler(req =>
        {
            if (req.RequestUri!.AbsolutePath.EndsWith(".sig", StringComparison.Ordinal))
                permanentlyInvalidReads++;
            return new HttpResponseMessage(HttpStatusCode.OK)
            {
                RequestMessage = req,
                Content = new ByteArrayContent(req.RequestUri!.AbsolutePath.EndsWith(
                    ".sig", StringComparison.Ordinal) ? currentSequenceSignature : signedDocument)
            };
        })))
        {
            bool blocked = false;
            try
            {
                await StableUpdateManifestFetcher.FetchSignedIfNewerWithClientAsync(
                    signedFeedOrigin, pub, new Version(0, 24, 36, 0), 41,
                    signedFeedNow, invalidFeedHttp);
            }
            catch (InvalidDataException e) when (
                e.Message == "STABLE_MANIFEST_SIGNATURE_INVALID") { blocked = true; }
            Test(blocked && permanentlyInvalidReads == 3,
                 "W143 permanently incoherent signed feed fails closed after bounded retries");
        }
        using (var tamperFeedHttp = new HttpClient(new FakeHandler(req =>
            new HttpResponseMessage(HttpStatusCode.OK)
            {
                RequestMessage = req,
                Content = new ByteArrayContent(req.RequestUri!.AbsolutePath.EndsWith(".sig",
                    StringComparison.Ordinal) ? new byte[70] : signedDocument)
            })))
        {
            bool signatureRejected = false;
            try { await StableUpdateManifestFetcher.FetchSignedWithClientAsync(
                    signedFeedOrigin, pub, new Version(0, 24, 36, 0), 41,
                    signedFeedNow, tamperFeedHttp); }
            catch (InvalidDataException e) when
                (e.Message == "STABLE_MANIFEST_SIGNATURE_INVALID")
            { signatureRejected = true; }
            Test(signatureRejected, "W107 signed feed refuses substituted signature");
        }
        using (var redirectFeedHttp = new HttpClient(new FakeHandler(req =>
            new HttpResponseMessage(HttpStatusCode.Redirect)
            {
                RequestMessage = req,
                Headers = { Location = new Uri("https://evil.example/latest.json") }
            })))
        {
            bool feedRedirectRejected = false;
            try { await StableUpdateManifestFetcher.FetchSignedWithClientAsync(
                    signedFeedOrigin, pub, new Version(0, 24, 36, 0), 41,
                    signedFeedNow, redirectFeedHttp); }
            catch (InvalidDataException e) when
                (e.Message == "STABLE_FEED_HTTP_INVALID")
            { feedRedirectRejected = true; }
            Test(feedRedirectRejected, "W107 stable feed never follows redirects");
        }
        byte[] BootstrapManifestBytes(string version = "0.24.36", long sequence = 40,
            object? rollback = null) =>
            JsonSerializer.SerializeToUtf8Bytes(new {
                schema = 2, channel = "stable", version, sequence,
                packageUrl = "https://celikom.example.test/CELIKOM/Windows/Updates/stable/"
                    + version + "/CELIKOM-Windows-" + version + ".exe",
                packageSize = 500000L, sha256 = new string('a', 64),
                publisher = "CELIKOM",
                applicationSha256 = new string('1', 64),
                nativeHostSha256 = new string('2', 64),
                rendererSha256 = new string('3', 64),
                supervisorSha256 = new string('4', 64),
                publishedAt = "2026-10-01T00:00:00Z",
                expiresAt = "2026-10-08T00:00:00Z",
                minimumVersion = "0.24.20", mandatory = false,
                notes = "Immutable bootstrap", rollback
            });
        var bootstrapDocument = BootstrapManifestBytes();
        var bootstrapSignature = releaseKey.SignData(bootstrapDocument,
            HashAlgorithmName.SHA256, DSASignatureFormat.Rfc3279DerSequence);
        var bootstrapRelease = StableUpdateManifestVerifier.VerifyBootstrap(
            bootstrapDocument, bootstrapSignature, pub, signedFeedOrigin,
            new Version(0, 24, 36, 0), signedFeedNow);
        Test(bootstrapRelease.Version == new Version(0, 24, 36, 0) &&
             bootstrapRelease.Sequence == 40 &&
             bootstrapRelease.ExpiresAt < signedFeedNow,
             "W116 immutable exact-version bootstrap accepts the current signed release after its offer expiry");
        bool bootstrapWrongVersionDenied = false;
        try
        {
            StableUpdateManifestVerifier.VerifyBootstrap(
                bootstrapDocument, bootstrapSignature, pub, signedFeedOrigin,
                new Version(0, 24, 35, 0), signedFeedNow);
        }
        catch (InvalidDataException e) when (e.Message == "STABLE_MANIFEST_VERSION_INVALID")
        { bootstrapWrongVersionDenied = true; }
        Test(bootstrapWrongVersionDenied,
            "W116 bootstrap manifest cannot seed a different installed version");
        var bootstrapRollback = BootstrapManifestBytes(rollback:
            new { fromVersion = "0.24.36", toVersion = "0.24.35" });
        bool bootstrapRollbackDenied = false;
        try
        {
            StableUpdateManifestVerifier.VerifyBootstrap(bootstrapRollback,
                releaseKey.SignData(bootstrapRollback, HashAlgorithmName.SHA256,
                    DSASignatureFormat.Rfc3279DerSequence),
                pub, signedFeedOrigin, new Version(0, 24, 36, 0), signedFeedNow);
        }
        catch (InvalidDataException) { bootstrapRollbackDenied = true; }
        Test(bootstrapRollbackDenied,
            "W116 immutable bootstrap manifest cannot smuggle a rollback directive");

        var bootstrapRequests = new List<string>();
        using (var bootstrapHttp = new HttpClient(new FakeHandler(req =>
        {
            bootstrapRequests.Add(req.RequestUri!.AbsolutePath);
            return new HttpResponseMessage(HttpStatusCode.OK)
            {
                RequestMessage = req,
                Content = new ByteArrayContent(req.RequestUri.AbsolutePath.EndsWith(".sig",
                    StringComparison.Ordinal) ? bootstrapSignature : bootstrapDocument)
            };
        })))
        {
            var fetchedBootstrap = await StableUpdateManifestFetcher.FetchSignedVersionWithClientAsync(
                signedFeedOrigin, pub, new Version(0, 24, 36, 0),
                signedFeedNow, bootstrapHttp);
            Test(fetchedBootstrap.Version == new Version(0, 24, 36, 0) &&
                 bootstrapRequests.SequenceEqual(new[] {
                    "/CELIKOM/Windows/Updates/stable/0.24.36/manifest.json",
                    "/CELIKOM/Windows/Updates/stable/0.24.36/manifest.json.sig"
                 }),
                 "W116 bootstrap fetches only the exact immutable version manifest and detached signature");
        }

        var signedRelease = VerifyManifest(signedDocument);
        Test(signedRelease.Sequence == 42 &&
             signedRelease.Version == new Version(0, 24, 37, 0) &&
             signedRelease.PackageUri.Host == signedFeedOrigin.Host &&
             signedRelease.ApplicationSha256 == new string('1', 64) &&
             signedRelease.NativeHostSha256 == new string('2', 64) &&
             signedRelease.RendererSha256 == new string('3', 64) &&
             signedRelease.SupervisorSha256 == new string('4', 64),
             "W101 pinned P256 stable manifest permits only newer exact-origin release");
        bool Reject(byte[] bytes, byte[]? signature = null, long lastSequence = 41)
        {
            try { VerifyManifest(bytes, signature, lastSequence); return false; }
            catch (InvalidDataException) { return true; }
        }

         byte[] ChangeManifestField(string field, object? value, bool remove = false)
         {
             using var source = JsonDocument.Parse(signedDocument);
             var fields = source.RootElement.EnumerateObject()
                 .Where(property => property.Name != field)
                 .ToDictionary(property => property.Name, property => property.Value.Clone());
             if (!remove) fields[field] = JsonSerializer.SerializeToElement(value);
             return JsonSerializer.SerializeToUtf8Bytes(fields);
         }
         Test(Reject(ChangeManifestField("rollback", null, remove: true)) &&
              Reject(ChangeManifestField("mandatory", null, remove: true)) &&
              Reject(ChangeManifestField("notes", null)) &&
              Reject(ChangeManifestField("minimumVersion", "")),
              "W155 required schema-2 fields, non-null notes and valid minimumVersion are enforced");
        Test(Reject(signedDocument, new byte[70]) &&
             Reject(ManifestBytes(channel: "beta")) &&
             Reject(ManifestBytes(version: "0.24.36")) &&
             Reject(ManifestBytes(sequence: 41)) &&
             Reject(ManifestBytes(schema: 1)) &&
             Reject(ManifestBytes(applicationHash: "bad")) &&
             Reject(ManifestBytes(nativeHostHash: "")) &&
             Reject(ManifestBytes(rendererHash: new string('Z', 64))) &&
              Reject(ManifestBytes(supervisorHash: "")) &&
             Reject(signedDocument, lastSequence: 42),
             "W101 unsigned, wrong-channel, same-version and replayed updates fail closed");
        Test(Reject(ManifestBytes(url:
                 "https://evil.example/CELIKOM/Windows/Updates/stable/0.24.37/CELIKOM-Windows-0.24.37.exe")) &&
              Reject(ManifestBytes(url:
                 "http://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.37/CELIKOM-Windows-0.24.37.exe")) &&
              Reject(ManifestBytes(url:
                 "https://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.38/CELIKOM-Windows-0.24.37.exe")) &&
              Reject(ManifestBytes(url:
                 "https://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.37/wrong.exe")),
              "W155 package origin, HTTPS, exact version directory and exact product filename are required");

        
        byte[] RollbackManifest(string from = "0.24.36",
            string target = "0.24.35", bool mandatory = true, long sequence = 48) =>
            JsonSerializer.SerializeToUtf8Bytes(new
            {
                schema = 2, channel = "stable", version = target, sequence,
                packageUrl = "https://celikom.example.test/CELIKOM/Windows/Updates/stable/"
                             + target + "/CELIKOM-Windows-" + target + ".exe",
                packageSize = 500000L, sha256 = new string('a', 64),
                publisher = "CELIKOM",
                applicationSha256 = new string('1', 64),
                nativeHostSha256 = new string('2', 64),
                rendererSha256 = new string('3', 64),
                supervisorSha256 = new string('4', 64),
                publishedAt = "2026-11-14T00:00:00Z",
                expiresAt = "2026-11-20T00:00:00Z",
                minimumVersion = "0.24.20", mandatory, notes = "Bad version rollback",
                rollback = new { fromVersion = from, toVersion = target }
            });
        var exactRollback = VerifyManifest(RollbackManifest(), previousSequence: 47);
        Test(exactRollback.RollbackFrom == new Version(0, 24, 36, 0) &&
             exactRollback.Version == new Version(0, 24, 35, 0) &&
             exactRollback.Mandatory && exactRollback.Sequence == 48,
             "W106 signed mandatory rollback is scoped to one exact bad version");
        Test(Reject(RollbackManifest(from: "0.24.34"), lastSequence: 47) &&
             Reject(RollbackManifest(target: "0.24.37"), lastSequence: 47) &&
             Reject(RollbackManifest(mandatory: false), lastSequence: 47) &&
             Reject(RollbackManifest(sequence: 47), lastSequence: 47) &&
             Reject(ManifestBytes(version: "0.24.35", url:
                 "https://celikom.example.test/CELIKOM/Windows/Updates/stable/0.24.35/CELIKOM-Windows-0.24.35.exe")),
             "W106 wrong source, downgrade without directive, replay and optional rollback fail closed");
    }

    // W104: explicit bridge failure / missing startup handshake triggers a
    // read-only compatibility refresh, never on a per-track 403 or originals.
    Test(YandexFailureRecheckGate.IsNativeHostFailure("HOST_ERROR") &&
         !YandexFailureRecheckGate.IsNativeHostFailure("NATIVE_SOURCE_FAILED") &&
         !YandexFailureRecheckGate.IsNativeHostFailure("ORIGINAL"),
        "W104 only native HOST_ERROR triggers immediate vendor recheck");
    Test(YandexFailureRecheckGate.IsMissingStartupHandshake("UNAVAILABLE") &&
         YandexFailureRecheckGate.IsMissingStartupHandshake("NOT_CONNECTED") &&
         !YandexFailureRecheckGate.IsMissingStartupHandshake("NATIVE_CONNECTED") &&
         !YandexFailureRecheckGate.IsMissingStartupHandshake("ORIGINAL") &&
         !YandexFailureRecheckGate.IsMissingStartupHandshake("NATIVE_SOURCE_FAILED"),
        "W104 do not interpret working native or audio source failure as bridge startup failure");
    var failureGate = new YandexFailureRecheckGate();
    var failureAt = new DateTimeOffset(2026, 11, 14, 0, 0, 0, TimeSpan.Zero);
    Test(failureGate.TryStart(failureAt) &&
         !failureGate.TryStart(failureAt.AddMinutes(3)),
        "W104 concurrent bridge failures coalesce while check is running");
    failureGate.Finish();
    Test(!failureGate.TryStart(failureAt.AddSeconds(119)) &&
         failureGate.TryStart(failureAt.AddSeconds(120)),
        "W104 compatibility requests throttle for two minutes after start");
    failureGate.Finish();
    Test(!failureGate.TryStart(failureAt.AddSeconds(359)) &&
         failureGate.TryStart(failureAt.AddSeconds(360)),
        "W104 repeated native failures back off to four minutes");
    failureGate.Finish();
    Test(YandexFailureRecheckGate.IsNativeHandshakePresent("ORIGINAL") &&
         YandexFailureRecheckGate.IsNativeHandshakePresent("NATIVE_CONNECTED") &&
         YandexFailureRecheckGate.IsNativeHandshakePresent("NATIVE_SOURCE_FAILED") &&
         YandexFailureRecheckGate.IsNativeHandshakePresent("NATIVE_ORIGINAL_SOURCE_VERIFIED") &&
         !YandexFailureRecheckGate.IsNativeHandshakePresent("HOST_ERROR"),
        "W104 native heartbeat presence is separate from successful alternative playback");
    failureGate.ConfirmNativeHealthy();
    Test(failureGate.TryStart(failureAt.AddSeconds(361)),
        "W104 valid native handshake clears repeated-failure backoff");
    failureGate.Finish();

    // W74: first Start must not confuse an in-flight host scan with an
    // unsupported vendor version. Existing active native integration is valid
    // without checking the original ASAR hash of the modified host.
    Test(StartupHostPreflight.BlockReason(Celikom.NativeInstaller.NativeInstallState.NotInstalled,
            null)!.Contains("ещё не завершена"),
        "W74 pending host scan never reports unsupported Yandex");
    Test(StartupHostPreflight.BlockReason(Celikom.NativeInstaller.NativeInstallState.Active,
            null) == null,
        "W74 existing native integration bypasses original-host hash probe");
    Test(StartupHostPreflight.BlockReason(Celikom.NativeInstaller.NativeInstallState.NotInstalled,
            new YandexHostResult(YandexHostStatus.OfficialBaselineVerified, "5.126.1.0")) == null,
        "W74 only verified official baseline permits first integration");
    Test(StartupHostPreflight.BlockReason(Celikom.NativeInstaller.NativeInstallState.NotInstalled,
            new YandexHostResult(YandexHostStatus.InspectionUnavailable, "")) is { } temporarily &&
         !temporarily.Contains("не поддерживается"),
        "W74 interrupted inspection never shows false unsupported modal");
    Test(StartupHostPreflight.BlockReason(Celikom.NativeInstaller.NativeInstallState.NotInstalled,
            new YandexHostResult(YandexHostStatus.UnsupportedVersion, "9.9.9"))!.Contains("не поддерживается"),
        "W74 genuine unsupported version still blocked");
    Test(StartupHostPreflight.BlockReason(Celikom.NativeInstaller.NativeInstallState.Changed,
            new YandexHostResult(YandexHostStatus.OfficialBaselineVerified, "5.126.1.0")) != null,
        "W74 changed patched host never bypasses backup safety gate");
    Test(StartupHostPreflight.BlockReason(Celikom.NativeInstaller.NativeInstallState.Changed,
            new YandexHostResult(YandexHostStatus.UnsupportedVersion, "5.128.0.r24000000"))!
            .Contains("Новая версия пока проходит проверку"),
        "W80 newly updated unsupported Yandex reports calm pending compatibility without changing files");
    Test(StartupHostPreflight.BlockReason(Celikom.NativeInstaller.NativeInstallState.VerifiedVendorUpdate,
            new YandexHostResult(YandexHostStatus.OfficialBaselineVerified, "5.127.0.r22015925")) == null,
        "W80 fully reviewed new vendor pair is startable even with previous snapshot");
    Test(StartupHostPreflight.ShouldContinuePendingStartOnVerifiedVendorUpdate(true,
            Celikom.NativeInstaller.NativeInstallState.VerifiedVendorUpdate),
        "W173 verified Yandex update discovered during Start preserves the same user Start request");
    Test(!StartupHostPreflight.ShouldContinuePendingStartOnVerifiedVendorUpdate(false,
            Celikom.NativeInstaller.NativeInstallState.VerifiedVendorUpdate) &&
         !StartupHostPreflight.ShouldContinuePendingStartOnVerifiedVendorUpdate(true,
            Celikom.NativeInstaller.NativeInstallState.Changed),
        "W173 only a reviewed vendor update preserves Start; background or changed files do not bypass safety");
    Test(StartupHostPreflight.BlockReason(Celikom.NativeInstaller.NativeInstallState.Changed,
            new YandexHostResult(YandexHostStatus.UntrustedExecutable, "5.128.0.r24000000"))!
            .Contains("заблокировано"),
        "W80 unknown tampered host remains blocked, never mistaken for verified update");
    // W82: transition-only native heartbeats cannot prove an outage.
    // Successful handoff is normal, not a yellow warning; true explicit
    // source failures are the only per-track red error.
    Test(UserFacingPlaybackHealth.Host(Celikom.NativeInstaller.NativeInstallState.Active,
        null, true).Level == UserFacingPlaybackHealth.Severity.Good,
        "W82 verified integrated host has good connectivity only");
    Test(UserFacingPlaybackHealth.Host(Celikom.NativeInstaller.NativeInstallState.Changed,
        new YandexHostResult(YandexHostStatus.UnsupportedVersion, "5.128.0.r24000000"), false)
        .Level == UserFacingPlaybackHealth.Severity.Error,
        "W82 genuinely unsupported official Yandex build remains actionable");
    Test(UserFacingPlaybackHealth.Track("NATIVE_SOURCE_FAILED", true, "approved").Level ==
        UserFacingPlaybackHealth.Severity.Error &&
         !UserFacingPlaybackHealth.Track("NATIVE_SOURCE_FAILED", true, "approved").Message
            .Contains("оригинал"),
        "W151 failed replacement never invents that the original is playing");
    Test(UserFacingPlaybackHealth.Track("NATIVE_MAPPING_ACCEPTED", true, "approved").Level ==
        UserFacingPlaybackHealth.Severity.Neutral,
        "W82 normal audio source accepted has no false warning");
    Test(UserFacingPlaybackHealth.Track("NATIVE_CONNECTED", true, "approved").Level ==
        UserFacingPlaybackHealth.Severity.Neutral,
        "W82 steady track and transition-only heartbeat must not report connection loss");
    Test(!PlaybackSourceEvidence.Verified(true, "NATIVE_MAPPING_ACCEPTED", "approved") &&
         PlaybackSourceEvidence.MappedButUnverified(true, "NATIVE_MAPPING_ACCEPTED", "approved") &&
         !PlaybackSourceEvidence.Verified(true, "SDK_MAPPING_ACCEPTED", "approved") &&
         !PlaybackSourceEvidence.Verified(true, "NATIVE_CONNECTED", "approved"),
         "W89 mapping or Yandex connection alone must never paint the current track green");
    Test(PlaybackSourceEvidence.MappedButUnverified(true,
             "NATIVE_MAPPING_ACCEPTED", "approved") &&
         !PlaybackSourceEvidence.Verified(true,
             "NATIVE_MAPPING_ACCEPTED", "approved") &&
         CompactPlaybackPresentation.VersionAvailableMessage == "Версия CELIKOM доступна" &&
         CompactPlaybackPresentation.ActiveVersionMessage == "Играет версия CELIKOM" &&
         CompactPlaybackPresentation.ServiceEnabledMessage == "Сервис включён",
         "W159 a mapped current track keeps availability copy after VPN recovery and Next");
    Test(PlaybackSourceEvidence.Verified(true, "NATIVE_SOURCE_VERIFIED", "approved") &&
         !PlaybackSourceEvidence.Verified(false, "NATIVE_SOURCE_VERIFIED", "approved") &&
         !PlaybackSourceEvidence.Verified(true, "NATIVE_SOURCE_VERIFIED", "none") &&
         !PlaybackSourceEvidence.MappedButUnverified(true, "NATIVE_SOURCE_VERIFIED", "approved"),
         "W89 only exact current decoder proof while enabled with approved version may paint green");
    Test(CompactPlaybackPresentation.ActiveReplacementStatusIsGreen(
             true, true, "ACTIVE_REPLACEMENT", "PLAYING", "NATIVE_SOURCE_VERIFIED", "approved") &&
         !CompactPlaybackPresentation.ActiveReplacementStatusIsGreen(
             true, true, "ACTIVE_REPLACEMENT", "PAUSED", "NATIVE_SOURCE_VERIFIED", "approved") &&
         !CompactPlaybackPresentation.ActiveReplacementStatusIsGreen(
             true, true, "ACTIVE_REPLACEMENT", "PLAYING", "NATIVE_MAPPING_ACCEPTED", "approved") &&
         !CompactPlaybackPresentation.ActiveReplacementStatusIsGreen(
             true, false, "ACTIVE_REPLACEMENT", "PLAYING", "NATIVE_SOURCE_VERIFIED", "approved"),
         "W167 green active status requires fresh PLAYING decoder proof and approved presence");
    Test(CompactPlaybackPresentation.IdleTrackPrompt ==
             "Откройте Яндекс Музыку и выберите песню." &&
         !CompactPlaybackPresentation.ShouldShowIdleTrackPrompt(
             true, true, false, false, false, "UNKNOWN", TimeSpan.FromSeconds(1)) &&
         CompactPlaybackPresentation.ShouldShowIdleTrackPrompt(
             true, true, false, false, false, "UNKNOWN", TimeSpan.FromSeconds(3)) &&
         !CompactPlaybackPresentation.ShouldShowIdleTrackPrompt(
             true, true, false, false, true, "UNKNOWN", TimeSpan.FromSeconds(3)) &&
         !CompactPlaybackPresentation.ShouldShowIdleTrackPrompt(
             true, true, false, true, false, "UNKNOWN", TimeSpan.FromSeconds(3)) &&
         !CompactPlaybackPresentation.ShouldShowIdleTrackPrompt(
             true, true, false, false, false, "PLAYING", TimeSpan.FromSeconds(3)) &&
         !CompactPlaybackPresentation.ShouldShowIdleTrackPrompt(
             true, true, true, false, false, "UNKNOWN", TimeSpan.FromSeconds(3)),
         "W168 idle guidance appears only for first connected idle session, never during Next");
    Test(CompactPlaybackPresentation.SupportPanelHeaderTopInsetPx == 3 &&
         CompactPlaybackPresentation.SupportPanelHeaderHeightPx == 31 &&
         CompactPlaybackPresentation.SupportPanelHeaderTopInsetPx +
             CompactPlaybackPresentation.SupportPanelHeaderHeightPx == 34,
         "W201 support accordion heading leaves the full top frame stroke visible");
    Test(CompactPlaybackPresentation.StatusIsGreen(
             CompactPlaybackPresentation.VersionAvailableMessage,
             true, true, false, true, false) &&
         !CompactPlaybackPresentation.StatusIsGreen(
             "Пауза", true, true, false, false, false) &&
         CompactPlaybackPresentation.StatusIsGreen(
             "Играет оригинал · Версия песни CELIKOM ещё не загружена", true, true, false, false, false, true) &&
         !CompactPlaybackPresentation.StatusIsGreen(
             "Играет оригинал", true, true, false, false, false) &&
         CompactPlaybackPresentation.StatusIsGreen(
             CompactPlaybackPresentation.ActiveVersionMessage,
             true, true, false, true, true) &&
         !CompactPlaybackPresentation.StatusIsGreen(
             CompactPlaybackPresentation.ActiveVersionMessage,
             true, true, false, true, false) &&
         !CompactPlaybackPresentation.StatusIsGreen(
             CompactPlaybackPresentation.VersionAvailableMessage,
             true, true, false, false, false) &&
         !CompactPlaybackPresentation.StatusIsGreen(
             "Пауза", true, false, false, false, false) &&
         !CompactPlaybackPresentation.StatusIsGreen(
             "Пауза", true, true, true, false, false),
         "W168 green original requires proof; pause remains neutral");
    Test(CompactPlaybackPresentation.HoldPreviousTrackDuringGap(
             true, true, false, false, false, true, "Предыдущая песня",
             "NATIVE_CONNECTED", "UNKNOWN", TimeSpan.FromMilliseconds(500)) &&
         CompactPlaybackPresentation.HoldPreviousTrackDuringGap(
             true, true, false, false, false, true, "Предыдущая песня",
             "NATIVE_MAPPING_ACCEPTED", "PAUSED", TimeSpan.FromSeconds(2)) &&
         !CompactPlaybackPresentation.HoldPreviousTrackDuringGap(
             true, true, false, false, false, false, "Предыдущая песня",
             "NATIVE_CONNECTED", "UNKNOWN", TimeSpan.FromSeconds(1)) &&
         !CompactPlaybackPresentation.HoldPreviousTrackDuringGap(
             true, true, false, false, false, true, "Предыдущая песня",
             "NATIVE_CONNECTED", "UNKNOWN", TimeSpan.FromMilliseconds(2600)) &&
         !CompactPlaybackPresentation.HoldPreviousTrackDuringGap(
             true, true, false, true, false, true, "Предыдущая песня",
             "NATIVE_CONNECTED", "PLAYING", TimeSpan.FromSeconds(1)) &&
         !CompactPlaybackPresentation.HoldPreviousTrackDuringGap(
             true, true, false, false, false, true, "Предыдущая песня",
             "NATIVE_CONNECTED", "STOPPED", TimeSpan.FromSeconds(1)) &&
         !CompactPlaybackPresentation.HoldPreviousTrackDuringGap(
             true, false, false, false, false, true, "Предыдущая песня",
             "NATIVE_CONNECTED", "PLAYING", TimeSpan.FromSeconds(1)) &&
         !CompactPlaybackPresentation.HoldPreviousTrackDuringGap(
             true, true, false, false, false, true, "Предыдущая песня",
             "HOST_ERROR", "UNKNOWN", TimeSpan.FromSeconds(1)),
         "W169 2.5-second title handoff covers ID-less Next but never hides Stop, VPN, stale heartbeat, host errors");
    Test(!CompactPlaybackPresentation.ShouldShowModuleUpdateHint(false, true, false, true) &&
         CompactPlaybackPresentation.ShouldShowModuleUpdateHint(false, false, false, true) &&
         !CompactPlaybackPresentation.ShouldShowModuleUpdateHint(false, false, true, true) &&
         !CompactPlaybackPresentation.ShouldShowModuleUpdateHint(true, false, false, true),
         "W167 module-update hint is hidden only during Start/reconnect or after playback is enabled");
    Test(!CompactPlaybackPresentation.CanCompleteStartPresentation(true, true, true) &&
         !CompactPlaybackPresentation.CanCompleteStartPresentation(false, false, true) &&
         !CompactPlaybackPresentation.CanCompleteStartPresentation(false, true, false) &&
         CompactPlaybackPresentation.CanCompleteStartPresentation(false, true, true),
         "W167 Start banner cannot complete while native module validation/upgrade is still in progress");
    Test(PlaybackSourceEvidence.OriginalVerified(true,
             "NATIVE_ORIGINAL_SOURCE_VERIFIED", "ORIGINAL") &&
         !PlaybackSourceEvidence.OriginalVerified(true, "ORIGINAL", "ORIGINAL") &&
         !PlaybackSourceEvidence.OriginalVerified(true, "NATIVE_CONNECTED", "ORIGINAL") &&
         !PlaybackSourceEvidence.OriginalVerified(false,
             "NATIVE_ORIGINAL_SOURCE_VERIFIED", "ORIGINAL"),
         "W151 original source requires explicit current-decoder verification");
    Test(UserFacingPlaybackHealth.Track("HOST_ERROR", true, "approved").Level ==
        UserFacingPlaybackHealth.Severity.Error,
        "W82 explicitly reported host failure remains visible");
    Test(UserFacingPlaybackHealth.Track("NATIVE_RECOVERING", true, "approved").Level ==
        UserFacingPlaybackHealth.Severity.Neutral,
        "W82 normal transient source recovery is not a customer warning");
    var yandexLifecycle = new YandexProcessLifecycleTracker();
    Test(!yandexLifecycle.Observe(false) &&
         !yandexLifecycle.Observe(false) &&
         !yandexLifecycle.Observe(true) &&
         yandexLifecycle.Observe(false) &&
         !yandexLifecycle.Observe(false) &&
         !yandexLifecycle.Observe(true) &&
         yandexLifecycle.Observe(false),
         "W157 only an observed Yandex process exit marks the player unavailable, once per lifecycle");
    Test(!CompactPlaybackPresentation.AutorunNativeConnected(true, false, false,
              "NATIVE_CONNECTED") &&
          !CompactPlaybackPresentation.AutorunNativeConnected(true, true, true,
              "UNAVAILABLE") &&
          !CompactPlaybackPresentation.AutorunNativeConnected(true, true, false,
              "UNAVAILABLE") &&
          !CompactPlaybackPresentation.AutorunNativeConnected(false, true, false,
              "NATIVE_CONNECTED") &&
          CompactPlaybackPresentation.AutorunNativeConnected(true, true, false,
              "NATIVE_CONNECTED") &&
          CompactPlaybackPresentation.AutorunNativeConnected(true, true, false,
              "NATIVE_MAPPING_ACCEPTED") &&
          CompactPlaybackPresentation.AutorunNativeConnected(true, true, false,
              "NATIVE_SOURCE_VERIFIED"),
          "W158 autorun waits for a real live native host after boot, delayed Yandex open and module repair");
    Test(CompactPlaybackPresentation.AutorunAwaitingPlayerMessage ==
             "Откройте Яндекс Музыку или нажмите Стоп → Старт для подключения." &&
         CompactPlaybackPresentation.IdleTrackPrompt ==
             "Откройте Яндекс Музыку и выберите песню." &&
         CompactPlaybackPresentation.ShouldShowAutorunAwaitingPlayerHint(
             true, true, false, false, "UNAVAILABLE") &&
         !CompactPlaybackPresentation.ShouldShowAutorunAwaitingPlayerHint(
             true, true, true, false, "NATIVE_CONNECTED") &&
         !CompactPlaybackPresentation.ShouldShowAutorunAwaitingPlayerHint(
             false, true, false, false, "UNAVAILABLE") &&
         !CompactPlaybackPresentation.ShouldShowAutorunAwaitingPlayerHint(
             true, false, false, false, "UNAVAILABLE"),
         "W201 autorun hint is plain separate guidance only while Windows autorun awaits Yandex");
    var metadataClock = DateTimeOffset.UtcNow;
    Test(BridgeServer.IsHeartbeatFresh(metadataClock.AddSeconds(-5), metadataClock) &&
         !BridgeServer.IsHeartbeatFresh(metadataClock.AddSeconds(-20), metadataClock) &&
         BridgeServer.IsTrackMetadataDisplayable(metadataClock.AddSeconds(-8), metadataClock, true, false) &&
         !BridgeServer.IsTrackMetadataDisplayable(metadataClock.AddSeconds(-10), metadataClock, true, false) &&
         !BridgeServer.IsTrackMetadataDisplayable(metadataClock.AddSeconds(-2), metadataClock, false, false) &&
         !BridgeServer.IsTrackMetadataDisplayable(metadataClock.AddSeconds(-2), metadataClock, true, true) &&
         BridgeServer.IsTransientTrackMetadataGap(false, "NATIVE_CONNECTED", "PLAYING") &&
         BridgeServer.IsTransientTrackMetadataGap(false, "NATIVE_RECOVERING", "PAUSED") &&
         !BridgeServer.IsTransientTrackMetadataGap(false, "UNAVAILABLE", "PLAYING") &&
         !BridgeServer.IsTransientTrackMetadataGap(false, "NATIVE_CONNECTED", "STOPPED"),
         "W163/W189 current-track identity expires consistently for UI, upload and proposal after the same 9-second metadata grace");
    var rendererGapHeartbeatAt = metadataClock.AddSeconds(-1);
    Test(CompactPlaybackPresentation.IsTransientRendererUnavailable(true, true, true,
             "UNAVAILABLE", rendererGapHeartbeatAt, metadataClock) &&
         !CompactPlaybackPresentation.IsTransientRendererUnavailable(true, true, true,
             "UNAVAILABLE", metadataClock.AddMilliseconds(-2600), metadataClock) &&
         !CompactPlaybackPresentation.IsTransientRendererUnavailable(true, false, true,
             "UNAVAILABLE", rendererGapHeartbeatAt, metadataClock) &&
         !CompactPlaybackPresentation.IsTransientRendererUnavailable(false, true, true,
             "UNAVAILABLE", rendererGapHeartbeatAt, metadataClock) &&
         !CompactPlaybackPresentation.IsTransientRendererUnavailable(true, true, false,
             "UNAVAILABLE", rendererGapHeartbeatAt, metadataClock) &&
         !CompactPlaybackPresentation.IsTransientRendererUnavailable(true, true, true,
             "NATIVE_CONNECTED", rendererGapHeartbeatAt, metadataClock) &&
         !CompactPlaybackPresentation.IsTransientRendererUnavailable(true, false, true,
             "UNAVAILABLE", DateTimeOffset.MinValue, metadataClock),
         "W189 a fresh UNAVAILABLE heartbeat is a short renderer handoff, while real process exit remains disconnected");

    Test(CompactPlaybackPresentation.TrackPlaceholder(true, false, "UNKNOWN",
             false, false, true, true) == "Подключитесь к Яндекс Музыке" &&
         UserFacingPlaybackHealth.CurrentTrack("UNAVAILABLE", true,
             "none", "UNKNOWN", "UNKNOWN", true).Message ==
             "Подключитесь к Яндекс Музыке" &&
         CompactPlaybackPresentation.TrackPlaceholder(false, false, "UNKNOWN",
             true, false, true, true) == "Подключитесь к Яндекс Музыке" &&
         UserFacingPlaybackHealth.CurrentTrack("UNAVAILABLE", false,
             "none", "UNKNOWN", "UNKNOWN", true).Message ==
             "Подключитесь к Яндекс Музыке",
         "W157 missing Yandex player remains explicit even while VPN/server recovery suspends the bridge");
    Test(UserFacingPlaybackHealth.CurrentTrack("NATIVE_SOURCE_VERIFIED", true,
             "approved", "ACTIVE_REPLACEMENT", "PLAYING").Level ==
         UserFacingPlaybackHealth.Severity.Good &&
         UserFacingPlaybackHealth.CurrentTrack("NATIVE_SOURCE_VERIFIED", true,
             "approved", "ACTIVE_REPLACEMENT", "PLAYING").Message ==
             CompactPlaybackPresentation.ActiveVersionMessage &&
         UserFacingPlaybackHealth.CurrentTrack("NATIVE_MAPPING_ACCEPTED", true,
             "approved", "UNKNOWN", "PLAYING").Level ==
         UserFacingPlaybackHealth.Severity.Neutral &&
         UserFacingPlaybackHealth.CurrentTrack("NATIVE_MAPPING_ACCEPTED", true,
             "approved", "UNKNOWN", "PLAYING").Message ==
             CompactPlaybackPresentation.VersionAvailableMessage,
         "W141 only native decoder proof may activate green replacement status");
    Test(UserFacingPlaybackHealth.CurrentTrack("NATIVE_ORIGINAL_SOURCE_VERIFIED", true,
             "approved", "ORIGINAL", "PLAYING").Message.Contains("оригинал") &&
         !UserFacingPlaybackHealth.CurrentTrack("NATIVE_CONNECTED", true,
             "approved", "ORIGINAL", "PLAYING").Message.Contains("оригинал"),
         "W151 renderer ORIGINAL hint alone never claims current original playback");
    Test(CompactPlaybackPresentation.StartupComplete(true, true) &&
         !CompactPlaybackPresentation.StartupComplete(true, false) &&
         !CompactPlaybackPresentation.StartupComplete(false, true),
         "W151 startup completes only on a fresh enabled current-player lease");
    Test(CompactPlaybackPresentation.NetworkRecoveryMessage == "Связь с сервером восстанавливается." &&
         !CompactPlaybackPresentation.NetworkRecoveryMessage.Contains("не переключаем"),
         "W160 VPN recovery is shown as a temporary server-connection state, not a playback failure");
    Test(CompactPlaybackPresentation.NetworkRecoveryPlaybackMessage("PLAYING") == "Музыка продолжает играть." &&
         CompactPlaybackPresentation.NetworkRecoveryPlaybackMessage("PAUSED") == "Музыка на паузе." &&
         CompactPlaybackPresentation.NetworkRecoveryPlaybackMessage("STOPPED") == "Воспроизведение остановлено." &&
         CompactPlaybackPresentation.NetworkRecoveryPlaybackMessage("UNKNOWN") == "",
         "W160 recovery copy reflects only the last fresh playback state captured before bridge suspension");
    Test(CompactPlaybackPresentation.TrackPlaceholder(false, false, "PLAYING",
             true, false, true) == "Музыка продолжает играть." &&
         CompactPlaybackPresentation.TrackPlaceholder(false, false, "PAUSED",
             true, false, true) == "Музыка на паузе." &&
         CompactPlaybackPresentation.TrackPlaceholder(false, false, "UNKNOWN",
             true, false, true) == "",
         "W160 compact track line preserves last-known playing/paused state during server recovery");
    Test(CompactPlaybackPresentation.ConnectingMessage ==
             "Подождите, идёт подключение\nк Яндекс Музыке." &&
         CompactPlaybackPresentation.TrackStatusBottomSpacingPx == 18 &&
         CompactPlaybackPresentation.ActiveTrackStatusHeightPx == 28 &&
         CompactPlaybackPresentation.ActiveTrackStatusBottomSpacingPx == 2 &&
         CompactPlaybackPresentation.StaleHeartbeatMessage("PLAYING") == "Музыка продолжает играть." &&
         CompactPlaybackPresentation.StaleHeartbeatMessage("PAUSED") == "Пауза" &&
         CompactPlaybackPresentation.StaleHeartbeatMessage("UNKNOWN") == "" &&
         CompactPlaybackPresentation.TrackPlaceholder(false, false, "UNKNOWN",
             false, false, true) ==
             "Подмена выключена. Нажмите «Старт», чтобы подключиться к Яндекс Музыке" &&
         CompactPlaybackPresentation.TrackPlaceholder(false, false, "UNKNOWN",
             false, true, true) == CompactPlaybackPresentation.ConnectingMessage &&
         CompactPlaybackPresentation.TrackPlaceholder(true, false, "UNKNOWN",
             false, true, true) == CompactPlaybackPresentation.ConnectingMessage,
         "W161 compact UI uses the agreed Start, disabled and Yandex connection copy");
    Test(CompactPlaybackPresentation.ServiceConnected(true, true, false) &&
         !CompactPlaybackPresentation.ServiceConnected(false, true, false) &&
         !CompactPlaybackPresentation.ServiceConnected(true, false, false) &&
         !CompactPlaybackPresentation.ServiceConnected(true, true, true),
         "W164 service indicator stays tied to a fresh native heartbeat, not a pending server-route recheck");
    Test(CompactPlaybackPresentation.TrackTitle("", "Предыдущая песня", true) ==
             "Предыдущая песня" &&
         CompactPlaybackPresentation.TrackTitle("", "Предыдущая песня", false) == "" &&
         CompactPlaybackPresentation.TrackTitle("Новая песня", "Предыдущая песня", true) ==
             "Новая песня" &&
         CompactPlaybackPresentation.PresenceStatusMessage("") == "" &&
         CompactPlaybackPresentation.PresenceStatusMessage("checking") == "" &&
         CompactPlaybackPresentation.PresenceStatusMessage("approved") ==
             CompactPlaybackPresentation.VersionAvailableMessage,
         "W189 track transition shows neutral presence-check copy instead of stale action state");

     var presenceNow = DateTimeOffset.UtcNow;
     Test(CompactPlaybackPresentation.PresenceCacheFresh("pending",
              presenceNow.AddSeconds(-14), presenceNow) &&
          CompactPlaybackPresentation.PresenceCacheFresh("none",
              presenceNow.AddSeconds(-1), presenceNow) &&
          !CompactPlaybackPresentation.PresenceCacheFresh("pending",
              presenceNow.AddSeconds(-15), presenceNow) &&
          !CompactPlaybackPresentation.PresenceCacheFresh("checking",
              presenceNow.AddSeconds(-1), presenceNow) &&
          !CompactPlaybackPresentation.PresenceCacheFresh("error",
              presenceNow.AddSeconds(-1), presenceNow),
          "W189 presence cache is bounded to 15 seconds and only authoritative states are cacheable");
     Test(CompactPlaybackPresentation.PendingPresenceRefreshDue("pending",
              presenceNow.AddSeconds(-2), presenceNow) &&
          !CompactPlaybackPresentation.PendingPresenceRefreshDue("pending",
              presenceNow.AddMilliseconds(-1999), presenceNow) &&
          CompactPlaybackPresentation.PendingPresenceRefreshDue("pending",
              DateTimeOffset.MinValue, presenceNow) &&
          !CompactPlaybackPresentation.PendingPresenceRefreshDue("approved",
              presenceNow.AddMinutes(-1), presenceNow) &&
          !CompactPlaybackPresentation.PendingPresenceRefreshDue("none",
              presenceNow.AddMinutes(-1), presenceNow),
          "W198 only a pending current-track status becomes due for the two-second visible-window refresh");
     Test(CompactPlaybackPresentation.CurrentPresenceRefreshDue("none",
              presenceNow.AddSeconds(-15), presenceNow, false) &&
          !CompactPlaybackPresentation.CurrentPresenceRefreshDue("approved",
              presenceNow.AddSeconds(-14), presenceNow, true) &&
          CompactPlaybackPresentation.CurrentPresenceRefreshDue("pending",
              presenceNow.AddSeconds(-2), presenceNow, true) &&
          !CompactPlaybackPresentation.CurrentPresenceRefreshDue("pending",
              presenceNow.AddSeconds(-2), presenceNow, false) &&
          CompactPlaybackPresentation.RetainConfirmedPresence("none", "error") == "none" &&
          CompactPlaybackPresentation.RetainConfirmedPresence("pending", "error") == "pending" &&
          CompactPlaybackPresentation.RetainConfirmedPresence("checking", "error") == "error",
          "Current-track display is revalidated in the background without discarding confirmed state on transport failure");
     var contributionMemory = new CompactContributionMemory();
     Test(contributionMemory.BindAccount(true, "https://api.celikom.com", "install", "a@example.com"),
          "A contribution cache starts with an authenticated account scope");
     var accountGeneration = contributionMemory.Generation;
     contributionMemory.RememberVersion("123", "requested", presenceNow);
     contributionMemory.RememberVersion("456", "approved", presenceNow);
     Test(contributionMemory.TryGetVersion("123", out var proposedVersion) && proposedVersion.Status == "requested" &&
          !CompactContributionMemory.CanSuggest(proposedVersion.Status) && CompactContributionMemory.CanUpload(proposedVersion.Status) &&
          contributionMemory.TryGetVersion("456", out var secondVersion) && secondVersion.Status == "approved" &&
          !contributionMemory.BindAccount(true, "https://api.celikom.com", "install", "A@example.com") &&
          contributionMemory.IsCurrent(accountGeneration),
          "Confirmed proposals persist across track switches independently of audio-upload state");
     Test(contributionMemory.BindAccount(true, "https://api.celikom.com", "install", "b@example.com") &&
          !contributionMemory.IsCurrent(accountGeneration) &&
          !contributionMemory.TryGetVersion("123", out _),
          "An account switch invalidates all old contribution data and in-flight generations");
     foreach (var (audioStatus, proposal, state, suggest, upload) in new[]
     {
         ("none", "none", "none", true, true),
         ("none", "pending", "requested", false, true),
         ("none", "reviewed", "reviewed", false, true),
         ("pending", "pending", "pending", false, false),
         ("approved", "none", "approved", false, false)
     })
     {
         var contract = System.Text.Json.JsonSerializer.SerializeToElement(new
         {
             status = audioStatus, request_status = proposal, state,
             can_suggest = suggest, can_upload = upload
         });
         var post = System.Text.Json.JsonSerializer.SerializeToElement(new { duplicate = true, track_state = contract });
         Test(CompactContributionMemory.ParseState(contract) == state &&
              CompactContributionMemory.ParseSuggestionResult(post) == state &&
              CompactContributionMemory.CanSuggest(state) == suggest &&
              CompactContributionMemory.CanUpload(state) == upload &&
              CompactContributionMemory.AudioStatus(state) == audioStatus,
              "Global moderation v2: " + state);
     }
     Test(CompactContributionMemory.ParseState(System.Text.Json.JsonSerializer.SerializeToElement(new
          { status = "none", request_status = "pending", state = "requested", can_suggest = true, can_upload = true })) == "error" &&
          CompactContributionMemory.ParseState(System.Text.Json.JsonSerializer.SerializeToElement(new { status = "none" })) == "error" &&
          !CompactContributionMemory.CanSuggest("error") && !CompactContributionMemory.CanUpload("error"),
          "Unknown/inconsistent moderation never permits submission");
     var resetContract = System.Text.Json.JsonSerializer.SerializeToElement(new
          { status = "none", request_status = "none", state = "none", can_suggest = true, can_upload = true });
     var resetState = CompactContributionMemory.ParseState(resetContract);
     contributionMemory.RememberVersion("123", "requested", presenceNow);
     contributionMemory.RememberVersion("123", resetState, presenceNow.AddSeconds(2));
     Test(resetState == "none" && CompactContributionMemory.CanSuggest(resetState) &&
          CompactContributionMemory.CanUpload(resetState) &&
          CompactPlaybackPresentation.RetainConfirmedPresence("requested", resetState) == "none" &&
          CompactPlaybackPresentation.RetainConfirmedPresence("pending", resetState) == "none" &&
          contributionMemory.TryGetVersion("123", out var resetVersion) && resetVersion.Status == "none" &&
          CompactContributionMemory.ParseState(System.Text.Json.JsonSerializer.SerializeToElement(new
          { status = "none", request_status = "rejected", state = "rejected", can_suggest = false, can_upload = true })) == "error",
          "Rejected/deleted contribution resets both forms and cached state; old rejected contract is invalid");
     Test(BridgeServer.NextCurrentTrackRevalidationEpoch(0) == 1 &&
          BridgeServer.NextCurrentTrackRevalidationEpoch(41) == 42 &&
          BridgeServer.NextCurrentTrackRevalidationEpoch(int.MaxValue) == 1,
          "W198 current-track approval refresh tickets advance safely");
     Test(CompactPlaybackPresentation.PresenceResponseMatchesCurrent("123", 7, "123", 7) &&
          !CompactPlaybackPresentation.PresenceResponseMatchesCurrent("456", 7, "123", 7) &&
          !CompactPlaybackPresentation.PresenceResponseMatchesCurrent("123", 8, "123", 7),
          "W189 stale presence responses cannot overwrite a newer track or mutation epoch");
    Test(CompactPlaybackPresentation.TrackPlaceholder(true, false, "PLAYING",
             false, false, true) == "Музыка продолжает играть." &&
         CompactPlaybackPresentation.TrackPlaceholder(true, false, "UNKNOWN",
             false, false, true) == "" &&
         CompactPlaybackPresentation.TrackPlaceholder(true, true, "UNKNOWN",
             false, false, true) == "",
         "W161 unknown track state no longer refers to an unspecified current player");
    Test(CompactPlaybackPresentation.TrackPlaceholder(true, true, "PAUSED",
             false, false, true) == "Пауза" &&
         CompactPlaybackPresentation.TrackPlaceholder(true, true, "STOPPED",
             false, false, true) == "" &&
         CompactPlaybackPresentation.TrackPlaceholder(true, true, "PLAYING",
             false, false, true).Contains("Играет"),
         "W151 compact UI preserves PLAYING/PAUSED/STOPPED when metadata is unavailable");
    Test(!CompactPlaybackPresentation.StartupTimeoutMessage.Contains("текущего плеера") &&
         CompactPlaybackPresentation.StartupTimeoutMessage.Contains("Яндекс Музыке"),
         "W161 startup timeout names the Yandex application instead of an unspecified player");
    Test(UserFacingPlaybackHealth.CurrentTrack("NATIVE_MAPPING_ACCEPTED", true,
             "approved", "UNKNOWN", "PAUSED").Message == "Пауза" &&
         UserFacingPlaybackHealth.CurrentTrack("NATIVE_MAPPING_ACCEPTED", true,
             "approved", "UNKNOWN", "STOPPED").Message ==
             "Воспроизведение остановлено" &&
         UserFacingPlaybackHealth.CurrentTrack("NATIVE_SOURCE_VERIFIED", true,
             "approved", "ACTIVE_REPLACEMENT", "PLAYING").Message ==
             CompactPlaybackPresentation.ActiveVersionMessage &&
         UserFacingPlaybackHealth.CurrentTrack("NATIVE_SOURCE_VERIFIED", true,
             "approved", "ACTIVE_REPLACEMENT", "PAUSED").Level ==
             UserFacingPlaybackHealth.Severity.Neutral,
         "W161 short version status stays separate from connected service and pause");
    Test(UserFacingPlaybackHealth.Track("RESOLVING", true, "approved").Level ==
        UserFacingPlaybackHealth.Severity.Neutral,
        "W82 normal resolving status is not a customer warning");
    Test(!UserFacingPlaybackHealth.Track("ORIGINAL", true, "approved").Message.Contains("оригинал") &&
         UserFacingPlaybackHealth.Track("NATIVE_ORIGINAL_SOURCE_VERIFIED", true, "approved")
             .Message.Contains("Оригинальный источник"),
        "W151 only explicit original-source proof is surfaced quietly");
    Test(UserFacingPlaybackHealth.Track("OFF", false, "approved").Level ==
        UserFacingPlaybackHealth.Severity.Neutral,
        "W82 explicitly stopped service is not a failure");
    // W83: recurring entitlement checks must not flash the promo label.
    const string lifetime = "Промокод · доступ навсегда";
    Test(CompactAccessRefresh.WhileChecking(lifetime, "install-1",
        "owner@example.test", "install-1", "OWNER@example.test") == lifetime,
        "W83 15s repeated entitlement request keeps confirmed lifetime promo visible");
    Test(CompactAccessRefresh.WhileChecking("Подписка до 1 января",
        "install-1", "owner@example.test", "install-1", "owner@example.test") ==
        "Подписка до 1 января",
        "W83 subscription label stays steady through server revalidation");
    Test(CompactAccessRefresh.WhileChecking(lifetime, "install-1",
        "owner@example.test", "install-2", "owner@example.test") ==
        CompactAccessRefresh.Checking,
        "W83 different device never sees previous lifetime promo");
    Test(CompactAccessRefresh.WhileChecking(lifetime, "install-1",
        "owner@example.test", "install-1", "another@example.test") ==
        CompactAccessRefresh.Checking,
        "W83 account switch never sees old account's entitlement");
    Test(CompactAccessRefresh.WhileChecking("Доступ не подтверждён", "",
        "", "install-1", "owner@example.test") == CompactAccessRefresh.Checking,
        "W83 unverified access always displays checking until server responds");
    Test(!CompactAccessRefresh.NeedsLabelChange(lifetime, lifetime) &&
        CompactAccessRefresh.NeedsLabelChange(lifetime, "Подписка завершена"),
        "W83 no text repaint for identical label but real revocation must repaint");
    // W88: one-time default-on enrollment is a preference, never
    // a playback entitlement. A recorded opt-out must survive upgrades.
    Test(WindowsLaunchSettings.ShouldEnableDefault(false),
        "W88 initial clean install enables tray autostart by default");
    Test(!WindowsLaunchSettings.ShouldEnableDefault(true),
        "W88 explicit autostart choice must never be overwritten on later launch");
    Test(WindowsLaunchSettings.StartupApprovalIsEnabled(null) &&
         WindowsLaunchSettings.StartupApprovalIsEnabled(
             new byte[] { 0x02, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }) &&
         WindowsLaunchSettings.StartupApprovalIsEnabled(
             new byte[] { 0x04, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }) &&
         WindowsLaunchSettings.StartupApprovalIsEnabled(
             new byte[] { 0x06, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }) &&
         WindowsLaunchSettings.StartupApprovalIsEnabled(
             new byte[] { 0x08, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }),
         "W153 absent and all known Windows StartupApproved ON markers agree with CELIKOM ON");
    Test(!WindowsLaunchSettings.StartupApprovalIsEnabled(
             new byte[] { 0x03, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }) &&
         !WindowsLaunchSettings.StartupApprovalIsEnabled(
             new byte[] { 0x07, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }) &&
         !WindowsLaunchSettings.StartupApprovalIsEnabled(
             new byte[] { 0x09, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }) &&
         !WindowsLaunchSettings.StartupApprovalIsEnabled(
             new byte[] { 0x63, 0x60, 0x60, 0x60, 0x62, 0xF9, 0x8C, 0x76,
                 0xC5, 0x3B, 0xD9, 0x91 }) &&
         !WindowsLaunchSettings.StartupApprovalIsEnabled(new byte[] { 0x02 }),
         "W153 Windows Startup Settings OFF markers and malformed data never trigger background resume");
    Test(WindowsLaunchSettings.ShouldPreserveExistingWindowsOptOut(true,
             new byte[] { 0x03, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }) &&
         WindowsLaunchSettings.ShouldPreserveExistingWindowsOptOut(true,
             new byte[] { 0x63, 0x60, 0x60, 0x60, 0x62, 0xF9, 0x8C, 0x76,
                 0xC5, 0x3B, 0xD9, 0x91 }) &&
         !WindowsLaunchSettings.ShouldPreserveExistingWindowsOptOut(true,
             new byte[] { 0x02, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }) &&
         !WindowsLaunchSettings.ShouldPreserveExistingWindowsOptOut(false,
             new byte[] { 0x03, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 }),
         "W153 first-launch default never overrides a pre-existing Windows Startup OFF choice");
    if (OperatingSystem.IsWindows())
    {
        const string runKeyPath = @"Software\Microsoft\Windows\CurrentVersion\Run";
        const string approvalKeyPath =
            @"Software\Microsoft\Windows\CurrentVersion\Explorer\StartupApproved\Run";
        const string settingsKeyPath = @"Software\CELIKOM\Windows";
        const string runName = "CELIKOM";
        const string choiceName = "AutoRunConfigured";

        static (bool Exists, object? Value, RegistryValueKind Kind) CaptureRegistryValue(
            string path, string name)
        {
            using var key = Registry.CurrentUser.OpenSubKey(path);
            if (key is null || !key.GetValueNames().Contains(name,
                StringComparer.OrdinalIgnoreCase))
                return (false, null, RegistryValueKind.None);
            return (true, key.GetValue(name, null,
                RegistryValueOptions.DoNotExpandEnvironmentNames),
                key.GetValueKind(name));
        }
        static void RestoreRegistryValue(string path, string name,
            (bool Exists, object? Value, RegistryValueKind Kind) snapshot)
        {
            using var key = Registry.CurrentUser.CreateSubKey(path, writable: true)
                ?? throw new InvalidOperationException("W153_REGISTRY_RESTORE_FAILED");
            if (snapshot.Exists)
                key.SetValue(name, snapshot.Value!, snapshot.Kind);
            else
                key.DeleteValue(name, throwOnMissingValue: false);
        }

        var oldRun = CaptureRegistryValue(runKeyPath, runName);
        var oldApproval = CaptureRegistryValue(approvalKeyPath, runName);
        var oldChoice = CaptureRegistryValue(settingsKeyPath, choiceName);
        var testExe = Path.Combine(Path.GetTempPath(), "CELIKOM Test",
            "CELIKOM.Companion.exe");
        try
        {
            RestoreRegistryValue(runKeyPath, runName, (false, null, RegistryValueKind.None));
            RestoreRegistryValue(approvalKeyPath, runName, (false, null, RegistryValueKind.None));
            RestoreRegistryValue(settingsKeyPath, choiceName, (false, null, RegistryValueKind.None));

            Test(WindowsLaunchSettings.EnsureFirstLaunchDefault(testExe) &&
                 WindowsLaunchSettings.IsRunAtLoginEnabled(testExe),
                "W153 real HKCU first launch creates an enabled quiet Run entry");
            using (var run = Registry.CurrentUser.OpenSubKey(runKeyPath))
                Test(run?.GetValue(runName) as string ==
                     WindowsLaunchSettings.BuildRunCommand(testExe),
                    "W153 tray state and actual HKCU Run command agree");

            using (var approval = Registry.CurrentUser.CreateSubKey(approvalKeyPath, writable: true))
                approval!.SetValue(runName,
                    new byte[] { 0x03, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 },
                    RegistryValueKind.Binary);
            using (var settings = Registry.CurrentUser.CreateSubKey(settingsKeyPath, writable: true))
                settings!.DeleteValue(choiceName, throwOnMissingValue: false);
            Test(!WindowsLaunchSettings.EnsureFirstLaunchDefault(testExe) &&
                 !WindowsLaunchSettings.IsRunAtLoginEnabled(testExe),
                "W153 first enrollment preserves a pre-existing Windows Startup OFF choice");
            using (var settings = Registry.CurrentUser.OpenSubKey(settingsKeyPath))
                Test(settings?.GetValue(choiceName) is int choice && choice == 1,
                    "W153 adopted Windows OFF becomes sticky across future launches/upgrades");

            Test(WindowsLaunchSettings.TrySetRunAtLogin(testExe, true) &&
                 WindowsLaunchSettings.IsRunAtLoginEnabled(testExe),
                "W153 explicit tray ON removes Windows Startup OFF and enables Run");
            using (var approval = Registry.CurrentUser.OpenSubKey(approvalKeyPath))
                Test(approval?.GetValue(runName) is null,
                    "W153 explicit tray ON clears the OS-level disabled marker");

            Test(WindowsLaunchSettings.TrySetRunAtLogin(testExe, false) &&
                 !WindowsLaunchSettings.IsRunAtLoginEnabled(testExe) &&
                 !WindowsLaunchSettings.EnsureFirstLaunchDefault(testExe),
                "W153 explicit tray OFF survives restart and in-place app upgrade");
            using (var run = Registry.CurrentUser.OpenSubKey(runKeyPath))
                Test(run?.GetValue(runName) is null,
                    "W153 explicit tray OFF removes only CELIKOM's own Run value");
        }
        finally
        {
            RestoreRegistryValue(runKeyPath, runName, oldRun);
            RestoreRegistryValue(approvalKeyPath, runName, oldApproval);
            RestoreRegistryValue(settingsKeyPath, choiceName, oldChoice);
        }
    }

    // W55: reopening the GUI manually must NEVER inherit the Windows-login
    // background auto-resume timer, even when saved playback intent exists.
    Test(!PlaybackStartGate.CanBackgroundAutoResume(false) &&
          PlaybackStartGate.CanBackgroundAutoResume(true),
        "W55 manual launch cannot auto-enable; genuine Windows background startup can");

    Test(TrackVersionDiagnostics.Classify("approved") == "TRACK_VERSION_ACTIVE" &&
          TrackVersionDiagnostics.Classify("pending") == "TRACK_VERSION_PENDING" &&
          TrackVersionDiagnostics.Classify("none") == "TRACK_VERSION_NO_ACTIVE" &&
          TrackVersionDiagnostics.Classify("requested") == "TRACK_VERSION_REQUESTED" &&
          TrackVersionDiagnostics.Classify("reviewed") == "TRACK_VERSION_REVIEWED" &&
          TrackVersionDiagnostics.Classify("error") == "TRACK_VERSION_UNKNOWN",
        "W55 per-track API statuses remain distinct; transport errors never mean absent");

    // W87: Windows login persistence is only a remembered user preference.
    // It can never replace server entitlement or grant access by itself.
    const string loginInstallation = "94e77e24-9abc-4c68-b3c0-a3e7aa1bb516";
    const string loginEmail = "owner@example.test";
    var loginFingerprint = WindowsLaunchSettings.FingerprintForTest(
        loginInstallation, loginEmail);
    Test(WindowsLaunchSettings.ShouldResume(true, true, loginFingerprint,
        loginInstallation, "OWNER@example.test"),
        "W87 explicit autostart and same signed-in account can request a server check");
    Test(!WindowsLaunchSettings.ShouldResume(false, true, loginFingerprint,
        loginInstallation, loginEmail),
        "W87 disabling autostart prevents all automatic playback attempts");
    Test(!WindowsLaunchSettings.ShouldResume(true, false, loginFingerprint,
        loginInstallation, loginEmail),
        "W87 last user Stop prevents silent resume across reboot");
    Test(WindowsLaunchSettings.ShouldResume(true, true, loginFingerprint,
        loginInstallation, loginEmail) &&
        !CompactPlaybackPresentation.AutorunNativeConnected(true, false, false,
            "UNAVAILABLE") &&
        !WindowsLaunchSettings.ShouldResume(true, false, loginFingerprint,
            loginInstallation, loginEmail),
        "W158 saved Start intent waits without a player; Stop before Yandex opens cancels future resume");
    Test(!WindowsLaunchSettings.ShouldResume(true, true, loginFingerprint,
        "c6e77e24-9abc-4c68-b3c0-a3e7aa1bb516", loginEmail),
        "W87 new installation never inherits another installation's Start");
    Test(!WindowsLaunchSettings.ShouldResume(true, true, loginFingerprint,
        loginInstallation, "other@example.test"),
        "W87 another account never inherits previous user's Start");
    Test(!WindowsLaunchSettings.ShouldResume(true, true, null,
        loginInstallation, loginEmail),
        "W87 missing saved intent cannot enable background");
    var runCmd = WindowsLaunchSettings.BuildRunCommand(
        @"C:\Program Files\CELIKOM\CELIKOM.Companion.exe");
    Test(runCmd.StartsWith('"') && runCmd.EndsWith(" --background") &&
        runCmd.Contains(@"C:\Program Files\CELIKOM\CELIKOM.Companion.exe"),
        "W87 HKCU Run command quotes paths with spaces and starts quietly");
    Test(UserFacingPlaybackHealth.Host(
        Celikom.NativeInstaller.NativeInstallState.Active, null,
        moduleMatches:false).Level == UserFacingPlaybackHealth.Severity.Neutral,
        "W87 normal new-app module refresh is a neutral Start hint, not red alarm");
    Test(UserFacingPlaybackHealth.Host(
        Celikom.NativeInstaller.NativeInstallState.Active, null,
        moduleMatches:false).Message.Contains("Старт"),
        "W87 repair instruction references the real Start button");

    Test(!PlaybackStartGate.CanAcceptStart(true, false, false, false, true, false,
              false, true) &&
          !PlaybackStartGate.CanAcceptStart(true, false, false, false, false, false,
              false, true) &&
          PlaybackStartGate.CanAcceptStart(true, false, false, false, true, false,
              false, false),
          "W158 Start is disabled throughout automatic VPN recovery and restored after its cancellation");
    Test(PlaybackStartGate.CanAcceptStart(true, false, false, false, false, false, false) &&
         !PlaybackStartGate.CanAcceptStart(true, false, false, true, false, false, false) &&
         !PlaybackStartGate.CanAcceptStart(true, true, false, false, false, false, false) &&
         !PlaybackStartGate.CanAcceptStart(true, false, true, false, false, false, false) &&
         !PlaybackStartGate.CanAcceptStart(true, false, false, false, true, true, false) &&
         !PlaybackStartGate.CanAcceptStart(false, false, false, false, false, false, false) &&
         !PlaybackStartGate.CanAcceptStart(true, false, false, false, false, false, true),
        "W121 Start gate blocks duplicate clicks while pending, integration/update busy, already enabled or closing");

    // W75: a temporary /auth/me failure must never hide an already
    // verified owner's diagnostics button, but never authorizes export.
    var temporaryError = new HttpRequestException("synthetic unreachable");
    Test(DiagnosticsAccessRecovery.KeepButtonOnFailure(
        true, true, "https://example.test", "installation-1", "owner@example.test",
        "https://example.test", "installation-1", "OWNER@example.test", temporaryError),
        "W75 existing verified owner keeps diagnostics control visible during transient network failure");
    Test(!DiagnosticsAccessRecovery.KeepButtonOnFailure(
        false, true, "https://example.test", "installation-1", "owner@example.test",
        "https://example.test", "installation-1", "owner@example.test", temporaryError),
        "W75 never shows developer diagnostics for unverified user");
    Test(!DiagnosticsAccessRecovery.KeepButtonOnFailure(
        true, true, "https://example.test", "installation-1", "owner@example.test",
        "https://example.test", "installation-1", "other@example.test", temporaryError),
        "W75 account switch always hides previous owner's diagnostics");
    Test(!DiagnosticsAccessRecovery.KeepButtonOnFailure(
        true, true, "https://example.test", "installation-1", "owner@example.test",
        "https://example.test", "installation-2", "owner@example.test", temporaryError),
        "W75 device change never reuses prior owner identity");
    Test(!DiagnosticsAccessRecovery.KeepButtonOnFailure(
        true, false, "https://example.test", "installation-1", "owner@example.test",
        "https://example.test", "installation-1", "owner@example.test", temporaryError),
        "W75 logout always revokes diagnostics");
    Test(!DiagnosticsAccessRecovery.KeepButtonOnFailure(
        true, true, "https://example.test", "installation-1", "owner@example.test",
        "https://example.test", "installation-1", "owner@example.test",
        new ApiFailure(403, "ACCESS_DENIED")),
        "W75 real server permission denial hides owner diagnostics");

    Test(YandexHostProbe.VerifiedVersion == "5.126.1.0", "pinned official host version");
    Test(YandexHostProbe.VerifiedAsarSha256.Length == 64, "pinned official ASAR fingerprint");
    Test(YandexHostProbe.Inspect(Path.Combine(folder, "yandex-not-installed")).Status ==
        YandexHostStatus.NotInstalled, "missing host does not prompt for patching");
    var incomplete = Path.Combine(folder, "broken-yandex");
    Directory.CreateDirectory(incomplete);
    File.WriteAllText(Path.Combine(incomplete, "Яндекс Музыка.exe"), "not an app");
    Test(YandexHostProbe.Inspect(incomplete).Status == YandexHostStatus.IncompleteInstallation,
        "incomplete install is never treated as compatible");
    Directory.Delete(incomplete, true);

    Test(BridgeServer.ValidNativeOrigin("https://desktop.app.music.yandex.net"),
        "native Yandex renderer is allowed");
    Test(!BridgeServer.ValidNativeOrigin("https://evil.yandex.net"),
        "unrelated renderer is denied");
    Test(!BridgeServer.ValidNativeOrigin("null"),
        "opaque origin denied without native capability");
    Test(BridgeServer.ValidNativeProtocolOrigin("null"),
        "custom Electron scheme can serialize an opaque origin");
    Test(BridgeServer.ValidNativeProtocolOrigin("musicapplication://desktop"),
        "exact official native protocol accepted for capability checking");
    Test(!BridgeServer.ValidNativeProtocolOrigin("file://local"),
        "arbitrary local protocol is not a native host");
    using (var native = new NativeTokenPublisher(Path.Combine(folder, "native-test")))
    {
        var key = new string('a', 64);
        native.Publish(key);
        Test(File.ReadAllText(native.FilePath) == key, "native bridge capability published");
        native.Publish(new string('b', 64));
        Test(File.ReadAllText(native.FilePath) == new string('b', 64),
            "native pairing capability rotates");
    }
    Test(!File.Exists(Path.Combine(folder, "native-test", "native-bridge.key")),
        "native bridge capability removed on shutdown");
    var store = new SessionStore(folder);
    var first = store.LoadOrCreate();
    Test(Guid.TryParse(first.InstallationId, out _), "device ID");
    Test(SessionStore.IsHexToken(first.BridgeToken), "bridge token");
    Test(first.AccessToken == "", "off by default");
    Test(Directory.GetFiles(folder).Length == 1, "only DPAPI session file");
    Test(!Encoding.UTF8.GetString(File.ReadAllBytes(Path.Combine(folder, "session.dpapi"))).Contains(first.BridgeToken),
        "bridge token is encrypted at rest");

    Test(CelikomApi.ProductionOrigin == "https://api.celikom.com",
        "new Windows installations use the Floki production API");
    Test(CelikomApi.GetLoginTargetClass(CelikomApi.ProductionOrigin) == "FLOKI" &&
         CelikomApi.GetLoginTargetClass("https://darkred-camel-588676.hostingersite.com") == "LEGACY" &&
         CelikomApi.GetLoginTargetClass("https://example.test") == "CUSTOM" &&
         CelikomApi.GetLoginTargetClass("not a URL") == "INVALID",
        "login diagnostics expose only the allowlisted origin class");

    // W188: migrate only the exact old production origin and preserve the
    // entire encrypted owner session, including InstallationId and all tokens.
    var migrationStore = new SessionStore(Path.Combine(folder, "origin-migration"));
    var legacySession = migrationStore.LoadOrCreate() with
    {
        Origin = "https://darkred-camel-588676.hostingersite.com",
        Email = "migration@example.test",
        AccessToken = new string('a', 64),
        RefreshToken = new string('b', 64)
    };
    migrationStore.Save(legacySession);
    using (var migratedApi = new CelikomApi(migrationStore))
    {
        var expected = legacySession with { Origin = "https://api.celikom.com" };
        Test(migratedApi.Settings == expected && migratedApi.IsLoggedIn &&
             migratedApi.Settings.InstallationId == legacySession.InstallationId &&
             migratedApi.Settings.BridgeToken == legacySession.BridgeToken,
            "Floki migration retains account, access/refresh/bridge tokens and installation");
        Test(migrationStore.LoadOrCreate() == expected,
            "Floki migration persists the encrypted DPAPI origin");
        Test(CelikomApi.MigrateProductionOrigin(expected) == expected,
            "Floki migration is idempotent");
        var custom = legacySession with { Origin = "https://example.test" };
        Test(CelikomApi.MigrateProductionOrigin(custom) == custom,
            "Floki migration leaves unrelated custom origins untouched");
        var lookalike = legacySession with
        {
            Origin = "https://darkred-camel-588676.hostingersite.com.example.test"
        };
        Test(CelikomApi.MigrateProductionOrigin(lookalike) == lookalike,
            "Floki migration rejects lookalike hostnames");
    }

    // W111: an updater must prove the SAME account and installation survived,
    // not merely that some new DPAPI file is decryptable after reinstall.
    var witnessDir = Path.Combine(folder, "session-identity-fixture");
    var witnessFile = Path.Combine(witnessDir, "session.dpapi");
    Test(SignedUpdateSessionIdentity.ReadExistingFingerprint(witnessFile) is null &&
         !File.Exists(witnessFile),
         "W111 checking for preserved session never creates a fresh login");
    var witnessStore = new SessionStore(witnessDir);
    var originalLogin = witnessStore.LoadOrCreate() with
    {
        Email = "owner@example.test",
        AccessToken = "old-access-token"
    };
    witnessStore.Save(originalLogin);
    var originalWitness = SignedUpdateSessionIdentity.ReadExistingFingerprint(witnessFile);
    Test(originalWitness is { Length: 64 } &&
         SignedUpdateSessionIdentity.ReadExisting(witnessFile)?.Email == "owner@example.test",
         "W111 original signed-in account identity can be read without mutation");
    witnessStore.Save(originalLogin with { AccessToken = "rotated-access-token" });
    Test(SignedUpdateSessionIdentity.ReadExistingFingerprint(witnessFile) == originalWitness,
         "W111 normal access-token refresh does not fake a session reset");
    witnessStore.Save(originalLogin with { InstallationId = Guid.NewGuid().ToString("D") });
    Test(SignedUpdateSessionIdentity.ReadExistingFingerprint(witnessFile) != originalWitness,
         "W111 newly recreated installation is not falsely marked preserved");
    witnessStore.Save(originalLogin with { Email = "other@example.test" });
    Test(SignedUpdateSessionIdentity.ReadExistingFingerprint(witnessFile) != originalWitness,
         "W111 different account is not falsely marked preserved");
    File.WriteAllBytes(witnessFile, new byte[256]);
    Test(SignedUpdateSessionIdentity.ReadExistingFingerprint(witnessFile) is null,
         "W111 corrupted DPAPI session never counts as healthy");

    var now = DateTimeOffset.UtcNow;
    var unix = now.ToUnixTimeSeconds() + 200;
    var audio = "/api/v1/audio/42?token=" + new string('a', 64) + "&expires=" + unix + "&sid=7";
    JsonElement Parse(object source) { using var json = JsonDocument.Parse(JsonSerializer.Serialize(source)); return json.RootElement.Clone(); }
    // W74: retry only an idempotent activation once after a bounded transient
    // network failure. A denial, throttle, or cancelled user intent is never
    // blindly replayed. The retry can authorize only from a fresh server JSON.
    var activationCalls = 0;
    var activationCodes = new List<string>();
    var freshAccess = Parse(new { allowed = true, source = "promo",
        valid_until = (string?)null, reason = "promo_lifetime" });
    var recoveredAccess = await StartupActivationRecovery.ActivateAsync(
        _ => {
            activationCalls++;
            return activationCalls == 1
                ? Task.FromException<JsonElement>(new HttpRequestException("synthetic route failure"))
                : Task.FromResult(freshAccess);
        }, () => true, activationCodes.Add);
    Test(activationCalls == 2 && recoveredAccess.GetProperty("allowed").GetBoolean() &&
         activationCodes.SequenceEqual(new [] {
             "ACTIVE_ENTITLEMENT_NETWORK_ERROR", "START_ENTITLEMENT_RETRY",
             "START_ENTITLEMENT_RETRY_OK"
         }), "W74 one network failure retries activation exactly once");
    activationCalls = 0;
    try {
        await StartupActivationRecovery.ActivateAsync(
            _ => {
                activationCalls++;
                return Task.FromException<JsonElement>(new ApiFailure(403, "ACCESS_DENIED"));
            }, () => true);
        throw new Exception("W74_DENIAL_MUST_THROW");
    } catch (ApiFailure denied) when (denied.HttpStatus == 403) { }
    Test(activationCalls == 1 && !StartupActivationRecovery.SafeToRetry(
        new ApiFailure(429, "RATE_LIMITED")), "W74 no retry for denial or throttle");
    activationCalls = 0;
    try {
        await StartupActivationRecovery.ActivateAsync(
            _ => {
                activationCalls++;
                return Task.FromException<JsonElement>(new HttpRequestException("synthetic"));
            }, () => false);
        throw new Exception("W74_INVALID_START_MUST_THROW");
    } catch (HttpRequestException) { }
    Test(activationCalls == 1, "W74 Stop/account change vetoes retry");
    var payload = Parse(new { found = true, audio_url = audio, expires_at = unix,
        duration_ms = 200_000, mime_type = "audio/mpeg", gain_db = 5.5 });
    var origin = GrantValidator.NormalizeOrigin("https://api.celikom.example");
    var grant = GrantValidator.FromResolve(payload, "123", origin, now);
    Test(grant != null, "real PHP ResolveService grant accepted");
    Test(grant!.ExpiresAt == unix * 1000, "server Unix seconds to JS milliseconds");
    Test(grant.MimeType == "audio/mpeg", "source mime survives bridge to native decoder");
    Test(grant.GainDb == 5.5, "W90 saved admin boost must survive typed Windows grant");
    Test(grant.GainApplied == false, "W91 raw grant cannot claim DSP applied");
    var gainWire = JsonSerializer.Serialize(grant, new JsonSerializerOptions(JsonSerializerDefaults.Web));
    Test(gainWire.Contains("gainDb"), "W90 native localhost grant includes camelCase gainDb");
    Test(GrantValidator.FromResolve(Parse(new { found = true, audio_url = audio,
        expires_at = unix, duration_ms = 200000, mime_type = "audio/mpeg" }),
        "123", origin, now)?.GainDb == 0,
        "W90 missing gain defaults to zero for older server contracts");
    Test(GrantValidator.FromResolve(Parse(new { found = true, audio_url = audio,
        expires_at = unix, duration_ms = 200000, mime_type = "audio/mpeg", gain_db = -9.0 }),
        "123", origin, now)?.GainDb == -9.0,
        "W90 negative admin gain survives grant as well");
    Test(GrantValidator.FromResolve(Parse(new { found = true, audio_url = audio,
        expires_at = unix, duration_ms = 200000, mime_type = "audio/mpeg", gain_db = 12.1 }),
        "123", origin, now) == null,
        "W90 rejects out-of-range admin gains");
    Test(GrantValidator.FromResolve(Parse(new { found = true, audio_url = audio,
        expires_at = unix, duration_ms = 200000, mime_type = "audio/mpeg", gain_db = "6" }),
        "123", origin, now) == null,
        "W90 rejects string gain and never guesses dB");
    Test(GrantValidator.FromResolve(Parse(new { found = true, audio_url = audio,
        expires_at = unix, duration_ms = 200000, mime_type = "audio/mpeg", gain_db = 1.25 }),
        "123", origin, now) == null,
        "W90 rejects unapproved fractional precision");
    var processedUrl = audio + "&variant=windows_gain_v1";
    var processed = GrantValidator.FromResolve(Parse(new { found = true,
        audio_url = processedUrl, expires_at = unix, duration_ms = 200000,
        mime_type = "audio/mpeg", gain_db = 11.5, gain_applied = true }),
        "123", origin, now);
    Test(processed?.GainApplied == true && processed.GainDb == 11.5 &&
         processed.AudioUrl.EndsWith("&variant=windows_gain_v1"),
         "W91 scoped offline render accepted only with explicit gain_applied");
    Test(GrantValidator.FromResolve(Parse(new { found = true,
        audio_url = processedUrl, expires_at = unix, duration_ms = 200000,
        mime_type = "audio/mpeg", gain_db = 11.5, gain_applied = false }),
        "123", origin, now) == null,
        "W91 raw and rendered source may never be confused");
    Test(GrantValidator.FromResolve(Parse(new { found = true,
        audio_url = audio, expires_at = unix, duration_ms = 200000,
        mime_type = "audio/mpeg", gain_db = 11.5, gain_applied = true }),
        "123", origin, now) == null,
        "W91 an unprocessed source cannot claim gain already applied");
    Test(grant.AudioUrl == "https://api.celikom.example" + audio, "exact HTTPS signed URL");
    Test(GrantValidator.FromResolve(Parse(new { found = true, audio_url = audio.Replace("&sid=7", ""),
        expires_at = unix, duration_ms = 200000, mime_type = "audio/mpeg" }), "123", origin, now) == null,
        "W68 legacy sid-less audio grants rejected before native SDK");
    Test(GrantValidator.FromResolve(Parse(new { found = true, audio_url = audio + "&sid=8",
        expires_at = unix, duration_ms = 200000, mime_type = "audio/mpeg" }), "123", origin, now) == null,
        "duplicate sid rejected");
    Test(GrantValidator.FromResolve(Parse(new { found = true, audio_url = audio,
        expires_at = unix + 1, duration_ms = 200000, mime_type = "audio/mpeg" }), "123", origin, now) == null,
        "mismatched expiry rejected");
    Test(GrantValidator.FromResolve(Parse(new { found = true, audio_url = audio,
        expires_at = unix, duration_ms = 200000, mime_type = "text/html" }), "123", origin, now) == null,
        "unsupported audio rejected");
    Test(GrantValidator.FromResolve(Parse(new { found = false }), "123", origin, now) == null,
        "missing track returns original");
    Test(!GrantValidator.IsTrackId("123:42"), "no fuzzy album ID");
    Test(!GrantValidator.IsTrackId("01"), "no ambiguous leading zeros");
    // W64: Only validate audio locally BEFORE a multipart request can begin.
    // Deterministic 128kbps 44.1kHz MPEG1 Layer III frames, no real music.
    var frames = new byte[417 * 90];
    for (var i = 0; i < 90; i++)
    {
        var at = i * 417;
        frames[at] = 0xff; frames[at + 1] = 0xfb;
        frames[at + 2] = 0x90; frames[at + 3] = 0x64;
    }
    var duration = AudioPreflight.Mp3DurationMs(frames);
    Test(duration is > 2300 and < 2400, "MP3 frames determine actual duration");
    var testAudio = Path.Combine(folder, "wrong_artist_wrong_song.mp3");
    Directory.CreateDirectory(folder);
    await File.WriteAllBytesAsync(testAudio, frames);
    var okDuration = await AudioPreflight.CheckAsync(testAudio, duration);
    Test(!okDuration.Blocked,
        "matching duration permits any filename regardless of title");
    var unicodeAudio = Path.Combine(folder, "中文-💿-неизвестно.mp3");
    File.Copy(testAudio, unicodeAudio);
    var unicodeOk = await AudioPreflight.CheckAsync(unicodeAudio, duration);
    Test(!unicodeOk.Blocked, "unicode filenames cannot trigger name-based rejection");
    File.Delete(unicodeAudio);
    var allowedBoundary = await AudioPreflight.CheckAsync(testAudio, duration!.Value + 1500);
    var rejectedBoundary = await AudioPreflight.CheckAsync(testAudio, duration.Value + 1501);
    Test(!allowedBoundary.Blocked && rejectedBoundary.Blocked,
        "W170 preserves the exact 1500 ms duration tolerance");
    var wrongDuration = await AudioPreflight.CheckAsync(testAudio, 223000);
    Test(wrongDuration.Blocked && wrongDuration.DurationMessage.Contains("Допуск подмены"),
        "large duration mismatch is rejected BEFORE any upload");
    var unknownOriginal = await AudioPreflight.CheckAsync(testAudio, null);
    Test(unknownOriginal.Blocked, "unverified original duration fails closed");
    var invalidAudio = Path.Combine(folder, "fake.mp3");
    await File.WriteAllBytesAsync(invalidAudio, new byte[2048]);
    var fake = await AudioPreflight.CheckAsync(invalidAudio, 2350);
    Test(fake.Blocked && fake.DurationMs == null &&
         fake.DurationMessage.Contains("повреждён"),
        "fake MP3 is rejected locally with a clear damaged-file message");
    File.Delete(testAudio);
    File.Delete(invalidAudio);

    var footerTag = Id3v24(35, footer: true);
    var secondTag = Id3v24(34);
    var doubleTagged = Concat(footerTag, secondTag, frames);
    Test(AudioPreflight.Mp3DurationMs(doubleTagged) == duration,
        "W170 multiple leading ID3v2.4 blocks and a validated footer are accepted");
    var malformedFooter = footerTag.ToArray();
    malformedFooter[10 + 35] = (byte)'X';
    Test(AudioPreflight.Mp3DurationMs(Concat(malformedFooter, frames)) is null,
        "W170 malformed ID3v2.4 footer is rejected");
    var excessiveTags = Concat(Id3v24(1), Id3v24(1), Id3v24(1),
        Id3v24(1), Id3v24(1), frames);
    Test(AudioPreflight.Mp3DurationMs(excessiveTags) is null,
        "W170 excessive leading metadata blocks remain bounded");

    var infoFrame = frames.AsSpan(0, 417).ToArray();
    Encoding.ASCII.GetBytes("Info").CopyTo(infoFrame, 36);
    var infoDuration = AudioPreflight.Mp3DurationMs(Concat(infoFrame, frames));
    var cleanupFixture = Concat(Id3v24(30), infoFrame, Id3v24(30),
        infoFrame, frames, Encoding.ASCII.GetBytes("TAG"), new byte[125]);
    Test(infoDuration is not null &&
         AudioPreflight.Mp3DurationMs(cleanupFixture) == infoDuration,
        "W170 duplicate Info/Xing headers and interleaved ID3 tags count only the first header");
    Test(AudioPreflight.Mp3DurationMs(Concat(infoFrame,
            frames.AsSpan(0, 417).ToArray(), Id3v24(30), frames)) is null &&
         AudioPreflight.Mp3DurationMs(Concat(infoFrame, frames, infoFrame)) is null,
        "W170 metadata appearing inside audio is never skipped");
    var cleanupFixturePath = Path.Combine(folder, "repairable-metadata.mp3");
    await File.WriteAllBytesAsync(cleanupFixturePath, cleanupFixture);
    var cleanupPreflight = await AudioPreflight.CheckAsync(
        cleanupFixturePath, infoDuration);
    Test(!cleanupPreflight.Blocked && cleanupPreflight.DurationMs == infoDuration &&
         (await File.ReadAllBytesAsync(cleanupFixturePath)).SequenceEqual(cleanupFixture),
        "W170 repairable MP3 metadata passes preflight and original file bytes remain unchanged");

    var inflatedTagBody = "TAG" + new string('Ж', 27) + new string('x', 97);
    var inflatedTail = Concat(Encoding.UTF8.GetBytes(inflatedTagBody), new byte[] { 7 });
    Test(AudioPreflight.Mp3DurationMs(Concat(frames, inflatedTail)) == duration,
        "W170 bounded UTF-8 inflated ID3v1 trailer is accepted by character count");
    Test(AudioPreflight.Mp3DurationMs(Concat(frames, inflatedTail, new byte[] { 1 })) is null,
        "W170 extra control bytes after an inflated ID3v1 trailer are rejected");

    var apeItem = new byte[] { 4, 0, 0, 0, 0, 0, 0, 0,
        84, 105, 116, 108, 101, 0, 84, 101, 115, 116 };
    var apeFooter = new byte[32];
    Encoding.ASCII.GetBytes("APETAGEX").CopyTo(apeFooter, 0);
    WriteLittleEndian(apeFooter, 8, 2000);
    WriteLittleEndian(apeFooter, 12, (uint)(32 + apeItem.Length));
    WriteLittleEndian(apeFooter, 16, 1);
    Test(AudioPreflight.Mp3DurationMs(Concat(frames, apeItem, apeFooter)) == duration,
        "W170 validated APEv2 footer is accepted");
    var invalidApeFooter = apeFooter.ToArray();
    WriteLittleEndian(invalidApeFooter, 8, 1234);
    Test(AudioPreflight.Mp3DurationMs(Concat(frames, apeItem, invalidApeFooter)) is null,
        "W170 malformed APEv2 footer is rejected");

    var damagedPayload = frames.ToArray();
    damagedPayload[100] = 0xff;
    Test(AudioPreflight.Mp3DurationMs(damagedPayload) == duration,
        "W170 structural preflight leaves full MP3 payload decoding to the server");

    // GitHub Windows installer workflow injects the built ZIP after Inno Setup.
    var zipFixture = Environment.GetEnvironmentVariable("CELIKOM_UPDATE_TEST_PACKAGE");
    if (!string.IsNullOrWhiteSpace(zipFixture))
    {
        var staged = AppUpdateManager.Stage(zipFixture, new Version(0, 24, 16, 0));
        Test(staged.Version == AppUpdateManager.RunningVersion,
            "W136 ZIP one-click updater accepts the actual current CELIKOM version");
        Test(System.Text.RegularExpressions.Regex.IsMatch(
                Path.GetFileName(staged.Path),
                @"^CELIKOM-W[0-9]{1,3}-[A-Z0-9-]{3,80}-UNSIGNED\.exe$",
                System.Text.RegularExpressions.RegexOptions.IgnoreCase |
                System.Text.RegularExpressions.RegexOptions.CultureInvariant),
            "W136 ZIP extraction stages only the current CELIKOM installer contract");
        bool oldRejected = false;
        try { AppUpdateManager.Stage(zipFixture, AppUpdateManager.RunningVersion); }
        catch (IOException e) when (e.Message == "UPDATE_NOT_NEWER") { oldRejected = true; }
        Test(oldRejected, "update button rejects already-installed version");
        Test(!File.Exists(Path.Combine(AppUpdateManager.RunningVersion.ToString(), "fake")),
            "upgrade acceptance never modifies Yandex");
    }
        var uploadBytes = cleanupFixture;
    var uploadDuration = infoDuration ?? throw new Exception("W170 cleanup fixture duration missing");
    var uploadPath = Path.Combine(folder, "repairable-original.mp3");
    await File.WriteAllBytesAsync(uploadPath, uploadBytes);
    var damagedUploadPath = Path.Combine(folder, "structurally-valid-damaged.mp3");
    await File.WriteAllBytesAsync(damagedUploadPath, damagedPayload);
    var expectedUploadBytes = uploadBytes;
    var expectedUploadRequestKey = Guid.NewGuid();
    var uploadRequests = 0;
    var uploadDuplicate = false;
    var uploadReject = false;
    var uploadResponseStatus = 202;

    var expectedAccess = new string('b', 64);
    var expectedRefresh = new string('c', 64);
    var backendCalls = new List<string>();
    var supportBodiesByKey = new Dictionary<string, string>();
    using var api = new CelikomApi(store, new FakeHandler(request =>
    {
        var path = request.RequestUri!.AbsolutePath;
        backendCalls.Add(path);
        if (path == "/api/v1/auth/login")
            return JsonResponse(new { user = new { id = 1, email = "test@example.com", status = "active" },
                access_token = expectedAccess, refresh_token = expectedRefresh, expires_in = 900 });
        if (path == "/api/v1/auth/activate")
        {
            Test(request.Method == HttpMethod.Post &&
                request.Headers.Authorization?.Parameter == expectedAccess,
                "W68 trial activation uses POST with current user bearer");
            return JsonResponse(new { ok = true, trial = new { activated = true, trial_seconds = 259200 },
                entitlement = new { allowed = true, source = "trial",
                    valid_until = now.AddDays(3).ToString("O"), reason = "trial_active" } });
        }
        if (path == "/api/v1/entitlement")
        {
            Test(request.Method == HttpMethod.Get && request.Headers.ConnectionClose == true &&
                 request.Headers.CacheControl?.NoStore == true &&
                 request.Headers.CacheControl?.NoCache == true,
                 "W72 entitlement GET bypasses stale cached VPN route and cache");
            return JsonResponse(new { allowed = true, source = "promo",
                valid_until = (string?)null, reason = "promo_lifetime" });
        }
        if (path == "/api/v1/uploads")
        {
            uploadRequests++;
            Test(request.Method == HttpMethod.Post &&
                 request.Headers.Authorization?.Parameter == expectedAccess,
                "W170 uploads use authenticated POST to the shared endpoint");
            Test(request.Content?.Headers.ContentType?.MediaType == "multipart/form-data",
                "W170 upload remains multipart/form-data");
            var body = request.Content!.ReadAsByteArrayAsync().GetAwaiter().GetResult();
            Test(body.AsSpan().IndexOf(expectedUploadBytes) >= 0,
                "W170 Windows sends the original selected MP3 bytes without local rewriting");
            var bodyText = Encoding.UTF8.GetString(body);
            bool HasField(string name) =>
                bodyText.Contains("name=\"" + name + "\"") ||
                bodyText.Contains("name=" + name);
            Test(HasField("service") && bodyText.Contains("yandex") &&
                 HasField("track_id") && bodyText.Contains("123") &&
                 HasField("declaration") && HasField("request_id") &&
                 bodyText.Contains(expectedUploadRequestKey.ToString("D")) &&
                 HasField("duration_ms") && bodyText.Contains(uploadDuration.ToString()),
                "W170 multipart preserves service, track, rights, duration and idempotency fields");
            return uploadReject
                ? JsonResponse(new { error = "invalid_mp3" }, 415)
                : JsonResponse(new { status = "pending", replacement_id = 321,
                    duplicate = uploadDuplicate }, uploadResponseStatus);
        }
        if (path == "/api/v1/promos/redeem")
        {
            Test(request.Headers.Authorization?.Parameter == expectedAccess,
                "promo uses CELIKOM bearer only");
            return JsonResponse(new { revoked = false, already_activated = false,
                entitlement = new { allowed = true, source = "promo",
                    valid_until = (string?)null, reason = "promo_lifetime" } });
        }
        if (path == "/api/v1/support")
        {
            Test(request.Headers.Authorization?.Parameter == expectedAccess,
                "support uses CELIKOM bearer only");
            var content = request.Content!.ReadAsStringAsync().GetAwaiter().GetResult();
            Test(!content.Contains("refresh_token") && !content.Contains("access_token"),
                "support does not leak tokens");
            using var payload = JsonDocument.Parse(content);
            var body = payload.RootElement;
            Test(body.GetProperty("request_key").GetString()!.Length == 36,
                "support idempotent request key");
            var client = body.GetProperty("client");
            Test(client.GetProperty("platform").GetString() == "windows" &&
                 client.GetProperty("version").GetString() == AppUpdateManager.RunningVersion.ToString(3),
                 "W226 all support types explicitly identify the running Windows version");
            var key = body.GetProperty("request_key").GetString()!;
            if (supportBodiesByKey.TryGetValue(key, out var previous))
                Test(previous == content, "W226 a retry preserves the exact client/body/diagnostics and request key");
            else supportBodiesByKey.Add(key, content);
            if (body.GetProperty("kind").GetString() == "song")
                Test(body.GetProperty("report").GetProperty("version").GetString() == client.GetProperty("version").GetString(),
                    "W226 song report and client versions agree");
            if (body.GetProperty("kind").GetString() == "song")
            {
                if (body.GetProperty("report").GetProperty("diagnostics")
                    .TryGetProperty("windows", out var songWindows) &&
                    songWindows.ValueKind == JsonValueKind.Object)
                    Test(songWindows.GetProperty("platform").GetString() == "windows" &&
                         songWindows.GetProperty("events").ValueKind == JsonValueKind.Array,
                         "W70 song ticket automatically carries bounded Windows diagnostic payload");
                Test(body.GetProperty("report").GetProperty("category").GetString() == "audio_issue",
                    "song report category matches extension");
                Test(body.GetProperty("report").GetProperty("track").GetProperty("id").GetString() == "144530503",
                    "only exact owner track ID reported");
            }
            else if (body.TryGetProperty("diagnostics", out var generalWindows) &&
                     generalWindows.ValueKind == JsonValueKind.Object)
            {
                Test(generalWindows.GetProperty("platform").GetString() == "windows" &&
                     generalWindows.GetProperty("scopeSeconds").GetInt32() == 900,
                     "W70 general ticket automatically carries bounded diagnostics");
            }
            return JsonResponse(new { ticket_id = 3 });
        }
        if (path == "/api/v1/auth/me")
        {
            Test(request.Headers.Authorization?.Parameter == expectedAccess,
                "diagnostic permission asks server using CELIKOM authorization");
            return JsonResponse(new { user = new { id = 1, email = "test@example.com", status = "active" } });
        }
        if (path == "/api/v1/resolve")
        {
            Test(request.Headers.Authorization?.Parameter == expectedAccess,
                "backend receives own CELIKOM session only");
            Test(request.RequestUri.Query.Contains("track_id=123"), "exact track ID query");
            return JsonResponse(new { found = true, audio_url = audio,
                expires_at = unix, duration_ms = 200000, mime_type = "audio/mpeg" });
        }
        if (path == "/api/v1/auth/logout") return JsonResponse(new { ok = true });
        return JsonResponse(new { error = "not_found" }, 404);
    }));

    await api.LoginAsync("https://api.celikom.example", "test@example.com", "own_password");
    Test(api.IsLoggedIn, "CELIKOM auth session accepted");
    Test(api.Email == "test@example.com", "account displayed");
    Test(store.LoadOrCreate().RefreshToken == expectedRefresh, "session retained through DPAPI");
    var authenticatedBridgeToken = store.LoadOrCreate().BridgeToken;
    Test(authenticatedBridgeToken != first.BridgeToken,
        "sign-in rotates prior add-on bridge capability");
    var resolved = await api.ResolveAsync("123", CancellationToken.None);
    Test(resolved?.AudioUrl == "https://api.celikom.example" + audio, "live-contract resolve mapping");
    Test(backendCalls.SequenceEqual(new [] { "/api/v1/auth/login", "/api/v1/resolve" }),
        "only expected private backend endpoints");
    var uploadKey = expectedUploadRequestKey;
    var firstUpload = await api.UploadTrackAsync("123", uploadPath, uploadDuration,
        "Fixture title", "Fixture artist", uploadKey, null);
    Test(firstUpload.GetProperty("status").GetString() == "pending" &&
         firstUpload.GetProperty("replacement_id").GetInt32() == 321 &&
         uploadRequests == 1,
        "W170 upload is reported only after HTTP 202 pending confirmation");

    uploadDuplicate = true;
    var duplicateUpload = await api.UploadTrackAsync("123", uploadPath, uploadDuration,
        "Fixture title", "Fixture artist", uploadKey, null);
    Test(duplicateUpload.GetProperty("duplicate").GetBoolean() &&
         uploadRequests == 2,
        "W170 repeated submission reuses the same request ID for server deduplication");

    uploadResponseStatus = 200;
    var unconfirmedUploadRejected = false;
    try
    {
        await api.UploadTrackAsync("123", uploadPath, uploadDuration,
            "Fixture title", "Fixture artist", uploadKey, null);
    }
    catch (ApiFailure error) when (error.Category == "UPLOAD_NOT_CONFIRMED")
    {
        unconfirmedUploadRejected = true;
    }
    Test(unconfirmedUploadRejected,
        "W170 a generic 2xx response without the server's 202 contract is not shown as success");

    uploadResponseStatus = 202;
    uploadReject = true;
    expectedUploadBytes = damagedPayload;
    expectedUploadRequestKey = Guid.NewGuid();
    var serverRejectedDamaged = false;
    try
    {
        await api.UploadTrackAsync("123", damagedUploadPath, uploadDuration,
            "Fixture title", "Fixture artist", expectedUploadRequestKey, null);
    }
    catch (ApiFailure error) when (error.Category == "invalid_mp3")
    {
        serverRejectedDamaged = true;
    }
    Test(serverRejectedDamaged && uploadRequests == 4,
        "W170 server decoder rejection is surfaced without an automatic duplicate POST");
    // W68 launch gate: trial begins on explicit first Start, never on login,
    // preview, or local session load. The server is the only clock/authority.
    var beforeTrialCalls = backendCalls.Count;
    var started = await api.ActivatePlaybackAsync();
    Test(backendCalls.Count == beforeTrialCalls + 1 &&
        backendCalls[^1] == "/api/v1/auth/activate",
        "W68 explicit server trial activation, not local timestamp");
    Test(PlaybackEntitlement.Allowed(started, now),
        "W68 active 72h trial accepted only after server response");
    Test(!PlaybackEntitlement.Allowed(Parse(new { allowed = true,
        source = "trial", valid_until = now.AddSeconds(-1).ToString("O"),
        reason = "trial_active" }), now), "W68 expired trial blocked");
    Test(!PlaybackEntitlement.Allowed(Parse(new { allowed = false,
        source = "subscription", valid_until = now.AddDays(10).ToString("O"),
        reason = "subscription_inactive" }), now), "W68 unpaid account blocked");
    Test(!PlaybackEntitlement.Allowed(Parse(new { allowed = true,
        source = "subscription", valid_until = (string?)null,
        reason = "subscription_active" }), now), "W68 malformed forever subscription denied");
    Test(!PlaybackEntitlement.Allowed(Parse(new { allowed = true,
        source = "none", valid_until = (string?)null,
        reason = "trial_not_started" }), now), "W68 unknown perpetual source denied");
    Test(!PlaybackEntitlement.Allowed(Parse(new { allowed = false,
        source = "trial", valid_until = now.AddHours(10).ToString("O"),
        reason = "service_incident" }), now), "W68 incident not marked active");
    Test(PlaybackEntitlement.Allowed(Parse(new { allowed = true,
        source = "promo", valid_until = (string?)null,
        reason = "promo_active" }), now), "W68 genuine lifetime promo accepted");
    Test(!PlaybackEntitlement.Allowed(Parse(new { allowed = true,
        source = "trial", valid_until = "invalid-date", reason = "trial_active" }), now),
        "W68 unparseable expiry fails closed");
    // W71: only fresh, positive authenticated entitlement may resume after a network flap.
    Test(EntitlementCheckRecovery.IsTransient(new HttpRequestException()) &&
         EntitlementCheckRecovery.IsTransient(new TaskCanceledException()) &&
         EntitlementCheckRecovery.IsTransient(new ApiFailure(429, "RATE_LIMITED")) &&
         EntitlementCheckRecovery.IsTransient(new ApiFailure(503, "API_ERROR")),
         "W71 temporary network, 429 and 5xx errors retryable");
    Test(EntitlementCheckRecovery.IsTransient(new ApiFailure(0, "INVALID_API_JSON")) &&
         EntitlementCheckRecovery.IsTransient(new ApiFailure(302, "REDIRECT_FORBIDDEN")) &&
         EntitlementCheckRecovery.FailureCode(new ApiFailure(0, "INVALID_API_JSON")) ==
             "ACTIVE_ENTITLEMENT_BAD_RESPONSE" &&
         EntitlementCheckRecovery.FailureCode(new TaskCanceledException()) ==
             "ACTIVE_ENTITLEMENT_TIMEOUT",
         "W72 captive-portal HTML, VPN redirect and timeout are classified safely");
    Test(EntitlementCheckRecovery.PollIntervalMs(false) == 15_000 &&
         EntitlementCheckRecovery.PollIntervalMs(true) == 3_000,
         "W89 suspended VPN recovery checks bounded to three seconds, healthy 15s unchanged");
    Test(EntitlementCheckRecovery.FastRouteCheck(true, now, DateTimeOffset.MinValue) &&
         EntitlementCheckRecovery.FastRouteCheck(false, now, now.AddSeconds(-4)) &&
         !EntitlementCheckRecovery.FastRouteCheck(false, now, now.AddSeconds(-9)) &&
         !EntitlementCheckRecovery.FastRouteCheck(false, now, now.AddMinutes(-2)) &&
         !EntitlementCheckRecovery.FastRouteCheck(false, now, DateTimeOffset.MinValue) &&
         EntitlementCheckRecovery.RouteWindow == TimeSpan.FromSeconds(8) &&
         EntitlementCheckRecovery.QuickRecheckTimeout == TimeSpan.FromSeconds(5),
         "W164 short timeout is limited to the immediate route-recovery window and successful validation restores normal timing");
    // W94: multiple network-address events during VPN switch are NOT skipped.
    // The last event owns the only new revalidation after the quiet period.
    Test(NetworkRouteBurstPolicy.ShouldCancelOldRequest(false) &&
         !NetworkRouteBurstPolicy.ShouldCancelOldRequest(true),
         "Repeated adapter notifications never cancel a fresh route validation");
    var firstRouteEpoch = NetworkRouteBurstPolicy.NextEpoch(0);
    var secondRouteEpoch = NetworkRouteBurstPolicy.NextEpoch(firstRouteEpoch);
    var lastRouteEpoch = NetworkRouteBurstPolicy.NextEpoch(secondRouteEpoch);
    Test(firstRouteEpoch == 1 && secondRouteEpoch == 2 && lastRouteEpoch == 3 &&
         !NetworkRouteBurstPolicy.Latest(firstRouteEpoch, lastRouteEpoch) &&
         !NetworkRouteBurstPolicy.Latest(secondRouteEpoch, lastRouteEpoch) &&
         NetworkRouteBurstPolicy.Latest(lastRouteEpoch, lastRouteEpoch),
         "W94 VPN bursts invalidate stale scheduled route checks, last signal wins");
    Test(NetworkRouteBurstPolicy.SameBurst(now.AddMilliseconds(100), now) &&
          NetworkRouteBurstPolicy.SameBurst(now.AddSeconds(7.999), now) &&
          !NetworkRouteBurstPolicy.SameBurst(now.AddSeconds(8), now) &&
          !NetworkRouteBurstPolicy.SameBurst(now, DateTimeOffset.MinValue) &&
          NetworkRouteBurstPolicy.RouteBurstWindow == TimeSpan.FromSeconds(8) &&
          NetworkRouteBurstPolicy.RecheckQuietPeriod == TimeSpan.FromSeconds(3),
          "W164 delayed VPN adapter notifications share one native hold marker and settle before the final entitlement check");
    Test(NetworkRouteBurstPolicy.RemainingQuietPeriod(now, now) ==
             NetworkRouteBurstPolicy.RecheckQuietPeriod &&
         NetworkRouteBurstPolicy.RemainingQuietPeriod(now.AddSeconds(2), now) ==
             TimeSpan.FromSeconds(1) &&
         NetworkRouteBurstPolicy.RemainingQuietPeriod(now.AddSeconds(3), now) ==
             TimeSpan.Zero &&
         NetworkRouteBurstPolicy.RemainingQuietPeriod(now.AddSeconds(3),
             now.AddSeconds(2)) == TimeSpan.FromSeconds(2),
         "W223 VPN check waits for the last adapter change, not the first");
    Test(CompactContributionMemory.BlockTitle("requested") == "Версия предложена" &&
         CompactContributionMemory.BlockNote("requested") == "Повторная отправка не требуется.",
         "W223 first proposer and subsequent users see neutral proposal wording");
    Test(NetworkRouteBurstPolicy.LogDue(now, DateTimeOffset.MinValue) &&
         !NetworkRouteBurstPolicy.LogDue(now.AddMilliseconds(100),
             now) &&
         NetworkRouteBurstPolicy.LogDue(now.AddMilliseconds(1400), now) &&
         NetworkRouteBurstPolicy.NextEpoch(int.MaxValue) == 1,
         "W94 1.4s log coalescing remains separate from route-settle and native-hold windows");
    Test(!EntitlementCheckRecovery.IsTransient(new ApiFailure(401, "INVALID_SESSION")) &&
         !EntitlementCheckRecovery.IsTransient(new ApiFailure(403, "ACCESS_DENIED")) &&
         !EntitlementCheckRecovery.IsTransient(new InvalidOperationException()),
         "W71 denied session and local errors not retryable");
    var freshAllowed = Parse(new { allowed = true, source = "promo",
        valid_until = (string?)null, reason = "promo_active" });
    var freshDenied = Parse(new { allowed = false, source = "trial",
        valid_until = now.AddHours(1).ToString("O"), reason = "service_incident" });
    Test(EntitlementCheckRecovery.MayResume(true, true, true, true, freshAllowed, now),
         "W71 approved server entitlement may restore suspended playback");
    Test(!EntitlementCheckRecovery.MayResume(false, true, true, true, freshAllowed, now) &&
         !EntitlementCheckRecovery.MayResume(true, false, true, true, freshAllowed, now) &&
         !EntitlementCheckRecovery.MayResume(true, true, false, true, freshAllowed, now) &&
         !EntitlementCheckRecovery.MayResume(true, true, true, false, freshAllowed, now) &&
         !EntitlementCheckRecovery.MayResume(true, true, true, true, freshDenied, now),
         "W71 manual stop, logout, mismatch and denied never auto-restart");
    var accessPreview = await api.GetEntitlementAsync();
    Test(accessPreview.GetProperty("source").GetString() == "promo" &&
         accessPreview.GetProperty("valid_until").ValueKind == JsonValueKind.Null,
        "W62 lifetime promo access is server-backed (not hardcoded)");
    var redeemed = await api.RedeemPromoAsync("TESTPROMO123");
    Test(redeemed.GetProperty("entitlement").GetProperty("allowed").GetBoolean(),
        "W62 promo redeems via existing service");
    var automaticDiagnostics = DiagnosticLog.ExportSupportSnapshot(
        "5.126.1.0", "ACTIVE", true, true, "0.24.19", true, "144530503");
    var generalSupportKey = Guid.NewGuid();
    var songSupportKey = Guid.NewGuid();
    var support = await api.SendSupportAsync("Проверка поддержки", generalSupportKey,
        diagnostics: automaticDiagnostics);
    Test(support.GetProperty("ticket_id").GetInt32() == 3, "W62 general support real API");
    var songSupport = await api.SendSongSupportAsync("Звук прерывается", songSupportKey,
        "144530503", "audio_issue", true, true,
        windowsDiagnostics: automaticDiagnostics);
    Test(songSupport.GetProperty("ticket_id").GetInt32() == 3,
        "W62 typed song support real API");
    await api.SendSupportAsync("Проверка поддержки", generalSupportKey, diagnostics: automaticDiagnostics);
    await api.SendSongSupportAsync("Звук прерывается", songSupportKey,
        "144530503", "audio_issue", true, true, windowsDiagnostics: automaticDiagnostics);
    await api.SendSupportAsync("Обычное сообщение без диагностики", Guid.NewGuid());
    Test(supportBodiesByKey.Count == 3, "W226 repeats do not create new support identities; text-only tickets still have provenance");
    Test(!await api.CanExportDiagnosticsAsync(),
        "regular active user cannot export owner diagnostics");
    Test(backendCalls[^1] == "/api/v1/auth/me",
        "diagnostics access revalidates server user, not UI email alone");

    await using (var bridge = new BridgeServer(api, store))
    {
        await bridge.StartAsync();
        using var http = new HttpClient { BaseAddress = new Uri("http://127.0.0.1:21471") };
        async Task<HttpResponseMessage> Request(string route, HttpMethod method,
            object? body = null, string? token = null, string originHeader = "https://addon-1024.pulsesync.invalid")
        {
            using var req = new HttpRequestMessage(method, route);
            req.Headers.TryAddWithoutValidation("Origin", originHeader);
            if (token != null) req.Headers.TryAddWithoutValidation("X-Celikom-Bridge-Token", token);
            if (body != null) req.Content = JsonContent.Create(body);
            return await http.SendAsync(req);
        }
        using (var bad = await Request("/v1/health", HttpMethod.Get,
            originHeader: "https://evil.example"))
            Test(bad.StatusCode == HttpStatusCode.Forbidden, "foreign site blocked");
        using (var bad = await Request("/v1/state", HttpMethod.Get))
            Test(bad.StatusCode == HttpStatusCode.Unauthorized, "unpaired state forbidden");
        using (var preflight = await Request("/v1/state", HttpMethod.Options))
            Test(preflight.StatusCode == HttpStatusCode.NoContent, "CORS preflight");
        using var paired = await Request("/v1/pair", HttpMethod.Post, new { code = bridge.PairCode });
        Test(paired.IsSuccessStatusCode, "one-time code pairs");
        using var pairJson = JsonDocument.Parse(await paired.Content.ReadAsStringAsync());
        var token = pairJson.RootElement.GetProperty("bridgeToken").GetString();
        Test(SessionStore.IsHexToken(token), "isolated bridge token issued");
        bridge.SetEnabled(false);
        bridge.SetNativeNetworkRecoveryPending(true);
        using (var w215SuspendedResponse = await Request("/v1/resolve?track_id=123", HttpMethod.Get, token: token))
        using (var suspendedJson = JsonDocument.Parse(await w215SuspendedResponse.Content.ReadAsStringAsync()))
            Test(!suspendedJson.RootElement.GetProperty("found").GetBoolean() &&
                 suspendedJson.RootElement.GetProperty("retryable").GetBoolean(),
                 "W215 transient network suspension is not authoritative catalog absence");
        bridge.SetNativeNetworkRecoveryPending(false);
        using (var stopped = await Request("/v1/resolve?track_id=123", HttpMethod.Get, token: token))
        using (var stoppedJson = JsonDocument.Parse(await stopped.Content.ReadAsStringAsync()))
            Test(!stoppedJson.RootElement.GetProperty("found").GetBoolean() &&
                 !stoppedJson.RootElement.GetProperty("retryable").GetBoolean(),
                 "W215 explicit Stop never retries or grants playback");
        bridge.SetEnabled(true);
        bridge.SetNativeNetworkRecoveryPending(true);
        using (var routeState = await Request("/v1/state", HttpMethod.Get, token: token))
        using (var routeJson = JsonDocument.Parse(await routeState.Content.ReadAsStringAsync()))
            Test(routeJson.RootElement.GetProperty("networkRecoveryPending").GetBoolean(),
                "W152 native bridge exposes transient VPN route recovery without disabling the player");
        var acceptedHeartbeatNotifications = 0;
        bridge.Changed += () => acceptedHeartbeatNotifications++;
        async Task<HttpResponseMessage> SendW141Heartbeat(object beat)
        {
            using var req = new HttpRequestMessage(HttpMethod.Post, "/v1/heartbeat");
            req.Headers.TryAddWithoutValidation("Origin", "musicapplication://desktop");
            req.Headers.TryAddWithoutValidation("X-Celikom-Bridge-Token", token);
            req.Headers.TryAddWithoutValidation("X-Celikom-Native-Host", "1");
            req.Content = JsonContent.Create(beat);
            return await http.SendAsync(req);
        }
        using (var beat1 = await SendW141Heartbeat(new {
            trackId = "123", status = "NATIVE_SOURCE_VERIFIED",
            title = "Ты", artist = "13 карат", durationMs = 190000,
            source = "ACTIVE_REPLACEMENT", playbackState = "PLAYING",
            instanceId = "w23-current-1", sequence = 1
        }))
            Test(beat1.IsSuccessStatusCode && bridge.HasFreshHeartbeat &&
                 bridge.LastSong == "123" &&
                 bridge.LastSource == "ACTIVE_REPLACEMENT" &&
                 bridge.LastPlaybackState == "PLAYING" &&
                 acceptedHeartbeatNotifications == 1,
                 "W141 current signed decoder track and state reach the GUI bridge");
        using (var outOfOrder = await SendW141Heartbeat(new {
            trackId = "999", status = "ORIGINAL",
            title = "Зима", artist = "CENTR", durationMs = 180000,
            source = "UNKNOWN", playbackState = "PLAYING",
            instanceId = "w23-current-1", sequence = 1
        }))
            Test(outOfOrder.IsSuccessStatusCode &&
                 bridge.LastSong == "123" && bridge.LastSource == "ACTIVE_REPLACEMENT" &&
                 acceptedHeartbeatNotifications == 1,
                 "W141 late previous-track heartbeat cannot overwrite current track");
        using (var next = await SendW141Heartbeat(new {
            trackId = "456", status = "NATIVE_CONNECTED",
            title = "Вечно молодой", artist = "Смысловые Галлюцинации",
            durationMs = 210000, source = "UNKNOWN", playbackState = "PLAYING",
            instanceId = "w23-current-1", sequence = 2
        }))
            Test(next.IsSuccessStatusCode && bridge.LastSong == "456" &&
                 bridge.LastSource == "UNKNOWN" &&
                 bridge.LastPlaybackState == "PLAYING" &&
                 acceptedHeartbeatNotifications == 2,
                 "W141 next track replaces previous metadata without source invention");
        // W142: a restarted native host may take over the UI, but an
        // in-flight heartbeat from its retired predecessor never may.
        using (var restarted = await SendW141Heartbeat(new {
            trackId = "789", status = "NATIVE_CONNECTED",
            title = "Новый трек", source = "UNKNOWN", playbackState = "PLAYING",
            instanceId = "w23-current-2", sequence = 1
        }))
            Test(restarted.IsSuccessStatusCode && bridge.LastSong == "789" &&
                 acceptedHeartbeatNotifications == 3,
                 "W142 newer native process takes over current-player lease");
        using (var retiredLate = await SendW141Heartbeat(new {
            trackId = "123", status = "NATIVE_SOURCE_VERIFIED",
            title = "Ты", source = "ACTIVE_REPLACEMENT", playbackState = "PLAYING",
            instanceId = "w23-current-1", sequence = 999
        }))
            Test(retiredLate.IsSuccessStatusCode && bridge.LastSong == "789" &&
                 bridge.LastSource == "UNKNOWN" && acceptedHeartbeatNotifications == 3,
                 "W142 retired native process cannot resurrect stale green song");
        using (var lateLegacy = await SendW141Heartbeat(new {
            trackId = "999", status = "ORIGINAL",
            title = "Зима", artist = "CENTR", durationMs = 180000
        }))
            Test(lateLegacy.IsSuccessStatusCode && bridge.LastSong == "789" &&
                 acceptedHeartbeatNotifications == 3,
                 "W141 legacy messages cannot overwrite sequenced host state");
        // Actual current-host shape: ordinary playing original is reported as
        // NATIVE_CONNECTED/UNKNOWN, not NATIVE_ORIGINAL_SOURCE_VERIFIED.
        var ordinaryOriginal = bridge.GetPlaybackSnapshot();
        Test(ordinaryOriginal.Status == "NATIVE_CONNECTED" &&
             ordinaryOriginal.Source == "UNKNOWN" && ordinaryOriginal.PlaybackState == "PLAYING",
             "W231 original-caption fixture follows the actual native heartbeat path");
        foreach (var absence in new[] { "none", "requested", "reviewed", "pending" })
            Test(CompactPlaybackPresentation.OriginalCaptionWithoutReplacement(
                    ordinaryOriginal, ordinaryOriginal.TrackId, absence),
                 "W231 ordinary original retains its existing caption for " + absence);
        foreach (var other in new[] { "approved", "checking", "error", "" })
            Test(!CompactPlaybackPresentation.OriginalCaptionWithoutReplacement(
                    ordinaryOriginal, ordinaryOriginal.TrackId, other),
                 "W231 an available or unconfirmed catalog result is not absence");
        foreach (var state in new[] { "PAUSED", "STOPPED", "UNKNOWN" })
            Test(!CompactPlaybackPresentation.OriginalCaptionWithoutReplacement(
                    ordinaryOriginal with { PlaybackState = state },
                    ordinaryOriginal.TrackId, "none"),
                 "W231 original caption is not shown while " + state);
        Test(!CompactPlaybackPresentation.OriginalCaptionWithoutReplacement(
                 ordinaryOriginal, "999", "none"),
             "W231 another track cannot supply the caption");
        var rememberedOriginal = new CompactContributionMemory();
        rememberedOriginal.BindAccount(true, "https://api.celikom.example", "caption-install", "owner@example.test");
        rememberedOriginal.RememberVersion(ordinaryOriginal.TrackId, "none", DateTimeOffset.UtcNow);
        Test(rememberedOriginal.TryGetVersion(ordinaryOriginal.TrackId, out var rememberedCaption) &&
             CompactPlaybackPresentation.OriginalCaptionWithoutReplacement(
                 ordinaryOriginal, ordinaryOriginal.TrackId, rememberedCaption.Status),
             "W231 returning to a cached original does not require contribution-submit revalidation");
        foreach (var captionGuardSnapshot in new[] {
            ordinaryOriginal with { Enabled = false },
            ordinaryOriginal with { HeartbeatFresh = false },
            ordinaryOriginal with { PlayerUnavailable = true },
            ordinaryOriginal with { TrackId = "" },
            ordinaryOriginal with { Status = "RESOLVING" },
            ordinaryOriginal with { Status = "NATIVE_RECOVERING" },
            ordinaryOriginal with { Status = "NATIVE_MAPPING_ACCEPTED" },
            ordinaryOriginal with { Status = "NATIVE_SOURCE_FAILED" },
            ordinaryOriginal with { Source = "ACTIVE_REPLACEMENT", Status = "NATIVE_SOURCE_VERIFIED" }
        })
            Test(!CompactPlaybackPresentation.OriginalCaptionWithoutReplacement(
                    captionGuardSnapshot, captionGuardSnapshot.TrackId, "none"),
                 "W231 stale, recovering, mapped and CELIKOM playback keep their existing status");

        using (var unverifiedOriginal = await SendW141Heartbeat(new {
            trackId = "789", status = "NATIVE_CONNECTED",
            title = "Новый трек", source = "ORIGINAL", playbackState = "PLAYING",
            instanceId = "w23-current-2", sequence = 2
        }))
            Test(unverifiedOriginal.IsSuccessStatusCode && bridge.LastSong == "789" &&
                 bridge.LastSource == "UNKNOWN" && acceptedHeartbeatNotifications == 4,
                 "W151 unverified ORIGINAL source hint remains UNKNOWN");
        using (var verifiedOriginal = await SendW141Heartbeat(new {
            trackId = "789", status = "NATIVE_ORIGINAL_SOURCE_VERIFIED",
            title = "Новый трек", source = "ORIGINAL", playbackState = "PLAYING",
            instanceId = "w23-current-2", sequence = 3
        }))
            Test(verifiedOriginal.IsSuccessStatusCode && bridge.LastSong == "789" &&
                 bridge.LastSource == "ORIGINAL" && acceptedHeartbeatNotifications == 5,
                 "W151 only explicit native original-source proof reaches the GUI");

        var closeNotifications = acceptedHeartbeatNotifications;
        bridge.MarkPlayerUnavailable(retireNativeHostInstance: true);
        Test(bridge.PlayerUnavailable && !bridge.HasFreshHeartbeat &&
             bridge.LastSong == "" && bridge.LastTrackTitle == "" &&
             bridge.LastStatus == "UNAVAILABLE" &&
             acceptedHeartbeatNotifications == closeNotifications + 1,
             "W157 process exit immediately clears current-player metadata and lease");
        using (var lateAfterExit = await SendW141Heartbeat(new {
            trackId = "789", status = "NATIVE_SOURCE_VERIFIED",
            title = "Новый трек", source = "ACTIVE_REPLACEMENT",
            playbackState = "PLAYING", instanceId = "w23-current-2", sequence = 4
        }))
            Test(lateAfterExit.IsSuccessStatusCode && bridge.PlayerUnavailable &&
                 bridge.LastSong == "" && acceptedHeartbeatNotifications == closeNotifications + 1,
                 "W157 a late packet from the exited native process cannot restore its old song");
        using (var reopened = await SendW141Heartbeat(new {
            trackId = "321", status = "NATIVE_CONNECTED",
            title = "Новый сеанс", source = "UNKNOWN", playbackState = "PLAYING",
            instanceId = "w23-current-3", sequence = 1
        }))
            Test(reopened.IsSuccessStatusCode && !bridge.PlayerUnavailable &&
                 bridge.LastSong == "321" && acceptedHeartbeatNotifications == closeNotifications + 2,
                 "W157 a new Yandex process can publish its fresh current player");
        using (var noPlayer = await SendW141Heartbeat(new {
            trackId = (string?)null, status = "UNAVAILABLE",
            source = "UNKNOWN", playbackState = "UNKNOWN",
            instanceId = "w23-current-3", sequence = 2
        }))
            Test(noPlayer.IsSuccessStatusCode && bridge.PlayerUnavailable &&
                 bridge.HasFreshHeartbeat && bridge.LastSong == "" &&
                 bridge.LastPlaybackState == "UNKNOWN" &&
                 acceptedHeartbeatNotifications == closeNotifications + 3,
                 "W157 native renderer destruction immediately clears the current-player lease");
        using (var resumedPlayer = await SendW141Heartbeat(new {
            trackId = "654", status = "NATIVE_CONNECTED",
            title = "Возобновлённый сеанс", source = "UNKNOWN",
            playbackState = "PLAYING", instanceId = "w23-current-3", sequence = 3
        }))
            Test(resumedPlayer.IsSuccessStatusCode && !bridge.PlayerUnavailable &&
                 bridge.LastSong == "654" &&
                 acceptedHeartbeatNotifications == closeNotifications + 4,
                 "W157 the same live host may publish a new renderer after its unavailable heartbeat");

        bridge.MarkPlayerUnavailable(retireNativeHostInstance: true);
        bridge.SetNativeNetworkRecoveryPending(true);
        bridge.SetEnabled(false);
        Test(bridge.PlayerUnavailable && bridge.LastSong == "",
             "W157 process-exit state survives a simultaneous transient network suspension");
        bridge.SetEnabled(true);
        var beforeLateAfterVpn = acceptedHeartbeatNotifications;
        using (var lateAfterVpn = await SendW141Heartbeat(new {
            trackId = "999", status = "NATIVE_SOURCE_VERIFIED",
            title = "Запоздавший трек", source = "ACTIVE_REPLACEMENT",
            playbackState = "PLAYING", instanceId = "w23-current-3", sequence = 4
        }))
            Test(lateAfterVpn.IsSuccessStatusCode && bridge.PlayerUnavailable &&
                 bridge.LastSong == "" &&
                 acceptedHeartbeatNotifications == beforeLateAfterVpn,
                 "W157 a retired Yandex process remains rejected after VPN recovery re-enables the bridge");
        using (var freshAfterVpn = await SendW141Heartbeat(new {
            trackId = "987", status = "NATIVE_CONNECTED",
            title = "Новый процесс", artist = "Тестовый исполнитель",
            durationMs = 180000, source = "UNKNOWN",
            playbackState = "PLAYING", instanceId = "w23-current-4", sequence = 1
        }))
            Test(freshAfterVpn.IsSuccessStatusCode && !bridge.PlayerUnavailable &&
                 bridge.LastSong == "987" &&
                 acceptedHeartbeatNotifications == beforeLateAfterVpn + 1,
                 "W157 a genuinely new Yandex process is accepted after VPN recovery");
        using (var sameTrackWithoutMetadata = await SendW141Heartbeat(new {
            trackId = "987", status = "NATIVE_CONNECTED",
            title = "", artist = "", durationMs = 0, source = "UNKNOWN",
            playbackState = "PAUSED", instanceId = "w23-current-4", sequence = 2
        }))
        {
            var sameTrackSnapshot = bridge.GetPlaybackSnapshot();
            Test(sameTrackWithoutMetadata.IsSuccessStatusCode &&
                 sameTrackSnapshot.HeartbeatFresh && sameTrackSnapshot.TrackId == "987" &&
                 sameTrackSnapshot.Title == "Новый процесс" &&
                 sameTrackSnapshot.Artist == "Тестовый исполнитель" &&
                 sameTrackSnapshot.DurationMs == 180000 &&
                 sameTrackSnapshot.PlaybackState == "PAUSED",
                 "W162 empty same-track heartbeat preserves title, artist and duration in one atomic snapshot");
        }
        using (var nextTrackWithMetadata = await SendW141Heartbeat(new {
            trackId = "988", status = "NATIVE_CONNECTED",
            title = "Следующая песня", artist = "Другой исполнитель",
            durationMs = 205000, source = "UNKNOWN",
            playbackState = "PLAYING", instanceId = "w23-current-4", sequence = 3
        }))
        {
            var nextTrackSnapshot = bridge.GetPlaybackSnapshot();
            Test(nextTrackWithMetadata.IsSuccessStatusCode &&
                 nextTrackSnapshot.TrackId == "988" &&
                 nextTrackSnapshot.Title == "Следующая песня" &&
                 nextTrackSnapshot.Artist == "Другой исполнитель" &&
                 nextTrackSnapshot.DurationMs == 205000 &&
                 nextTrackSnapshot.PlaybackState == "PLAYING",
                 "W162 a real Next replaces all metadata together without leaking the previous track");
        }
        using (var partialMetadataRefresh = await SendW141Heartbeat(new {
            trackId = "988", status = "NATIVE_CONNECTED",
            title = "Обновлённое название", artist = "", durationMs = 0,
            source = "UNKNOWN", playbackState = "PLAYING",
            instanceId = "w23-current-4", sequence = 4
        }))
        {
            var partialSnapshot = bridge.GetPlaybackSnapshot();
            Test(partialMetadataRefresh.IsSuccessStatusCode &&
                 partialSnapshot.TrackId == "988" &&
                 partialSnapshot.Title == "Обновлённое название" &&
                 partialSnapshot.Artist == "Другой исполнитель" &&
                 partialSnapshot.DurationMs == 205000,
                 "W162 non-empty metadata refresh updates one field without clearing the other");
        }
        using (var transientTrackGap = await SendW141Heartbeat(new {
            trackId = "", status = "NATIVE_CONNECTED", title = "", artist = "",
            durationMs = 0, source = "UNKNOWN", playbackState = "PLAYING",
            instanceId = "w23-current-4", sequence = 5
        }))
        {
            var gapSnapshot = bridge.GetPlaybackSnapshot();
            Test(transientTrackGap.IsSuccessStatusCode && gapSnapshot.HeartbeatFresh &&
                 gapSnapshot.TrackId == "988" && gapSnapshot.Title == "Обновлённое название" &&
                 gapSnapshot.Artist == "Другой исполнитель",
                 "W163 a short ID-less PLAYING heartbeat does not blank the current song during Next");
        }
        using (var nextAfterGap = await SendW141Heartbeat(new {
            trackId = "989", status = "NATIVE_CONNECTED", title = "Третья песня",
            artist = "Третий исполнитель", durationMs = 190000, source = "UNKNOWN",
            playbackState = "PLAYING", instanceId = "w23-current-4", sequence = 6
        }))
        {
            var afterGapSnapshot = bridge.GetPlaybackSnapshot();
            Test(nextAfterGap.IsSuccessStatusCode && afterGapSnapshot.TrackId == "989" &&
                 afterGapSnapshot.Title == "Третья песня" && afterGapSnapshot.Artist == "Третий исполнитель",
                 "W163 a real next track atomically replaces the retained transition metadata");
        }
        using (var stoppedWithoutTrack = await SendW141Heartbeat(new {
            trackId = "", status = "NATIVE_CONNECTED", title = "", artist = "",
            durationMs = 0, source = "UNKNOWN", playbackState = "STOPPED",
            instanceId = "w23-current-4", sequence = 7
        }))
        {
            var stoppedSnapshot = bridge.GetPlaybackSnapshot();
            Test(stoppedWithoutTrack.IsSuccessStatusCode && stoppedSnapshot.TrackId == "" &&
                 stoppedSnapshot.Title == "" && stoppedSnapshot.Artist == "",
                 "W163 explicit STOPPED state clears the retained track metadata");
        }
        bridge.SetNativeNetworkRecoveryPending(false);
        bridge.SetEnabled(false);
        bridge.MarkPlayerUnavailable();
        bridge.SetEnabled(false);
        Test(!bridge.PlayerUnavailable,
             "W157 explicit stop clears unavailable state when the bridge is already disabled");
        bridge.SetEnabled(true);
        Test(bridge.Enabled,
             "W157 lifecycle test restores the active bridge for following integration checks");

        foreach (var nativeOrigin in new[] { "null", "musicapplication://desktop" })
        {
            using (var nativePreflight = new HttpRequestMessage(HttpMethod.Options, "/v1/state"))
            {
                nativePreflight.Headers.TryAddWithoutValidation("Origin", nativeOrigin);
                nativePreflight.Headers.TryAddWithoutValidation(
                    "Access-Control-Request-Headers", "x-celikom-bridge-token, x-celikom-native-host");
                using var response = await http.SendAsync(nativePreflight);
                Test(response.StatusCode == HttpStatusCode.NoContent,
                    "native custom-protocol preflight permitted");
                Test(response.Headers.GetValues("Access-Control-Allow-Origin").Single() == nativeOrigin,
                    "native preflight scoped to actual origin");
            }
            using (var nativeState = new HttpRequestMessage(HttpMethod.Get, "/v1/state"))
            {
                nativeState.Headers.TryAddWithoutValidation("Origin", nativeOrigin);
                nativeState.Headers.TryAddWithoutValidation("X-Celikom-Bridge-Token", token);
                nativeState.Headers.TryAddWithoutValidation("X-Celikom-Native-Host", "1");
                using var response = await http.SendAsync(nativeState);
                Test(response.IsSuccessStatusCode, "native Yandex renderer reads authorized state");
            }
            using (var foreign = new HttpRequestMessage(HttpMethod.Get, "/v1/state"))
            {
                foreign.Headers.TryAddWithoutValidation("Origin", nativeOrigin);
                foreign.Headers.TryAddWithoutValidation("X-Celikom-Bridge-Token", token);
                using var response = await http.SendAsync(foreign);
                Test(response.StatusCode == HttpStatusCode.Forbidden,
                    "opaque-origin request without native marker refused");
            }
        }
        using (var state = await Request("/v1/state", HttpMethod.Get, token: token))
        {
            Test(state.IsSuccessStatusCode, "paired can read state");
            var body = await state.Content.ReadAsStringAsync();
            Test(body.Contains("\"enabled\":true"), "start action reaches addon");
            Test(!body.Contains(expectedAccess), "no CELIKOM access token leaked");
            Test(!body.Contains(expectedRefresh), "no CELIKOM refresh token leaked");
        }
        using (var response = await Request("/v1/resolve?track_id=123", HttpMethod.Get, token: token))
        {
            var json = await response.Content.ReadAsStringAsync();
            Test(response.IsSuccessStatusCode && json.Contains("https://api.celikom.example"),
                "paired route emits authorized signed media");
            Test(!json.Contains(expectedAccess) && !json.Contains(expectedRefresh),
                "audio grant never exposes API credentials");
        }
        bridge.SetEnabled(false);
        Test(!bridge.HasFreshHeartbeat && bridge.LastSong == "" &&
             bridge.LastSource == "UNKNOWN" && bridge.LastPlaybackState == "UNKNOWN",
             "W141 Stop immediately invalidates previous current-player evidence");
        bridge.SetNativeNetworkRecoveryPending(true);
        bridge.SetEnabled(true);
        Test(bridge.NativeNetworkRecoveryPending,
            "W152 network recovery marker survives bridge re-enable until native heartbeat");
        var retiredRecoveryEpoch = bridge.NativeNetworkRecoveryEpoch;
        bridge.SetNativeNetworkRecoveryPending(true); // A second VPN route supersedes the first.
        var latestRecoveryEpoch = bridge.NativeNetworkRecoveryEpoch;
        Test(latestRecoveryEpoch > retiredRecoveryEpoch,
            "W158 each distinct route marker invalidates a stale native recovery acknowledgement");
        using (var staleRouteBeat = await SendW141Heartbeat(new {
            trackId = "123", status = "NATIVE_CONNECTED",
            title = "Ты", artist = "13 карат", durationMs = 190000,
            source = "UNKNOWN", playbackState = "PLAYING",
            instanceId = "w23-route-resume-1", sequence = 1,
            recoveryEpoch = retiredRecoveryEpoch
        }))
            Test(staleRouteBeat.IsSuccessStatusCode && bridge.NativeNetworkRecoveryPending,
                "W158 stale route heartbeat cannot prematurely clear source hold");
        bridge.SetEnabled(false);
        var suspended = bridge.GetPlaybackSnapshot();
        Test(!suspended.Enabled && !suspended.HeartbeatFresh && !bridge.CanResolve &&
             suspended.TrackId == "123" && suspended.Title == "Ты" &&
             suspended.Source == "UNKNOWN" && bridge.LastSong == "",
             "Transient VPN suspension retains display-only metadata but no source or contribution authority");
        using (var duringVpnNext = await SendW141Heartbeat(new {
            trackId = "456", status = "ORIGINAL", title = "Следующая песня",
            artist = "Исполнитель", durationMs = 160000, source = "UNKNOWN",
            playbackState = "PLAYING", instanceId = "w23-route-resume-1", sequence = 2
        }))
        {
            var nextDuringSuspension = bridge.GetPlaybackSnapshot();
            Test(duringVpnNext.IsSuccessStatusCode && nextDuringSuspension.TrackId == "456" &&
                 nextDuringSuspension.Title == "Следующая песня" &&
                 !nextDuringSuspension.HeartbeatFresh && !bridge.CanResolve,
                 "Authenticated native metadata follows Next even during suspended server access");
        }
        bridge.SetEnabled(true);
        using (var oldState = await SendW141Heartbeat(new {
            trackId = "123", status = "NATIVE_CONNECTED",
            title = "Ты", artist = "13 карат", durationMs = 190000,
            source = "UNKNOWN", playbackState = "PLAYING",
            instanceId = "w23-route-resume-2", sequence = 1
        }))
            Test(oldState.IsSuccessStatusCode && bridge.NativeNetworkRecoveryPending,
                "W158 pre-delivery heartbeat must not clear latest no-kUrl hold");
        using (var resumed = await SendW141Heartbeat(new {
            trackId = "123", status = "NATIVE_CONNECTED",
            title = "Ты", artist = "13 карат", durationMs = 190000,
            source = "UNKNOWN", playbackState = "PLAYING",
            instanceId = "w23-route-resume-2", sequence = 2,
            recoveryEpoch = latestRecoveryEpoch
        }))
            Test(resumed.IsSuccessStatusCode && !bridge.NativeNetworkRecoveryPending,
                "W158 only post-renderer matching-epoch native heartbeat releases route hold");
        bridge.SetEnabled(false);
        using (var response = await Request("/v1/resolve?track_id=123", HttpMethod.Get, token: token))
            Test((await response.Content.ReadAsStringAsync()).Contains("\"found\":false"),
                "stop disables future source replacement");
    }

    // W72: extension's refresh-race regression ported to real Windows DPAPI.
    // An old 401 can spawn a refresh that finishes AFTER a user's logout.
    // The late successful POST must never resurrect that earlier login.
    var raceFolder = Path.Combine(folder, "refresh-race");
    var raceStore = new SessionStore(raceFolder);
    var refreshEntered = new TaskCompletionSource<bool>(
        TaskCreationOptions.RunContinuationsAsynchronously);
    var releaseRefresh = new TaskCompletionSource<HttpResponseMessage>(
        TaskCreationOptions.RunContinuationsAsynchronously);
    var raceRefreshCalls = 0;
    using (var raceApi = new CelikomApi(raceStore,
        new AsyncFakeHandler(async (request, cancel) =>
        {
            var route = request.RequestUri!.AbsolutePath;
            if (route == "/api/v1/auth/login")
                return JsonResponse(new { user = new { id = 91, email = "race@example.invalid", status = "active" },
                    access_token = new string('1', 64), refresh_token = new string('2', 64), expires_in = 900 });
            if (route == "/api/v1/entitlement")
                return JsonResponse(new { error = "invalid_session" }, 401);
            if (route == "/api/v1/auth/refresh")
            {
                ++raceRefreshCalls;
                refreshEntered.TrySetResult(true);
                return await releaseRefresh.Task.WaitAsync(cancel);
            }
            if (route == "/api/v1/auth/logout") return JsonResponse(new { ok = true });
            return JsonResponse(new { error = "not_found" }, 404);
        })))
    {
        await raceApi.LoginAsync("https://api.celikom.example",
            "race@example.invalid", "test_password");
        var pendingOldRefresh = raceApi.GetEntitlementAsync();
        await refreshEntered.Task.WaitAsync(TimeSpan.FromSeconds(5));
        await raceApi.LogoutAsync();
        releaseRefresh.SetResult(JsonResponse(new {
            user = new { id = 91, email = "race@example.invalid", status = "active" },
            access_token = new string('3', 64), refresh_token = new string('4', 64), expires_in = 900 }));
        var oldRefreshRejected = false;
        try { await pendingOldRefresh; }
        catch (ApiFailure ex) when (ex.HttpStatus == 401) { oldRefreshRejected = true; }
        Test(oldRefreshRejected && !raceApi.IsLoggedIn &&
             raceStore.LoadOrCreate().RefreshToken == "" &&
             raceStore.LoadOrCreate().AccessToken == "" &&
             raceRefreshCalls == 1,
             "W72 stale in-flight refresh cannot restore access after logout");
    }
    await api.LogoutAsync();
    Test(!api.IsLoggedIn, "only Windows CELIKOM session logged out");
    Test(store.LoadOrCreate().RefreshToken == "", "local refresh token cleared");
    Test(store.LoadOrCreate().BridgeToken != authenticatedBridgeToken,
        "logout invalidates old add-on pairing without touching Yandex account");
    var safeTimestamp = "2026-11-09T17:06:00.000Z";
    Test(DiagnosticLog.IsSafeEntry(safeTimestamp + "|SOURCE_MAPPED|track=123"),
        "safe numeric track event passes export");
    Test(!DiagnosticLog.IsSafeEntry(safeTimestamp + "|SOURCE_MAPPED|track=123?token=SECRET"),
        "signed URL cannot appear in diagnostic event");
    Test(!DiagnosticLog.IsSafeEntry(safeTimestamp + "|LOGIN_EMAIL=test@example.com"),
        "email cannot appear in diagnostic event");
    Test(DiagnosticLog.IsSafeEntry(safeTimestamp + "|PLAYER_NET_REQUEST|resource_id=139"),
        "W53 native resource id survives export allowlist");
    Test(DiagnosticLog.IsSafeEntry(safeTimestamp + "|PLAYER_403_PHP_INVALID_AUDIO_TOKEN|resource_id=139"),
        "W53 typed 403 event survives export allowlist");
    Test(DiagnosticLog.IsSafeEntry(safeTimestamp + "|PLAYER_URL_QUERY_CHANGED|resource_id=89"),
        "W53 signed URL mismatch classification survives export");
    Test(!DiagnosticLog.IsSafeEntry(safeTimestamp + "|PLAYER_URL_MATCH|resource_id=139?token=SECRET"),
        "W53 rejects URLs and query leakage in signed request log");
    Test(!DiagnosticLog.IsSafeEntry(safeTimestamp + "|PLAYER_403_HTML|resource_id=139|token=secret"),
        "W53 rejects extra log fields");
    Test(!DiagnosticLog.IsSafeEntry(safeTimestamp + "|PLAYER_NET_REQUEST|resource_id=0139"),
        "W53 rejects ambiguous leading-zero resource IDs");
    Test(!DiagnosticLog.IsSafeEntry(safeTimestamp + "|PLAYER_NET_REQUEST|resource_id=139\nSECRET"),
        "W53 rejects multiline log injection");
    Test(DiagnosticLog.IsSafeEntry(safeTimestamp + "|LOGIN_TARGET_FLOKI") &&
         DiagnosticLog.IsSafeEntry(safeTimestamp + "|LOGIN_HTTP_401") &&
         !DiagnosticLog.IsSafeEntry(safeTimestamp + "|LOGIN_TARGET_FLOKI|email=private"),
        "W188 login diagnostics allow only safe event codes and reject identity fields");
    Test(DiagnosticLog.IsIncidentCode("APP_LAUNCH_MANUAL") &&
          DiagnosticLog.IsIncidentCode("APP_LAUNCH_BACKGROUND") &&
          DiagnosticLog.IsIncidentCode("APP_SECONDARY_MANUAL") &&
          DiagnosticLog.IsIncidentCode("START_BUTTON_CLICK_EVENT") &&
          DiagnosticLog.IsIncidentCode("START_BUTTON_BRIDGE_ENABLED") &&
          DiagnosticLog.IsIncidentCode("STOP_BUTTON_CLICK_EVENT") &&
          DiagnosticLog.IsIncidentCode("STOP_TRAY_MENU_EVENT") &&
          DiagnosticLog.IsIncidentCode("AUTO_RESUME_BRIDGE_ENABLED") &&
          DiagnosticLog.IsIncidentCode("TRACK_VERSION_ACTIVE") &&
          DiagnosticLog.IsIncidentCode("TRACK_VERSION_NO_ACTIVE") &&
          DiagnosticLog.IsIncidentCode("TRACK_VERSION_UNKNOWN") &&
          DiagnosticLog.IsIncidentCode("PLAYER_ENGINE_FAST_PAUSE"),
        "W55 provenance and track catalog results are retained independently of native heartbeat noise");
    Test(DiagnosticLog.IsIncidentCode("NATIVE_ELECTRON_EVENT_LOOP_STALL") &&
         DiagnosticLog.IsIncidentCode("NATIVE_ELECTRON_MEMORY_HIGH") &&
         DiagnosticLog.IsIncidentCode("NATIVE_ELECTRON_CPU_HIGH") &&
         DiagnosticLog.IsIncidentCode("PLAYER_CDP_PROPERTIES_SEEN") &&
         DiagnosticLog.IsIncidentCode("PLAYER_CDP_URL_PROPERTY_SEEN") &&
         DiagnosticLog.IsIncidentCode("PLAYER_CURRENT_GAIN_VARIANT_URL_MISSING") &&
         DiagnosticLog.IsIncidentCode("PLAYER_CURRENT_NATIVE_VOLUME_DROP") &&
         DiagnosticLog.IsIncidentCode("PLAYER_CURRENT_SOURCE_LEFT_CELIKOM") &&
         DiagnosticLog.IsIncidentCode("PLAYER_DECODER_CELIKOM_SOURCE_MATCHED") &&
         DiagnosticLog.IsIncidentCode("NATIVE_ORIGINAL_SOURCE_NO_RELOAD") &&
         DiagnosticLog.IsIncidentCode("NATIVE_UNKNOWN_SOURCE_NO_RELOAD") &&
         DiagnosticLog.IsIncidentCode("NATIVE_REPLACEMENT_SOURCE_RELOAD") &&
         DiagnosticLog.IsIncidentCode("SOURCE_ORIGINAL") &&
         DiagnosticLog.IsIncidentCode("SOURCE_UNKNOWN") &&
         DiagnosticLog.IsIncidentCode("SOURCE_ACTIVE_REPLACEMENT") &&
         DiagnosticLog.IsIncidentCode("LOGIN_TARGET_FLOKI") &&
         DiagnosticLog.IsIncidentCode("LOGIN_HTTP_401") &&
         DiagnosticLog.IsIncidentCode("LOGIN_TIMEOUT") &&
         DiagnosticLog.IsIncidentCode("RESOLVE_LOCAL_SESSION_MISSING") &&
         DiagnosticLog.IsIncidentCode("RESOLVE_LOCAL_ORIGIN_INVALID") &&
         DiagnosticLog.IsIncidentCode("RESOLVE_SESSION_REFRESH_FAILED") &&
         DiagnosticLog.IsIncidentCode("RESOLVE_SESSION_CHANGED") &&
         DiagnosticLog.IsIncidentCode("RESOLVE_GRANT_REJECTED") &&
         !DiagnosticLog.IsIncidentCode("RESOLVE_SERVER_NO_GRANT") &&
         !DiagnosticLog.IsIncidentCode("RESOLVE_GRANT_VALID") &&
         !DiagnosticLog.IsIncidentCode("RESOLVE_QUEUED") &&
         !DiagnosticLog.IsIncidentCode("NATIVE_CONNECTED") &&
         !DiagnosticLog.IsIncidentCode("WEB_CONTENTS_PRESENT"),
        "W135/W178 failure causes are durable incidents while normal grant/no-grant/queue events remain ordinary");
    var fixtureLogsDirectory = Path.Combine(folder, "owner-export-isolated");
    var nativeFixture = Path.Combine(fixtureLogsDirectory, "native-events.log");
    Directory.CreateDirectory(fixtureLogsDirectory);
    var when = DateTimeOffset.UtcNow.ToString("yyyy-MM-ddTHH:mm:ss.fffZ",
        System.Globalization.CultureInfo.InvariantCulture);
    File.AppendAllText(nativeFixture,
        when + "|PLAYER_NET_REQUEST|resource_id=739209\n" +
        when + "|PLAYER_NET_HTTP_FORBIDDEN|resource_id=739209\n" +
        when + "|PLAYER_URL_QUERY_CHANGED|resource_id=739209\n" +
        when + "|PLAYER_URL_SIGNED_FIELDS_INTACT|resource_id=739209\n" +
        when + "|PLAYER_403_PHP_INVALID_AUDIO_TOKEN|resource_id=739209\n" +
        when + "|PLAYER_403_HTML|resource_id=739209\n" +
        when + "|PLAYER_403_PHP_ACCESS_DENIED|resource_id=739209\n" +
        when + "|PLAYER_NET_REQUEST|resource_id=739209?token=SENSITIVE\n" +
        when + "|PLAYER_NET_REQUEST|resource_id=739209|sid=SENSITIVE\n" +
        when + "|NATIVE_ELECTRON_EVENT_LOOP_STALL\n" +
        when + "|NATIVE_ELECTRON_MEMORY_HIGH\n" +
        when + "|NATIVE_ELECTRON_CPU_HIGH\n" +
        when + "|PLAYER_CDP_PROPERTIES_SEEN\n" +
        when + "|PLAYER_CDP_URL_PROPERTY_SEEN\n" +
        when + "|PLAYER_CURRENT_GAIN_VARIANT_URL_SELECTED|track=739209\n" +
        when + "|PLAYER_CURRENT_GAIN_VARIANT_URL_MISSING|track=739209\n" +
        when + "|PLAYER_CURRENT_NATIVE_VOLUME_DROP|track=739209\n" +
        when + "|PLAYER_CURRENT_SOURCE_LEFT_CELIKOM|track=739209\n");
    File.AppendAllText(Path.Combine(fixtureLogsDirectory, "companion-events.log"),
        when + "|OWNER_DIAG_TEST|track=123\n");
    DiagnosticLog.Record("OWNER_DIAG_TEST", "123");
    var snapshot = DiagnosticLog.ExportText("5.126.1.0", "ACTIVE", true, true, true,
        diagnosticDirectory: fixtureLogsDirectory);
    Test(snapshot.Contains("OWNER_DIAG_TEST|track=123"), "diagnostic export has observed event");
    Test(snapshot.Contains("DiagnosticScope=LAST_15_MINUTES"), "recent sessions only");
    Test(snapshot.Contains("ReplacementAudibleProof=NOT_AVAILABLE_FROM_NETWORK_OR_MAPPING"),
        "successful MP3 probe never implies audio replacement");
    Test(snapshot.Contains("PLAYER_CDP_PROPERTIES_SEEN/PLAYER_CDP_URL_PROPERTY_SEEN show Media-domain field availability only"),
        "W130 export explicitly says CDP field visibility is not current-source proof");
    Test(snapshot.Contains("CodeBaseline=W55_STARTUP_PROVENANCE_AND_CATALOG_STATUS_SAFE"), "W54 truthful diagnostics baseline");
    Test(snapshot.Contains("PLAYER_URL_QUERY_CHANGED|resource_id=739209"),
        "W53 native URL mismatch reaches actual exported TXT");
    Test(snapshot.Contains("PLAYER_403_PHP_INVALID_AUDIO_TOKEN|resource_id=739209"),
        "W53 real PHP denial category reaches owner export");
    Test(snapshot.Contains("NativeAudio403Observed=true") &&
         snapshot.Contains("PlayerNetworkRequestObserved=true") &&
         snapshot.Contains("NativeMediaUrlQueryMismatchObserved=true") &&
         snapshot.Contains("NativeMediaUrlSignedFieldsIntactObserved=true") &&
         snapshot.Contains("Native403PhpSignatureRejectionObserved=true") &&
         snapshot.Contains("Native403PhpAccessDenialObserved=true") &&
         snapshot.Contains("Native403HtmlResponseObserved=true") &&
         snapshot.Contains("ElectronEventLoopStallObserved=true") &&
         snapshot.Contains("ElectronMemoryHighObserved=true") &&
         snapshot.Contains("ElectronCpuHighObserved=true") &&
         snapshot.Contains("NativeDecoderPropertiesObserved=true") &&
         snapshot.Contains("NativeDecoderUrlPropertyObserved=true") &&
         snapshot.Contains("PlayerGainVariantUrlSelectedObserved=true") &&
         snapshot.Contains("PlayerGainVariantUrlMissingObserved=true") &&
         snapshot.Contains("PlayerNativeVolumeDropObserved=true") &&
         snapshot.Contains("PlayerCelikomSourceLeftObserved=true"),
        "W54 owner summary correctly reflects native resource and current-player events");
    Test(!snapshot.Contains("SENSITIVE"),"W53 malformed native lines cannot leak signed query or sid");
    var w216Earlier = DateTimeOffset.UtcNow.AddHours(-2).ToString("yyyy-MM-ddTHH:mm:ss.fffZ");
    File.AppendAllText(Path.Combine(fixtureLogsDirectory, "native-events.log"),
        w216Earlier + "|CURRENT_SOURCE_IDENTITY_MISMATCH|track=48591588\n" +
        w216Earlier + "|CURRENT_SOURCE_IDENTITY_OBSERVED|track=48592437\n" +
        w216Earlier + "|SOURCE_HANDOFF_IDENTITY_RETRY|track=48591588\n");
    var w216ArchivedExport = DiagnosticLog.ExportText("5.130.1.r22391770", "ACTIVE", true, true, true,
        diagnosticDirectory: fixtureLogsDirectory);
    Test(w216ArchivedExport.Contains("CURRENT_SOURCE_IDENTITY_MISMATCH|track=48591588") &&
         w216ArchivedExport.Contains("CURRENT_SOURCE_IDENTITY_OBSERVED|track=48592437") &&
         w216ArchivedExport.Contains("SOURCE_HANDOFF_IDENTITY_RETRY|track=48591588") &&
         !w216ArchivedExport.Contains("SENSITIVE"),
        "W216 wrong-source identity pair survives the 15-minute window in the private incident archive");
    var importedNativeIncidents = DiagnosticLog.ReadIncidentHistory(fixtureLogsDirectory);
    Test(importedNativeIncidents.Any(x => x.Contains("|NATIVE_ELECTRON_EVENT_LOOP_STALL")) &&
         importedNativeIncidents.Any(x => x.Contains("|NATIVE_ELECTRON_MEMORY_HIGH")) &&
         importedNativeIncidents.Any(x => x.Contains("|NATIVE_ELECTRON_CPU_HIGH")) &&
         importedNativeIncidents.Any(x => x.Contains("|PLAYER_CDP_PROPERTIES_SEEN")) &&
         importedNativeIncidents.Any(x => x.Contains("|PLAYER_CDP_URL_PROPERTY_SEEN")) &&
         importedNativeIncidents.Any(x => x.Contains("|PLAYER_CURRENT_GAIN_VARIANT_URL_MISSING|track=739209")) &&
         importedNativeIncidents.Any(x => x.Contains("|PLAYER_CURRENT_NATIVE_VOLUME_DROP|track=739209")) &&
         importedNativeIncidents.Any(x => x.Contains("|PLAYER_CURRENT_SOURCE_LEFT_CELIKOM|track=739209")),
        "W53/W54 native Electron and current-player incidents are imported into the 7-day archive on export");
    var importedCount = importedNativeIncidents.Count;
    DiagnosticLog.ExportText("5.126.1.0", "ACTIVE", true, true, true,
        diagnosticDirectory: fixtureLogsDirectory);
    Test(DiagnosticLog.ReadIncidentHistory(fixtureLogsDirectory).Count == importedCount,
        "repeated owner exports do not duplicate native incident history");
    var auto = DiagnosticLog.ExportSupportSnapshot("5.126.1.0","ACTIVE", true, true,
        "0.24.20", true, "123", fixtureLogsDirectory);
    var autoJson = JsonSerializer.Serialize(auto);
    using (var parsedAuto = JsonDocument.Parse(autoJson))
    {
        var root = parsedAuto.RootElement;
        Test(root.GetProperty("platform").GetString() == "windows" &&
            root.GetProperty("scopeSeconds").GetInt32() == 900,
            "W70 auto-attachment includes version, bounded scope and platform");
        Test(root.GetProperty("nativeDecoderPropertiesObserved").GetBoolean() &&
             root.GetProperty("nativeDecoderUrlPropertyObserved").GetBoolean(),
            "W130 auto-support distinguishes CDP player-property and kUrl visibility");
        var events = root.GetProperty("events");
        Test(events.GetArrayLength() <= 64 &&
             events.EnumerateArray().Any(x => x.GetProperty("code").GetString() ==
                "PLAYER_NET_HTTP_FORBIDDEN" &&
                x.GetProperty("resourceId").GetString() == "739209"),
             "W70 auto-support includes recent error and safe numeric resource id");
    }
    Test(!autoJson.Contains("SENSITIVE") && !autoJson.Contains("token=") &&
         !autoJson.Contains("test@example.com") && !autoJson.Contains("sid="),
         "W70 automatic customer attachment is free of tokens, email and signed URLs");
    // W71: flood of status polls cannot hide three intermittent network outages.
    var pollingFlood = string.Concat(Enumerable.Repeat(when + "|NATIVE_STATE_RECEIVED\n" +
        when + "|LOCAL_STATE_OK\n" + when + "|RENDERER_STATE_DELIVERED\n", 200));
    File.AppendAllText(Path.Combine(fixtureLogsDirectory, "companion-events.log"),
        pollingFlood + when + "|ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED\n" +
        when + "|ACTIVE_ENTITLEMENT_RECOVERED\n" +
        when + "|ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED\n" +
        when + "|ACTIVE_ENTITLEMENT_RECOVERED\n" +
        when + "|ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED\n");
    var outageJson = JsonSerializer.Serialize(DiagnosticLog.ExportSupportSnapshot(
        "5.126.1.0", "ACTIVE", true, false, "0.24.20", true, "123", fixtureLogsDirectory));
    using (var outageDoc = JsonDocument.Parse(outageJson))
    {
        var incidents = outageDoc.RootElement.GetProperty("events").EnumerateArray().ToArray();
        Test(incidents.Length <= 64 &&
             incidents.Count(x => x.GetProperty("code").GetString() ==
                 "ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED") == 3 &&
             incidents.Count(x => x.GetProperty("code").GetString() ==
                 "ACTIVE_ENTITLEMENT_RECOVERED") == 2,
             "W71 three network disconnects survive 600 polling messages");
        Test(incidents.All(x => x.GetProperty("code").GetString() is not
                 ("NATIVE_STATE_RECEIVED" or "LOCAL_STATE_OK" or "RENDERER_STATE_DELIVERED")),
             "W71 noisy status polling never floods hidden support attachment");
    }
    Test(!outageJson.Contains("SENSITIVE") && !outageJson.Contains("token="),
         "W71 intermittent outage report remains secret-free");
    // W72 regression: the owner-export TXT keeps only 1600 recent rows,
    // whereas hidden support must retain an event from thirteen minutes ago
    // even after 2500 harmless native status polls.
    var oldIncidentStamp = DateTimeOffset.UtcNow.AddMinutes(-13)
        .ToString("yyyy-MM-ddTHH:mm:ss.fffZ");
    File.AppendAllText(Path.Combine(fixtureLogsDirectory, "companion-events.log"),
        when + "|NATIVE_ELECTRON_EVENT_LOOP_STALL\n" +
         when + "|NATIVE_ELECTRON_MEMORY_HIGH\n" +
         when + "|PLAYER_CURRENT_GAIN_VARIANT_URL_MISSING|track=123\n" +
         when + "|PLAYER_CURRENT_NATIVE_VOLUME_DROP|track=123\n" +
         when + "|PLAYER_CURRENT_SOURCE_LEFT_CELIKOM|track=123\n" +
         when + "|NATIVE_ORIGINAL_SOURCE_NO_RELOAD|track=123\n" +
         when + "|NATIVE_UNKNOWN_SOURCE_NO_RELOAD|track=124\n" +
         when + "|NATIVE_REPLACEMENT_SOURCE_RELOAD|track=125\n" +
         when + "|PLAYER_DECODER_CELIKOM_SOURCE_MATCHED|track=125\n" +
         oldIncidentStamp + "|ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED\n" +
        string.Concat(Enumerable.Repeat(when + "|NATIVE_STATE_RECEIVED\n", 2_500)) +
        when + "|ACTIVE_ENTITLEMENT_RECOVERED\n");
    var fullWindowJson = JsonSerializer.Serialize(DiagnosticLog.ExportSupportSnapshot(
        "5.126.1.0", "ACTIVE", true, false, "0.24.20", true, "123",
        fixtureLogsDirectory));
    using (var fullWindowDoc = JsonDocument.Parse(fullWindowJson))
    {
        var history = fullWindowDoc.RootElement.GetProperty("events")
            .EnumerateArray().ToArray();
        Test(history.Length <= 64 && history.Any(x =>
            x.GetProperty("code").GetString() == "ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED" &&
            x.GetProperty("ageSeconds").GetInt32() >= 720),
            "W72 13-minute-old disconnect survives more than 2500 later status polls");
         Test(history.Any(x => x.GetProperty("code").GetString() == "PLAYER_CURRENT_GAIN_VARIANT_URL_MISSING" &&
              x.GetProperty("trackId").GetString() == "123") &&
              history.Any(x => x.GetProperty("code").GetString() == "PLAYER_CURRENT_NATIVE_VOLUME_DROP" &&
              x.GetProperty("trackId").GetString() == "123") &&
              history.Any(x => x.GetProperty("code").GetString() == "PLAYER_CURRENT_SOURCE_LEFT_CELIKOM" &&
              x.GetProperty("trackId").GetString() == "123"),
             "W54 gain, volume and source transitions survive later native status polling");
         Test(history.Any(x => x.GetProperty("code").GetString() == "NATIVE_ORIGINAL_SOURCE_NO_RELOAD" &&
              x.GetProperty("trackId").GetString() == "123") &&
              history.Any(x => x.GetProperty("code").GetString() == "NATIVE_UNKNOWN_SOURCE_NO_RELOAD" &&
              x.GetProperty("trackId").GetString() == "124") &&
              history.Any(x => x.GetProperty("code").GetString() == "NATIVE_REPLACEMENT_SOURCE_RELOAD" &&
              x.GetProperty("trackId").GetString() == "125") &&
              history.Any(x => x.GetProperty("code").GetString() == "PLAYER_DECODER_CELIKOM_SOURCE_MATCHED" &&
              x.GetProperty("trackId").GetString() == "125"),
             "W135 original/unknown/replacement decisions and exact decoder proof survive later native status polling");
         Test(history.Any(x => x.GetProperty("code").GetString() == "NATIVE_ELECTRON_EVENT_LOOP_STALL") &&
              history.Any(x => x.GetProperty("code").GetString() == "NATIVE_ELECTRON_MEMORY_HIGH") &&
              history.Any(x => x.GetProperty("code").GetString() == "NATIVE_ELECTRON_CPU_HIGH"),
             "W53 performance incidents survive later native status polling in support attachment");
        Test(!history.Any(x => x.GetProperty("code").GetString() ==
             "NATIVE_STATE_RECEIVED") &&
             !fullWindowJson.Contains("SENSITIVE") && !fullWindowJson.Contains("token="),
             "W72 full-window incident report is bounded, filtered and redacted");
    }

    // W75: persistent incident file survives noisy rolling event logs and
    // remains entirely allowlisted without storing log strings or tokens.
    var archiveDir = Path.Combine(folder, "w75-persistent-incidents");
    Directory.CreateDirectory(archiveDir);
    DiagnosticLog.Record("ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED", null, archiveDir);
    DiagnosticLog.Record("ACTIVE_ENTITLEMENT_RECOVERED", null, archiveDir);
    DiagnosticLog.Record("NATIVE_ELECTRON_EVENT_LOOP_STALL", null, archiveDir);
    DiagnosticLog.Record("NATIVE_ELECTRON_MEMORY_HIGH", null, archiveDir);
    DiagnosticLog.Record("NATIVE_ELECTRON_CPU_HIGH", null, archiveDir);
    DiagnosticLog.Record("LOGIN_TARGET_FLOKI", null, archiveDir);
    DiagnosticLog.Record("LOGIN_HTTP_401", null, archiveDir);
     DiagnosticLog.Record("PLAYER_CURRENT_GAIN_VARIANT_URL_MISSING", "123", archiveDir);
     DiagnosticLog.Record("PLAYER_CURRENT_NATIVE_VOLUME_DROP", "123", archiveDir);
     DiagnosticLog.Record("PLAYER_CURRENT_SOURCE_LEFT_CELIKOM", "123", archiveDir);
     DiagnosticLog.Record("NATIVE_ORIGINAL_SOURCE_NO_RELOAD", "123", archiveDir);
     DiagnosticLog.Record("NATIVE_UNKNOWN_SOURCE_NO_RELOAD", "124", archiveDir);
     DiagnosticLog.Record("NATIVE_REPLACEMENT_SOURCE_RELOAD", "125", archiveDir);
     DiagnosticLog.Record("PLAYER_DECODER_CELIKOM_SOURCE_MATCHED", "125", archiveDir);
    DiagnosticLog.Record("NATIVE_STATE_RECEIVED", null, archiveDir);
    var preserved = DiagnosticLog.ReadIncidentHistory(archiveDir);
    Test(preserved.Count == 14 &&
         preserved.Any(x => x.Contains("|ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED")) &&
         preserved.Any(x => x.Contains("|ACTIVE_ENTITLEMENT_RECOVERED")) &&
         preserved.Any(x => x.Contains("|LOGIN_TARGET_FLOKI")) &&
         preserved.Any(x => x.Contains("|LOGIN_HTTP_401")) &&
          preserved.Any(x => x.Contains("|NATIVE_ELECTRON_EVENT_LOOP_STALL")) &&
          preserved.Any(x => x.Contains("|NATIVE_ELECTRON_MEMORY_HIGH")) &&
          preserved.Any(x => x.Contains("|NATIVE_ELECTRON_CPU_HIGH")) &&
          preserved.Any(x => x.Contains("|PLAYER_CURRENT_GAIN_VARIANT_URL_MISSING|track=123")) &&
          preserved.Any(x => x.Contains("|PLAYER_CURRENT_NATIVE_VOLUME_DROP|track=123")) &&
          preserved.Any(x => x.Contains("|PLAYER_CURRENT_SOURCE_LEFT_CELIKOM|track=123")) &&
          preserved.Any(x => x.Contains("|NATIVE_ORIGINAL_SOURCE_NO_RELOAD|track=123")) &&
          preserved.Any(x => x.Contains("|NATIVE_UNKNOWN_SOURCE_NO_RELOAD|track=124")) &&
          preserved.Any(x => x.Contains("|NATIVE_REPLACEMENT_SOURCE_RELOAD|track=125")) &&
          preserved.Any(x => x.Contains("|PLAYER_DECODER_CELIKOM_SOURCE_MATCHED|track=125")),
        "W75/W53/W54 outage, performance and missing-gain incidents are durably archived, not native poll chatter");
    var noisy = string.Concat(Enumerable.Repeat(
        DateTimeOffset.UtcNow.ToString("yyyy-MM-ddTHH:mm:ss.fffZ") +
        "|NATIVE_STATE_RECEIVED\n", 3000));
    File.WriteAllText(Path.Combine(archiveDir, "companion-events.log"), noisy);
    var historic = DiagnosticLog.ExportText("5.126.1.0", "ACTIVE",
        true, false, true, "0.24.22", true, archiveDir);
    Test(historic.Contains("PERSISTENT INCIDENT HISTORY") &&
         historic.Contains("|ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED") &&
         historic.Contains("|ACTIVE_ENTITLEMENT_RECOVERED") &&
         historic.Contains("|LOGIN_TARGET_FLOKI") &&
         historic.Contains("|LOGIN_HTTP_401"),
        "W75 owner export still contains incident even after thousands of native polls");
    Test(!DiagnosticLog.IsIncidentCode("NATIVE_STATE_RECEIVED") &&
          historic.Contains("|NATIVE_ELECTRON_EVENT_LOOP_STALL") &&
          historic.Contains("|NATIVE_ELECTRON_MEMORY_HIGH") &&
          historic.Contains("|NATIVE_ELECTRON_CPU_HIGH") &&
          historic.Contains("|PLAYER_CURRENT_GAIN_VARIANT_URL_MISSING|track=123") &&
          historic.Contains("|PLAYER_CURRENT_NATIVE_VOLUME_DROP|track=123") &&
          historic.Contains("|PLAYER_CURRENT_SOURCE_LEFT_CELIKOM|track=123") &&
          historic.Contains("|NATIVE_ORIGINAL_SOURCE_NO_RELOAD|track=123") &&
          historic.Contains("|NATIVE_UNKNOWN_SOURCE_NO_RELOAD|track=124") &&
          historic.Contains("|NATIVE_REPLACEMENT_SOURCE_RELOAD|track=125") &&
          historic.Contains("|PLAYER_DECODER_CELIKOM_SOURCE_MATCHED|track=125") &&
         !historic.Contains("token=") && !historic.Contains("password="),
        "W75/W135 archived incidents preserve source decisions without polling chatter or credentials");
    var savedPast = DateTimeOffset.UtcNow.AddHours(-3).ToString("yyyy-MM-ddTHH:mm:ss.fffZ");
    File.WriteAllText(Path.Combine(archiveDir, "incident-events.log"),
        savedPast + "|ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED\n");
    Test(DiagnosticLog.ReadIncidentHistory(archiveDir).Any(x =>
        x.Contains(savedPast) && x.Contains("|ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED")),
        "W75 owner can recover outage history hours after disconnect");
    var stale = DateTimeOffset.UtcNow.AddDays(-8).ToString("yyyy-MM-ddTHH:mm:ss.fffZ");
    File.AppendAllText(Path.Combine(archiveDir, "incident-events.log"),
        stale + "|ACTIVE_ENTITLEMENT_NETWORK_SUSPENDED\n" +
        savedPast + "|ACCESS_TOKEN=SECRET\n");
    Test(DiagnosticLog.ReadIncidentHistory(archiveDir).Count == 1,
        "W75 seven-day cutoff and allowlist reject stale and tampered incident archive");

    Test(snapshot.Contains("EngineFastPauseObserved=") &&
        snapshot.Contains("PlayerAudibleEventObserved=") &&
        snapshot.Contains("DecoderErrorObserved="), "typed owner playback evidence summary");
    Test(snapshot.Contains("PlayerNetworkRequestObserved=") &&
        snapshot.Contains("PlayerNetworkCorsFailureObserved=") &&
        snapshot.Contains("FastPauseTrackAttribution=NOT_AVAILABLE_WITHOUT_PLAYER_TRACK_ID"),
        "real Yandex network evidence remains distinct from playable audio");
    Test(!snapshot.Contains("yandex-drm") && !snapshot.Contains("token="),
        "owner export never leaks native crypto or signed URLs");
    Test(!snapshot.Contains(expectedAccess) && !snapshot.Contains(expectedRefresh) &&
        !snapshot.Contains("test@example.com"), "diagnostics exclude credentials and email");
    if (Environment.GetEnvironmentVariable("CELIKOM_STABLE_OTA_LIVE_REPRO") == "1")
        await StableOtaLiveRepro.RunAsync(Test, folder);
    Test(DiagnosticLog.ExportText("5.130.1.r22391770", "ACTIVE", true, true, true,
        diagnosticDirectory: folder).Contains("YandexVersion=5.130.1.r22391770") &&
        DiagnosticLog.ExportText("5.126.1.0", "ACTIVE", true, true, true,
            diagnosticDirectory: folder).Contains("YandexVersion=5.126.1.0"),
        "W214 private diagnostics retain genuine vendor revision instead of unknown");

    Test(UserFacingPlaybackHealth.Host(Celikom.NativeInstaller.NativeInstallState.VerifiedVendorUpdate,
        null, false) is { Level: UserFacingPlaybackHealth.Severity.Neutral, Message: "" } &&
        UserFacingPlaybackHealth.Host(Celikom.NativeInstaller.NativeInstallState.Interrupted,
            null, false).Level == UserFacingPlaybackHealth.Severity.Error,
        "W222 verified vendor update needs no red reconnect warning; interrupted installation stays actionable");
    var deliveryProof = updateRelease with { Version = new Version(0, 24, 94, 0), Sha256 = new string('c', 64) };
    UpdateDeliveryJournal ManualJournal(string name)
    {
        var j = new UpdateDeliveryJournal(name, Path.Combine(folder, "manual-delivery"));
        j.Observe("celikom", "0.24.94", deliveryProof.Sha256, "0.24.93.0", "waiting");
        return j;
    }
    var manualJournal = ManualJournal("exact-and-newer");
    manualJournal.Observe("celikom", "0.24.93", new string('b', 64), "0.24.90.0", "failed", "NETWORK_UNAVAILABLE");
    manualJournal.Observe("celikom", "0.24.95", new string('a', 64), "0.24.93.0", "waiting");
    manualJournal.Observe("celikom", "0.24.94", new string('d', 64), "0.24.93.0", "waiting");
    var reconciled = await StableUpdateDeliveryReconciliation.ReconcileAsync(manualJournal,
        deliveryProof.Version, true, () => Task.FromResult(deliveryProof), () => true);
    Test(reconciled == 2 && manualJournal.Snapshot().Single(e => e.Identity == deliveryProof.Sha256)
        is { Stage: "success", Reason: "MANUAL_INSTALL_VERIFIED" } &&
        manualJournal.Snapshot().Single(e => e.Target == "0.24.93")
        is { Stage: "success", Reason: "NEWER_VERSION_VERIFIED", Failures: 1, LastFailure: "NETWORK_UNAVAILABLE" },
        "W222 exact verified manual install closes waiting; newer verified install closes older goal without erasing its failure");
    Test(manualJournal.Snapshot().Where(e => e.Identity != deliveryProof.Sha256 && e.Target != "0.24.93")
        .All(e => e.Stage == "waiting"),
        "W222 a version string cannot confirm another package digest or a future target");
    var noProofJournal = ManualJournal("verification-fails");
    bool verificationFailed = false;
    try { await StableUpdateDeliveryReconciliation.ReconcileAsync(noProofJournal,
        deliveryProof.Version, true, () => Task.FromException<StableUpdateManifestVerifier.VerifiedRelease>(
            new IOException("SIGNED_MANIFEST_OR_INSTALLED_PAYLOAD_INVALID")), () => true); }
    catch (IOException) { verificationFailed = true; }
    Test(verificationFailed && noProofJournal.Snapshot().Single().Stage == "waiting",
        "W222 failed signature/payload verification or offline manifest cannot manufacture installed success");
    var switchedJournal = ManualJournal("account-switched");
    Test(await StableUpdateDeliveryReconciliation.ReconcileAsync(switchedJournal,
        deliveryProof.Version, true, () => Task.FromResult(deliveryProof), () => false) == 0 &&
        switchedJournal.Snapshot().Single().Stage == "waiting",
        "W222 old account proof cannot acknowledge a report after account switch/close");
    Test(await StableUpdateDeliveryReconciliation.ReconcileAsync(switchedJournal,
        deliveryProof.Version, true, () => Task.FromResult(deliveryProof with { Version = new Version(0, 24, 93) }),
        () => true) == 0 && switchedJournal.Snapshot().Single().Stage == "waiting",
        "W222 signed identity for another running version cannot close a manual installation report");
    var supervisorJournal = ManualJournal("supervisor-owned-current");
    supervisorJournal.Observe("celikom", "0.24.93", new string('b', 64), "0.24.90.0", "waiting");
    Test(await StableUpdateDeliveryReconciliation.ReconcileAsync(supervisorJournal,
        deliveryProof.Version, false, () => Task.FromResult(deliveryProof), () => true) == 1 &&
        supervisorJournal.Snapshot().Single(e => e.Target == "0.24.94").Stage == "waiting",
        "W222 current supervised transaction still requires Supervisor Healthy; only the older goal is superseded");
    var persistedManual = new UpdateDeliveryJournal("exact-and-newer", Path.Combine(folder, "manual-delivery"));
    Test(persistedManual.Snapshot().Count(e => e.Stage == "success") == 2 &&
        await StableUpdateDeliveryReconciliation.ReconcileAsync(persistedManual,
            deliveryProof.Version, true, () => Task.FromResult(deliveryProof), () => true) == 0,
        "W222 manual acknowledgements persist across restart and are idempotent");
    var deliveryFolder = Path.Combine(folder, "delivery");
    var delivery = new UpdateDeliveryJournal("account-a|device-a", deliveryFolder);
    var firstDelivery = delivery.Observe("celikom", "0.24.88", new string('a', 64), "0.24.87.0", "downloading");
    var failedDelivery = delivery.Observe("celikom", "0.24.88", new string('a', 64), "0.24.87.0", "failed", "NETWORK_UNAVAILABLE");
    Test(UpdateDeliveryJournal.MayResumeNativePreparation(failedDelivery with { Kind = "yandex" }) &&
        UpdateDeliveryJournal.MayResumeNativePreparation(failedDelivery with { Kind = "yandex", Stage = "installing" }) &&
        !UpdateDeliveryJournal.MayResumeNativePreparation(failedDelivery with { Kind = "yandex", Stage = "preparing" }) &&
        !UpdateDeliveryJournal.MayResumeNativePreparation(failedDelivery),
        "W214 prepared native files resume only a previously recorded apply attempt, never metadata receipt");
    var retryJournal = new UpdateDeliveryJournal("retry-backoff", deliveryFolder);
    retryJournal.Observe("celikom", "0.24.89", new string('b', 64), "0.24.88.0", "failed", "MANIFEST_NETWORK_FAILED");
    retryJournal.Observe("celikom", "0.24.89", new string('b', 64), "0.24.88.0", "pending", newAttempt: true);
    var failedBeforeManifest = retryJournal.Observe("celikom", "0.24.89", new string('b', 64), "0.24.88.0", "failed", "MANIFEST_NETWORK_FAILED");
    Test(failedBeforeManifest.Attempts == 2 && failedBeforeManifest.Failures == 2 &&
        failedBeforeManifest.RetryAt > DateTimeOffset.UtcNow.AddSeconds(45),
        "W214 repeated failures before manifest receipt increase durable retry backoff");
    var reloadedDelivery = new UpdateDeliveryJournal("account-a|device-a", deliveryFolder);
    Test(reloadedDelivery.Snapshot().Single().Failures == 1 && reloadedDelivery.Snapshot().Single().RetryAt > DateTimeOffset.UtcNow,
        "W214 interrupted update and bounded retry persist across restart");
    delivery.Acknowledge("celikom", new string('a', 64), firstDelivery.Revision);
    Test(delivery.Snapshot().Single().Dirty, "W214 late acknowledgement cannot drop a new failure");
    var repeatDelivery = delivery.Observe("celikom", "0.24.88", new string('a', 64), "0.24.87.0", "downloading", newAttempt: true);
    var successDelivery = delivery.Observe("celikom", "0.24.88", new string('a', 64), "0.24.88.0", "success");
    Test(repeatDelivery.AttemptId != firstDelivery.AttemptId && successDelivery.Failures == 1 && successDelivery.Attempts == 2,
        "W214 recovery preserves failed-attempt evidence");
    delivery.Observe("celikom", "0.24.88", new string('a', 64), "0.24.87.0", "failed", "LATE_FAILURE");
    Test(delivery.Snapshot().Single().Stage == "success" &&
        new UpdateDeliveryJournal("account-b|device-a", deliveryFolder).Snapshot().Length == 0,
        "W214 success is terminal and account outboxes are isolated");
    Test(UpdateDeliveryJournal.Backoff(1) == TimeSpan.FromSeconds(30) &&
        UpdateDeliveryJournal.Backoff(30) == TimeSpan.FromMinutes(30), "W214 retry backoff is bounded");
    Test(YandexUpdatePresentation.VendorChangedNotice == "Яндекс Музыка обновилась. Состояние в\u00a0разделе «Обновление».",
        "W227 unchanged notice keeps the preposition with the following word");
    var updateNow = DateTimeOffset.UtcNow;
    var yandexUpdate = new YandexUpdateStatus(1, "5.130.0", "checking", updateNow,
        updateNow.AddMinutes(-2), updateNow.AddMinutes(5), "");
    var parsedUpdate = YandexUpdateStatus.Parse(JsonSerializer.SerializeToUtf8Bytes(yandexUpdate), updateNow);
    Test(parsedUpdate.State == "checking", "W213 real server progress parses");
    Test(YandexUpdatePresentation.Present("5.130.0.r22300000", false, false, false,
        yandexUpdate, false, updateNow).Summary == YandexUpdatePresentation.Preparing,
        "W214 remote vendor checks are preparation, never local downloads");
    Test(YandexUpdatePresentation.Present("5.130.0.r22300000", true, true, false,
        yandexUpdate with { State = "ready" }, false, updateNow) is { Stage: 0, Summary: YandexUpdatePresentation.Latest },
        "W214 latest exact vendor has no progress bar");
    Test(YandexUpdatePresentation.Present("5.129.0.r22300000", true, true, false,
        yandexUpdate with { State = "ready" }, false, updateNow).Summary != YandexUpdatePresentation.Latest,
        "W214 compatible older vendor is never called latest");
    Test(YandexUpdatePresentation.Present("5.130.0.r22300000", true, true, false,
        null, true, updateNow).Summary == YandexUpdatePresentation.Retry,
        "W214 offline informational state cannot claim latest");
    Test(YandexUpdatePresentation.Present("5.130.0.r22300000", false, false, false,
        yandexUpdate, false, updateNow.AddMinutes(16)).Summary == YandexUpdatePresentation.Retry,
        "W214 stale remote worker cannot promise completed update");
    Test(YandexUpdatePresentation.ShortVersion("5.130.1.r22391770") == "5.130.1" &&
        YandexUpdatePresentation.ShortVersion("https://invalid") == "",
        "W214 user version omits internal revision");
    foreach (var invalidUpdate in new[] {
        yandexUpdate with { State = "execute" },
        yandexUpdate with { VendorVersion = "https://invalid" },
        yandexUpdate with { UpdatedAt = updateNow.AddHours(1) },
        yandexUpdate with { ReasonCode = "<raw server error>" } })
    {
        var rejectedUpdate = false;
        try { YandexUpdateStatus.Parse(JsonSerializer.SerializeToUtf8Bytes(invalidUpdate), updateNow); }
        catch (InvalidDataException) { rejectedUpdate = true; }
        Test(rejectedUpdate, "W213 untrusted or future status is rejected");
    }
    Console.WriteLine("W15_NATIVE_CONTRACT_PASS " + checks);
}
finally
{
    if (Directory.Exists(folder)) Directory.Delete(folder, true);
}

static HttpResponseMessage JsonResponse(object value, int status = 200) =>
    new((HttpStatusCode)status) { Content = JsonContent.Create(value) };

sealed class FakeHandler(Func<HttpRequestMessage, HttpResponseMessage> reply) : HttpMessageHandler
{
    protected override Task<HttpResponseMessage> SendAsync(
        HttpRequestMessage request, CancellationToken cancellationToken) =>
        Task.FromResult(reply(request));
}

sealed class CaptureProgress<T> : IProgress<T>
{
    public List<T> Values { get; } = new();
    public void Report(T value) => Values.Add(value);
}

sealed class AsyncFakeHandler(
    Func<HttpRequestMessage, CancellationToken, Task<HttpResponseMessage>> reply) : HttpMessageHandler
{
    protected override Task<HttpResponseMessage> SendAsync(
        HttpRequestMessage request, CancellationToken cancellationToken) =>
        reply(request, cancellationToken);
}
