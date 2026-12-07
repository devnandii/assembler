#!/usr/bin/env bash
set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"

if [ ! -f "$ROOT/bin/main/Main.class" ]; then
  echo "Compilando o montador..."
  mkdir -p "$ROOT/bin"
  find "$ROOT/src/main/java" -name '*.java' -print0 \
    | xargs -0 javac -encoding UTF-8 -d "$ROOT/bin"
fi

exec java -cp "$ROOT/bin" main.Main "$@"
