#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."
source scripts/dependencies.sh

jacoco_version=0.8.13
agent=out/deps/jacocoagent-$jacoco_version.jar
cli=out/deps/jacococli-$jacoco_version.jar
fetch_dependency "$agent" "org/jacoco/org.jacoco.agent/$jacoco_version/org.jacoco.agent-$jacoco_version-runtime.jar"
fetch_dependency "$cli" "org/jacoco/org.jacoco.cli/$jacoco_version/org.jacoco.cli-$jacoco_version-nodeps.jar"

stage="$(mktemp -d out/.coverage.XXXXXX)"
trap 'rm -rf -- "$stage"' EXIT
mkdir -p "$stage/classes"

# Все процессы тестов дописывают данные в один отчёт; агент инструментирует только код проекта.
LAB_JACOCO_AGENT_OPTION="-javaagent:$agent=destfile=$stage/jacoco.exec,includes=lab1.*" bash ./scripts/test.sh

# JaCoCo сверяет классы с тем же JAR, который выполнялся при тестировании.
app_jar="$PWD/out/app.jar"
(
  cd "$stage/classes"
  jar xf "$app_jar" lab1
)
java -jar "$cli" report "$stage/jacoco.exec" \
  --classfiles "$stage/classes" --sourcefiles src/main/kotlin --xml "$stage/jacoco.xml"

mkdir -p out/coverage
rm -rf -- out/coverage/classes
mv -- "$stage/classes" "$stage/jacoco.xml" out/coverage/
printf 'Отчёт покрытия: out/coverage/jacoco.xml\n'
