#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

cli_jar="${KOTLINX_CLI_JAR:-lib/kotlinx-cli-jvm-0.3.6.jar}"
if [[ ! -f "$cli_jar" ]]; then
  printf 'Не найден файл зависимости: %s\n' "$cli_jar" >&2
  exit 1
fi

mkdir -p out
stage="$(mktemp -d out/.build.XXXXXX)"
trap 'rm -rf -- "$stage"' EXIT

kotlinc src -jvm-target 11 -include-runtime -cp "$cli_jar" -d "$stage/app.jar"
mkdir -p "$stage/cli"
cli_jar="$(cd "$(dirname "$cli_jar")" && pwd)/$(basename "$cli_jar")"
(
  cd "$stage/cli"
  jar xf "$cli_jar" kotlinx META-INF/kotlinx-cli.kotlin_module
)
jar uf "$stage/app.jar" -C "$stage/cli" kotlinx -C "$stage/cli" META-INF/kotlinx-cli.kotlin_module
mv -f -- "$stage/app.jar" out/app.jar
printf 'Приложение собрано: out/app.jar\n'
