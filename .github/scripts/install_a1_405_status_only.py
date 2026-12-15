#!/usr/bin/env python3
"""Add only the A1-405 authenticated song-status route and resolver via immutable release."""
from pathlib import Path
from urllib.error import HTTPError
from urllib.request import urlopen
import os
import shutil
import subprocess
import sys

def stop(reason):
    raise SystemExit("A1_405_STATUS_ONLY_DEPLOY_ABORT: " + reason)

if len(sys.argv) != 4:
    stop("usage: install_a1_405_status_only.py ACTIVE_SRC STAGING RUN_ID")

live_src = Path(sys.argv[1]).resolve()
staging = Path(sys.argv[2]).resolve()
run_id = sys.argv[3]
if not run_id.isdecimal():
    stop("invalid run id")
domain = Path.home() / "domains" / "darkred-camel-588676.hostingersite.com"
root = domain / "celikom"
current = root / "current"
releases = root / "releases"
if not current.is_symlink() or not releases.is_dir():
    stop("immutable CELIKOM release layout missing")
before = current.resolve()
if not before.is_relative_to(releases.resolve()) or live_src != before / "src":
    stop("live release pointer changed or is not inside releases")

active_app = live_src / "Application.php"
active_service = live_src / "Application" / "TrackUploadStatusService.php"
incoming_app = staging / "Application.php"
incoming_service = staging / "TrackUploadStatusService.php"
for path in (active_app, active_service, incoming_app, incoming_service):
    if not path.is_file() or path.is_symlink():
        stop("required regular PHP source missing")

app_text = active_app.read_text(encoding="utf-8")
service_text = active_service.read_text(encoding="utf-8")
new_app = incoming_app.read_text(encoding="utf-8")
new_service = incoming_service.read_text(encoding="utf-8")
route_start = "        if ($method === 'GET' && $path === '/api/v1/tracks/version-status-by-metadata') {"
route_end = "        if ($method === 'GET' && $path === '/api/v1/tracks/upload-status') {"
service_start = "    /**\n     * Read-only status-side lookup for the song ALREADY displayed by Android."
service_end = "    public function state(string $service, string $trackId): array"

if not all(token in app_text for token in ("class Application", "/api/v1/resolve",
        "TrackUploadStatusService", "/api/v1/tracks/version-status")):
    stop("unrecognized active API app")
if not all(token in service_text for token in ("class TrackUploadStatusService",
        "public function get(", "public function state(")):
    stop("unrecognized active status service")
if route_start in app_text or "function resolveMetadata" in service_text:
    stop("already deployed: refusing second patch")
for source, start, end in (
    (new_app, route_start, route_end),
    (new_service, service_start, service_end),
):
    if source.count(start) != 1 or source.count(end) != 1 or source.index(start) >= source.index(end):
        stop("candidate route/method changed")
if app_text.count(route_end) != 1 or service_text.count(service_end) != 1:
    stop("live insert anchors changed")

route = route_start + new_app.split(route_start, 1)[1].split(route_end, 1)[0]
method = service_start + new_service.split(service_start, 1)[1].split(service_end, 1)[0]
if "resolveMetadata" not in route or "resolveMetadata" not in method or "track_id" not in method:
    stop("candidate is not a status-only resolver")

after_app = app_text.replace(route_end, route + route_end)
after_service = service_text.replace(service_end, method + service_end)
out = releases / (before.name + "-a1405status-" + run_id)
if out.exists():
    stop("target immutable release already exists")

shutil.copytree(before, out, symlinks=True)
switched = False
try:
    target_app = out / "src" / "Application.php"
    target_service = out / "src" / "Application" / "TrackUploadStatusService.php"
    target_app.write_text(after_app, encoding="utf-8")
    target_service.write_text(after_service, encoding="utf-8")
    for f in (target_app, target_service):
        subprocess.run(["php", "-l", str(f)], check=True,
                       stdout=subprocess.DEVNULL, stderr=subprocess.PIPE)

    if current.resolve() != before:
        stop("concurrent production release")
    backup = Path.home() / "celikom-private-backups" / ("a1-405-status-" + run_id)
    backup.mkdir(mode=0o700, parents=True, exist_ok=False)
    (backup / "previous-release").write_text(str(before) + "\n", encoding="utf-8")
    (backup / "new-release").write_text(str(out) + "\n", encoding="utf-8")

    staged_pointer = root / (".a1-405-status-current-" + run_id)
    staged_pointer.symlink_to(out)
    os.replace(staged_pointer, current)
    switched = True

    # Auth gate is checked before metadata validation: no session must yield 401.
    url = ("https://darkred-camel-588676.hostingersite.com"
           "/api/v1/tracks/version-status-by-metadata"
           "?service=yandex&title=Test&artist=Test&album=Test&duration_ms=180000")
    try:
        with urlopen(url, timeout=16) as response:
            status = response.status
    except HTTPError as error:
        status = error.code
    if status != 401:
        stop("live endpoint did not enforce 401 auth gate (got %s)" % status)
    if current.resolve() != out:
        stop("concurrent release after verification")
    print("A1_405_STATUS_DEPLOY_PASS: isolated route/service only; auth 401; prior release preserved")
except BaseException:
    if switched and current.is_symlink() and current.resolve() == out:
        rollback = root / (".a1-405-status-rollback-" + run_id)
        rollback.symlink_to(before)
        os.replace(rollback, current)
        print("A1_405_STATUS_DEPLOY_ROLLBACK: previous release restored", file=sys.stderr)
    elif not switched and current.is_symlink() and current.resolve() == before:
        shutil.rmtree(out, ignore_errors=True)
    raise
