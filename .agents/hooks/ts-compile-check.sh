#!/usr/bin/env bash

FILE_PATH="${1:-${FILE_PATH:-${CHANGED_FILE:-${TOOL_FILE_PATH:-}}}}"

if [[ -z "$FILE_PATH" && ! -t 0 ]]; then
  PAYLOAD="$(cat)"
  if [[ -n "$PAYLOAD" ]]; then
    FILE_PATH="$(printf '%s' "$PAYLOAD" | sed -nE 's/.*"(file_path|filePath|path)"[[:space:]]*:[[:space:]]*"([^"]+)".*/\2/p' | head -n 1)"
  fi
fi

FILE_PATH="${FILE_PATH//\\//}"

if [[ "$FILE_PATH" != *.ts && "$FILE_PATH" != *.tsx ]]; then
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

case "/$FILE_PATH" in
  "/$CLIENT/"*) ;;
  *) exit 0 ;;
esac

if OUTPUT="$(cd "$CLIENT" && npx tsc --noEmit 2>&1)"; then
  STATUS="OK"
else
  STATUS="FAILED"
fi

printf '[ts-compile-check] npx tsc --noEmit: %s\n' "$STATUS"
if [[ -n "$OUTPUT" ]]; then
  printf '%s\n' "$OUTPUT"
fi
exit 0
