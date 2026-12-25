#!/usr/bin/env bash

# Вызывается из корня проекта. Скачивает только отсутствующие зависимости.
fetch_dependency() {
  local destination="$1"
  local coordinates="$2"
  local temporary

  [[ -f "$destination" ]] && return 0
  local directory
  directory="$(dirname "$destination")"
  mkdir -p "$directory"
  temporary="$(mktemp "$directory/.download.XXXXXX")"
  if ! curl --proto '=https' --proto-redir '=https' --fail --silent --show-error --location --retry 2 \
    "https://repo.maven.apache.org/maven2/$coordinates" -o "$temporary"; then
    rm -f -- "$temporary"
    return 1
  fi
  mv -f -- "$temporary" "$destination"
}
