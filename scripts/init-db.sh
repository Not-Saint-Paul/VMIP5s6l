#!/usr/bin/env bash
set -euo pipefail
umask 077

cd "$(dirname "${BASH_SOURCE[0]}")/.."

database_path="${LAB_DB_PATH-data/access}"
if [[ -z "${database_path//[[:space:]]/}" || "$database_path" == *';'* || "$database_path" == */ ]]; then
  printf 'Укажите в LAB_DB_PATH путь к базе без настроек JDBC и расширения .mv.db.\n' >&2
  exit 1
fi

directory="$(dirname -- "$database_path")"
mkdir -p -- "$directory"
directory="$(cd "$directory" && pwd)"
if [[ "$directory" == *';'* ]]; then
  printf 'Путь к базе должен исключать точку с запятой.\n' >&2
  exit 1
fi
database_file="$directory/$(basename -- "$database_path").mv.db"

if [[ -f "$database_file" ]]; then
  printf 'База уже существует: %s\n' "$database_file"
  exit 0
fi
if [[ -e "$database_file" || -L "$database_file" ]]; then
  printf 'По пути базы должен находиться обычный файл: %s\n' "$database_file" >&2
  exit 1
fi

stage="$(mktemp -d "$directory/.init-db.XXXXXX")"
trap 'rm -rf -- "$stage"' EXIT
java -cp "${LAB_DB_INIT_CLASSPATH:-lib/h2-2.4.240.jar}" org.h2.tools.RunScript \
  -url "jdbc:h2:file:$stage/access" -user sa -script scripts/init.sql

# Публикация атомарна. Если другой процесс уже создал базу, его файл сохраняется.
if ln -- "$stage/access.mv.db" "$database_file" 2>/dev/null; then
  printf 'База создана: %s\n' "$database_file"
elif [[ -f "$database_file" ]]; then
  printf 'База уже существует: %s\n' "$database_file"
else
  printf 'Не удалось сохранить базу: %s\n' "$database_file" >&2
  exit 1
fi
