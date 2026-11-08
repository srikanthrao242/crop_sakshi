#!/usr/bin/env bash
set -euo pipefail

usage() {
  cat <<'USAGE'
Usage: bash scripts/android-apk.sh [--no-clean] [--dry-run] [--build-number NUMBER]

Build a standalone release APK for direct tester installation (no Metro needed).
Clean builds and automatic version codes are the defaults.
The current project uses its debug signing key: tester distribution only.
USAGE
}

fail() { printf 'Error: %s\n' "$*" >&2; exit 1; }

script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
mobile_dir="$(cd "$script_dir/.." && pwd)"
clean_build=true
dry_run=false
build_number=''

while [[ $# -gt 0 ]]; do
  case "$1" in
    --no-clean) clean_build=false; shift ;;
    --dry-run) dry_run=true; shift ;;
    --build-number)
      [[ $# -ge 2 ]] || fail '--build-number requires a value.'
      build_number="$2"; shift 2 ;;
    --help|-h) usage; exit 0 ;;
    *) fail "Unknown argument: $1. Use --help." ;;
  esac
done

build_number="${build_number:-$(( $(date +%s) - 1577836800 ))}"
[[ "$build_number" =~ ^[1-9][0-9]{0,9}$ ]] || fail 'Build number must be a positive integer.'
(( build_number <= 2100000000 )) || fail 'Build number must not exceed 2100000000.'

output_dir="$mobile_dir/build/android/$(date '+%Y%m%d-%H%M%S')-$$"
apk_path="$mobile_dir/android/app/build/outputs/apk/release/app-release.apk"
actions=()
[[ "$clean_build" == false ]] || actions+=(clean)
actions+=(:app:assembleRelease "-PWATER_MEASURE_VERSION_CODE=$build_number")

printf 'Building Android version code %s\n' "$build_number"
printf 'Warning: APK uses the project debug signing key. Do not publish it to Google Play.\n'
if [[ "$clean_build" == true ]]; then
  printf 'Reset generated native build cache: %s\n' "$mobile_dir/android/app/.cxx"
fi
printf '+ cd %q && bash ./gradlew ' "$mobile_dir/android"
printf '%q ' "${actions[@]}"
printf '\nAPK: %s/WaterMeasure.apk\n' "$output_dir"
[[ "$dry_run" == false ]] || exit 0

command -v node >/dev/null || fail 'Install Node.js and add it to PATH.'
command -v java >/dev/null || fail 'Install a JDK compatible with the project Gradle configuration.'
[[ -d "$mobile_dir/node_modules" ]] || fail 'Run yarn in WaterMeasureMobile first.'
mkdir -p "$output_dir"
(
  cd "$mobile_dir/android"
  if [[ "$clean_build" == true ]]; then
    rm -rf -- "$mobile_dir/android/app/.cxx"
  fi
  bash ./gradlew "${actions[@]}"
) 2>&1 | tee "$output_dir/build.log"
[[ -f "$apk_path" ]] || fail "Build completed but APK was not found: $apk_path"
cp "$apk_path" "$output_dir/WaterMeasure.apk"
printf '\nReady to share: %s/WaterMeasure.apk\n' "$output_dir"
