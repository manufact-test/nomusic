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

# Exact owner-requested 50-song pilot: live dedupe -> strict MP3 validation -> atomic pending import -> independent audit.
stage=$(mktemp -d /srv/celikom/data/.celikom-music-50.XXXXXXXX)
trap 'rm -rf -- "$stage"' EXIT
chown www-data:www-data "$stage"
chmod 700 "$stage"
cat > "$stage/candidates.json" <<'CELIKOM_CANDIDATES'
{"schema":1,"source_repository":"fcensor-data/FkCensorData","source_commit":"4d6de8b9906773210bbbc84eb12701a3750698ca","target_pending":50,"candidates":[{"id":"90199336","title":"TGG","artist":"Santiz","date":"2026-11-30T17:29:53Z","track_commit":"4d6de8b9906773210bbbc84eb12701a3750698ca","duration_ms":209929,"blob":"d39af522b7f4c6c58e2f5b1638451b64bdd7743e","size":8399978,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"134309000","title":"Радио Нева","artist":"2hug","date":"2026-11-30T17:26:57Z","track_commit":"c19e9ec484bbe073f24330736040f675b6abf50b","duration_ms":109662,"blob":"5d008ed94cc6bef806abf54e5e99a44964135246","size":4442959,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"49344615","title":"Вечера на хуторе близ Дыбенко (feat. Тони Раут)","artist":"Гарри Топор, Тони Раут","date":"2026-11-30T17:23:26Z","track_commit":"a30f7ecf5c2687ac6d0ab2c2f3d4b3d1310823e5","duration_ms":198831,"blob":"a9186f197d14bb50b81b9000f779a5b685893250","size":8040464,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"118504991","title":"DestroyLife (Remix)","artist":"i61, Basic Boy, Unit Boy","date":"2026-11-30T17:12:51Z","track_commit":"237216a3e1e24c408f1c42c5bb360a24b805d13c","duration_ms":140487,"blob":"9d6cc4bee72862d6798f2c983813d3c4fd95732f","size":5694330,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"140797932","title":"ScaleVVizard","artist":"CODE80","date":"2026-11-30T17:10:33Z","track_commit":"119e6e71a29658aa072bc148848409fc2c962461","duration_ms":136046,"blob":"e98ce25c9b25179cbad554859245fdda260e3274","size":5441828,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"141073130","title":"В ТАНЦПОЛЕ","artist":"LUFNAEL, RVMZES","date":"2026-11-30T17:09:42Z","track_commit":"919c224c56656c54ecb63d8f104b4796ac9da6cd","duration_ms":137430,"blob":"d23ed24e907a49e1c8a69a4a9f2ca7ad5acfcee1","size":5497208,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"118504992","title":"TRANQ (Any Act Remix)","artist":"i61, SYBYR","date":"2026-11-30T17:09:20Z","track_commit":"8bac3230742b2107fb40d38dfe673d6c06fca95f","duration_ms":217704,"blob":"b22fb14179f0fe397d7033b5473a2a12b59c9109","size":8783000,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"146409456","title":"Planta Rosa","artist":"HUNGRY PUNK","date":"2026-11-30T17:08:53Z","track_commit":"0d544eb161c7f7e8d7e06af15c350ebbc1fbd6cf","duration_ms":136803,"blob":"778e21c282e7163254b037c0ca991e23705d2767","size":5472130,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"118504989","title":"TRIP (Prod.by i61, Evian Voag)","artist":"i61","date":"2026-11-30T17:07:10Z","track_commit":"75370ce723c333afd13608f68f53fab580d64fc7","duration_ms":126041,"blob":"3ec1d287f2fc28f39775f7450f61b697f7b38357","size":5116447,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"105530632","title":"МИСТЕР ДЖОУЛЬ","artist":"D46L.O","date":"2026-11-30T17:04:47Z","track_commit":"80ba6e28cfd9766551c0d28333bcd500130dffc1","duration_ms":91533,"blob":"a4a9b328332e5359bd6b5322086ad4caa065c05f","size":3661322,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"156128394","title":"Bolide","artist":"WormGanger, CODE10, MANEMXNEYLXRD, ICYBANDO","date":"2026-11-30T17:03:42Z","track_commit":"fbf487b1c2a50b1f0d7a3f5e4c28ae2480d00e37","duration_ms":206028,"blob":"f4021f013d019386501b8a0d5f4ba8b95eef22db","size":8241110,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"71254429","title":"Young Shabba 97","artist":"LOVV66","date":"2026-11-30T17:02:42Z","track_commit":"e38a62daf87e532f643b622ad7dd290176102762","duration_ms":147644,"blob":"d0500cc80d4d37df346509dd0c9cb4a92f8a1a60","size":3593146,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"148114680","title":"Рома","artist":"Sero4ka","date":"2026-11-30T17:02:11Z","track_commit":"9130ef02b7564923810cb8b73a4e12e149433207","duration_ms":139102,"blob":"a617a4ca0b0b27dc7346d69541ca63eafd66095d","size":5564081,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"66385375","title":"I CAN KICK IT","artist":"GONE.Fludd, bbno$","date":"2026-11-30T17:00:34Z","track_commit":"f03849eab7b09fb8c7b94a4af64933668484d3f6","duration_ms":179174,"blob":"ff052e2b81cd571c276f0f66a7683596a6f3398e","size":7238772,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"40498605","title":"В ЧЕМ ДЕЛО, ДОК","artist":"GONE.Fludd","date":"2026-11-30T17:00:06Z","track_commit":"f21c35c1bbb11d628e2ae856ff578ef9d36be5a5","duration_ms":89234,"blob":"75f2f9147ea4bf6c1e04547b59f2823e3c407518","size":2218951,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"48591477","title":"Другая волна","artist":"Баста, GUF","date":"2026-11-30T16:59:47Z","track_commit":"03f36d43255c6cb2daa1f956ad7eef09c21678d2","duration_ms":303076,"blob":"f68ae862c29cbb21c94fc09980177114c127319e","size":12127130,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"125535656","title":"Повезло","artist":"MAYOT, OG Buda","date":"2026-11-30T16:59:25Z","track_commit":"17ee723d98111bffa403f7b96d7b53bdeca8366e","duration_ms":127896,"blob":"0adbbc21873e6af56ab37e03d92871fae4aa1485","size":5202011,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"131898072","title":"Пинту в Ванну","artist":"OG Buda, 163ONMYNECK","date":"2026-11-30T16:58:59Z","track_commit":"0746068870fb2bdfe2548ff77545899b94054538","duration_ms":157623,"blob":"b905302f0507415ac20e693b0ad9b67b1b75ff43","size":6522669,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"134997173","title":"Прямой Эфир","artist":"OG Buda","date":"2026-11-30T16:58:40Z","track_commit":"d0b2e2eb443fa8513432642cdac5b1bc4e975112","duration_ms":208144,"blob":"d6222d48ab59da6ae975a298a15c63ea0caa7a6d","size":8407954,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"134997175","title":"6","artist":"OG Buda, Слава КПСС","date":"2026-11-30T16:57:45Z","track_commit":"114add58eabb07316337bdec7517e2e3fb0004e4","duration_ms":213211,"blob":"7c9c38f4b4a8c85824770cf08ebb5bc1e8e81d7b","size":8610688,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"148716996","title":"Сердце для ш","artist":"Платина","date":"2026-11-30T16:56:47Z","track_commit":"bbfb2e50c30a3799dfca5dbca365985216b00167","duration_ms":151615,"blob":"4c2ca07712de50aea4b21fbd1445710eec438549","size":6064587,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"136032950","title":"Крабовое Оружие","artist":"GONE.Fludd, Гриб Крабоид","date":"2026-11-30T16:55:37Z","track_commit":"943b385c340bdb4249685fdacfa6fa669a3516a2","duration_ms":139180,"blob":"621bb1b61910e1ef58e0f9e6a51252cead595ca0","size":5668408,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"45439390","title":"Hustle Tales (feat. FEDUK)","artist":"Big Baby Tape, FEDUK","date":"2026-11-30T16:53:56Z","track_commit":"d7da5f869b164baab069380eafb87215bd3a2d7d","duration_ms":190152,"blob":"ad8830f44d8d1b82cca00eb9f6f23d7f60694fb5","size":4569639,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"45439394","title":"Trap Medals (feat. Tape LaFlare & Alizade)","artist":"Big Baby Tape, ALIZADE, Tape LaFlare","date":"2026-11-30T16:53:36Z","track_commit":"09051fec38176e5e65eaba25f765bf2d296987a0","duration_ms":190745,"blob":"d586146ec432a54a6f834e3bb45d060bdc5e0f4e","size":4583429,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"45439395","title":"Go Go Tape","artist":"Big Baby Tape","date":"2026-11-30T16:53:18Z","track_commit":"dab1c4a07978f783ba5c1bcc847998f08067ec0a","duration_ms":226978,"blob":"bdcefca0a785ebad30b6b4982a1317843ac2902f","size":9079118,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"118504983","title":"TRANQ (Prod. by Evian Voag)","artist":"i61, SYBYR","date":"2026-11-30T16:52:58Z","track_commit":"cee2fbfe3cf2b6572988698e5ab9b7bd2677383b","duration_ms":143203,"blob":"30799e5ca03965c7986e7b5015f7a636675a7e1b","size":5802961,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"52765484","title":"Weight (Prod. DJ Tape)","artist":"Big Baby Tape","date":"2026-11-30T16:52:16Z","track_commit":"ab2e2cb0739e61ccab6c58cbf4a509ea127a1034","duration_ms":146617,"blob":"dd279c00aec3847a05233bb4f20f474373ec8f9e","size":3575250,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"52765486","title":"Balaclava (Prod. DJ Tape & Serge Laconic)","artist":"Big Baby Tape","date":"2026-11-30T16:51:26Z","track_commit":"005eedfc517a0d8682ee9f844744817ea5d0f4d9","duration_ms":218443,"blob":"b7157f4e8d16af89b35a075dd6c8658c4d3f9644","size":5299369,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"52765479","title":"FAX (Prod. FlexyBoy)","artist":"Big Baby Tape","date":"2026-11-30T16:50:51Z","track_commit":"91d650af5f21b697f53fae21b4f5e71dad2be5eb","duration_ms":123000,"blob":"47029f9a7b0cf80922dcbb187cce23997f8496ef","size":3008493,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"70679266","title":"ERRDAY","artist":"Big Baby Tape","date":"2026-11-30T16:50:33Z","track_commit":"6318a753fdfd6a7c2af2b28cb7a1dafd19f285d3","duration_ms":157910,"blob":"173832fa6b448dd4d55fd8742dabaff0025ebf39","size":4039147,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"108955479","title":"Мой Белый","artist":"Big Baby Tape, Young Moscow","date":"2026-11-30T16:49:49Z","track_commit":"48a8be04019090022ef13d7579fbd7c045894116","duration_ms":153391,"blob":"2c17bbb6858307929ce03d1ea1c408269e7e78d6","size":6135640,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"45439392","title":"Gas Face (feat. Polyana)","artist":"Big Baby Tape, Polyana","date":"2026-11-30T16:47:38Z","track_commit":"8bbbc2e7748c747ca3982f932d19b5eb9c7befd2","duration_ms":193620,"blob":"d6add7e6edc827cb67bb76d82021347ec74a8fb4","size":4652387,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"150853436","title":"WASSUP","artist":"Anonymous Ember","date":"2026-11-30T16:47:18Z","track_commit":"faf167bf4279d69f88d331fa77eb44912ad6ce89","duration_ms":102702,"blob":"f15f2ee5c626779ad9c381f0e31330fd05777957","size":3916553,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"150853437","title":"R.I.P","artist":"Anonymous Ember","date":"2026-11-30T16:46:59Z","track_commit":"2ecb64e40402c6e2e05082f90fec5276028243bd","duration_ms":106672,"blob":"b01bf1a0b976b2781303660da0dc420798b28d9d","size":3632060,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"150853439","title":"iNeedfood (no jive cuz im still 40kg)","artist":"Anonymous Ember","date":"2026-11-30T16:46:40Z","track_commit":"36335c4c165781df5959e3dea9c4ea91ea5c4f75","duration_ms":105639,"blob":"78c7d748beac0e0c1de2ba135dbc22762c564ad2","size":4225567,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"108996251","title":"OZZY","artist":"Смоки Мо, Murovei, GUF, Ноггано","date":"2026-11-30T16:43:44Z","track_commit":"e8cdfbfa537382fc8d67edd8b9285b16f3bcb55e","duration_ms":318798,"blob":"c74c966cf1a15f464aa37955277015b64fc9fd27","size":12760829,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"25738214","title":"Н.Г.2","artist":"GUF","date":"2026-11-30T16:43:17Z","track_commit":"179932676ef20bb6b0056fc5b086a22c303395aa","duration_ms":201391,"blob":"93f44aaa3dbbd88509bf8642d011578113a7cc61","size":8721433,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"59475888","title":"Рэп: Суецыд из-за тёлки","artist":"плм","date":"2026-11-30T16:40:34Z","track_commit":"6410a25f92dd5d095b1a96868bc903058459a3d6","duration_ms":166609,"blob":"cb6d031a744b88fd7e9a67809f8da8314764f247","size":3998615,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"27323565","title":"Провода (feat. МиГ29)","artist":"GUF, МиГ29","date":"2026-11-30T16:34:13Z","track_commit":"0f73c135b6cf69fa9113d76883bda60aacd84b1f","duration_ms":222080,"blob":"eeee0747d8b8eb9533d53f7d8b579d18df6b1d63","size":8887032,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"27317256","title":"ПНП (feat. ТГК)","artist":"GUF, Триагрутрика","date":"2026-11-30T16:32:47Z","track_commit":"fbc1f60d1c78ed8e5a4f95d451baf78f115551cf","duration_ms":260560,"blob":"e82f12d9dd23c89333f57091acc334d017699e20","size":10463775,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"29851861","title":"Max Payne","artist":"PHARAOH, Boulevard Depo, Preachernicky","date":"2026-11-30T16:30:53Z","track_commit":"1c38e75e10eb9ab5d64db8470d9c1bcb7ddd620f","duration_ms":230186,"blob":"37d096980f09485fcd023977c7f41a67f3487dfd","size":9283285,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"40345279","title":"White Trash (feat. ЛАУД)","artist":"Boulevard Depo, ЛАУД","date":"2026-11-30T16:27:29Z","track_commit":"fc0576f47c3f5324ca1461a9325c9dc66401fc3e","duration_ms":96091,"blob":"cb2f4a36494ff2b6da10b75fc34e209be57dc3e0","size":4046296,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"34468521","title":"Звёзды (feat. Young P&H)","artist":"Big Russian Boss, Young P&H","date":"2026-11-30T16:26:20Z","track_commit":"36e782b4be86aac713d5004c15fe00856808ddc8","duration_ms":230691,"blob":"d81deebf026faa77656fb46332a15fce5ac2405b","size":9446058,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"65005402","title":"Непогода","artist":"GUF, Murovei","date":"2026-11-30T09:35:15Z","track_commit":"79d5d4250f9c477037a3d21d7e70ec56f3a9aa28","duration_ms":270041,"blob":"4971442a5cc9d13443626c23ae3058c9b7d4c0d8","size":10874609,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"106776073","title":"YEEI","artist":"ALBLAK 52","date":"2026-11-29T20:18:23Z","track_commit":"21c071f64bf3da03196a96c7eb30dedd8bf3b42f","duration_ms":116820,"blob":"c9e66bd14db26ce2a9109c0a963ddc2012525f65","size":4698064,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"118504981","title":"DestroyLife (Prod. by kayyo)","artist":"i61, Basic Boy","date":"2026-11-29T20:16:45Z","track_commit":"015e4b4dfe42ef7c15eb156a3abea3699aee7537","duration_ms":168856,"blob":"23cf21a9150bdc4da3ea1abb608a723c61736ddf","size":6829069,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"29851855","title":"Сюр","artist":"PHARAOH, Boulevard Depo","date":"2026-11-29T20:13:23Z","track_commit":"7e222eb2f98ecf723eb740f86a751d5559838c12","duration_ms":151115,"blob":"8a005c20faa2c8e0d26fc1a78359dc3e12bea04c","size":2895261,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"136021526","title":"Ау (Remix)","artist":"Max Beatstone","date":"2026-11-29T20:11:20Z","track_commit":"5274f878adfa87b4d8ee81e27071bf068e7e1154","duration_ms":139691,"blob":"462d0bd5528c881aaca862bd4bd8c9766756f9e5","size":5719554,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"36035125","title":"Burnout","artist":"Boulevard Depo","date":"2026-11-29T20:07:20Z","track_commit":"36a99315726c3c9033dde91262c6ef27a0c76152","duration_ms":144922,"blob":"5aa49d1640eff48a6629e31ce19bb92e7676c51c","size":5799182,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"97178417","title":"Трахаца","artist":"ЛЯЛЬКА","date":"2026-11-29T20:06:35Z","track_commit":"84f1dda62ab9d1d3180810d97d867458a23325f1","duration_ms":147722,"blob":"5869d6709555c6380e2f55dc5d19adc3d0219e24","size":3583070,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"140397792","title":"Милая","artist":"too much","date":"2026-11-29T20:05:55Z","track_commit":"264adb0b133257ff2409f712e256a1fe25b6bd28","duration_ms":157675,"blob":"f94233963cd85ab9208e9cf668a6c4301ec91003","size":6312361,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"51678915","title":"Фиолетово","artist":"RASA, kavabanga Depo kolibri","date":"2026-11-29T20:05:09Z","track_commit":"9c2b3d2c5e7a7fae6d42e6ae9c1ecd06c9276908","duration_ms":176906,"blob":"865e12a6c3eaf925561a47eb753c27304283f66a","size":7096848,"repo":"FkCensorData_17","repo_commit":"27b99b93dc26bdd2907ebd9e1f927f53a6db2535"},{"id":"139883213","title":"Курение Вредит Вашему Здоровью","artist":"VILLIAN","date":"2026-11-29T13:43:07Z","track_commit":"51c1f9c69d17bbd9ad38397fcd57683cc4dfabc9","duration_ms":113358,"blob":"d9719b59ea157579802377210e93f4db553204e2","size":2059776,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"23090240","title":"Тот самый тип","artist":"Yanix","date":"2026-11-29T13:40:25Z","track_commit":"3ddaae7b47fc87fc65784e42708fafc322518f9d","duration_ms":236308,"blob":"7159ba01e5a0e4e396bfe5177070559fa57edf45","size":23893667,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"23090239","title":"Boom","artist":"Yanix","date":"2026-11-29T13:39:37Z","track_commit":"874fbad4272c7512ad1b87691a27bb303d6aba58","duration_ms":203052,"blob":"defd74908957d3276f9a57e64b1822048504e415","size":22232534,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"42915599","title":"Если я","artist":"Саша Скул, COLDCLOUD","date":"2026-11-29T13:39:09Z","track_commit":"9823aae03e8f727968788664bef45a7d0bc968c5","duration_ms":150622,"blob":"200a36323b60977f13af2935390588c392817565","size":6075941,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"23090238","title":"Шанс","artist":"Yanix","date":"2026-11-29T13:38:47Z","track_commit":"93d39719e0e875a28003bacef8fc2f80080634c4","duration_ms":232836,"blob":"ff3355cc27aef8c1a71846bf93a4912333750d76","size":29354103,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"81874006","title":"Мёртвые президенты","artist":"Yanix, ЛСП","date":"2026-11-29T13:38:20Z","track_commit":"12de499b741d4da849f57d9052702d830bae8e64","duration_ms":243685,"blob":"c9a1e304ddb802851dff68020d5d5ba319ad41da","size":31241621,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"81874005","title":"Ничего или всё","artist":"Yanix","date":"2026-11-29T13:36:49Z","track_commit":"9f64a66fddbfcb9f68744b6fe0fd9e8ebcd1ad3e","duration_ms":228368,"blob":"b76542cd2ef09a9dac301424740a59e34e8d42b7","size":29758615,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"23090233","title":"Салют","artist":"Yanix","date":"2026-11-29T13:36:22Z","track_commit":"5dd6783b0b78395e6c0b88cecfb8863905ed4385","duration_ms":206671,"blob":"9ab27a8cbb5d0b18734491abc5adf0fd273b4d03","size":26897758,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"23090234","title":"Бэнкролл","artist":"Yanix","date":"2026-11-29T13:34:55Z","track_commit":"ea90dde2410f616a9db53eedba17f94ce4675630","duration_ms":176932,"blob":"3caf348f8d0554de1804ccadeec7658c36dc7e03","size":19694525,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"41570480","title":"Иней!","artist":"Платина","date":"2026-11-29T13:26:09Z","track_commit":"5e52f91a7f2ea73a7cc56e018666faae39e2502b","duration_ms":174312,"blob":"e8a641581c06f20ae712237c91be8f9b4dc6086a","size":4228729,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"82915538","title":"Будильник","artist":"Саша Скул, Олег Харитонов","date":"2026-11-29T13:15:08Z","track_commit":"45c0f5b367e6d4357a9d264cdee3dca5a7eb9f9f","duration_ms":261303,"blob":"2aa811a0c40969abec77768c0b7ee3015660409d","size":6271268,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"84982384","title":"Камо грядеши","artist":"Саша Скул","date":"2026-11-29T13:14:18Z","track_commit":"fa3bf55ce08fe52604240ed6860aa04d3df17397","duration_ms":159164,"blob":"d297675a2a1bad4c311c33709e471450e053ec83","size":3819938,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"115597280","title":"Моя Тень и Я","artist":"kizaru","date":"2026-11-29T13:12:45Z","track_commit":"5fea9ece046d90b69ea7921a85fb7858c047069b","duration_ms":169091,"blob":"510937d10d3ddbef781d07c30d399eabaf4108dd","size":6824170,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"47259519","title":"3D-КАТАЛОГ","artist":"GONE.Fludd","date":"2026-11-29T13:07:34Z","track_commit":"6ff055b48d1aa18ee1daef252cd11a6f183e6ad2","duration_ms":168125,"blob":"5074d253e0d750b8279536299281f80cff16b77f","size":6728142,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"56895611","title":"Интеллект (feat. GONE.Fludd, IROH, CAKEBOY, FLIPPER FLOYD)","artist":"GLAM GO!, CAKEBOY, Flipper Floyd, GONE.Fludd, IROH","date":"2026-11-29T13:08:40Z","track_commit":"762a49f8e51517a48465dac0603a25848c324b6e","duration_ms":208797,"blob":"d504e1d8df17bc3e5bd91d995e106cccecb06c71","size":5607418,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"120046706","title":"000-000-000","artist":"GONE.Fludd","date":"2026-11-29T13:06:20Z","track_commit":"fbe7678fdceb5afd6d78d96f23f9b205a64aa5e7","duration_ms":199967,"blob":"a9d5ff1a83175c200b68ca1ab52150c8eeb9946a","size":7999782,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"140224388","title":"Летят поезда (Remix)","artist":"Elvira T, MVGMA","date":"2026-11-29T12:35:02Z","track_commit":"a29008e342420a1615bdbd3609f2eab5fdedf3ba","duration_ms":135889,"blob":"5f102a557990bd43ef87a86ab2200d6797efb42a","size":5459442,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"36360205","title":"Папин","artist":"Yanix","date":"2026-11-29T12:33:48Z","track_commit":"b616c6e9e52f251edb4fea9d2fa22bb6309b5494","duration_ms":130642,"blob":"86efcb3024bba5f5c6260d7defee7f2c390c42c6","size":5379733,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"36360194","title":"Шоу улиц гетто","artist":"Yanix","date":"2026-11-29T12:33:15Z","track_commit":"7cbeb7b187e09f216ca2b81de1bb6503a7eb27fc","duration_ms":232023,"blob":"61208b1b9f0154c77800e9a739e5ab464b538aac","size":9434997,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"81874002","title":"Boy","artist":"Yanix","date":"2026-11-29T12:32:53Z","track_commit":"120b16cb9aac0f30e49175c03aa454f190a1e023","duration_ms":186178,"blob":"1f958503f2d50f928516a01325d3d07581d302f6","size":7601203,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"81874003","title":"Cтрип клаб","artist":"Yanix","date":"2026-11-29T12:32:31Z","track_commit":"4c2ef4f2180f645e42d64c2553c5f48cdf5f04c0","duration_ms":299236,"blob":"9a06ffcecc56f6934e3a6ebf9baf55bce0ce7154","size":12123562,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"36360198","title":"Должен выиграть","artist":"Yanix","date":"2026-11-29T12:32:09Z","track_commit":"ab64fbf4af6c7f6e37f89da75557677a8b819311","duration_ms":222803,"blob":"56aecd34801cd8eedb74b8440a2493e7147bd0af","size":7583136,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"106904226","title":"ТЕБЕ","artist":"ЕГОР НАТС, Никита Киоссе","date":"2026-11-29T12:30:23Z","track_commit":"89c336f57f67ec101bad5c93ed28023795c6ae89","duration_ms":126589,"blob":"0e8548591166086f791ae18d1671fddc03872cea","size":5115943,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"106904225","title":"ВИНОВАТЫ САМИ","artist":"ЕГОР НАТС","date":"2026-11-29T12:30:00Z","track_commit":"ba900f9329ef5e00dffca6be8a7d6db8e314ef6d","duration_ms":135027,"blob":"7edfa7332b851af93e577d35a826b55936fc6c49","size":5453407,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"112302357","title":"Все твои чувства пое...","artist":"deodron","date":"2026-11-29T12:28:48Z","track_commit":"9874a1df50eee1b05ad1c0a121e3ecb06cfe5c9c","duration_ms":160967,"blob":"bdab0134a44f9d16b9ca0971da098ba58ec83cbb","size":6500808,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"121231982","title":"лавбомбинг","artist":"playingtheangel, гнилаялирика","date":"2026-11-29T12:28:16Z","track_commit":"5dd39524224773e6145e147ebd62c8c9551f2f04","duration_ms":194247,"blob":"f6295994cc898d0bf1e0d5a2204dce38b3a6445c","size":7770950,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"109647067","title":"Пикассо","artist":"f0lk","date":"2026-11-29T12:06:10Z","track_commit":"5a3ab540257d711e67f1ee012a5561b766dfc10c","duration_ms":152398,"blob":"ba872d9e4d197ebda698772caa4b8be98a3876e3","size":6101291,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"38139936","title":"Sorta","artist":"MLK+, Sorta, Ploty","date":"2026-11-29T12:04:07Z","track_commit":"48f036c933766bea2a9ab4b42eeff5424290f944","duration_ms":209923,"blob":"ba5d95667558067ac9333f56d3858eb2de76eab6","size":8483968,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"68015694","title":"P.A.S.S.","artist":"JEEMBO, TVETH","date":"2026-11-29T11:55:08Z","track_commit":"9a832343c3c671082c19bbbab3a4a982a2304c52","duration_ms":142347,"blob":"2b1569ccc0eda3232968f69fadc9b07f0e462812","size":3503357,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"148716972","title":"Все цветы вокруг меня цветут","artist":"Платина, 104","date":"2026-11-29T11:50:57Z","track_commit":"e5164e545fd3527aac616fdf36428e8fa4820c78","duration_ms":183478,"blob":"89b72cf1c01a15de093aacad032e6c6cfd1e2f30","size":19061869,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"71562462","title":"Дудь","artist":"WhiteNight\\_4.5","date":"2026-11-29T11:50:17Z","track_commit":"84ff33659647708c5c498a02b7121aa819821621","duration_ms":162038,"blob":"b717c10d7caecbe8c3765c02937bef5ca590cd19","size":6481502,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"40344347","title":"Тигра стиль","artist":"Триагрутрика, ОУ74","date":"2026-11-29T11:48:51Z","track_commit":"8842dd17cde655f5791575ac082d9d4a3c158f79","duration_ms":384340,"blob":"6f97496b05a6790fd6083770e7795133f9035184","size":15530734,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"124271555","title":"Универ","artist":"Baby Cute","date":"2026-11-29T11:46:54Z","track_commit":"ad6f0190e4f6fe09efb6010eac484bf10aae56d2","duration_ms":144379,"blob":"7a9fe9854bd1b66e6e530a7c2ee1c10c3cd13275","size":5780508,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"37227095","title":"Chainsaw","artist":"JEEMBO, PHARAOH","date":"2026-11-29T11:40:55Z","track_commit":"ce26e01c2a1dd54ad0e65c7a62d34d82196a5199","duration_ms":178952,"blob":"0410ebd8037dceffa37d0524417e94599f70c709","size":7232180,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"106897084","title":"Эстакада","artist":"PINQ, MAYOT, YUNGWAY, LOVV66, Scally Milano, uglystephan","date":"2026-11-29T11:35:37Z","track_commit":"d7ba1fc34879e9c072e6a4f28943e5bdb2207269","duration_ms":208863,"blob":"583b2cca8171d1cb01c44d86db4678afeb55235d","size":6643182,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"25168290","title":"Bankroll (feat. Sil-A)","artist":"ЛСП, SIL-A","date":"2026-11-29T11:31:46Z","track_commit":"443f8894091964e37dac4d8b08632e4b1c24a77b","duration_ms":205845,"blob":"5d12b141f431b278d5213eaa08a074dfbde42739","size":6923302,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"35006179","title":"Ghost","artist":"DOPECLVB, PHARAOH, Thomas Mraz","date":"2026-11-29T11:30:48Z","track_commit":"ef4522dc417e08a818d09a3937ee1fb607113610","duration_ms":216990,"blob":"34916deab68f19830ec76945ffc085b40f193c3b","size":7080141,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"34270615","title":"Музыка","artist":"Элджей, Miyagi & Эндшпиль","date":"2026-11-29T11:29:37Z","track_commit":"b703c67f7b62fb2fa87d312e31c34b9aa674b41e","duration_ms":291948,"blob":"6d2ca167bd3be1d11664b173cfbe4381d20fe65c","size":13646886,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"29508047","title":"RAW","artist":"PHARAOH","date":"2026-11-29T11:09:23Z","track_commit":"668ada728d9cb0250c1e548905a54c24e8e4b8a6","duration_ms":122175,"blob":"84977ca7bfcc5d8e1e684479036ff0abc9d35676","size":5051422,"repo":"FkCensorData_09","repo_commit":"1c416e42168b5af5324fae5effb45de6412ddd62"},{"id":"130649448","title":"Паутины","artist":"Апология","date":"2026-11-29T11:06:03Z","track_commit":"d38602dbb4d2a0ea02a1426549394ae7f0fc023c","duration_ms":134861,"blob":"735580c68b0c8473eda30ce2c568cfbd8b9d0318","size":4420571,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"95670484","title":"Прядь (Prod. by Killtrip)","artist":"DIOR, CAPTOWN","date":"2026-11-29T10:59:52Z","track_commit":"64f11b36ff8736285ec2c05ef491530323fb1108","duration_ms":189289,"blob":"3bf0bd3e419579907fce8f21368bc34ae2548e0a","size":6778911,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"148716990","title":"Бригада","artist":"Платина","date":"2026-11-29T10:59:21Z","track_commit":"d2c523bbcdc25519127c45e5f37c0b931021f176","duration_ms":141386,"blob":"66c4eff8ebf32c17a0feff081337166283b0ab1e","size":4424183,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"30213002","title":"Это рэп","artist":"Yanix, Obe 1 Kanobe","date":"2026-11-29T10:17:45Z","track_commit":"22f339364b98326c629923c09d450fedd046947c","duration_ms":264963,"blob":"6423ee510c1e0fc4105e72ef9e9bdb78d80a2a50","size":10724056,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"30213001","title":"Ближе-дальше","artist":"Yanix","date":"2026-11-29T10:16:59Z","track_commit":"72590d8c684021824b1828297fa302bb3f437236","duration_ms":234891,"blob":"f81fcc4a8b284830f4d836fbbdb3b0fd3894a38c","size":9521143,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"30213000","title":"Хайпим","artist":"Yanix","date":"2026-11-29T10:16:36Z","track_commit":"e0f13ea5b8183d6a89e42108c392458573711536","duration_ms":221595,"blob":"b0d85b93b6b05cfac5bf80f34b2390a1c48f5bbb","size":8989291,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"30212995","title":"Свеж и молод","artist":"Yanix, HIRO","date":"2026-11-29T10:15:12Z","track_commit":"eb2978aa99d5c990a168f03f22d4fe7764b3b23f","duration_ms":253059,"blob":"e518b382d68ae97f80e4db427fda934eb3cc3ddd","size":10247889,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"30212994","title":"Всё и сразу","artist":"Yanix","date":"2026-11-29T10:13:52Z","track_commit":"2c629f98158f194ad6952188b3b121f0b0666490","duration_ms":199011,"blob":"eeeaffc60efc7b144239787e9f638897fd511152","size":8085941,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"30212993","title":"GangBang","artist":"Yanix","date":"2026-11-29T10:13:09Z","track_commit":"57fa39bff6dfac25a0961520b8163e385a933130","duration_ms":230019,"blob":"9857dda6f66e7b05c324daa4d931713208f7fe7a","size":9326255,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"43528293","title":"ФРЕЙМДАТА (PROD. BY CAKEBOY)","artist":"GONE.Fludd","date":"2026-11-29T09:50:04Z","track_commit":"a7bb23a07764cf652328a8cc7b2d0a875a458904","duration_ms":122540,"blob":"68218336a20cf8d217dc5b13139412f7b4b64b77","size":3049371,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"108231352","title":"Butterfly","artist":"DIOR, PUSSYKILLER","date":"2026-11-29T08:50:58Z","track_commit":"d55f6c80d4ea71098f68cd51b6c99f3a9cd1017d","duration_ms":192026,"blob":"fc9e651d799a4f5094dbdc90918ba4935feb2c5a","size":7733368,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"150583745","title":"старая жизнь","artist":"не совладал","date":"2026-11-29T01:32:45Z","track_commit":"99ac07e09cb5bb4f5b3247cacc82ccba7ddaec59","duration_ms":183449,"blob":"e2f728d2350e0fcb3c8b3cce32154be1efb38a1e","size":3705675,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"108484175","title":"Впорядке","artist":"Элджей","date":"2026-11-29T01:20:46Z","track_commit":"2921762a2d690cf1f557649c788c522b2d216acf","duration_ms":131500,"blob":"6debd38832aca56a3488bd7216e93fcb496795a2","size":5919431,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"5405502","title":"Вы этого не увидите","artist":"Триада","date":"2026-11-29T01:13:23Z","track_commit":"c372902ce57f745fba5f3c71edb4e8011a9dc0a5","duration_ms":234146,"blob":"84589bc7b4583e53a2eef269f114852550f54f39","size":5654005,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"124849032","title":"Vog","artist":"LAZZY2WICE","date":"2026-11-29T01:12:07Z","track_commit":"3e39270c0198c1d417518b4f924599b9a9693d2e","duration_ms":159637,"blob":"7fbf0ecaa7f94effc9f70290e365b03430bfd6d1","size":6389595,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"27317248","title":"Бессонница (feat. Муровей)","artist":"GUF, Murovei","date":"2026-11-29T01:06:07Z","track_commit":"e5691bff089e9288af39567a77b02bc8c7743a5f","duration_ms":233120,"blob":"a57e2b3276f069c2cc3610451df3f9de98a7b72b","size":9366652,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"105785049","title":"Эй поц","artist":"Криспи","date":"2026-11-29T01:01:53Z","track_commit":"844eb489d43b1d4a2b8ce52afcc407f48e4edd6b","duration_ms":120046,"blob":"7737e1242f8a493fc7db313e75cd3a481035f1e7","size":2424785,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"138583614","title":"Captions","artist":"MLK+, O.T, Ploty, Ameriqa, May Wave$","date":"2026-11-29T01:01:37Z","track_commit":"0fab3ebe015bc504b5923a471111b9391e47e5e5","duration_ms":211069,"blob":"dc2a638752bfa2f106ed4edd408fdbbd934a5843","size":8465564,"repo":"FkCensorData_15","repo_commit":"22855d6c449cc9056edc9a8ab500b0aeb7aed2ec"},{"id":"138766214","title":"XAPRY","artist":"MLK+, Ploty, O.T, May Wave$, Ameriqa","date":"2026-11-29T01:00:29Z","track_commit":"66382e507250890436afdb8e1ffe911e80cf825a","duration_ms":242651,"blob":"4264e48e7dc46f97ddc139b9fbdbb4a65b49dd9b","size":9734684,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"53721609","title":"Решето","artist":"SALUKI, Синекдоха Монток, CREAM SODA","date":"2026-11-29T00:28:00Z","track_commit":"3625f00908a554815033a0e592f50c5433c80976","duration_ms":193859,"blob":"1e5b05e25ea064236b1e0ef35106cd5a2803b538","size":4658646,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"17926956","title":"Эрогенная зона","artist":"Чиж & Co","date":"2026-11-29T00:22:18Z","track_commit":"f6a6530dda6dae5a44b901d6f9a27c7b50242c78","duration_ms":269087,"blob":"ed799ac147da5497bbd3293c3099aea19c73781d","size":10763556,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"124733486","title":"Убивать","artist":"RABOCHIY GORODOK","date":"2026-11-29T00:20:48Z","track_commit":"cf7e278ae72eceb4c9826d76c5ff9184bed81e2a","duration_ms":190354,"blob":"47e8aa3c67ea91e9a8809a2182d39e94c1ea8af7","size":7614171,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"17198952","title":"Торчи, п., торчи","artist":"Кирпичи","date":"2026-11-29T00:17:59Z","track_commit":"9baa6c98f029d5634dfe11c63f2fb7a05418bf6f","duration_ms":157280,"blob":"8a3d3402ac28f7b333fb4a0267ff75eaedc7e2db","size":3804279,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"124711313","title":"Разница","artist":"Whole Lotta Swag","date":"2026-11-29T00:16:30Z","track_commit":"6bf7336d4963b010251d3e619c431d0e08380136","duration_ms":140539,"blob":"49936de67de8f99d616b4409bff760f9fe4a7e4b","size":5642198,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"96843950","title":"ПЛАЦКАРТ","artist":"SODA LUV, Хаски","date":"2026-11-29T00:15:29Z","track_commit":"01823bb7ea38aec3e83508d8a1b313410edea28e","duration_ms":158694,"blob":"22cd4cfd0efd17ecae43c49b96467b24a3c2e61d","size":3862877,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"77232310","title":"вера","artist":"валюта скуратов","date":"2026-11-29T00:14:07Z","track_commit":"d79b28f7af206763efef9a70112a76545c123328","duration_ms":149185,"blob":"c85bcd9d694a0fdaa7c5198df7e2b692f08385c5","size":6042375,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"49215340","title":"Ламбо","artist":"Платина, FEDUK","date":"2026-11-29T00:10:10Z","track_commit":"7c8d3c646547f2167266d85fe275db0d47e5dd28","duration_ms":208144,"blob":"17f251e109a8034915eade02d350b686421864a2","size":8325747,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"37180869","title":"Дура","artist":"GSPD","date":"2026-11-29T00:02:57Z","track_commit":"674d5f70698fbeb752573bb4b2ad1fa4609f2816","duration_ms":232246,"blob":"4c202238b3e3eeb0a6a0e786df39db0e49c3b520","size":3611552,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"125372162","title":"КАНДАГАР","artist":"SNIZOV","date":"2026-11-28T23:48:04Z","track_commit":"048ea401db87cc577fe9a878da2663cce7a92bb3","duration_ms":183066,"blob":"b82e45ad9c734b35a1b972373c267df320abcbb5","size":3831066,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"35304070","title":"Rare Death","artist":"Boulevard Depo, i61","date":"2026-11-28T23:45:00Z","track_commit":"c5bed819c4572d0ede362f947bbfade96cd04fac","duration_ms":218514,"blob":"767b8c108b18646e644cad8535d4cc58c18dc4b5","size":8828804,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"35006111","title":"Rare Mess","artist":"Boulevard Depo, i61","date":"2026-11-28T23:40:28Z","track_commit":"62f0d43fc3a846c28ef2a74febb5571bb3db0139","duration_ms":214518,"blob":"e1d3ccaec988e438a2dae55e88afcce3162cd2fc","size":8586059,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"121591047","title":"Нагота","artist":"SNIZOV","date":"2026-11-28T23:33:49Z","track_commit":"d0c516e9ef2545671bf9a7b76b74963354009072","duration_ms":169195,"blob":"2cfebbe22291b24162ffbb5aac8e391aa653384d","size":6812382,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"52854724","title":"Холод","artist":"OG Buda","date":"2026-11-28T23:30:31Z","track_commit":"9fe8030b412c1d49228a5451581b0efd2d19a879","duration_ms":202031,"blob":"ec28d97cef83ad6b8c8929d5dfe7bc3641f923ff","size":8081240,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"51471356","title":"Делюга","artist":"N1NT3ND0","date":"2026-11-28T23:28:58Z","track_commit":"22dc4bf2c4e29b63547201423e2236f2d5b353e1","duration_ms":207412,"blob":"6a5eadb1c15e47f5bd93d79afc8785f0b2134c26","size":4999635,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"145356556","title":"LaLaLa","artist":"Skurt","date":"2026-11-28T21:52:24Z","track_commit":"f7f041537d9a33421e2f3ac38cb1c82bff0726a2","duration_ms":129750,"blob":"1990c74b275b204667827580c65631060970db27","size":5190008,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"81549433","title":"КАЗАНТИП","artist":"SODA LUV, SQWOZ BAB","date":"2026-11-28T21:30:22Z","track_commit":"0545336fea99e5a5d67aa9fd8b78634bc68f4330","duration_ms":186387,"blob":"e7fdb526616de64d2d80ae74e9a730eea2e6e573","size":5628249,"repo":"FkCensorData_02","repo_commit":"024cf74bea857f2c26a8abc7de2d1945e5cd4c3b"},{"id":"112679393","title":"SIGMA FLOW","artist":"SODA LUV, SEEMEE","date":"2026-11-28T21:10:20Z","track_commit":"9af126d30eb87cc570b2782d9f54fc61af533580","duration_ms":193750,"blob":"0c66ac3e108819d136911b07e0ed6eed3db250aa","size":7750008,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"29851858","title":"В сердце тьмы","artist":"PHARAOH, Boulevard Depo","date":"2026-11-28T21:09:50Z","track_commit":"7b1ab07f2589cc36baaf7a693ea2cc4c430afb08","duration_ms":148846,"blob":"e77226f67e2ad2cf0f082cbfd525f5cb7a90e011","size":5953828,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"119296541","title":"Стоматологичка","artist":"163ONMYNECK, BUSHIDO ZHO","date":"2026-11-28T21:08:27Z","track_commit":"04f451a7fd804c328dc6cb90e96db78ef364dcc8","duration_ms":147853,"blob":"aa18b674a21088b8d58ad8afe6873e801eedd4fa","size":5975647,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"111498368","title":"Фэритэйл","artist":"CMH","date":"2026-11-28T21:07:55Z","track_commit":"d473a55d7fa0a5d2af15df523cddad8765d1418e","duration_ms":127164,"blob":"0a2e9228eb7cfdd8e7d6be59f7b128c6da9e2309","size":5119302,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"65579419","title":"White Force Alert","artist":"MAYOT","date":"2026-11-28T21:05:03Z","track_commit":"98f802251a227fa0d838a4f8a572cd499de32bab","duration_ms":99474,"blob":"0c4ccffff6adc0c9ff9128dd9379e64e507f7cb7","size":4066159,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"147131680","title":"зачем?","artist":"whyspurky","date":"2026-11-28T20:50:41Z","track_commit":"6c13636c9f401f8a6450166515c1455c5132039a","duration_ms":151275,"blob":"03957bb9644c980e15e65426496540d215e95194","size":6051004,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"112996881","title":"SOLOIST","artist":"SALUKI, JEEMBO","date":"2026-11-28T20:48:07Z","track_commit":"fa30454d425d72f2d3b861ad947e7993c1ee3a5a","duration_ms":186753,"blob":"6a5f3e82c7c5f883bc20f1b933ec948e93fcd138","size":7506967,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"149155919","title":"Тик так","artist":"LIL KRYSTALLL","date":"2026-11-28T20:46:13Z","track_commit":"1993246cccd776c3e510d48ed0ab59dc2bcd191f","duration_ms":104124,"blob":"5407422c3fc533dd15eefc8103cfdb879983dbe9","size":4194945,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"45495054","title":"My Life My Rules","artist":"ЛАУД, Boulevard Depo, i61","date":"2026-11-28T20:44:24Z","track_commit":"11c8e639f1468c89d3ef6eb7978809c40b39b9fa","duration_ms":220598,"blob":"26a218cb8e243659a00893f153a5ca89d553a26a","size":8913420,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"42832392","title":"Откровение успешного человека","artist":"PHARAOH","date":"2026-11-28T20:40:07Z","track_commit":"354b2df49bf8ac59c41608630b3573fb3c1077f7","duration_ms":156059,"blob":"078f1ef229fab410716608e7c08063bbcd7f8812","size":6329388,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"95412918","title":"МЫ ЕДЕМ В КЛУБ","artist":"SQWOZ BAB, GOODY","date":"2026-11-28T20:38:23Z","track_commit":"5bc662fc274a08a403aa0ee571f998aa363a3c7b","duration_ms":165228,"blob":"c34e82127a937999c9f2734b3e6579f69b11cc58","size":6695123,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"69208764","title":"Вечность пахнет грустью","artist":"Murda Killa, 13senpai","date":"2026-11-28T20:37:18Z","track_commit":"c74ee6ea1edc9f74fa44e79cbe061c4a9c9cec4f","duration_ms":134560,"blob":"2bfcfa994888e883588772f9f6dd5d5898217785","size":5469437,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"48950737","title":"Тупик","artist":"SALUKI, ROCKET","date":"2026-11-28T20:36:19Z","track_commit":"f0d0960e9276fae070d3b45ff75dff238ed9b6b4","duration_ms":184800,"blob":"5c6171bc80b07a717b56a65a9018d21fee80a1c8","size":7480886,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"128837402","title":"Хард","artist":"Субурра","date":"2026-11-28T20:34:54Z","track_commit":"58be1cc6955b8ac2870c65d422efc276f826c32b","duration_ms":146913,"blob":"61b05edd82351788a084e69134a1ce0b5dc56712","size":5876506,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"58472757","title":"Порно фильмы","artist":"badCurt","date":"2026-11-28T20:33:17Z","track_commit":"21ecf053f4aeb728e3077d17abfdeaac754fcc9a","duration_ms":140304,"blob":"bec37daba82eb496be5171bd2ce69a2283fe77a2","size":3436321,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"33790386","title":"Плановая","artist":"9 грамм","date":"2026-11-28T20:31:42Z","track_commit":"20a9e7171c586787cebb9c1dcab9367763c3e733","duration_ms":236000,"blob":"c44760a9fc5e626185e5430203f7c201ef4634e0","size":9446966,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"39439317","title":"3 Минуты Соуса","artist":"May Wave$, Ameriqa","date":"2026-11-28T20:31:21Z","track_commit":"f997a5f076644d6678d96f6878995bcd68fa9641","duration_ms":180167,"blob":"8736cff709905637bb4b767358738e9a2192c847","size":7206661,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"145731441","title":"Останься","artist":"T.A. Loc","date":"2026-11-28T20:30:36Z","track_commit":"0d64cdb968d6c80df0fcbcb16c02bb8812999d57","duration_ms":172072,"blob":"5c51070f661ddc9bbfd8fa5e2728c7382ec38cb5","size":6886966,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"69236319","title":"Подпали","artist":"4К","date":"2026-11-28T20:29:04Z","track_commit":"4ccbeb5b80705c381942dedf7c36da571353f604","duration_ms":253809,"blob":"18e668e18b6697b4d5f2c99287ca491f7f46a3ed","size":10238373,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"63607798","title":"Мутиться","artist":"4К, UZA302","date":"2026-11-28T20:28:05Z","track_commit":"c1bcfbfd845b8a89dec2eb97803d6eda33fe72a2","duration_ms":316473,"blob":"d57f9e7ca71120aeab4adde3735b6b19df9267a5","size":12734099,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"},{"id":"44270521","title":"Vrum vrum","artist":"Элджей","date":"2026-11-28T20:25:27Z","track_commit":"8d5215f7371431f3dde2beff790d65f07d92b462","duration_ms":239782,"blob":"7ea56c07355d0b4b0fc17dc78b189a71e65e8cc8","size":9594297,"repo":"FkCensorData_14","repo_commit":"8155fb2e45684915a2e8576f1046cae0e3b5c201"}]}
CELIKOM_CANDIDATES
cat > "$stage/prepare.php" <<'CELIKOM_PREPARE'
<?php
declare(strict_types=1);
if(PHP_SAPI!=='cli'||$argc!==3)exit(2);
ini_set('display_errors','0');
$app=$argv[1];$stage=$argv[2];
if(realpath($stage)!==$stage||is_link($stage)||!preg_match('~^/srv/celikom/data/\\.celikom-music-50\\.[A-Za-z0-9]+$~D',$stage))
 throw new RuntimeException('unsafe_private_staging');
require_once $app.'/bootstrap.php';
$cfg=require $app.'/config/app.php';
if(($cfg['environment']??'')!=='production'||($cfg['storage_driver']??'')!=='local'
 ||realpath((string)$cfg['storage_path'])!== '/srv/celikom/data/candidate-20261124/audio')
 throw new RuntimeException('unexpected_live_configuration');
$manifest=json_decode(file_get_contents($stage.'/candidates.json'),true,512,JSON_THROW_ON_ERROR);
if(($manifest['source_commit']??'')!=='4d6de8b9906773210bbbc84eb12701a3750698ca'
 ||($manifest['target_pending']??null)!==50||count($manifest['candidates']??[])!==148)
 throw new RuntimeException('invalid_pinned_candidate_manifest');
$pdo=\Celikom\Database\Connection::open($cfg);
$pdo->exec('START TRANSACTION READ ONLY');
$track=$pdo->prepare("SELECT id FROM tracks WHERE service='yandex' AND service_track_id=? LIMIT 1");
$repl=$pdo->prepare("SELECT r.id FROM track_replacements r JOIN tracks t ON t.id=r.track_id WHERE t.service='yandex' AND t.service_track_id=? LIMIT 1");
$req=$pdo->prepare("SELECT id FROM track_requests WHERE service='yandex' AND service_track_id=? LIMIT 1");
$tomb=$pdo->prepare("SELECT replacement_id FROM bulk_moderation_tombstones WHERE service='yandex' AND service_track_id=? LIMIT 1");
$same=$pdo->prepare("SELECT service_track_id FROM tracks WHERE service='yandex' AND LOWER(TRIM(artist))=LOWER(TRIM(?)) AND LOWER(TRIM(title))=LOWER(TRIM(?)) LIMIT 1");
$eligible=[];$rejected=[];$seenIds=[];$seenNames=[];
foreach($manifest['candidates'] as $c){
 $id=(string)($c['id']??'');
 if(!preg_match('/^[1-9][0-9]{0,19}$/D',$id)||isset($seenIds[$id]))throw new RuntimeException('invalid_or_duplicate_candidate_id');
 $seenIds[$id]=true;$artist=(string)($c['artist']??'');$title=(string)($c['title']??'');
 $name=mb_strtolower(trim($artist).'|'.trim($title),'UTF-8');
 $track->execute([$id]);$a=$track->fetchColumn();
 $repl->execute([$id]);$b=$repl->fetchColumn();
 $req->execute([$id]);$d=$req->fetchColumn();
 $tomb->execute([$id]);$e=$tomb->fetchColumn();
 $same->execute([$artist,$title]);$f=$same->fetchColumn();
 $why='';$other=null;
 if($a!==false||$b!==false)$why='track_exists';
 elseif($d!==false)$why='request_exists';
 elseif($e!==false)$why='previously_removed';
 elseif($f!==false){$why='matching_artist_title_in_catalogue';$other=(string)$f;}
 elseif(isset($seenNames[$name])){$why='duplicate_artist_title_in_source_batch';$other=$seenNames[$name];}
 if($why!=='')$rejected[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'reason'=>$why,'other_id'=>$other];
 else{$eligible[]=$c;$seenNames[$name]=$id;}
}
$pdo->rollBack();
$inspector=new \Celikom\Application\Mp3Inspector();
$selected=[];$technical=[];$ips=['185.199.108.133','185.199.109.133','185.199.110.133','185.199.111.133'];
foreach($eligible as $entry){
 if(count($selected)>=50)break;
 $id=(string)$entry['id'];$artist=trim((string)$entry['artist']);$title=trim((string)$entry['title']);
 $size=$entry['size']??0;$blob=$entry['blob']??'';$repo=$entry['repo']??'';$repoCommit=$entry['repo_commit']??'';
 if(!is_int($size)||$size<1024||$size>25000000){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'reason'=>'file_too_large_or_invalid_size'];continue;}
 if(!preg_match('/^FkCensorData_[0-9]{2}$/D',(string)$repo)||!preg_match('/^[a-f0-9]{40}$/D',(string)$repoCommit)||!preg_match('/^[a-f0-9]{40}$/D',(string)$blob)){
  $technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'reason'=>'invalid_pinned_source_reference'];continue;
 }
 $file=$stage.'/'.$id.'.mp3';$url='https://raw.githubusercontent.com/fcensor-data/'.$repo.'/'.$repoCommit.'/tracks/'.$id;
 $fetched=false;
 foreach($ips as $ip){
  if(is_file($file)||is_link($file))@unlink($file);
  $cmd='/usr/bin/curl --silent --show-error --fail --location --retry 1 --retry-all-errors --connect-timeout 10 --max-time 120 --resolve '
   .escapeshellarg('raw.githubusercontent.com:443:'.$ip).' --output '.escapeshellarg($file).' '.escapeshellarg($url).' 2>&1';
  $output=[];$rc=1;
  if(function_exists('exec'))exec($cmd,$output,$rc);
  if($rc===0){$fetched=true;break;}
 }
 if(!$fetched){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'reason'=>'source_fetch_failed'];if(is_file($file))@unlink($file);continue;}
 if(is_link($file)||!is_file($file)||realpath($file)!==$file||filesize($file)!==$size){
  $technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'reason'=>'source_size_mismatch'];@unlink($file);continue;
 }
 $git=hash_init('sha1');hash_update($git,'blob '.$size."\0");
 $fp=fopen($file,'rb');if(!$fp){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'reason'=>'source_unreadable'];@unlink($file);continue;}
 try{while(!feof($fp)){$buf=fread($fp,262144);if($buf===false)throw new RuntimeException('source_read_failed');if($buf!=='')hash_update($git,$buf);}}
 finally{fclose($fp);}
 if(!hash_equals((string)$blob,hash_final($git))){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'reason'=>'source_git_blob_mismatch'];@unlink($file);continue;}
 $mime=(new finfo(FILEINFO_MIME_TYPE))->file($file);$duration=$inspector->durationMs($file);
 if($mime!=='audio/mpeg'||$duration===null){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'reason'=>'mp3_inspector_rejected'];@unlink($file);continue;}
 $sourceDuration=$entry['duration_ms']??null;
 if($sourceDuration!==null&&(!is_int($sourceDuration)||abs($duration-$sourceDuration)>1500)){
  $technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'reason'=>'source_duration_mismatch'];@unlink($file);continue;
 }
 $sha=hash_file('sha256',$file);
 if(!is_string($sha)||!preg_match('/^[a-f0-9]{64}$/D',$sha)){ $technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'reason'=>'source_sha256_failed'];@unlink($file);continue; }
 $selected[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'size'=>$size,'blob'=>$blob,'duration_ms'=>$duration,
  'source_duration_ms'=>$sourceDuration,'sha256'=>$sha,'repo'=>$repo,'repo_commit'=>$repoCommit,'date'=>$entry['date']??''];
}
$rejected=array_merge($rejected,$technical);
$report=['schema'=>1,'source_commit'=>$manifest['source_commit'],'target_pending'=>50,'selected'=>$selected,'rejected'=>$rejected];
file_put_contents($stage.'/selected.json',json_encode($report,JSON_PRETTY_PRINT|JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR)."\n");
$fh=fopen($stage.'/rejected.csv','wb');
fputcsv($fh,['track_id','artist','title','reason','other_id','yandex_url']);
foreach($rejected as $r)fputcsv($fh,[$r['id']??'',$r['artist']??'',$r['title']??'',$r['reason']??'',$r['other_id']??'',isset($r['id'])?'https://music.yandex.ru/track/'.$r['id']:'']);
fclose($fh);
$out=['status'=>count($selected)===50?'PREPARED':'NOT_ENOUGH_VALID_FILES','scanned'=>count($seenIds),
 'eligible_count'=>count($eligible),'selected_count'=>count($selected),'rejected_count'=>count($rejected),
 'selected'=>array_map(static fn($e)=>['id'=>$e['id'],'artist'=>$e['artist'],'title'=>$e['title'],'date'=>$e['date']],$selected),
 'rejected'=>$rejected,'writes'=>0];
echo json_encode($out,JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR),PHP_EOL;
if(count($selected)!==50)exit(1);

CELIKOM_PREPARE
cat > "$stage/import.php" <<'CELIKOM_IMPORT'
<?php
declare(strict_types=1);
if(PHP_SAPI!=='cli'||$argc!==3)exit(2);
ini_set('display_errors','0');error_reporting(E_ALL);
$app=$argv[1];$stage=$argv[2];$pdo=null;$locked=false;$committed=false;$copied=[];
$dry=getenv('CELIKOM_BLUR_DRY_RUN')==='1';
try{
 if(realpath($stage)!==$stage||is_link($stage)||!preg_match('~^/srv/celikom/data/\\.celikom-music-50\\.[A-Za-z0-9]+$~D',$stage))
  throw new RuntimeException('unsafe_private_staging');
 if(realpath($app)!==$app||$app!=='/srv/celikom/app/staging-20261122'||!is_file($app.'/bootstrap.php')||!is_file($app.'/config/app.php'))
  throw new RuntimeException('unsafe_current_app');
 require_once $app.'/bootstrap.php';$cfg=require $app.'/config/app.php';
 if(($cfg['environment']??'')!=='production'||($cfg['storage_driver']??'')!=='local'
  ||realpath((string)$cfg['storage_path'])!=='/srv/celikom/data/candidate-20261124/audio')
  throw new RuntimeException('unexpected_live_storage');
 $manifest=json_decode(file_get_contents($stage.'/selected.json'),true,512,JSON_THROW_ON_ERROR);
 $entries=$manifest['selected']??null;
 if(!is_array($entries)||count($entries)!==50||($manifest['target_pending']??null)!==50
  ||($manifest['source_commit']??'')!=='4d6de8b9906773210bbbc84eb12701a3750698ca')
  throw new RuntimeException('invalid_exact_50_manifest');
 $pdo=\Celikom\Database\Connection::open($cfg);
 $lockId='celikom_music_pending_batch_v1';$lockQ=$pdo->prepare('SELECT GET_LOCK(?,15)');$lockQ->execute([$lockId]);
 if((int)$lockQ->fetchColumn()!==1)throw new RuntimeException('another_music_import_in_progress');$locked=true;
 $inspector=new \Celikom\Application\Mp3Inspector();$storage=new \Celikom\Storage\LocalStorageAdapter($cfg['storage_path']);
 $tested=[];$seen=[];$names=[];$totalSize=0;
 foreach($entries as $e){
  $id=(string)($e['id']??'');
  if(!preg_match('/^[1-9][0-9]{0,19}$/D',$id)||isset($seen[$id]))throw new RuntimeException('invalid_or_repeated_track_id');
  $seen[$id]=true;$artist=$e['artist']??null;$title=$e['title']??null;
  if(!is_string($artist)||!is_string($title)||trim($artist)===''||trim($title)===''||mb_strlen($artist)>240||mb_strlen($title)>240)
   throw new RuntimeException('invalid_source_label_'.$id);
  $name=mb_strtolower(trim($artist).'|'.trim($title),'UTF-8');
  if(isset($names[$name]))throw new RuntimeException('duplicate_title_in_selected_batch_'.$id);$names[$name]=true;
  $size=$e['size']??0;$blob=$e['blob']??'';$sha=$e['sha256']??'';
  if(!is_int($size)||$size<1024||$size>25000000||!preg_match('/^[a-f0-9]{40}$/D',(string)$blob)||!preg_match('/^[a-f0-9]{64}$/D',(string)$sha))
   throw new RuntimeException('invalid_source_hash_or_size_'.$id);
  $file=$stage.'/'.$id.'.mp3';
  if(is_link($file)||!is_file($file)||realpath($file)!==$file||filesize($file)!==$size)throw new RuntimeException('source_missing_or_size_'.$id);
  $git=hash_init('sha1');hash_update($git,'blob '.$size."\0");$fp=fopen($file,'rb');
  if(!$fp)throw new RuntimeException('source_unreadable_'.$id);
  try{while(!feof($fp)){$buf=fread($fp,262144);if($buf===false)throw new RuntimeException('source_read_failed_'.$id);if($buf!=='')hash_update($git,$buf);}}
  finally{fclose($fp);}
  if(!hash_equals((string)$blob,hash_final($git)))throw new RuntimeException('source_git_blob_mismatch_'.$id);
  $mime=(new finfo(FILEINFO_MIME_TYPE))->file($file);$duration=$inspector->durationMs($file);
  if($mime!=='audio/mpeg'||$duration===null||abs($duration-(int)$e['duration_ms'])>1500)
   throw new RuntimeException('source_mp3_validation_'.$id);
  $srcDur=$e['source_duration_ms']??null;
  if($srcDur!==null&&abs($duration-(int)$srcDur)>1500)throw new RuntimeException('source_duration_mismatch_'.$id);
  $actualSha=hash_file('sha256',$file);
  if(!is_string($actualSha)||!hash_equals((string)$sha,$actualSha))throw new RuntimeException('source_sha256_mismatch_'.$id);
  $key='audio/'.substr($sha,0,2).'/'.$sha.'.mp3';
  $tested[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'size'=>$size,'file'=>$file,'sha'=>$sha,'key'=>$key,'duration'=>$duration];
  $totalSize+=$size;
 }
 $free=disk_free_space($cfg['storage_path']);
 if($free===false||$free<$totalSize+100000000)throw new RuntimeException('private_storage_capacity_insufficient');
 $findTrack=$pdo->prepare("SELECT id FROM tracks WHERE service='yandex' AND service_track_id=? LIMIT 1 FOR UPDATE");
 $findReq=$pdo->prepare("SELECT id FROM track_requests WHERE service='yandex' AND service_track_id=? LIMIT 1 FOR UPDATE");
 $findRemoved=$pdo->prepare("SELECT replacement_id FROM bulk_moderation_tombstones WHERE service='yandex' AND service_track_id=? LIMIT 1");
 $findSame=$pdo->prepare("SELECT service_track_id FROM tracks WHERE service='yandex' AND LOWER(TRIM(artist))=LOWER(TRIM(?)) AND LOWER(TRIM(title))=LOWER(TRIM(?)) LIMIT 1 FOR UPDATE");
 $findAsset=$pdo->prepare('SELECT id,storage_key,mime_type,size_bytes,duration_ms FROM audio_assets WHERE sha256=? LIMIT 1 FOR UPDATE');
 $insertTrack=$pdo->prepare("INSERT INTO tracks(service,service_track_id,artist,title,album,duration_ms) VALUES ('yandex',?,?,?,?,?)");
 $insertAsset=$pdo->prepare("INSERT INTO audio_assets(storage_driver,storage_key,sha256,mime_type,size_bytes,duration_ms) VALUES('local',?,?,'audio/mpeg',?,?)");
 $insertReplacement=$pdo->prepare("INSERT INTO track_replacements(track_id,audio_asset_id,status,is_active,uploaded_by_user_id) VALUES(?,?,'pending',0,NULL)");
 $pdo->beginTransaction();$records=[];$new=[];
 foreach($tested as $item){
  $id=$item['id'];
  $findTrack->execute([$id]);if($findTrack->fetchColumn()!==false)throw new DomainException('track_exists_'.$id);
  $findReq->execute([$id]);if($findReq->fetchColumn()!==false)throw new DomainException('request_exists_'.$id);
  $findRemoved->execute([$id]);if($findRemoved->fetchColumn()!==false)throw new DomainException('previously_removed_'.$id);
  $findSame->execute([$item['artist'],$item['title']]);if($findSame->fetchColumn()!==false)throw new DomainException('title_exists_other_track_'.$id);
  $findAsset->execute([$item['sha']]);$asset=$findAsset->fetch(PDO::FETCH_ASSOC);
  if($asset&&($asset['storage_key']!==$item['key']||$asset['mime_type']!=='audio/mpeg'
    ||(int)$asset['size_bytes']!==$item['size']||abs((int)$asset['duration_ms']-$item['duration'])>1500))
   throw new DomainException('audio_asset_hash_conflict_'.$id);
  if($dry){$new[]=['id'=>$id,'replacement_id'=>0];continue;}
  if(!$storage->exists($item['key'])){
   $f=fopen($item['file'],'rb');if(!$f)throw new RuntimeException('mp3_open_error_'.$id);
   try{$storage->put($item['key'],$f);$copied[$item['key']]=$item['sha'];}
   finally{fclose($f);}
  }
  if($storage->getSize($item['key'])!==$item['size']||$storage->getMimeType($item['key'])!=='audio/mpeg')
   throw new RuntimeException('private_audio_not_matching_'.$id);
  $stream=$storage->openStream($item['key']);
  try{$h=hash_init('sha256');hash_update_stream($h,$stream);}
  finally{fclose($stream);}
  if(!hash_equals($item['sha'],hash_final($h)))throw new RuntimeException('private_audio_digest_mismatch_'.$id);
  if($asset)$assetId=(int)$asset['id'];
  else{$insertAsset->execute([$item['key'],$item['sha'],$item['size'],$item['duration']]);$assetId=(int)$pdo->lastInsertId();}
  $insertTrack->execute([$id,$item['artist'],$item['title'],'',$item['duration']]);$trackId=(int)$pdo->lastInsertId();
  $insertReplacement->execute([$trackId,$assetId]);$records[]=['id'=>$id,'replacement_id'=>(int)$pdo->lastInsertId()];
 }
 if($dry){
  $pdo->rollBack();
  echo json_encode(['status'=>'DRY_RUN_PASS','verified_files'=>50,'possible_new'=>count($new),'writes'=>0,
   'approved'=>0,'active'=>0,'rights_confirmed'=>false],JSON_UNESCAPED_UNICODE|JSON_THROW_ON_ERROR),PHP_EOL;
 }else{
  $pdo->commit();$committed=true;
  $post=$pdo->prepare("SELECT r.id,r.status,r.is_active FROM track_replacements r JOIN tracks t ON t.id=r.track_id WHERE t.service='yandex' AND t.service_track_id=? ORDER BY r.id DESC LIMIT 1");
  foreach($records as $row){
   $post->execute([$row['id']]);$actual=$post->fetch(PDO::FETCH_ASSOC);
   if(!$actual||$actual['status']!=='pending'||(int)$actual['is_active']!==0||(int)$actual['id']!==$row['replacement_id'])
    throw new RuntimeException('postcommit_pending_mismatch_'.$row['id']);
  }
  echo json_encode(['status'=>'PASS','requested'=>50,'new_pending'=>count($records),'approved'=>0,'active'=>0,
   'rights_confirmed'=>false,'bytes'=>$totalSize,'records'=>$records],JSON_UNESCAPED_UNICODE|JSON_THROW_ON_ERROR),PHP_EOL;
 }
}catch(Throwable $e){
 if($pdo instanceof PDO&&$pdo->inTransaction())$pdo->rollBack();
 if(!$committed&&isset($storage)&&$storage instanceof \Celikom\Storage\LocalStorageAdapter){
  foreach($copied as $key=>$sha){
   try{$q=$pdo->prepare('SELECT id FROM audio_assets WHERE sha256=? LIMIT 1');$q->execute([$sha]);
    if($q->fetchColumn()===false)$storage->delete($key);
   }catch(Throwable){}
  }
 }
 fwrite(STDERR,'BATCH50_IMPORT_REFUSED: '.$e->getMessage().PHP_EOL);exit(1);
}finally{
 if($locked&&$pdo instanceof PDO){try{$s=$pdo->prepare('SELECT RELEASE_LOCK(?)');$s->execute([$lockId]);}catch(Throwable){}}
}

CELIKOM_IMPORT
cat > "$stage/verify.php" <<'CELIKOM_VERIFY'
<?php
declare(strict_types=1);
if(PHP_SAPI!=='cli'||$argc!==3)exit(2);
ini_set('display_errors','0');
$app=$argv[1];$stage=$argv[2];$pdo=null;
try{
 if(realpath($stage)!==$stage||is_link($stage)||!preg_match('~^/srv/celikom/data/\\.celikom-music-50\\.[A-Za-z0-9]+$~D',$stage))
  throw new RuntimeException('unsafe_private_staging');
 require_once $app.'/bootstrap.php';$cfg=require $app.'/config/app.php';
 if(($cfg['environment']??'')!=='production'||realpath((string)$cfg['storage_path'])!=='/srv/celikom/data/candidate-20261124/audio')
  throw new RuntimeException('unexpected_live_configuration');
 $plan=json_decode(file_get_contents($stage.'/selected.json'),true,512,JSON_THROW_ON_ERROR);
 $entries=$plan['selected']??null;
 if(!is_array($entries)||count($entries)!==50||($plan['target_pending']??null)!==50
  ||($plan['source_commit']??'')!=='4d6de8b9906773210bbbc84eb12701a3750698ca')
  throw new RuntimeException('invalid_verification_manifest');
 $pdo=\Celikom\Database\Connection::open($cfg);$store=new \Celikom\Storage\LocalStorageAdapter($cfg['storage_path']);
 $pdo->exec('START TRANSACTION READ ONLY');
 $catalogue=(new \Celikom\Application\ReplacementCatalogueService($pdo))->snapshot();
 $listed=[];foreach(($catalogue['tracks']??[]) as $item)$listed[(string)$item['track_id']]=true;
 $q=$pdo->prepare("SELECT t.artist,t.title,r.id,r.status,r.is_active,r.approved_at,r.approved_by_admin_id,r.disabled_at,
  (SELECT COUNT(*) FROM track_replacements other WHERE other.track_id=t.id) AS total_versions,
  a.storage_driver,a.storage_key,a.sha256,a.size_bytes,a.mime_type,a.duration_ms
  FROM tracks t JOIN track_replacements r ON r.track_id=t.id JOIN audio_assets a ON a.id=r.audio_asset_id
  WHERE t.service='yandex' AND t.service_track_id=? ORDER BY r.id");
 $issues=[];$records=[];$bytes=0;$seen=[];
 foreach($entries as $e){
  $id=(string)$e['id'];if(isset($seen[$id]))throw new RuntimeException('duplicate_selected_id');$seen[$id]=true;
  $q->execute([$id]);$found=$q->fetchAll(PDO::FETCH_ASSOC);
  if(count($found)!==1){$issues[]=['id'=>$id,'reason'=>'missing_or_multiple_replacements'];continue;}
  $r=$found[0];
  if($r['status']!=='pending'||(int)$r['is_active']!==0||$r['approved_at']!==null||$r['approved_by_admin_id']!==null||$r['disabled_at']!==null
    ||(int)$r['total_versions']!==1){$issues[]=['id'=>$id,'reason'=>'not_single_unapproved_pending'];continue;}
  if(isset($listed[$id])){$issues[]=['id'=>$id,'reason'=>'present_in_active_catalogue'];continue;}
  if($r['artist']!==$e['artist']||$r['title']!==$e['title']||$r['storage_driver']!=='local'||$r['mime_type']!=='audio/mpeg'
    ||(int)$r['size_bytes']!==(int)$e['size']||abs((int)$r['duration_ms']-(int)$e['duration_ms'])>1500
    ||!hash_equals((string)$e['sha256'],(string)$r['sha256'])
    ||!preg_match('~^audio/[a-f0-9]{2}/[a-f0-9]{64}\\.mp3$~D',(string)$r['storage_key'])
    ||!$store->exists((string)$r['storage_key'])||$store->getSize((string)$r['storage_key'])!==(int)$r['size_bytes']
    ||$store->getMimeType((string)$r['storage_key'])!=='audio/mpeg'){
    $issues[]=['id'=>$id,'reason'=>'private_audio_or_metadata_mismatch'];continue;
  }
  $stream=$store->openStream((string)$r['storage_key']);
  try{$h=hash_init('sha256');hash_update_stream($h,$stream);}
  finally{fclose($stream);}
  if(!hash_equals((string)$r['sha256'],hash_final($h))){$issues[]=['id'=>$id,'reason'=>'private_audio_digest_mismatch'];continue;}
  $bytes+=(int)$r['size_bytes'];$records[]=['track_id'=>$id,'replacement_id'=>(int)$r['id']];
 }
 $pdo->rollBack();
 $out=['status'=>'LIVE50_PENDING_VERIFIED','checked'=>count($entries),'pending_count'=>count($records),
  'files_verified'=>count($records),'bytes_verified'=>$bytes,'automatic_approvals'=>0,'active'=>0,
  'rights_confirmed_by_import'=>false,'writes'=>0,'issues'=>$issues,'records'=>$records,
  'pass'=>count($records)===50&&!$issues];
 echo json_encode($out,JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR),PHP_EOL;
 if(!$out['pass'])exit(1);
}catch(Throwable $e){
 if($pdo instanceof PDO&&$pdo->inTransaction())$pdo->rollBack();
 fwrite(STDERR,'LIVE50_AUDIT_REFUSED: '.$e->getMessage().PHP_EOL);exit(2);
}

CELIKOM_VERIFY
chown -R www-data:www-data "$stage"
chmod 600 "$stage/candidates.json" "$stage/prepare.php" "$stage/import.php" "$stage/verify.php"
php -l "$stage/prepare.php"
php -l "$stage/import.php"
php -l "$stage/verify.php"
runuser -u www-data -- php "$stage/prepare.php" "$APP" "$stage" | tee "$stage/prepare-output.json"
python3 - "$stage/prepare-output.json" <<'PY'
import json,sys
j=json.load(open(sys.argv[1],encoding="utf-8"))
if j.get("status")!="PREPARED" or j.get("selected_count")!=50 or j.get("writes")!=0:
    raise SystemExit("CELIKOM_MUSIC_PREPARE_REFUSED")
print("CELIKOM_MUSIC_PREPARE_OK",j["selected_count"],"selected",j["rejected_count"],"rejected")
PY
runuser -u www-data -- env CELIKOM_BLUR_DRY_RUN=1 php "$stage/import.php" "$APP" "$stage" | tee "$stage/dry-run.json"
python3 - "$stage/dry-run.json" <<'PY'
import json,sys
j=json.load(open(sys.argv[1],encoding="utf-8"))
if j.get("status")!="DRY_RUN_PASS" or j.get("possible_new")!=50 or j.get("writes")!=0 or j.get("approved")!=0 or j.get("active")!=0:
    raise SystemExit("CELIKOM_MUSIC_DRY_RUN_REFUSED")
print("CELIKOM_MUSIC_DRY_RUN_OK")
PY
runuser -u www-data -- php "$stage/import.php" "$APP" "$stage" | tee "$stage/import-result.json"
python3 - "$stage/import-result.json" <<'PY'
import json,sys
j=json.load(open(sys.argv[1],encoding="utf-8"))
if j.get("status")!="PASS" or j.get("requested")!=50 or j.get("new_pending")!=50 or j.get("approved")!=0 or j.get("active")!=0 or j.get("rights_confirmed") is not False:
    raise SystemExit("CELIKOM_MUSIC_IMPORT_RESULT_REFUSED")
print("CELIKOM_MUSIC_IMPORT_COMMITTED",j["new_pending"],"pending")
PY
runuser -u www-data -- php "$stage/verify.php" "$APP" "$stage" | tee "$stage/verify-result.json"
python3 - "$stage/prepare-output.json" "$stage/import-result.json" "$stage/verify-result.json" <<'PY'
import json,sys
p=json.load(open(sys.argv[1],encoding="utf-8"))
i=json.load(open(sys.argv[2],encoding="utf-8"))
v=json.load(open(sys.argv[3],encoding="utf-8"))
if v.get("status")!="LIVE50_PENDING_VERIFIED" or v.get("pending_count")!=50 or v.get("files_verified")!=50 or not v.get("pass") or v.get("active")!=0:
    raise SystemExit("CELIKOM_MUSIC_LIVE_VERIFY_FAILED")
print("CELIKOM_MUSIC_BATCH_RESULT",json.dumps({
 "status":"PASS","selected":p.get("selected"),"rejected":p.get("rejected"),
 "new_pending":i.get("new_pending"),"replacement_records":i.get("records"),
 "verified":v.get("pending_count"),"files_verified":v.get("files_verified"),
 "approved":i.get("approved"),"active":i.get("active"),"rights_confirmed":i.get("rights_confirmed")
},ensure_ascii=False,separators=(",",":")))
PY
echo CELIKOM_MUSIC_BATCH_50_IMPORTED_AND_VERIFIED
