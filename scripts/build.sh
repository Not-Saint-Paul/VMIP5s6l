#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

h2_jar=lib/h2-2.4.240.jar
if [[ ! -f "$h2_jar" ]]; then
  printf 'Не найден файл драйвера: %s\n' "$h2_jar" >&2
  exit 1
fi

mkdir -p out
stage="$(mktemp -d out/.build.XXXXXX)"
trap 'rm -rf -- "$stage"' EXIT

kotlinc src/main/kotlin -jvm-target 11 -include-runtime -d "$stage/app.jar"
printf 'Class-Path: ../%s\n\n' "$h2_jar" > "$stage/classpath.mf"
jar ufm "$stage/app.jar" "$stage/classpath.mf"
mv -f -- "$stage/app.jar" out/app.jar
printf 'Приложение собрано: out/app.jar\n'
