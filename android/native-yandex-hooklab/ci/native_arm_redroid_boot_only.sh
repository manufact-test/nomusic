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
# Record only stable host facts needed to compare successful and failed ARM runners.
host_kernel="$(uname -r)"
host_docker="$(docker version --format '{{.Server.Version}}' 2>/dev/null || echo unavailable)"
host_binderfs=false
if grep -qE '^[[:space:]]*nodev[[:space:]]+bindersudo modprobe binder_linux devices=binder,hwbinder,vndbinder >/dev/null 2>&1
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
# A runner can intermittently start a container which immediately exits.
# Retry up to three times in a CLEAN throwaway /data (no APK installed yet).
# A subset of GitHub-hosted ARM runners sporadically exits redroid init (129)
# before any Android boot log; run a bounded clean retry, NEVER skip boot gate.
# Re-used guest, downgraded signature checks or fake Android passes forbidden.
# No publisher or user APK exists in this throwaway guest.
boot=false
used_second_attempt=false
docker rm -f celikom-native-arm-android13 >/dev/null 2>&1 || true
for boot_attempt in 1 2 3; do
  if [ "$boot_attempt" -ge 2 ]; then
    used_second_attempt=true
    docker rm -f celikom-native-arm-android13 >/dev/null 2>&1 || true
    sudo rm -rf -- "$RUNNER_TEMP/celikom-redroid-data"
    sleep 5
  fi
  mkdir -p "$RUNNER_TEMP/celikom-redroid-data"
  ports=(-p 127.0.0.1:5555:5555)
  if [ "${CELIKOM_FRIDA_PORT_FORWARD:-0}" = "1" ]; then
    ports+=(-p 127.0.0.1:27042:27042)
  fi
  runerr="$(mktemp "$RUNNER_TEMP/celikom-a1-redroid-runerr.XXXXXX")"
  boot_reason="GUEST_BOOT_COMPLETION_TIMEOUT"
  # Do NOT emit raw Docker/Android logs; only fixed, bounded reason categories.
  # Keep a failed container for classification, then destroy it before retry.
  if docker run -d --privileged \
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
  # Fixed-cause telemetry only. Prefer this guest's own logs over host-wide
  # dmesg: unrelated Binder messages on the runner must not mislabel the cause.
  log_signal="ANDROID_BOOT_LOG_UNCLASSIFIED"
  oom_killed="$(docker inspect celikom-native-arm-android13 --format '{{.State.OOMKilled}}' 2>/dev/null || true)"
  state_error="$(docker inspect celikom-native-arm-android13 --format '{{.State.Error}}' 2>/dev/null || true)"
  if [ "$oom_killed" = "true" ]; then
    log_signal="ANDROID_BOOT_CONTAINER_OOM"
  elif docker logs --tail 200 celikom-native-arm-android13 2>&1 | grep -qiE 'InitFatalReboot|signal 7|SIGBUS|Bus error'; then
    log_signal="ANDROID_BOOT_GUEST_FATAL_SIGNAL"
  elif docker logs --tail 200 celikom-native-arm-android13 2>&1 | grep -qiE 'prop_area::map_prop_area_rw|SystemProperties::AreaInit|property.*area'; then
    log_signal="ANDROID_BOOT_PROPERTY_AREA_INIT_FAILURE"
  elif docker logs --tail 200 celikom-native-arm-android13 2>&1 | grep -qiE 'apexd-bootstrap.*fail|Failed to mount|mount\(.*\/sys|uevent.*socket'; then
    log_signal="ANDROID_BOOT_GUEST_INIT_OR_MOUNT_FAILURE"
  elif docker logs --tail 200 celikom-native-arm-android13 2>&1 | grep -qiE 'binder.*(failed|denied)|binder.*transaction.*failed|cannot.*open.*binder'; then
    log_signal="ANDROID_BOOT_GUEST_BINDER_FAILURE"
  elif docker logs --tail 200 celikom-native-arm-android13 2>&1 | grep -qiE 'ashmem|memfd'; then
    log_signal="ANDROID_BOOT_GUEST_MEMORY_BACKEND_FAILURE"
  elif docker logs --tail 200 celikom-native-arm-android13 2>&1 | grep -qiE 'permission|denied|selinux'; then
    log_signal="ANDROID_BOOT_GUEST_ACCESS_FAILURE"
  elif [ -n "$state_error" ]; then
    log_signal="ANDROID_BOOT_DOCKER_STATE_ERROR_PRESENT"
  elif sudo dmesg --color=never 2>/dev/null | tail -n 120 | grep -qiE 'InitFatalReboot|apexd-bootstrap.*fail'; then
    log_signal="ANDROID_BOOT_HOST_KERNEL_INIT_OR_APEX_SIGNAL"
  elif sudo dmesg --color=never 2>/dev/null | tail -n 120 | grep -qiE 'binder.*(failed|denied)|binder.*transaction.*failed'; then
    log_signal="ANDROID_BOOT_HOST_KERNEL_BINDER_SIGNAL"
  fi
  echo "{\"result\":\"NATIVE_ARM13_GUEST_BOOT_ATTEMPT_FAILED\",\"attempt\":$boot_attempt,\"reason\":\"$boot_reason\",\"guest_exit_code\":$exit_code,\"log_signal\":\"$log_signal\",\"oom_killed\":\"$oom_killed\",\"docker_state_error_present\":$([ -n "$state_error" ] && echo true || echo false),\"issuer_apk_installed\":false}"
  docker rm -f celikom-native-arm-android13 >/dev/null 2>&1 || true
done
if [ "$boot" != "true" ]; then
  echo '{"result":"CONTAINER_ARM_ANDROID_THREE_CLEAN_BOOT_ATTEMPTS_FAILED","owner_phone_touched":false,"vendor_apk_installed":false}'
  exit 2
fi
echo "{\"result\":\"NATIVE_ARM_ANDROID_BOOT_RETRY_STATUS\",\"second_clean_boot_attempt_used\":$used_second_attempt,\"vendor_apk_installed\":false}"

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
 /proc/filesystems; then host_binderfs=true; fi
echo "{\"result\":\"NATIVE_ARM_HOST_PROFILE\",\"kernel\":\"$host_kernel\",\"docker_server\":\"$host_docker\",\"page_size\":4096,\"binderfs\":$host_binderfs}"
sudo modprobe binder_linux devices=binder,hwbinder,vndbinder >/dev/null 2>&1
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
# A runner can intermittently start a container which immediately exits.
# Retry up to three times in a CLEAN throwaway /data (no APK installed yet).
# A subset of GitHub-hosted ARM runners sporadically exits redroid init (129)
# before any Android boot log; run a bounded clean retry, NEVER skip boot gate.
# Re-used guest, downgraded signature checks or fake Android passes forbidden.
# No publisher or user APK exists in this throwaway guest.
boot=false
used_second_attempt=false
docker rm -f celikom-native-arm-android13 >/dev/null 2>&1 || true
for boot_attempt in 1 2 3; do
  if [ "$boot_attempt" -ge 2 ]; then
    used_second_attempt=true
    docker rm -f celikom-native-arm-android13 >/dev/null 2>&1 || true
    sudo rm -rf -- "$RUNNER_TEMP/celikom-redroid-data"
    sleep 5
  fi
  mkdir -p "$RUNNER_TEMP/celikom-redroid-data"
  ports=(-p 127.0.0.1:5555:5555)
  if [ "${CELIKOM_FRIDA_PORT_FORWARD:-0}" = "1" ]; then
    ports+=(-p 127.0.0.1:27042:27042)
  fi
  runerr="$(mktemp "$RUNNER_TEMP/celikom-a1-redroid-runerr.XXXXXX")"
  boot_reason="GUEST_BOOT_COMPLETION_TIMEOUT"
  # Do NOT emit raw Docker/Android logs; only fixed, bounded reason categories.
  # Keep a failed container for classification, then destroy it before retry.
  if docker run -d --privileged \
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
  # Fixed-cause telemetry only: no dmesg/docker raw vendor or user data.
  log_signal="ANDROID_BOOT_LOG_UNCLASSIFIED"
  oom_killed="$(docker inspect celikom-native-arm-android13 --format '{{.State.OOMKilled}}' 2>/dev/null || true)"
  if [ "$oom_killed" = "true" ]; then
    log_signal="ANDROID_BOOT_CONTAINER_OOM"
  elif sudo dmesg --color=never 2>/dev/null | tail -n 120 | grep -qiE 'InitFatalReboot|apexd-bootstrap.*fail'; then
    log_signal="ANDROID_BOOT_KERNEL_INIT_OR_APEX_SIGNAL"
  elif sudo dmesg --color=never 2>/dev/null | tail -n 120 | grep -qiE 'binder.*(failed|denied)|binder.*transaction.*failed'; then
    log_signal="ANDROID_BOOT_KERNEL_BINDER_SIGNAL"
  elif docker logs --tail 120 celikom-native-arm-android13 2>&1 | grep -qiE 'binder|hwbinder|vndbinder'; then
    log_signal="ANDROID_BOOT_BINDER_SIGNAL"
  elif docker logs --tail 120 celikom-native-arm-android13 2>&1 | grep -qiE 'ashmem|memfd'; then
    log_signal="ANDROID_BOOT_MEMORY_SIGNAL"
  elif docker logs --tail 120 celikom-native-arm-android13 2>&1 | grep -qiE 'permission|denied|selinux'; then
    log_signal="ANDROID_BOOT_ACCESS_SIGNAL"
  elif docker logs --tail 120 celikom-native-arm-android13 2>&1 | grep -qiE 'zygote|init.*fatal|aborted|crash'; then
    log_signal="ANDROID_BOOT_INIT_SIGNAL"
  fi
  echo "{\"result\":\"NATIVE_ARM13_GUEST_BOOT_ATTEMPT_FAILED\",\"attempt\":$boot_attempt,\"reason\":\"$boot_reason\",\"guest_exit_code\":$exit_code,\"log_signal\":\"$log_signal\",\"issuer_apk_installed\":false}"
  docker rm -f celikom-native-arm-android13 >/dev/null 2>&1 || true
done
if [ "$boot" != "true" ]; then
  echo '{"result":"CONTAINER_ARM_ANDROID_THREE_CLEAN_BOOT_ATTEMPTS_FAILED","owner_phone_touched":false,"vendor_apk_installed":false}'
  exit 2
fi
echo "{\"result\":\"NATIVE_ARM_ANDROID_BOOT_RETRY_STATUS\",\"second_clean_boot_attempt_used\":$used_second_attempt,\"vendor_apk_installed\":false}"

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
