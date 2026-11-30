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

# Read-only test of raw GitHub access without DNS (GitHub raw IPv4 anycast addresses).
command -v curl >/dev/null
ok=0
for ip in 185.199.108.133 185.199.109.133 185.199.110.133 185.199.111.133; do
  if curl --silent --show-error --fail --head --connect-timeout 5 --max-time 12 \
    --resolve "raw.githubusercontent.com:443:$ip" \
    "https://raw.githubusercontent.com/fcensor-data/FkCensorData_17/27b99b93dc26bdd2907ebd9e1f927f53a6db2535/tracks/90199336" >/dev/null; then
    echo "CELIKOM_MUSIC_RAW_GITHUB_DIRECT_IP_OK=$ip"
    runuser -u www-data -- curl --silent --show-error --fail --head --connect-timeout 5 --max-time 12 \
      --resolve "raw.githubusercontent.com:443:$ip" \
      "https://raw.githubusercontent.com/fcensor-data/FkCensorData_17/27b99b93dc26bdd2907ebd9e1f927f53a6db2535/tracks/90199336" | grep -Ei "^(HTTP/|Content-Length:|Content-Type:)" || true
    echo CELIKOM_MUSIC_AUDIO_SOURCE_HEAD_OK
    ok=1
    break
  fi
done
if [[ "$ok" != 1 ]]; then
  echo CELIKOM_MUSIC_RAW_GITHUB_DIRECT_IP_FAILED
  exit 26
fi
echo CELIKOM_MUSIC_SOURCE_NETWORK_READONLY_OK
