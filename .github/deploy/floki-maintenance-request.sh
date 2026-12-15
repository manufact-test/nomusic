#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]] || exit 64
python3 - <<'PY'
"""Owner-authorized A1-405 Floki status-only deployment. No audio, DB or Passport changes."""
from pathlib import Path
import hashlib
import os
import shutil
import stat
import subprocess
import tempfile
from urllib.request import urlopen
from urllib.error import HTTPError

app = Path("/srv/celikom/app/staging-20261122/src/Application.php")
service = Path("/srv/celikom/app/staging-20261122/src/Application/TrackUploadStatusService.php")
expected = {
    app: "3002bb0cbccad05b53ebc79a15bbd2f861b92172",
    service: "27b2c9172713c212c7f0f2660c8ab5b98593115d",
}
for p in (app, service):
    if p.is_symlink() or not p.is_file() or p.stat().st_nlink != 1:
        raise SystemExit("A1_STATUS_UNEXPECTED_LIVE_FILE")
    sha = subprocess.check_output(["git", "hash-object", str(p)], text=True).strip()
    if sha != expected[p]:
        raise SystemExit("A1_STATUS_LIVE_SOURCE_CHANGED_ABORT_NO_WRITE")
    for parent in (p.parent, p.parent.parent):
        if parent.is_symlink():
            raise SystemExit("A1_STATUS_UNEXPECTED_LIVE_PARENT")

route = r"""        if ($method === 'GET' && $path === '/api/v1/tracks/version-status-by-metadata') {
            // Status-only lookup; no playback, grant, upload or session mutations.
            if (!($this->config['auth_enabled'] ?? false)) return Response::json(404, ['error' => 'not_found']);
            $pdo = $this->database();
            if ((new BearerAuthenticator($pdo))->session($headers) === null) {
                return Response::json(401, ['error' => 'invalid_session']);
            }
            foreach (['service', 'title', 'artist', 'album', 'duration_ms'] as $name) {
                if (!is_string($query[$name] ?? null)) {
                    return Response::json(400, ['error' => 'invalid_metadata']);
                }
            }
            if (!preg_match('/^[1-9]\d{0,7}$/D', $query['duration_ms'])) {
                return Response::json(400, ['error' => 'invalid_metadata']);
            }
            try {
                $data = (new TrackUploadStatusService($pdo))
                    ->resolveMetadata($query['service'], $query['title'], $query['artist'],
                        $query['album'], (int) $query['duration_ms']);
                $response = Response::json(200, $data);
                $response->headers['Cache-Control'] = 'no-store';
                return $response;
            } catch (\InvalidArgumentException) {
                return Response::json(400, ['error' => 'invalid_metadata']);
            }
        }
"""
method = r"""    /**
     * Match only the song metadata already displayed by Android.
     * One exact catalogue row: return publisher ID/status; unknown otherwise.
     * No playback, source detection, media reads or catalogue writes.
     */
    public function resolveMetadata(string $service, string $title, string $artist,
        string $album, int $durationMs): array
    {
        if ($service !== 'yandex' || $durationMs < 1000 || $durationMs > 86400000) {
            throw new \InvalidArgumentException('invalid_metadata');
        }
        foreach ([$title, $artist, $album] as $value) {
            if (strlen($value) > 240 || !preg_match('//u', $value)
                || preg_match('/[\x00-\x1F\x7F]/', $value)) {
                throw new \InvalidArgumentException('invalid_metadata');
            }
        }
        $title = trim($title);
        $artist = trim($artist);
        $album = trim($album);
        if ($title === '' || $artist === '') {
            throw new \InvalidArgumentException('invalid_metadata');
        }
        $stmt = $this->pdo->prepare("SELECT t.service_track_id
            FROM tracks t
            WHERE t.service = ? AND HEX(t.title) = HEX(?)
              AND HEX(t.artist) = HEX(?) AND HEX(t.album) = HEX(?)
              AND ABS(CAST(t.duration_ms AS SIGNED) - ?) <= 1500
            LIMIT 2");
        $stmt->execute([$service, $title, $artist, $album, $durationMs]);
        $ids = $stmt->fetchAll(\PDO::FETCH_COLUMN);
        if (count($ids) !== 1) {
            return ['status' => 'unknown', 'reason' => count($ids) ? 'ambiguous' : 'not_indexed'];
        }
        $id = (string) $ids[0];
        if (!preg_match('/^[1-9]\d{0,23}$/D', $id)) {
            return ['status' => 'unknown', 'reason' => 'invalid_catalogue_id'];
        }
        $state = $this->state($service, $id);
        $status = $state['status'];
        // Existing Floki catalogue tracks pending suggestions separately.
        if ($status === 'none' && ($state['request_status'] ?? 'none') === 'pending') {
            $status = 'pending';
        }
        return ['status' => $status, 'track_id' => $id,
            'match' => 'unique_catalogue_metadata'];
    }

"""
app_anchor = "        if ($method === 'GET' && $path === '/api/v1/tracks/upload-status') {"
method_anchor = "    public function state(string $service, string $trackId): array"
a = app.read_text(encoding="utf-8")
b = service.read_text(encoding="utf-8")
if a.count(app_anchor)!=1 or b.count(method_anchor)!=1:
    raise SystemExit("A1_STATUS_INSERT_ANCHOR_CHANGED")
if "/api/v1/tracks/version-status-by-metadata" in a or "resolveMetadata(" in b:
    raise SystemExit("A1_STATUS_ALREADY_DEPLOYED_ABORT")
new_content = {
    app: a.replace(app_anchor, route + app_anchor),
    service: b.replace(method_anchor, method + method_anchor),
}
# All byte changes are exactly one inserted status route and one inserted status method.
for p, old in ((app, a), (service, b)):
    candidate = new_content[p]
    if p == app:
        assert candidate.replace(route, "", 1) == old
    else:
        assert candidate.replace(method, "", 1) == old

backup = Path(tempfile.mkdtemp(prefix="a1-405-status-only-", dir="/root"))
for p in (app, service):
    shutil.copy2(p, backup / p.name)
(backup/"previous-git-blobs.txt").write_text(
    "\n".join(f"{p.name} {expected[p]}" for p in (app,service)) + "\n")
print("A1_STATUS_BACKUP_PRESERVED")

def staged_file(p: Path, text: str) -> Path:
    fd, filename = tempfile.mkstemp(prefix=".a1405-status-", suffix=".php", dir=str(p.parent))
    st = p.stat()
    with os.fdopen(fd, "w", encoding="utf-8") as f:
        f.write(text)
        f.flush()
        os.fsync(f.fileno())
        os.fchmod(f.fileno(), stat.S_IMODE(st.st_mode))
        os.fchown(f.fileno(), st.st_uid, st.st_gid)
    staged = Path(filename)
    subprocess.run(["php", "-l", str(staged)], check=True,
                   stdout=subprocess.DEVNULL, stderr=subprocess.PIPE)
    return staged

prepared = {}
installed = []
try:
    for p in (service, app):
        prepared[p] = staged_file(p, new_content[p])
    for p in (service, app):  # Install method BEFORE the new endpoint becomes visible.
        if subprocess.check_output(["git","hash-object",str(p)], text=True).strip()!=expected[p]:
            raise RuntimeError("A1_STATUS_CONCURRENT_CHANGE_ABORT")
        os.replace(prepared[p],p)
        installed.append(p)
    for p in (service, app):
        subprocess.run(["php", "-l", str(p)], check=True,
                       stdout=subprocess.DEVNULL, stderr=subprocess.PIPE)

    def http_status(url: str) -> int:
        try:
            with urlopen(url, timeout=14) as response:
                return response.status
        except HTTPError as e:
            return e.code
    origin="https://api.celikom.com"
    metadata=origin+("/api/v1/tracks/version-status-by-metadata"
             "?service=yandex&title=Test&artist=Test&album=Test&duration_ms=180000")
    statuses = (
        http_status(origin+"/api/v1/health"),
        http_status(origin+"/api/v1/tracks/version-status?service=yandex&track_id=1"),
        http_status(origin+"/api/v1/resolve?service=yandex&track_id=1"),
        http_status(metadata),
    )
    if statuses != (200, 401, 401, 401):
        raise RuntimeError("A1_STATUS_LIVE_HTTP_GATES_FAILED_"+str(statuses))
    print("A1_STATUS_FLOKI_LIVE_HTTP_200_401_401_401_PASS")
    print("A1_STATUS_ONLY_DEPLOY_SUCCEEDED_NO_AUDIO_OR_DATABASE_CHANGE")
except BaseException:
    for p in reversed(installed):
        st = p.stat()
        fd, fn = tempfile.mkstemp(prefix=".a1405-rollback-", suffix=".php", dir=str(p.parent))
        with os.fdopen(fd, "wb") as target, (backup/p.name).open("rb") as source:
            shutil.copyfileobj(source, target)
            target.flush(); os.fsync(target.fileno())
            os.fchmod(target.fileno(), stat.S_IMODE(st.st_mode))
            os.fchown(target.fileno(),st.st_uid,st.st_gid)
        os.replace(fn,p)
    print("A1_STATUS_DEPLOY_ROLLBACK_RESTORED_PREVIOUS_PHP")
    raise
finally:
    for p in prepared.values():
        if p.exists(): p.unlink()
PY
