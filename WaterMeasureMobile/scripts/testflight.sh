#!/usr/bin/env bash
set -euo pipefail

usage() {
  cat <<'USAGE'
Usage: bash scripts/testflight.sh [--upload] [--no-clean] [--dry-run]
       bash scripts/testflight.sh --archive PATH [--upload] [--dry-run]

Clean, automatically number, and archive a Release build, then export an IPA.
--upload               Upload to App Store Connect instead of exporting an IPA.
--build-number NUMBER  Override automatic numbering with a newer build number.
--no-clean             Skip Xcode clean and use an incremental build.
--archive PATH         Reuse an existing .xcarchive without rebuilding.
--dry-run              Print commands without building, writing files, or uploading.
--help                 Show this help.

Run from any directory. Sign in to your Apple team in Xcode first.
Set TEAM_ID to your ten-character Apple Developer Team ID. DEVELOPER_DIR defaults to the installed Xcode.
Artifacts and logs are saved under WaterMeasureMobile/build/testflight/.
USAGE
}

fail() {
  printf 'Error: %s\n' "$*" >&2
  exit 1
}

script_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
mobile_dir="$(cd "$script_dir/.." && pwd)"
build_number=''
archive_path=''
destination=export
dry_run=false
clean_build=true

while [[ $# -gt 0 ]]; do
  case "$1" in
    --build-number|--archive)
      [[ $# -ge 2 && -n "$2" && "$2" != --* ]] || fail "$1 requires a value."
      if [[ "$1" == --build-number ]]; then
        build_number="$2"
      else
        archive_path="$2"
      fi
      shift 2
      ;;
    --upload) destination=upload; shift ;;
    --no-clean) clean_build=false; shift ;;
    --dry-run) dry_run=true; shift ;;
    --help|-h) usage; exit 0 ;;
    *) fail "Unknown argument: $1. Use --help." ;;
  esac
done

if [[ -n "$archive_path" ]]; then
  [[ -z "$build_number" ]] || fail '--archive cannot be combined with --build-number.'
  [[ -f "$archive_path/Info.plist" ]] || fail "Archive not found: $archive_path"
  archive_path="$(cd "$archive_path" && pwd)"
elif [[ -n "$build_number" ]]; then
  [[ "$build_number" =~ ^[1-9][0-9]{0,3}(\.[0-9]{1,2}){0,2}$ ]] || fail 'Invalid --build-number. Use a positive integer or a version such as 353.10.2.'
fi

team_id="${TEAM_ID:-}"
[[ "$team_id" =~ ^[A-Z0-9]{10}$ ]] || fail 'Set TEAM_ID to your 10-character Apple Developer Team ID.'
export DEVELOPER_DIR="${DEVELOPER_DIR:-/Applications/Xcode.app/Contents/Developer}"
[[ -x "$DEVELOPER_DIR/usr/bin/xcodebuild" ]] || fail 'Full Xcode is required. Set DEVELOPER_DIR to Xcode.app/Contents/Developer.'

if [[ -z "$archive_path" ]]; then
  command -v node >/dev/null || fail 'Install Node.js and make it available on PATH.'
  [[ -d "$mobile_dir/node_modules" ]] || fail 'Install mobile dependencies with yarn first.'
  [[ -f "$mobile_dir/ios/Pods/Manifest.lock" ]] || fail 'Install iOS dependencies with bundle exec pod install in ios/ first.'
fi

output_dir="$mobile_dir/build/testflight/$(date '+%Y%m%d-%H%M%S')-$$"
options_path="$output_dir/ExportOptions.plist"

run() {
  printf '+ '
  printf '%q ' "$@"
  printf '\n'
  if [[ "$dry_run" == false ]]; then
    "$@"
  fi
}

run_logged() {
  local log_path="$1"
  shift
  if [[ "$dry_run" == true ]]; then
    run "$@"
  else
    if ! run "$@" 2>&1 | tee "$log_path"; then
      fail "Xcode failed. See $log_path"
    fi
  fi
}

if [[ -z "$archive_path" ]]; then
  build_number="$(node "$script_dir/build-number.cjs" "$mobile_dir/build/testflight/last-build-number" "$build_number" "$dry_run")"
  printf 'Build number: %s\n' "$build_number"
fi

run mkdir -p "$output_dir"
run cp "$mobile_dir/ios/ExportOptions-TestFlight.plist" "$options_path"
run /usr/libexec/PlistBuddy -c "Set :destination $destination" "$options_path"
run /usr/libexec/PlistBuddy -c "Set :teamID $team_id" "$options_path"

if [[ -z "$archive_path" ]]; then
  archive_path="$output_dir/WaterMeasure.xcarchive"
  build_actions=(archive)
  if [[ "$clean_build" == true ]]; then
    build_actions=(clean archive)
  fi
  run_logged "$output_dir/archive.log" xcodebuild \
    -workspace "$mobile_dir/ios/WaterMeasureMobile.xcworkspace" \
    -scheme WaterMeasureMobile -configuration Release \
    -destination 'generic/platform=iOS' \
    -archivePath "$archive_path" \
    -derivedDataPath "$mobile_dir/build/testflight/DerivedData" \
    -allowProvisioningUpdates "DEVELOPMENT_TEAM=$team_id" \
    CODE_SIGN_STYLE=Automatic "CURRENT_PROJECT_VERSION=$build_number" "${build_actions[@]}"
fi

export_arguments=(
  -exportArchive -archivePath "$archive_path"
  -exportOptionsPlist "$options_path" -allowProvisioningUpdates
)
if [[ "$destination" == export ]]; then
  export_arguments+=(-exportPath "$output_dir/export")
fi
run_logged "$output_dir/$destination.log" xcodebuild "${export_arguments[@]}"

if [[ "$dry_run" == true ]]; then
  printf 'Dry run complete; nothing was built or uploaded.\n'
elif [[ "$destination" == upload ]]; then
  printf 'Upload completed. Check App Store Connect > WaterMeasure > TestFlight for processing status.\nLogs: %s\n' "$output_dir"
else
  printf 'TestFlight IPA exported to: %s/export\n' "$output_dir"
fi
