#!/usr/bin/env bash
# Build the pinned upstream LSPatch source archive for a CELIKOM owner review.
# NOT a complete corresponding-source bundle for the CELIKOM Android APK.
set -euo pipefail

LSPATCH_SHA=0dc50f42503711b14f5e2bb217c2bdd6321ce5be
VECTOR_SHA=e00c5c5038bbcc14e0b382ab893301d6993e6989
EXPECTED_SUBMODULES=(
  "external/apache/commons-lang:e66ad3dd2e8538e24940d97179c960a60dd25495"
  "external/axml/manifest-editor:c238e28f3a1a0275c38945aa4f646b065d3f5889"
  "external/dobby:05a09ac6807a6bb1726350e40ea4b127c1c79809"
  "external/fmt:21d4cc15c8a2a3536aab5623258ba3b3dae573ce"
  "external/lsplant:49d2e5641dfb222e24cd1fc0e9968a5a00496baa"
  "external/lsplt:9df80d48ac9084d614c2c81a52614ed78a434a9d"
  "external/xz-embedded:ae63ae3a36ed01724674e8f3d750dc47bf125410"
  "services/libxposed:3318940876192e29cf6ab07637e899e22a87ebf0"
  "xposed/libxposed:39cac0845771547c9c67a3e3ce255af110a54a0e"
)

if [[ $# -ne 1 ]]; then
  printf '%s\n' "Usage: $0 OUTPUT_DIRECTORY" >&2
  exit 2
fi
command -v git >/dev/null || { echo "git missing" >&2; exit 2; }
command -v tar >/dev/null || { echo "tar missing" >&2; exit 2; }
command -v sha256sum >/dev/null || { echo "sha256sum missing" >&2; exit 2; }
out=$(mkdir -p -- "$1" && cd -- "$1" && pwd)
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT

# Unmodified upstream source, pinned to the exact release used by the APK.
git clone --no-checkout https://github.com/JingMatrix/LSPatch.git "$tmp/lspatch"
git -C "$tmp/lspatch" checkout --detach "$LSPATCH_SHA"
git -C "$tmp/lspatch" submodule sync --recursive
git -C "$tmp/lspatch" submodule update --init --recursive

if [[ $(git -C "$tmp/lspatch" rev-parse HEAD) != "$LSPATCH_SHA" ]] ||
   [[ $(git -C "$tmp/lspatch/core" rev-parse HEAD) != "$VECTOR_SHA" ]]; then
  echo "UPSTREAM_REVISION_MISMATCH" >&2
  exit 3
fi

for entry in "${EXPECTED_SUBMODULES[@]}"; do
  path=${entry%%:*}
  sha=${entry##*:}
  actual=$(git -C "$tmp/lspatch/core/$path" rev-parse HEAD)
  if [[ "$actual" != "$sha" ]]; then
    echo "UPSTREAM_SUBMODULE_MISMATCH: $path" >&2
    exit 3
  fi
done

# Preserve all source and upstream attribution. Exclude only VCS internals.
archive="$out/lspatch-v1.2-487-upstream-source.tar.gz"
# Preserve .gitmodules and other build metadata needed to reconstruct the tree;
# exclude only VCS internals, never source, licenses or attribution.
tar --exclude='*/.git' --exclude='*/.git/**' -C "$tmp" -czf "$archive" lspatch
# Never include a runner/home/local path in the public checksum file.
archive_basename=$(basename -- "$archive")
(cd "$out" && sha256sum "$archive_basename" > "$archive_basename.sha256")
printf '%s\n' "UPSTREAM_LSPATCH_ARCHIVE_CREATED" \
  "This archive alone does NOT complete CELIKOM Corresponding Source." \
  "$archive"
