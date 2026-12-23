#!/bin/bash
# A1-509 read-only discovery of the Floki mirror sync mechanism.
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
echo "A1_509_MIRROR_TIMERS_BEGIN"
/usr/bin/systemctl list-timers --all --no-legend --no-pager | /usr/bin/grep -Ei 'mirror|github|forgejo|git' || true
echo "A1_509_MIRROR_TIMERS_END"
echo "A1_509_MIRROR_SERVICES_BEGIN"
/usr/bin/systemctl list-units --all --type=service --no-legend --no-pager | /usr/bin/grep -Ei 'mirror|github|forgejo|git' || true
echo "A1_509_MIRROR_SERVICES_END"
echo "A1_509_MIRROR_UNIT_FILES_BEGIN"
/usr/bin/find /etc/systemd/system /usr/lib/systemd/system -maxdepth 2 -type f \( -iname '*mirror*' -o -iname '*github*' -o -iname '*forgejo*' \) -printf '%p\n' 2>/dev/null | /usr/bin/sort
echo "A1_509_MIRROR_UNIT_FILES_END"
echo "A1_509_MIRROR_HOME_BEGIN"
/usr/bin/find /home/celikom-mirror -maxdepth 2 -mindepth 1 -printf '%y %p\n' 2>/dev/null | /usr/bin/sort | /usr/bin/head -n 40
echo "A1_509_MIRROR_HOME_END"
