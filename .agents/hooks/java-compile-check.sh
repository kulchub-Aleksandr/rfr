#!/usr/bin/env bash

FILE_PATH="${1:-${FILE_PATH:-${CHANGED_FILE:-${TOOL_FILE_PATH:-}}}}"

if [[ -z "$FILE_PATH" && ! -t 0 ]]; then
  PAYLOAD="$(cat)"
  if [[ -n "$PAYLOAD" ]]; then
    FILE_PATH="$(printf '%s' "$PAYLOAD" | sed -nE 's/.*"(file_path|filePath|path)"[[:space:]]*:[[:space:]]*"([^"]+)".*/\2/p' | head -n 1)"
  fi
fi

FILE_PATH="${FILE_PATH//\\//}"

if [[ "$FILE_PATH" != *.java ]]; then
  exit 0
fi

if command -v cygpath >/dev/null 2>&1; then
  FILE_PATH="$(cygpath -u "$FILE_PATH" 2>/dev/null || printf '%s' "$FILE_PATH")"
fi

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

if [[ "$FILE_PATH" != /* ]]; then
  FILE_PATH="$ROOT/$FILE_PATH"
fi

FILE_DIR="$(dirname "$FILE_PATH")"
if [[ -d "$FILE_DIR" ]]; then
  FILE_DIR="$(cd "$FILE_DIR" && pwd)"
  FILE_PATH="$FILE_DIR/$(basename "$FILE_PATH")"
fi

MODULE_DIR="$FILE_DIR"
while [[ -n "$MODULE_DIR" && "$MODULE_DIR" != "/" && "$MODULE_DIR" != "$ROOT" ]]; do
  if [[ -f "$MODULE_DIR/build.gradle" || -f "$MODULE_DIR/build.gradle.kts" ]]; then
    break
  fi
  MODULE_DIR="$(dirname "$MODULE_DIR")"
done

if [[ -z "$MODULE_DIR" || "$MODULE_DIR" == "/" || "$MODULE_DIR" == "$ROOT" ]]; then
  exit 0
fi
if [[ ! -f "$MODULE_DIR/build.gradle" && ! -f "$MODULE_DIR/build.gradle.kts" ]]; then
  exit 0
fi

MODULE="${MODULE_DIR#"$ROOT"/}"
if [[ "/$FILE_PATH" == *"/src/test/"* ]]; then
  COMPILE_TASK="compileTestJava"
else
  COMPILE_TASK="compileJava"
fi
TASK=":${MODULE//\//:}:$COMPILE_TASK"

if [[ "$OSTYPE" == msys* || "$OSTYPE" == cygwin* || "$OSTYPE" == win32* ]]; then
  GRADLE=(cmd.exe //c gradlew.bat)
else
  GRADLE=(./gradlew)
fi

if OUTPUT="$(cd "$ROOT" && "${GRADLE[@]}" "$TASK" --console=plain 2>&1)"; then
  STATUS="OK"
else
  STATUS="FAILED"
fi

printf '[java-compile-check] %s: %s\n' "$TASK" "$STATUS"
if [[ -n "$OUTPUT" ]]; then
  printf '%s\n' "$OUTPUT"
fi
exit 0
