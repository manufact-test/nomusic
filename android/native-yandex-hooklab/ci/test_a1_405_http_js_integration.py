#!/usr/bin/env python3
"""A1-405 hermetic HTTP -> real Java Presence/CTA -> embedded WebPanel JS test.

No production requests, accounts, databases, uploads, APK builds or audio code.
The HTTP transport is a local fixture; Android customerGet is additionally checked
by the retained Android integration/source compile gates.
"""
import json
import os
import pathlib
import re
import subprocess
import tempfile
import threading
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlsplit

ROOT = pathlib.Path(__file__).resolve().parents[3]
JAVA_DIR = ROOT / "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
TEST_DIR = ROOT / "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness"
JS_TEST = ROOT / "android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs"

def must(condition, message):
    if not condition:
        raise AssertionError(message)

class Fixture(BaseHTTPRequestHandler):
    hits = []
    errors = []

    def log_message(self, _format, *_args):
        return

    def do_GET(self):
        try:
            self.serve_status()
        except Exception as exc:
            self.errors.append(str(exc))
            self.send_response(500)
            self.end_headers()

    def serve_status(self):
        parsed = urlsplit(self.path)
        must(self.headers.get("Authorization") == "Bearer fixture-only",
             "Local test transport missing auth boundary")
        q = parse_qs(parsed.query, keep_blank_values=True, strict_parsing=True)
        self.hits.append((parsed.path, q, parsed.query))
        if parsed.path == "/api/v1/tracks/version-status":
            must(q.get("service") == ["yandex"], "Wrong exact service")
            must(q.get("track_id") in (["19900"], ["19901"], ["19902"], ["32100"]),
                 "Unverified exact publisher ID")
            status = "approved" if q["track_id"] == ["19900"] else "none"
            result = {"status": "none" if q["track_id"] == ["19902"] else status,
                      "request_status": "pending" if q["track_id"] == ["19902"] else "none",
                      "state": "requested" if q["track_id"] == ["19902"] else status,
                      "can_suggest": status == "none" and q["track_id"] != ["19902"],
                      "can_upload": status == "none" and q["track_id"] != ["19902"]}
        else:
            must(parsed.path == "/api/v1/tracks/version-status-by-metadata",
                 "Unexpected API route")
            must(q.get("service") == ["yandex"], "Wrong metadata service")
            must(all(k in q for k in ("title", "artist", "album", "duration_ms")),
                 "Missing displayed metadata")
            title, artist, album = (q[k][0] for k in ("title", "artist", "album"))
            must(int(q["duration_ms"][0]) >= 1000, "Invalid zero-duration request")
            if title == "Slow_A":
                time.sleep(0.30)
            if title == "RateLimited":
                self.send_response(429)
                self.end_headers()
                return
            if title == "BadServer":
                self.send_response(503)
                self.end_headers()
                return
            if title == "NoSession":
                self.send_response(401)
                self.end_headers()
                return
            catalogue = {
                ("Свой трек", "Свой артист", "Альбом"): ("19100", "approved"),
                ("На модерации", "Артист", "Альбом"): ("19101", "pending"),
                ("Предложено", "Артист", ""): ("19102", "pending"),
                ("Обычная & O'Connor", "Сложный & Исполнитель", ""): ("19103", "none"),
                ("Unicode Ё & '", "O'Брайен", ""): ("19104", "none"),
                ("Café déjà", "Unicode", ""): ("19105", "approved"),
                ("Трек с NBSP", "Whitespace", ""): ("19106", "pending"),
                ("Café é", "Conflict", ""): ("19107", "approved"),
                ("Cafe\u0301 e\u0301", "Conflict", ""): ("9108", "none"),
                # Test-only mock of a pre-existing catalogue row; never proof of live DB.
                ("Хлоп-Хлоп", "GUF, Птаха", "Город дорог"): ("42498648", "approved"),
                # Floki's approved 48591944 stores album='', while Yandex
                # displays Баста+; the client may probe that exact legacy tuple.
                ("Всем берегам", "Баста, CENTR", ""): ("48591944", "approved"),
                ("Ансамбль", "А, Б, В", "Альбом"): ("19201", "approved"),
                # Production-confirmed SQL rows, represented as local HTTP fixtures.
                # These are tests of the general resolver, not runtime hardcoded IDs.
                ("Сверху видно всё", "GUF, Tandem Foundation", "Дома"):
                    ("27323568", "approved"),
                ("Кокаин  2025", "Не будите спящих", ""):
                    ("148475008", "approved"),
            }
            if title == "Два издания":
                result = {"status": "unknown", "reason": "ambiguous"}
            elif title == "Уже предложено":
                # Request history is independent of audio-version status and upload eligibility.
                result = {"status": "none", "request_status": "pending", "state": "requested",
                          "track_id": "19109", "match": "unique_catalogue_metadata"}
            elif (title, artist, album) not in catalogue:
                result = {"status": "unknown", "reason": "not_indexed"}
            else:
                publisher_id, status = catalogue[(title, artist, album)]
                result = {"status": status, "track_id": publisher_id,
                          "match": "unique_catalogue_metadata"}
        raw = json.dumps(result, ensure_ascii=False).encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(raw)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(raw)

def main():
    owner_source = (JAVA_DIR / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
    panel_source = (JAVA_DIR / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
    background_source=(JAVA_DIR / "NativeCelikomBackgroundPresence.java").read_text(
        encoding="utf-8")
    must("windowPresence=background.presence()" in panel_source
         and "NativeWindowSongPresence.resolveMetadata(" in background_source,
         "Production WebPanel must receive the application-scoped canonical resolver")
    must("control.customerGet(path,(data,error)->{" in background_source
         and "},trace);" in background_source,
         "Background presence must use the existing traced customerGet")
    allowlist = owner_source[owner_source.index("private static boolean customerGetAllowed"):
                             owner_source.index("private void customerReply(",owner_source.index(
                                 "private static boolean customerGetAllowed"))]
    route_start = allowlist.rindex('path.matches("tracks/version-status-by-metadata')
    route_end = allowlist.index(");", route_start)
    java_parts = re.findall(r'"([^"]*)"', allowlist[route_start:route_end])
    java_pattern = "".join(java_parts).replace("\\\\", "\\")

    Fixture.hits.clear()
    Fixture.errors.clear()
    server = ThreadingHTTPServer(("127.0.0.1", 0), Fixture)
    worker = threading.Thread(target=server.serve_forever, daemon=True)
    worker.start()
    try:
        with tempfile.TemporaryDirectory(prefix="celikom-a1-status-integration-") as tmp:
            out = pathlib.Path(tmp)
            subprocess.run(
                ["javac", "--release", "17", "-encoding", "UTF-8", "-d", str(out),
                 str(JAVA_DIR / "NativeYandexTrackLink.java"),
                 str(JAVA_DIR / "NativeWindowSongPresence.java"),
                 str(TEST_DIR / "NativeWindowStatusHttpFixtureRunner.java")],
                check=True, timeout=30, capture_output=True, text=True)
            result = subprocess.run(
                ["java", "-cp", str(out),
                 "pro.celikom.a1exitwitness.NativeWindowStatusHttpFixtureRunner",
                 f"http://127.0.0.1:{server.server_address[1]}"],
                check=False, timeout=30, capture_output=True, text=True)
            must(result.returncode == 0,
                 "Java HTTP integration failed:\n" + result.stderr + "\n" + result.stdout)
            rows = [json.loads(line) for line in result.stdout.splitlines() if line.strip()]
            must(len(rows) == 28, f"Expected 28 status payloads, received {len(rows)}")
            must(not Fixture.errors, "HTTP fixture contract error: " + repr(Fixture.errors))
            statuses = {row["versionStatus"] for row in rows}
            must(statuses == {"approved", "pending", "none", "unknown"},
                 "Missing real HTTP-derived presence statuses")
            must(any(row["versionStatus"] == "none" and row["canSuggest"] and row["canUpload"]
                     for row in rows), "Real NONE never unlocked both allowed CTAs")
            must(any(row["versionStatus"] == "none" and not row["canSuggest"]
                     for row in rows), "Signed grant conflict did not fail closed")
            must(any(row["versionStatus"] == "none" and row["canSuggest"]
                     and not row["canUpload"] for row in rows),
                 "Exact NONE with unknown duration must allow Suggest but not Upload")
            must(all(not row["canSuggest"] and not row["canUpload"]
                     for row in rows if row["versionStatus"] != "none"),
                 "Approved/pending/unknown incorrectly unlocked CTA")
            must(any(path.endswith("by-metadata") and q.get("artist") == ["GUF, Птаха"]
                     for path,q,_raw in Fixture.hits),
                 "Two-artist reordered metadata never reached the existing exact endpoint")
            must(any(path.endswith("by-metadata") and q.get("artist") == ["А, Б, В"]
                     for path,q,_raw in Fixture.hits),
                 "Three-artist reordered metadata never reached the existing exact endpoint")
            must(any(path.endswith("by-metadata") and
                         q.get("title") == ["Сверху видно всё"] and
                         q.get("artist") == ["GUF, Tandem Foundation"] and
                         q.get("album") == ["Дома"] and
                         q.get("duration_ms") == ["233090"]
                     for path,q,_raw in Fixture.hits),
                 "Owner feat suffix did not reach a verified exact catalogue tuple")
            must(any(path.endswith("by-metadata") and
                         q.get("title") == ["Кокаин  2025"] and
                         q.get("artist") == ["Не будите спящих"] and
                         q.get("album") == [""] and
                         q.get("duration_ms") == ["226920"]
                     for path,q,_raw in Fixture.hits),
                 "Owner remaster did not reach the verified legacy exact tuple")
            must(not any(path.endswith("/version-status") and
                         q.get("track_id") == ["42498648"] for path,q,_raw in Fixture.hits),
                 "Approved artist-order match improperly fell through to current-ID lookup")
            paths = [raw for _path,_q,raw in Fixture.hits]
            must(any("%26" in raw and "%27" in raw for raw in paths),
                 "Ampersand/apostrophe not URL encoded in real request")
            must(any("%D0%" in raw for raw in paths),
                 "Unicode metadata was not URL encoded")
            for path, _q, raw in Fixture.hits:
                if path.endswith("by-metadata"):
                    must(re.fullmatch(java_pattern, path.removeprefix("/api/v1/")+"?"+raw)
                         is not None, "Real HTTP path rejected by Android allowlist")
            datafile = out / "presence-http-payloads.json"
            datafile.write_text(json.dumps(rows,ensure_ascii=False),encoding="utf-8")
            env = dict(os.environ, A1_405_HTTP_JVM_PAYLOADS=str(datafile))
            js = subprocess.run(["node", str(JS_TEST)], env=env, check=False,
                                capture_output=True, text=True, timeout=30)
            must(js.returncode == 0,
                 "Actual embedded JS integration failed:\n" + js.stderr + "\n" + js.stdout)
            must("HTTP_INTEGRATION_RENDERER_PASS" in js.stdout,
                 "Actual embedded JS renderer did not consume HTTP-derived states")
            print("PASS A1-405: local HTTP/URL/allowlist/response -> real JVM Presence "
                  "and shared CTA -> real embedded WebPanel JS; 20 states, "
                  f"{len(Fixture.hits)} GETs, stale/owner fences")
            print(result.stderr.strip())
    finally:
        server.shutdown()
        server.server_close()
        worker.join(timeout=3)

if __name__ == "__main__":
    main()
