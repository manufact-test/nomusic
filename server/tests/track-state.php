<?php

declare(strict_types=1);
require dirname(__DIR__) . '/bootstrap.php';
// Contract policy matrix without credentials or a database; SQL is exercised by the HTTP probe.
final class StateContractStatement extends PDOStatement
{
    public function __construct(private mixed $value) {}
    public function execute(?array $params = null): bool { return true; }
    public function fetchColumn(int $column = 0): mixed { return $this->value ?: false; }
}
final class StateContractConnection extends PDO
{
    public function __construct(private array $values) {}
    public function prepare(string $query, array $options = []): PDOStatement|false
    { return new StateContractStatement(array_shift($this->values)); }
}
$count=0;
foreach (['none','pending','approved'] as $audio) foreach (['none','pending','reviewed','rejected'] as $proposal) {
    $pdo = new StateContractConnection([$audio === 'none' ? false : $audio, $proposal === 'none' ? false : $proposal]);
    $state = (new Celikom\Application\TrackUploadStatusService($pdo))->state('yandex','12345');
    $effective = $proposal === 'rejected' ? 'none' : $proposal;
    $expected = ['status'=>$audio,'request_status'=>$effective,
        'state'=>$audio!=='none'?$audio:($effective==='pending'?'requested':$effective),
        'can_suggest'=>$audio==='none'&&$effective==='none','can_upload'=>$audio==='none'];
    if ($state !== $expected) throw new RuntimeException('Track state contract mismatch');
    ++$count;
}
echo 'TRACK_STATE_CONTRACT_MATRIX_PASS ' . $count . "\n";
