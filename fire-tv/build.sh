#!/usr/bin/env bash
set -euo pipefail

usage='Usage: build.sh <build-tools-dir> <android.jar> <signing-keystore> <output.apk>'
[[ $# == 4 ]] || { echo "$usage" >&2; exit 2; }
sdk_tools=$(realpath "$1")
android_jar=$(realpath "$2")
keystore=$(realpath "$3")
output=$(realpath -m "$4")
source_dir=$(cd "$(dirname "$0")" && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT

mkdir -p "$work/classes" "$(dirname "$output")"
"$sdk_tools/aapt2" compile --dir "$source_dir/res" -o "$work/resources.zip"
"$sdk_tools/aapt2" link -I "$android_jar" --manifest "$source_dir/AndroidManifest.xml" \
    --java "$work" -A "$source_dir/assets" -o "$work/unsigned.apk" "$work/resources.zip"
mapfile -t java_sources < <(find "$source_dir/src" "$work/me" -name '*.java')
javac --release 8 -classpath "$android_jar" -d "$work/classes" "${java_sources[@]}"
jar cf "$work/classes.jar" -C "$work/classes" .
"$sdk_tools/d8" --min-api 22 --lib "$android_jar" --output "$work" "$work/classes.jar"
(cd "$work" && zip -q unsigned.apk classes.dex)
"$sdk_tools/zipalign" -f 4 "$work/unsigned.apk" "$work/aligned.apk"
"$sdk_tools/apksigner" sign --ks "$keystore" --out "$output" "$work/aligned.apk"
"$sdk_tools/apksigner" verify --verbose "$output"
