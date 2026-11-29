#!/bin/bash
set -Eeuo pipefail
# Windows release dispatch investigation. Read-only; never restart shared runners,
# kill workers, change permissions, or inspect credentials.
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
guard=/usr/local/sbin/celikom-windows-runner-dispatch-guard.py
[[ $(id -u) == 0 && -f "$guard" && ! -L "$guard" && $(stat -c '%u:%a' "$guard") == 0:600 ]]
echo WINDOWS_FLOKI_DISPATCH_DIAGNOSTIC_BEGIN
systemctl show celikom-ci-runner.service celikom-ci-runner2.service -p Id -p ActiveState -p SubState -p MainPID -p ExecMainStartTimestamp
systemctl show celikom-windows-runner-dispatch-guard.timer -p ActiveState -p LastTriggerUSec -p NextElapseUSecRealtime
journalctl -u celikom-windows-runner-dispatch-guard.service --since '100 minutes ago' --no-pager -o cat | grep -E '^CELIKOM_WINDOWS_RUNNER_GUARD (runner=celikom-floki-ci0[12] |dry_run )' | tail -n 100 || true
python3 "$guard" --max-event-age 7200
python3 - "$guard" <<'PY'
import importlib.util, sys, time, datetime as dt
from pathlib import Path
spec=importlib.util.spec_from_file_location('runner_guard_diagnostic', sys.argv[1])
m=importlib.util.module_from_spec(spec)
sys.modules[spec.name]=m
spec.loader.exec_module(m)
now=time.time()
def kind(value):
    if not value: return 'unknown'
    s=value.lower()
    if 'android' in s or 'a1' in s: return 'android'
    if 'publish_floki.stage' in s or 'windows-stable' in s: return 'windows_publish'
    if 'crossbuild' in s: return 'windows_build'
    if 'windows' in s: return 'windows_other'
    if 'ci' in s: return 'ci_other'
    return 'other'
for runner in m.RUNNERS:
    processes=m.read_process_table()
    listeners=[p for p in processes if p.comm=='Runner.Listener' and m.process_matches_runner(p.pid,runner.root)]
    workers=[p for p in processes if p.comm=='Runner.Worker' and m.process_matches_runner(p.pid,runner.root)]
    print('RUNNER_PROCESS_STATE',runner.name,'listeners',len(listeners),'workers',len(workers))
    diag=runner.root/'_diag'
    if not diag.is_dir() or diag.is_symlink(): continue
    paths=sorted((p for p in diag.glob('Runner_*.log') if p.is_file() and not p.is_symlink()),key=lambda p:p.stat().st_mtime)
    lines=[]
    for p in paths[-12:]:
        if p.stat().st_size>64*1024*1024: continue
        lines.extend(p.read_text(encoding='utf-8',errors='replace').splitlines()[-200000:])
    for e in m.parse_dispatch_events(lines):
        if now-e.timestamp>7200: continue
        print('RUNNER_DISPATCH_EVENT',runner.name,dt.datetime.fromtimestamp(e.timestamp,dt.timezone.utc).isoformat(),
              'old',kind(e.old_orchestration),'new',kind(e.new_orchestration),
              'old_started',e.old_started,'old_completed',e.old_completed,
              'new_started',e.new_started,'newer_request',e.newer_job_request_after_event)
    # Output only fixed event labels, never raw listener messages/JWTs/URLs.
    for line in lines:
        for pattern,label in ((m.JOB_REQUEST_RE,'received'),(m.ORCHESTRATION_RE,'orchestration'),(m.RUNNING_RE,'running'),(m.COMPLETED_RE,'completed'),(m.CANCEL_RE,'dispatch_cancel')):
            match=pattern.search(line)
            if not match or now-m.parse_log_time(match.group('ts'))>4800: continue
            fields=match.groupdict()
            print('RUNNER_EVENT',runner.name,fields['ts'],label,
                  kind(fields.get('orchestration') or fields.get('name')),fields.get('result') or '')
            break
print('WINDOWS_FLOKI_DISPATCH_DIAGNOSTIC_END')
PY
