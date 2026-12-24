#!/bin/bash
set -euo pipefail

echo '### Start mysql db ###'
docker compose up -d --wait mysql
