#!/usr/bin/env bash

STRICT=0
MODE="plain"
while [[ $# -gt 0 ]]; do
  case "$1" in
    --strict)
      STRICT=1
      shift
      ;;
    --claude)
      MODE="json"
      shift
      ;;
    --)
      shift
      break
      ;;
    *)
      break
      ;;
  esac
done

FILE_PATH="${1:-${FILE_PATH:-${CHANGED_FILE:-${TOOL_FILE_PATH:-}}}}"

if [[ -z "$FILE_PATH" && ! -t 0 ]]; then
  PAYLOAD="$(cat)"
  if [[ -n "$PAYLOAD" ]]; then
    FILE_PATH="$(printf '%s' "$PAYLOAD" | sed -nE 's/.*"(file_path|filePath|path)"[[:space:]]*:[[:space:]]*"([^"]+)".*/\2/p' | head -n 1)"
  fi
fi

FILE_PATH="$(printf '%s' "$FILE_PATH" | sed 's/\\\\/\\/g')"
FILE_PATH="${FILE_PATH//\\//}"

if [[ -z "$FILE_PATH" ]]; then
  exit 0
fi

if command -v cygpath >/dev/null 2>&1; then
  FILE_PATH="$(cygpath -u "$FILE_PATH" 2>/dev/null || printf '%s' "$FILE_PATH")"
fi

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
CLIENT="$ROOT/rfr-gql-client"

if [[ "$FILE_PATH" != /* ]]; then
  FILE_PATH="$ROOT/$FILE_PATH"
fi

FILE_DIR="$(dirname "$FILE_PATH")"
if [[ -d "$FILE_DIR" ]]; then
  FILE_DIR="$(cd "$FILE_DIR" && pwd)"
  FILE_PATH="$FILE_DIR/$(basename "$FILE_PATH")"
fi

finish() {
  if [[ "$1" != "OK" && "$STRICT" -eq 1 ]]; then
    exit 1
  fi
  exit 0
}

emit() {
  local label="$1"
  local status="$2"
  local output="$3"
  local text="[compile-check] ${label}: ${status}"
  if [[ -n "$output" ]]; then
    text="${text}"$'\n'"${output}"
  fi
  if [[ "$MODE" == "json" ]]; then
    local escaped
    escaped="$(printf '%s' "$text" | sed -e 's/\\/\\\\/g' -e 's/"/\\"/g' -e 's/\t/\\t/g' -e 's/\r/\\r/g' | awk '{printf "%s\\n", $0}')"
    printf '{"hookSpecificOutput":{"hookEventName":"PostToolUse","additionalContext":"%s"}}\n' "$escaped"
  else
    printf '%s\n' "$text"
  fi
}

if [[ "$FILE_PATH" == *.ts || "$FILE_PATH" == *.tsx ]]; then
  case "/$FILE_PATH" in
    "/$CLIENT/"*) ;;
    *) exit 0 ;;
  esac
  if OUTPUT="$(cd "$CLIENT" && npx tsc --noEmit 2>&1)"; then
    STATUS="OK"
  else
    STATUS="FAILED"
  fi
  emit "npx tsc --noEmit" "$STATUS" "$OUTPUT"
  finish "$STATUS"
fi

if [[ "$FILE_PATH" != *.java ]]; then
  exit 0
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

emit "$TASK" "$STATUS" "$OUTPUT"
finish "$STATUS"
