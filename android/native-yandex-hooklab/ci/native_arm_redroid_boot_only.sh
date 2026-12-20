#!/usr/bin/env bash
# Real ARM64 Linux -> containerized Android 13. NO user APK, Yandex or accounts.
# Only disposable GitHub Actions ARM VM; no phone/cloud account connection.
set -euo pipefail

if [ "${GITHUB_ACTIONS:-}" != "true" ] || [ "$(uname -m)" != "aarch64" ]; then
  echo '{"result":"NOT_DISPOSABLE_ARM64_CI","android_started":false}'
  exit 2
fi
if [ "$(getconf PAGESIZE)" != "4096" ]; then
  echo '{"result":"UNSUPPORTED_HOST_PAGE_SIZE","android_started":false}'
  exit 2
fi

# Read the host kernel feature config before spending time on a guest boot.
host_kernel="$(uname -r)"
host_docker="$(docker version --format '{{.Server.Version}}' 2>/dev/null || echo unavailable)"
kernel_config="/boot/config-$host_kernel"
if [ ! -r "$kernel_config" ] && [ -r /proc/config.gz ]; then
  kernel_config="$RUNNER_TEMP/a1-405-host-kernel-config"
  zcat /proc/config.gz > "$kernel_config"
fi
config_flag() {
  local key="$1"
  if [ ! -r "$kernel_config" ]; then
    printf 'unknown'
  elif grep -Eq "^$key=(y|m)$" "$kernel_config"; then
    printf 'true'
  else
    printf 'false'
  fi
}
host_binder_ipc="$(config_flag CONFIG_ANDROID_BINDER_IPC)"
host_binderfs_config="$(config_flag CONFIG_ANDROID_BINDERFS)"
host_ipv6="$(config_flag CONFIG_IPV6)"
host_compat="$(config_flag CONFIG_COMPAT)"
host_compat_32bit_time="$(config_flag CONFIG_COMPAT_32BIT_TIME)"
host_dmabuf_heaps_system="$(config_flag CONFIG_DMABUF_HEAPS_SYSTEM)"
host_ion="$(config_flag CONFIG_ION)"
host_ashmem="$(config_flag CONFIG_ASHMEM)"
sudo modprobe binder_linux devices=binder,hwbinder,vndbinder >/dev/null 2>&1
host_binderfs=false
if grep -Fq binder /proc/filesystems; then host_binderfs=true; fi
missing_kernel_features=()
for feature in CONFIG_ANDROID_BINDER_IPC CONFIG_ANDROID_BINDERFS CONFIG_IPV6 CONFIG_COMPAT CONFIG_COMPAT_32BIT_TIME; do
  case "$feature" in
    CONFIG_ANDROID_BINDER_IPC) value="$host_binder_ipc" ;;
    CONFIG_ANDROID_BINDERFS) value="$host_binderfs_config" ;;
    CONFIG_IPV6) value="$host_ipv6" ;;
    CONFIG_COMPAT) value="$host_compat" ;;
    CONFIG_COMPAT_32BIT_TIME) value="$host_compat_32bit_time" ;;
  esac
  if [ "$value" = "false" ]; then missing_kernel_features+=("$feature"); fi
done
if [ "$host_dmabuf_heaps_system" = "false" ] && [ "$host_ion" = "false" ]; then
  missing_kernel_features+=("CONFIG_DMABUF_HEAPS_SYSTEM_OR_ION")
fi
missing_features_csv="$(IFS=,; echo "${missing_kernel_features[*]}")"
kernel_config_available=false
if [ -r "$kernel_config" ]; then kernel_config_available=true; fi
echo "{\"result\":\"NATIVE_ARM_HOST_PROFILE\",\"kernel\":\"$host_kernel\",\"docker_server\":\"$host_docker\",\"page_size\":4096,\"kernel_config_available\":$kernel_config_available,\"binder_ipc\":\"$host_binder_ipc\",\"binderfs_config\":\"$host_binderfs_config\",\"binderfs_mounted_support\":$host_binderfs,\"ipv6\":\"$host_ipv6\",\"compat\":\"$host_compat\",\"compat_32bit_time\":\"$host_compat_32bit_time\",\"dmabuf_heaps_system\":\"$host_dmabuf_heaps_system\",\"ion\":\"$host_ion\",\"ashmem_optional\":\"$host_ashmem\",\"missing_required_features\":\"$missing_features_csv\"}"
if [ "$host_binderfs" != "true" ] || [ "${#missing_kernel_features[@]}" -gt 0 ]; then
  echo "{\"result\":\"NATIVE_ARM_HOST_KERNEL_FEATURES_INCOMPLETE\",\"android_started\":false,\"binderfs\":$host_binderfs,\"missing_required_features\":\"$missing_features_csv\"}"
  exit 2
fi
sudo mkdir -p /dev/binderfs
sudo mount -t binder binder /dev/binderfs
test -c /dev/binderfs/binder-control
# Some GitHub ARM hosts already have binder_linux loaded without the module
# devices= parameter. A fresh binderfs mount then contains ONLY binder-control.
# Provision the three normal Android binder devices using the kernel's signed
# BINDER_CTL_ADD ABI; abort if any device cannot be created. No boot bypass.
sudo python3 - <<'PY'
import fcntl
import os
import pathlib
import stat
import struct
root = pathlib.Path("/dev/binderfs")
ctl = root / "binder-control"
# include/uapi/linux/android/binderfs.h: struct binderfs_device
# char name[256]; u32 major; u32 minor; _IOWR('b', 1, struct ...)
BINDER_CTL_ADD = 0xC1086201
names = ("binder", "hwbinder", "vndbinder")
for name in names:
    device = root / name
    if device.exists():
        if not stat.S_ISCHR(device.stat().st_mode):
            raise SystemExit("BINDERFS_NOT_CHARACTER_DEVICE")
        continue
    fd = os.open(ctl, os.O_RDONLY | os.O_CLOEXEC)
    try:
        arg = bytearray(struct.pack("256sII", name.encode("ascii"), 0, 0))
        fcntl.ioctl(fd, BINDER_CTL_ADD, arg, True)
    finally:
        os.close(fd)
    if not device.exists() or not stat.S_ISCHR(device.stat().st_mode):
        raise SystemExit("BINDERFS_DEVICE_CREATE_FAILED")
print('{"result":"NATIVE_ARM64_BINDERFS_DEVICES_READY","binder":true,"hwbinder":true,"vndbinder":true}')
PY
for device in binder hwbinder vndbinder; do
  test -c "/dev/binderfs/$device"
done
docker info >/dev/null
echo '{"result":"NATIVE_ARM64_BINDERFS_READY","page_size":4096,"vendor_apk_downloaded":false}'

# Source: redroid 13 multi-arch official Docker manifest. Pinned by digest.
image="redroid/redroid@sha256:41e5f0c1ff27a4a474c474e5595168cedf6c40fc5dd102c5617f48c80f511e9e"
docker pull --platform linux/arm64 "$image" >/dev/null
arch="$(docker image inspect "$image" --format '{{.Architecture}}')"
if [ "$arch" != "arm64" ]; then
  echo '{"result":"CONTAINER_IMAGE_ARCH_NOT_ARM64","android_started":false}'
  exit 2
fi
# One clean boot attempt only. Repeating the same failing guest without a
# changed host prerequisite would add noise rather than evidence.
# Re-used guest, downgraded signature checks or fake Android passes forbidden.
# No publisher or user APK exists in this throwaway guest.
boot=false
docker rm -f celikom-native-arm-android13 >/dev/null 2>&1 || true
for boot_attempt in 1; do
  mkdir -p "$RUNNER_TEMP/celikom-redroid-data"
  ports=(-p 127.0.0.1:5555:5555)
  if [ "${CELIKOM_FRIDA_PORT_FORWARD:-0}" = "1" ]; then
    ports+=(-p 127.0.0.1:27042:27042)
  fi
  runerr="$(mktemp "$RUNNER_TEMP/celikom-a1-redroid-runerr.XXXXXX")"
  dmesg_before="$RUNNER_TEMP/celikom-a1-redroid-dmesg-before-$boot_attempt.txt"
  dmesg_after="$RUNNER_TEMP/celikom-a1-redroid-dmesg-after-$boot_attempt.txt"
  dmesg_delta="$RUNNER_TEMP/celikom-a1-redroid-dmesg-delta-$boot_attempt.txt"
  : > "$dmesg_before"
  sudo dmesg --color=never > "$dmesg_before" 2>/dev/null || true
  dmesg_before_lines="$(wc -l < "$dmesg_before" | tr -d ' ')"
  boot_reason="GUEST_BOOT_COMPLETION_TIMEOUT"
  # Do NOT emit raw Docker/Android logs; only fixed, bounded reason categories.
  # Keep a failed container for classification, then destroy it before retry.
  if docker run -itd --privileged \
      --name celikom-native-arm-android13 \
      --network bridge \
      "${ports[@]}" \
      --mount type=bind,source=/dev/binderfs,target=/dev/binderfs \
      --mount type=bind,source="$RUNNER_TEMP/celikom-redroid-data",target=/data \
      "$image" androidboot.use_memfd=1 androidboot.redroid_gpu_mode=guest >/dev/null 2>"$runerr"; then
    for attempt in $(seq 1 90); do
      if ! docker inspect celikom-native-arm-android13 \
          --format '{{.State.Running}}' 2>/dev/null | grep -q '^true$'; then
        boot_reason="GUEST_EXITED_BEFORE_BOOT"
        break
      fi
      state="$(docker exec celikom-native-arm-android13 getprop sys.boot_completed 2>/dev/null || true)"
      if [ "$state" = "1" ]; then
        boot=true
        break
      fi
      sleep 3
    done
  else
    boot_reason="DOCKER_RUN_UNCLASSIFIED_FAILURE"
    if grep -qiE 'address already in use|port is already allocated|bind.*failed' "$runerr"; then
      boot_reason="DOCKER_PORT_CONFLICT"
    elif grep -qiE 'operation not permitted|permission denied|not permitted|OCI runtime create' "$runerr"; then
      boot_reason="DOCKER_RUNTIME_PERMISSION_OR_OCI"
    elif grep -qiE 'mount|not a directory|no such file or directory' "$runerr"; then
      boot_reason="DOCKER_MOUNT_OR_BINDERFS"
    elif grep -qiE 'already in use by container|Conflict.*container name' "$runerr"; then
      boot_reason="DOCKER_CONTAINER_NAME_CONFLICT"
    fi
  fi
  rm -f -- "$runerr"
  if [ "$boot" = true ]; then break; fi
  exit_code="$(docker inspect celikom-native-arm-android13 --format '{{.State.ExitCode}}' 2>/dev/null || true)"
  if ! [[ "$exit_code" =~ ^[0-9]{1,3}$ ]]; then exit_code=999; fi
  # Capture the disposable guest's own exit metadata and bounded boot log.
  # Never infer the guest cause from host-wide dmesg: it can contain unrelated noise.
  log_signal="ANDROID_BOOT_LOG_UNCLASSIFIED"
  oom_killed="$(docker inspect celikom-native-arm-android13 --format '{{.State.OOMKilled}}' 2>/dev/null || true)"
  state_error="$(docker inspect celikom-native-arm-android13 --format '{{.State.Error}}' 2>/dev/null || true)"
  state_status="$(docker inspect celikom-native-arm-android13 --format '{{.State.Status}}' 2>/dev/null || true)"
  state_started="$(docker inspect celikom-native-arm-android13 --format '{{.State.StartedAt}}' 2>/dev/null || true)"
  state_finished="$(docker inspect celikom-native-arm-android13 --format '{{.State.FinishedAt}}' 2>/dev/null || true)"
  container_tty="$(docker inspect celikom-native-arm-android13 --format '{{.Config.Tty}}' 2>/dev/null || echo unknown)"
  container_open_stdin="$(docker inspect celikom-native-arm-android13 --format '{{.Config.OpenStdin}}' 2>/dev/null || echo unknown)"
  container_path="$(docker inspect celikom-native-arm-android13 --format '{{.Path}}' 2>/dev/null || true)"
  case "$container_path" in
    /init|/system/bin/init) container_entrypoint_category="ANDROID_INIT" ;;
    "") container_entrypoint_category="UNKNOWN" ;;
    *) container_entrypoint_category="OTHER" ;;
  esac
  guest_logs="$(docker logs --tail 160 celikom-native-arm-android13 2>&1 || true)"
  : > "$dmesg_after"
  sudo dmesg --color=never > "$dmesg_after" 2>/dev/null || true
  : > "$dmesg_delta"
  if [[ "$dmesg_before_lines" =~ ^[0-9]+$ ]]; then
    tail -n "+$((dmesg_before_lines + 1))" "$dmesg_after" > "$dmesg_delta" 2>/dev/null || true
  fi
  dmesg_delta_lines="$(wc -l < "$dmesg_delta" | tr -d ' ')"
  count_dmesg_matches() {
    local count
    count="$(grep -ciE "$1" "$2" || true)"
    printf '%s' "${count:-0}"
  }
  host_dmesg_init_lines="$(count_dmesg_matches '(^|[[:space:]])init:' "$dmesg_delta")"
  host_dmesg_init_uevent_lines="$(count_dmesg_matches 'init:.*uevent.*(failed|socket)|init:.*ueventd.*(failed|error)' "$dmesg_delta")"
  host_dmesg_init_binder_lines="$(count_dmesg_matches 'init:.*binder.*(failed|denied)|init:.*cannot.*open.*binder' "$dmesg_delta")"
  host_dmesg_init_property_lines="$(count_dmesg_matches 'init:.*(prop_area::map_prop_area_rw|SystemProperties::AreaInit|__system_property_area_init)' "$dmesg_delta")"
  host_dmesg_init_mount_lines="$(count_dmesg_matches 'init:.*(mount.*(failed|error)|Failed to mount)' "$dmesg_delta")"
  host_dmesg_uevent_lines="$(count_dmesg_matches 'uevent.*(failed|socket)|ueventd.*(failed|error)' "$dmesg_delta")"
  host_dmesg_binder_lines="$(count_dmesg_matches 'binder.*(failed|denied|transaction.*failed)|cannot.*open.*binder' "$dmesg_delta")"
  dmesg_fatal_signal="NONE"
  if grep -qi "InitFatalReboot: signal 7" "$dmesg_delta"; then
    dmesg_fatal_signal="7"
  elif grep -qi "InitFatalReboot: signal 11" "$dmesg_delta"; then
    dmesg_fatal_signal="11"
  elif grep -qi "InitFatalReboot: signal" "$dmesg_delta"; then
    dmesg_fatal_signal="OTHER"
  fi
  state_error_present=false
  if [ -n "$state_error" ]; then state_error_present=true; fi
  if [ "$oom_killed" = "true" ]; then
    log_signal="ANDROID_BOOT_CONTAINER_OOM"
  elif printf '%s\\n' "$guest_logs" | grep -qiE 'InitFatalReboot|signal 7|SIGBUS|Bus error'; then
    log_signal="ANDROID_BOOT_GUEST_FATAL_SIGNAL"
  elif printf '%s\\n' "$guest_logs" | grep -qiE 'prop_area::map_prop_area_rw|SystemProperties::AreaInit|property.*area'; then
    log_signal="ANDROID_BOOT_PROPERTY_AREA_INIT_FAILURE"
  elif printf '%s\\n' "$guest_logs" | grep -qiE 'apexd-bootstrap.*fail|Failed to mount|uevent.*socket'; then
    log_signal="ANDROID_BOOT_GUEST_INIT_OR_MOUNT_FAILURE"
  elif printf '%s\\n' "$guest_logs" | grep -qiE 'binder.*(failed|denied)|binder.*transaction.*failed|cannot.*open.*binder'; then
    log_signal="ANDROID_BOOT_GUEST_BINDER_FAILURE"
  elif printf '%s\\n' "$guest_logs" | grep -qiE 'ashmem|memfd'; then
    log_signal="ANDROID_BOOT_GUEST_MEMORY_BACKEND_FAILURE"
  elif printf '%s\\n' "$guest_logs" | grep -qiE 'permission|denied|selinux'; then
    log_signal="ANDROID_BOOT_GUEST_ACCESS_FAILURE"
  elif [ -n "$state_error" ]; then
    log_signal="ANDROID_BOOT_DOCKER_STATE_ERROR_PRESENT"
  fi
  if [ "$log_signal" = "ANDROID_BOOT_LOG_UNCLASSIFIED" ]; then
    case "$dmesg_fatal_signal" in
      7) log_signal="ANDROID_BOOT_INIT_FATAL_SIGNAL_7" ;;
      11) log_signal="ANDROID_BOOT_INIT_FATAL_SIGNAL_11" ;;
      OTHER) log_signal="ANDROID_BOOT_INIT_FATAL_SIGNAL_OTHER" ;;
      NONE)
        if grep -qiE 'init:.*(prop_area::map_prop_area_rw|SystemProperties::AreaInit|__system_property_area_init)' "$dmesg_delta"; then
          log_signal="ANDROID_BOOT_PROPERTY_AREA_INIT_FAILURE"
        elif grep -qiE 'init:.*uevent.*(failed|socket)|init:.*ueventd.*(failed|error)' "$dmesg_delta"; then
          log_signal="ANDROID_BOOT_UEVENT_INIT_FAILURE"
        elif grep -qiE 'init:.*binder.*(failed|denied)|init:.*cannot.*open.*binder' "$dmesg_delta"; then
          log_signal="ANDROID_BOOT_GUEST_BINDER_FAILURE"
        elif grep -qiE 'init:.*(apexd.*(fail|error)|Failed to mount)' "$dmesg_delta"; then
          log_signal="ANDROID_BOOT_GUEST_APEX_FAILURE"
        fi
        ;;
    esac
  fi
  echo "{\"result\":\"NATIVE_ARM13_GUEST_BOOT_ATTEMPT_FAILED\",\"attempt\":$boot_attempt,\"reason\":\"$boot_reason\",\"guest_exit_code\":$exit_code,\"guest_state\":\"$state_status\",\"log_signal\":\"$log_signal\",\"oom_killed\":\"$oom_killed\",\"docker_state_error_present\":$state_error_present,\"container_tty\":\"$container_tty\",\"container_open_stdin\":\"$container_open_stdin\",\"container_entrypoint_category\":\"$container_entrypoint_category\",\"host_dmesg_delta_lines\":$dmesg_delta_lines,\"host_dmesg_init_lines\":$host_dmesg_init_lines,\"host_dmesg_init_uevent_lines\":$host_dmesg_init_uevent_lines,\"host_dmesg_init_binder_lines\":$host_dmesg_init_binder_lines,\"host_dmesg_init_property_lines\":$host_dmesg_init_property_lines,\"host_dmesg_init_mount_lines\":$host_dmesg_init_mount_lines,\"host_dmesg_uevent_lines\":$host_dmesg_uevent_lines,\"host_dmesg_binder_lines\":$host_dmesg_binder_lines,\"host_dmesg_fatal_signal\":\"$dmesg_fatal_signal\",\"issuer_apk_installed\":false}"
  echo "NATIVE_ARM13_GUEST_EXIT_METADATA attempt=$boot_attempt started=$state_started finished=$state_finished"
  if [ -n "$state_error" ]; then
    echo "NATIVE_ARM13_GUEST_DOCKER_STATE_ERROR: $state_error"
  fi
  echo "NATIVE_ARM13_GUEST_LOG_TAIL_BEGIN attempt=$boot_attempt"
  printf '%s\\n' "$guest_logs" | tail -n 100
  echo "NATIVE_ARM13_GUEST_LOG_TAIL_END attempt=$boot_attempt"
  rm -f "$dmesg_before" "$dmesg_after" "$dmesg_delta"

  docker rm -f celikom-native-arm-android13 >/dev/null 2>&1 || true
done
if [ "$boot" != "true" ]; then
  echo '{"result":"CONTAINER_ARM_ANDROID_ONE_CLEAN_BOOT_ATTEMPT_FAILED","owner_phone_touched":false,"vendor_apk_installed":false}'
  exit 2
fi
echo '{"result":"NATIVE_ARM_ANDROID_BOOT_ATTEMPT_STATUS","clean_retry_used":false,"vendor_apk_installed":false}'

sdk="$(docker exec celikom-native-arm-android13 getprop ro.build.version.sdk 2>/dev/null || true)"
abi="$(docker exec celikom-native-arm-android13 getprop ro.product.cpu.abilist 2>/dev/null || true)"
abi32="$(docker exec celikom-native-arm-android13 getprop ro.product.cpu.abilist32 2>/dev/null || true)"
guest_kernel="$(docker exec celikom-native-arm-android13 uname -m 2>/dev/null || true)"
native64=false
native32=false
if [ "$guest_kernel" = "aarch64" ] && printf '%s' "$abi" | grep -q 'arm64-v8a'; then native64=true; fi
if printf '%s' "$abi32" | grep -q 'armeabi-v7a'; then native32=true; fi
if [ "$sdk" != "33" ] || [ "$native64" != "true" ]; then
  echo "{\"result\":\"CONTAINER_NATIVE_ANDROID_ABI_OR_VERSION_INVALID\",\"api33\":false,\"native64\":$native64,\"native32\":$native32,\"vendor_apk_installed\":false}"
  exit 2
fi
echo "{\"result\":\"NATIVE_ARM_ANDROID_13_CONTAINER_BOOTED\",\"sdk33\":true,\"native64\":$native64,\"native32\":$native32,\"ready_for_armv7_lspatch\":$native32,\"owner_phone_touched\":false,\"vendor_apk_installed\":false,\"account_tested\":false,\"audio_tested\":false,\"play_protect_tested\":false}"
