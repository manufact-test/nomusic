#!/bin/bash
set -Eeuo pipefail
umask 077
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
: "${CELIKOM_A1_GH_READ_TOKEN:?A1 protected approval token missing}"
[[ "$(id -u)" == 0 ]]
python3 - <<'PY'
import hashlib, json, os, re, shutil, stat, subprocess, tempfile
import urllib.error, urllib.parse, urllib.request, zipfile
from pathlib import Path

REPO = "manufact-test/nomusic"
BRANCH = "feature/android-main-update-center-20261220"
CODE = 24025631
SHA = "04e42e27ebda0363f17115c2736833db17ded426e45e85deba1f98ef0dc92c8e"
SIZE = 72540198
SOURCE_RUN = 50866597603
SOURCE_COMMIT = "95b623c24d4970a8c7c3681fda54872bbd7b6610"
VERIFY_RUN = 50868273252
VERIFY_COMMIT = "04ad1ab4d7cb120978b656d29780869668c62445"
BUILD_ARTIFACT = 17467830479
BUILD_ARTIFACT_NAME = "celikom-a1-497-24025631-update-center-owner-test-private"
VERIFY_ARTIFACT = 17465394711
VERIFY_ARTIFACT_NAME = "celikom-a1-497-24025631-exact-unpublished-ota-metadata"
APK_NAME = "CELIKOM-A1-497-24025631-UPDATE-CENTER-OWNER-CANDIDATE.apk"
CERT = "048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"
PKG = "pro.celikom.yandex.nativeclonelab"
TOKEN = os.environ.get("CELIKOM_A1_GH_READ_TOKEN", "")
MIRROR = "/home/celikom-mirror/github-mirror.git"
CONSUMER = Path("/usr/local/lib/celikom-android-a1/consumer.py")
SPOOL = Path("/srv/celikom/ci-runner/runner/celikom-a1-497-spool")
PRIVATE = Path("/srv/celikom-releases/private/android-a1")
PUBLIC = Path("/srv/celikom-releases/public/android-a1-stable")
BASELINE_SHA = "cfb34a7dbece92e046f07e763a4a623721f173342c6d9b2d397ae42e6d063d62"

def need(ok, reason):
    if not ok:
        raise RuntimeError("A1_500_PRIVATE_STAGE_" + reason)

def run(args, timeout=60):
    return subprocess.run(args, capture_output=True, text=True,
                          timeout=timeout, check=True)

need(os.geteuid() == 0, "ROOT_REQUIRED")
need(16 <= len(TOKEN) <= 2048 and all(33 <= ord(c) <= 126 for c in TOKEN),
     "GITHUB_READ_TOKEN_INVALID")
need(CONSUMER.is_file() and not CONSUMER.is_symlink() and
     CONSUMER.stat().st_uid == 0, "ROOT_CONSUMER_MISSING")
need(SPOOL.is_dir() and not SPOOL.is_symlink(), "ROOT_SPOOL_MISSING")
spool_st = SPOOL.lstat()
need(spool_st.st_uid != 0 and stat.S_IMODE(spool_st.st_mode) == 0o700,
     "ROOT_SPOOL_PERMISSIONS")
receipts_dir = SPOOL / "receipts"
need(receipts_dir.is_dir() and not receipts_dir.is_symlink() and
     receipts_dir.lstat().st_uid == 0 and
     stat.S_IMODE(receipts_dir.lstat().st_mode) == 0o755,
     "ROOT_RECEIPTS_PERMISSIONS")

def api_json(path):
    need(path.startswith("/repos/" + REPO + "/"), "API_PATH")
    req = urllib.request.Request("https://api.github.com" + path, headers={
        "Authorization": "Bearer " + TOKEN,
        "Accept": "application/vnd.github+json",
        "X-GitHub-Api-Version": "2022-11-28",
        "User-Agent": "CELIKOM-A1-499-Root-Private-Stage"
    })
    with urllib.request.urlopen(req, timeout=45) as response:
        need(response.status == 200, "GITHUB_API_STATUS")
        raw = response.read(2_000_001)
    need(len(raw) <= 2_000_000, "GITHUB_API_OVERSIZE")
    return json.loads(raw)

def verify_run(run_id, branch, sha, workflow_path):
    r = api_json(f"/repos/{REPO}/actions/runs/{run_id}")
    need(r.get("id") == run_id and r.get("status") == "completed" and
         r.get("conclusion") == "success" and
         r.get("head_repository", {}).get("full_name") == REPO and
         r.get("head_branch") == branch and r.get("head_sha") == sha and
         str(r.get("path", "")).split("@")[0] == workflow_path,
         "SOURCE_RUN_IDENTITY")

verify_run(SOURCE_RUN, BRANCH, SOURCE_COMMIT,
           ".github/workflows/android-a1-497-owner-private.yml")
verify_run(VERIFY_RUN, BRANCH, VERIFY_COMMIT,
           ".github/workflows/android-a1-497-owner-stage.yml")
jobs = api_json(f"/repos/{REPO}/actions/runs/{VERIFY_RUN}/jobs?per_page=100").get("jobs", [])
need(any(j.get("name") == "verify-candidate" and j.get("conclusion") == "success"
         for j in jobs), "INDEPENDENT_VERIFY_JOB")

def artifact_metadata(run_id, artifact_id, name, size):
    items = api_json(f"/repos/{REPO}/actions/runs/{run_id}/artifacts?per_page=100").get("artifacts", [])
    matches = [a for a in items if a.get("id") == artifact_id]
    need(len(matches) == 1, "ARTIFACT_NOT_UNIQUE")
    a = matches[0]
    need(a.get("name") == name and a.get("expired") is False and
         a.get("size_in_bytes") == size and
         a.get("workflow_run", {}).get("id") == run_id, "ARTIFACT_IDENTITY")
    return a

build_artifact = artifact_metadata(SOURCE_RUN, BUILD_ARTIFACT,
                                   BUILD_ARTIFACT_NAME, 52660340)
verify_artifact = artifact_metadata(VERIFY_RUN, VERIFY_ARTIFACT,
                                    VERIFY_ARTIFACT_NAME, 463)

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *unused):
        return None

no_redirect = urllib.request.build_opener(NoRedirect())

def download_artifact(artifact_id, expected_size, expected_digest, destination):
    url = f"https://api.github.com/repos/{REPO}/actions/artifacts/{artifact_id}/zip"
    request = urllib.request.Request(url, headers={
        "Authorization": "Bearer " + TOKEN,
        "Accept": "application/vnd.github+json",
        "User-Agent": "CELIKOM-A1-499-Artifact-Download"
    })
    try:
        response = no_redirect.open(request, timeout=60)
        status = response.status
        location = response.geturl()
        source = response
    except urllib.error.HTTPError as error:
        need(error.code in (301, 302, 303, 307, 308), "ARTIFACT_REDIRECT_STATUS")
        status = error.code
        location = error.headers.get("Location", "")
        source = None
    if status != 200:
        parsed = urllib.parse.urlparse(location)
        need(parsed.scheme == "https" and parsed.hostname is not None and
             parsed.hostname.endswith(".blob.core.windows.net"),
             "ARTIFACT_REDIRECT_HOST")
        source = urllib.request.urlopen(
            urllib.request.Request(location, headers={"Accept-Encoding": "identity"}),
            timeout=180)
    digest = hashlib.sha256()
    total = 0
    try:
        with destination.open("xb") as out:
            while True:
                block = source.read(1024 * 1024)
                if not block:
                    break
                total += len(block)
                need(total <= expected_size, "ARTIFACT_ZIP_OVERSIZE")
                digest.update(block)
                out.write(block)
            out.flush()
            os.fsync(out.fileno())
    finally:
        source.close()
    need(total == expected_size and digest.hexdigest() == expected_digest,
         "ARTIFACT_ZIP_DIGEST")

def read_zip_exact(path, expected_names):
    archive = zipfile.ZipFile(path, "r")
    try:
        infos = archive.infolist()
        names = [x.filename for x in infos]
        need(len(names) == len(set(names)) and set(names) == set(expected_names),
             "ARTIFACT_CONTENTS")
        for info in infos:
            mode = (info.external_attr >> 16) & 0o170000
            need(not info.is_dir() and mode != stat.S_IFLNK and
                 "/" not in info.filename and "\\" not in info.filename and
                 info.filename not in ("", ".", ".."), "ARTIFACT_ENTRY_TYPE")
        return archive
    except BaseException:
        archive.close()
        raise

def write_owned(path, payload, uid, gid):
    fd = os.open(path, os.O_WRONLY | os.O_CREAT | os.O_EXCL | os.O_NOFOLLOW, 0o600)
    with os.fdopen(fd, "wb") as stream:
        stream.write(payload)
        stream.flush()
        os.fsync(stream.fileno())
        os.fchown(stream.fileno(), uid, gid)
        os.fchmod(stream.fileno(), 0o600)

timer_active = subprocess.run(
    ["systemctl", "is-active", "--quiet", "celikom-android-a1-497.timer"]).returncode == 0
if timer_active:
    run(["systemctl", "stop", "celikom-android-a1-497.timer"])
try:
    need(subprocess.run(
        ["systemctl", "is-active", "--quiet", "celikom-android-a1-497.service"]).returncode != 0,
        "ROOT_IMPORTER_BUSY")

    # Sync and pin the accepted main marker. This operation is private-only.
    run(["systemctl", "start", "celikom-mirror-sync.service"], timeout=300)
    # Install the reviewed main-branch root importer that accepts the friendly 100.x manifest label.
    source_bytes = run(["/usr/bin/git", "-c", "safe.directory=" + MIRROR,
        "--git-dir=" + MIRROR, "show",
        "refs/heads/main:.github/scripts/floki-a1-497-release-root.py"]).stdout.encode()
    source_blob = subprocess.run(["/usr/bin/git", "hash-object", "--stdin"],
        input=source_bytes, capture_output=True, text=False, check=True).stdout.decode().strip()
    need(source_blob == "ce57d9fec770cf58ce6482ca0a4ccd7336eb77a8",
         "REVIEWED_ROOT_IMPORTER_BLOB")
    compile(source_bytes.decode("utf-8"), str(CONSUMER), "exec")
    current_blob = run(["/usr/bin/git", "hash-object", str(CONSUMER)]).stdout.strip()
    prior_blob = "dcd5420d5470c254f584adefdb50863847f83422"
    if current_blob == prior_blob:
        backup = CONSUMER.with_name("consumer.py.before-celikom-100x-version-support")
        if backup.exists():
            need(run(["/usr/bin/git", "hash-object", str(backup)]).stdout.strip()
                 == prior_blob, "ROOT_IMPORTER_BACKUP_CONFLICT")
        else:
            os.link(CONSUMER, backup)
        fd, temporary = tempfile.mkstemp(prefix=".a1-499-root-consumer-", dir=str(CONSUMER.parent))
        try:
            with os.fdopen(fd, "wb") as stream:
                stream.write(source_bytes)
                stream.flush()
                os.fsync(stream.fileno())
            os.chown(temporary, 0, 0)
            os.chmod(temporary, 0o644)
            os.replace(temporary, CONSUMER)
        finally:
            if os.path.lexists(temporary):
                os.unlink(temporary)
    else:
        need(current_blob == source_blob, "ROOT_IMPORTER_UNEXPECTED_BLOB")
    need(run(["/usr/bin/git", "hash-object", str(CONSUMER)]).stdout.strip()
         == source_blob, "ROOT_IMPORTER_INSTALL_FAILED")

    marker_raw = run(["/usr/bin/git", "-c", "safe.directory=" + MIRROR,
        "--git-dir=" + MIRROR, "show",
        "refs/heads/main:.github/release/android-a1-customer-stable.json"]).stdout
    marker = json.loads(marker_raw)
    expected_marker = {"schema": 1, "channel": "stable", "approved": {
        "version_code": CODE, "sha256": SHA,
        "source_run": SOURCE_RUN, "approval_run": 50869681616,
        "owner_accepted": True
    }}
    need(marker == expected_marker, "APPROVED_MAIN_MARKER_NOT_EXACT")

    accepted = json.loads((PUBLIC / "accepted.json").read_text())
    accepted_identity = (accepted.get("versionCode"), accepted.get("sha256"))
    need(accepted_identity in ((24025630, BASELINE_SHA), (CODE, SHA)) and
         accepted.get("https_verified") is True, "PUBLIC_RECEIPT_UNEXPECTED")

    feed_url = "https://celikom.com/updates/android/a1-stable.json"
    feed_request = urllib.request.Request(feed_url, headers={
        "User-Agent": "CELIKOM-A1-499-Baseline-Check"})
    with no_redirect.open(feed_request, timeout=45) as response:
        need(response.status == 200 and response.geturl() == feed_url,
             "BASELINE_FEED_HTTP")
        feed_raw = response.read(16385)
    need(len(feed_raw) <= 16384, "BASELINE_FEED_OVERSIZE")
    feed = json.loads(feed_raw)
    feed_identity = (feed.get("versionCode"), feed.get("apkSha256"))
    need(feed.get("channel") == "stable" and
         feed_identity in ((24025630, BASELINE_SHA), (CODE, SHA)),
         "PUBLIC_FEED_UNEXPECTED")

    with tempfile.TemporaryDirectory(prefix="a1-499-root-stage-", dir="/root") as td:
        temp = Path(td)
        build_zip = temp / "build.zip"
        verify_zip = temp / "verify.zip"
        download_artifact(BUILD_ARTIFACT, build_artifact["size_in_bytes"],
                          build_artifact["digest"].removeprefix("sha256:"), build_zip)
        download_artifact(VERIFY_ARTIFACT, verify_artifact["size_in_bytes"],
                          verify_artifact["digest"].removeprefix("sha256:"), verify_zip)

        build_names = [APK_NAME, "BUILD-PROVENANCE.json", "README-A1-405-RU.txt",
                       "SHA256SUMS.txt", "A1-497-EXACT-SCOPE-PROOF.json"]
        with read_zip_exact(build_zip, build_names) as archive:
            provenance_raw = archive.read("BUILD-PROVENANCE.json")
            sums_raw = archive.read("SHA256SUMS.txt")
            apk_temp = temp / APK_NAME
            apk_hash = hashlib.sha256()
            apk_size = 0
            with archive.open(APK_NAME) as source, apk_temp.open("xb") as target:
                while block := source.read(1024 * 1024):
                    apk_size += len(block)
                    need(apk_size <= SIZE, "APK_OVERSIZE")
                    apk_hash.update(block)
                    target.write(block)
                target.flush()
                os.fsync(target.fileno())
            need(apk_size == SIZE and apk_hash.hexdigest() == SHA,
                 "APK_BYTES_NOT_EXACT")
        provenance = json.loads(provenance_raw)
        need(provenance.get("schema") == 1 and
             provenance.get("distribution_only") is True and
             provenance.get("product_release") is False and
             provenance.get("source_repository") == REPO and
             provenance.get("source_branch") == BRANCH and
             provenance.get("source_commit") == SOURCE_COMMIT and
             provenance.get("workflow_run_id") == SOURCE_RUN and
             provenance.get("workflow_run_attempt") == 1 and
             provenance.get("apk") == APK_NAME and
             provenance.get("apk_sha256") == SHA and
             provenance.get("apk_size") == SIZE and
             provenance.get("source_version_code") == str(CODE) and
             provenance.get("version_code") == str(CODE) and
             provenance.get("owner_signer_verified") is True and
             provenance.get("owner_signer_sha256") == CERT and
             provenance.get("install_mode") == "UPDATE_EXISTING",
             "BUILD_PROVENANCE_NOT_EXACT")
        sum_lines = [line.split() for line in sums_raw.decode("utf-8").splitlines()]
        need(any(len(parts) >= 2 and parts[0] == SHA and
                 parts[-1].rsplit("/", 1)[-1] == APK_NAME for parts in sum_lines),
             "SHA256SUMS_NOT_EXACT")

        with read_zip_exact(verify_zip, ["a1-stable-UNPUBLISHED.json"]) as archive:
            manifest_raw = archive.read("a1-stable-UNPUBLISHED.json")
        manifest = json.loads(manifest_raw)
        expected_url = f"https://celikom.com/releases/android/a1/{CODE}-{SHA}.apk"
        need(manifest == {
            "apkSha256": SHA, "apkUrl": expected_url, "channel": "stable",
            "enabled": True, "minSdk": 28, "notesRu": "",
            "packageName": PKG, "schemaVersion": 1, "signerSha256": CERT,
            "sizeBytes": SIZE, "versionCode": CODE, "versionName": "100.3"
        }, "UNPUBLISHED_MANIFEST_NOT_EXACT")

        signer = run(["/usr/bin/apksigner", "verify", "--verbose", "--print-certs",
                      str(apk_temp)], timeout=120).stdout
        need(re.findall(r"(?m)^Signer #1 certificate SHA-256 digest: ([0-9a-f]{64})$",
                        signer) == [CERT] and
             re.search(r"(?m)^Verified using v[23] scheme .*: true$", signer),
             "APK_SIGNER_NOT_EXACT")
        badge = run(["/usr/bin/aapt", "dump", "badging", str(apk_temp)],
                    timeout=120).stdout
        need(re.search(r"(?m)^package: name='" + re.escape(PKG) +
                       r"' versionCode='" + str(CODE) + r"' ", badge) is not None,
             "APK_PACKAGE_VERSION_NOT_EXACT")

        folder = SPOOL / f"a1-{CODE}-{SHA}"
        payloads = {
            APK_NAME: apk_temp.read_bytes(),
            "manifest.json": manifest_raw,
            "BUILD-PROVENANCE.json": provenance_raw
        }
        if folder.exists() or folder.is_symlink():
            need(folder.is_dir() and not folder.is_symlink(), "EXISTING_SPOOL_NOT_DIRECTORY")
            st = folder.lstat()
            need(st.st_uid == spool_st.st_uid and stat.S_IMODE(st.st_mode) == 0o700,
                 "EXISTING_SPOOL_PERMISSIONS")
            for name, payload in payloads.items():
                target = folder / name
                fs = target.lstat()
                need(stat.S_ISREG(fs.st_mode) and fs.st_uid == spool_st.st_uid and
                     stat.S_IMODE(fs.st_mode) == 0o600 and
                     hashlib.sha256(target.read_bytes()).digest() ==
                     hashlib.sha256(payload).digest(), "EXISTING_SPOOL_CONFLICT")
        else:
            incoming = Path(tempfile.mkdtemp(prefix=".incoming-", dir=str(SPOOL)))
            try:
                for name, payload in payloads.items():
                    write_owned(incoming / name, payload, spool_st.st_uid, spool_st.st_gid)
                os.chown(incoming, spool_st.st_uid, spool_st.st_gid)
                os.chmod(incoming, 0o700)
                os.rename(incoming, folder)
            finally:
                if incoming.exists():
                    shutil.rmtree(incoming)

    # Root independently imports the exact data and verifies the private HTTPS route.
    consumer = subprocess.run(["/usr/bin/python3", str(CONSUMER)],
                              capture_output=True, text=True, timeout=780,
                              env=os.environ.copy())
    if consumer.stdout.strip():
        print(consumer.stdout.strip())
    if consumer.returncode != 0:
        detail = consumer.stderr.strip()
        detail = re.sub(r"https://celikom\\.com/downloads/android/a1-owner/\\S+",
                        "[OWNER_URL_REDACTED]", detail)
        detail = re.sub(r"(?i)authorization[^\\s,]*", "[AUTH_REDACTED]", detail)
        detail = re.sub(r"[0-9a-fA-F]{64}", "[SHA_REDACTED]", detail)
        print("A1_500_ROOT_CONSUMER_ERROR", detail[-2400:])
        raise RuntimeError("A1_500_ROOT_CONSUMER_FAILED")

    receipt_path = SPOOL / "receipts" / f"a1-{CODE}-{SHA}.json"
    receipt = json.loads(receipt_path.read_text())
    need(receipt.get("schema") == 1 and receipt.get("channel") == "owner-only" and
         receipt.get("https_verified") is True and receipt.get("version_code") == CODE and
         receipt.get("sha256") == SHA and receipt.get("size") == SIZE and
         receipt.get("source_run") == SOURCE_RUN and
         receipt.get("source_commit") == SOURCE_COMMIT, "ROOT_PRIVATE_RECEIPT_NOT_EXACT")

    private_manifest = json.loads((PRIVATE / f"manifest-{CODE}-{SHA}.json").read_text())
    private_source = json.loads((PRIVATE / f"source-{CODE}-{SHA}.json").read_text())
    private_apk = PRIVATE / "versions" / f"{CODE}-{SHA}.apk"
    need(private_manifest == manifest and
         private_source.get("source_run") == SOURCE_RUN and
         private_source.get("source_commit") == SOURCE_COMMIT and
         private_source.get("sha256") == SHA and
         private_apk.is_file() and private_apk.stat().st_size == SIZE and
         hashlib.sha256(private_apk.read_bytes()).hexdigest() == SHA,
         "ROOT_PRIVATE_COPY_NOT_EXACT")

    accepted_after = json.loads((PUBLIC / "accepted.json").read_text())
    need(accepted_after.get("versionCode") == CODE and
         accepted_after.get("sha256") == SHA and
         accepted_after.get("versionName") == "100.3" and
         accepted_after.get("sourceRun") == SOURCE_RUN and
         accepted_after.get("https_verified") is True, "STABLE_100_3_RECEIPT_NOT_ACCEPTED")
    with no_redirect.open(feed_request, timeout=45) as response:
        need(response.status == 200 and response.geturl() == feed_url,
             "STABLE_FEED_AFTER_PROMOTION_HTTP")
        feed_after = json.loads(response.read(16385))
    need(feed_after.get("channel") == "stable" and
         feed_after.get("versionCode") == CODE and
         feed_after.get("apkSha256") == SHA, "STABLE_FEED_NOT_100_3")

    def sha256_file(path):
        digest = hashlib.sha256()
        with path.open("rb") as stream:
            while block := stream.read(1024 * 1024):
                digest.update(block)
        return digest.hexdigest()

    public_version = PUBLIC / "versions" / f"{CODE}-{SHA}.apk"
    public_generic = PUBLIC / "CELIKOM-Android-stable.apk"
    for public_apk in (public_version, public_generic):
        need(public_apk.is_file() and public_apk.stat().st_size == SIZE and
             sha256_file(public_apk) == SHA, "PUBLIC_APK_BYTES_NOT_EXACT")
    print("A1_500_STABLE_PROMOTION_100_3_PASS")
finally:
    if timer_active:
        run(["systemctl", "start", "celikom-android-a1-497.timer"])
PY
