#!/bin/bash
# Read-only preflight request revision 2; result is posted as CELIKOM/music-batch status.
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]] || { echo CELIKOM_MUSIC_PREFLIGHT_ROOT_REQUIRED; exit 64; }

APP=/srv/celikom/app/staging-20261122
[[ -d "$APP" && ! -L "$APP" && "$(realpath "$APP")" == "$APP" ]]
[[ -f "$APP/bootstrap.php" && ! -L "$APP/bootstrap.php" ]]
[[ -f "$APP/config/app.php" && ! -L "$APP/config/app.php" ]]

runuser -u www-data -- php -r '
ini_set("display_errors", "0");
error_reporting(E_ALL);
require $argv[1] . "/bootstrap.php";
$cfg = require $argv[1] . "/config/app.php";
if (($cfg["environment"] ?? "") !== "production") { fwrite(STDERR, "unexpected_environment\n"); exit(20); }
if (($cfg["storage_driver"] ?? "") !== "local") { fwrite(STDERR, "unexpected_storage_driver\n"); exit(21); }
$pdo = Celikom\Database\Connection::open($cfg);
$db = (string) $pdo->query("SELECT DATABASE()")->fetchColumn();
if ($db !== "celikom_cutover_20261124") { fwrite(STDERR, "unexpected_live_database\n"); exit(22); }
$path = (string) ($cfg["storage_path"] ?? "");
$resolved = realpath($path);
if ($resolved === false || is_link($path) || !is_dir($resolved) ||
    !str_starts_with($resolved, "/srv/celikom/data/")) {
    fwrite(STDERR, "unexpected_private_storage_path\n"); exit(23);
}
$required = ["tracks","audio_assets","track_replacements","track_requests","bulk_moderation_tombstones"];
foreach ($required as $table) {
    $q = $pdo->prepare("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name=?");
    $q->execute([$table]);
    if ((int) $q->fetchColumn() !== 1) { fwrite(STDERR, "required_table_missing\n"); exit(24); }
}
$counts = [];
$queries = [
    "tracks_yandex" => "SELECT COUNT(*) FROM tracks WHERE service=\"yandex\"",
    "audio_assets" => "SELECT COUNT(*) FROM audio_assets",
    "replacements_total" => "SELECT COUNT(*) FROM track_replacements",
    "replacements_pending" => "SELECT COUNT(*) FROM track_replacements WHERE status=\"pending\"",
    "replacements_approved" => "SELECT COUNT(*) FROM track_replacements WHERE status=\"approved\"",
    "requests_yandex" => "SELECT COUNT(*) FROM track_requests WHERE service=\"yandex\"",
    "tombstones_yandex" => "SELECT COUNT(*) FROM bulk_moderation_tombstones WHERE service=\"yandex\""
];
foreach ($queries as $name => $sql) $counts[$name] = (int) $pdo->query($sql)->fetchColumn();
$free = disk_free_space($resolved);
if ($free === false || $free < 1000000000) { fwrite(STDERR, "private_storage_space_low\n"); exit(25); }
echo "CELIKOM_MUSIC_PREFLIGHT ", json_encode([
    "database" => $db,
    "storage_path" => $resolved,
    "storage_free_bytes" => $free,
    "counts" => $counts
], JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PHP_EOL;
' "$APP"

echo CELIKOM_MUSIC_READ_ONLY_PREFLIGHT_OK

# Read-only outbound-source reachability test for the owner-requested 50-song pilot.
python3 - <<'PY'
import hashlib, json
from urllib.request import Request, urlopen
base = "https://raw.githubusercontent.com/fcensor-data/FkCensorData/4d6de8b9906773210bbbc84eb12701a3750698ca/"
for name in ("README.md", "list_v2.json"):
    req = Request(base + name, headers={"User-Agent": "CELIKOM-private-music-import/1.0"})
    with urlopen(req, timeout=25) as response:
        data = response.read(8 * 1024 * 1024 + 1)
        if len(data) > 8 * 1024 * 1024:
            raise RuntimeError("source_metadata_too_large")
        print("SOURCE_METADATA_OK", name, len(data), hashlib.sha256(data).hexdigest())
j = json.loads(urlopen(Request(base + "list_v2.json", headers={"User-Agent":"CELIKOM-private-music-import/1.0"}), timeout=25).read())
storages = j["sources"][0]["tracksStorages"]
chosen = None
for storage in storages.values():
    for item in storage["trackIds"]:
        if isinstance(item, dict) and isinstance(item.get("durationMs"), int):
            chosen = (storage["urlTemplate"].replace("%%", str(item["id"])), item["id"])
            break
    if chosen:
        break
if not chosen:
    raise RuntimeError("no_duration_pinned_source_sample")
req = Request("https://" + chosen[0], headers={"User-Agent":"CELIKOM-private-music-import/1.0"}, method="HEAD")
with urlopen(req, timeout=25) as response:
    print("SOURCE_AUDIO_HEAD_OK", chosen[1], response.status, response.headers.get("Content-Length"), response.headers.get("Content-Type"))
PY
echo CELIKOM_MUSIC_SOURCE_NETWORK_READONLY_OK
