#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
PLATAFORMA=()
[ "$(uname -m)" = "aarch64" ] && PLATAFORMA=(--platform linux/amd64)

docker network inspect pruebas >/dev/null 2>&1 || docker network create pruebas

docker run --rm -d "${PLATAFORMA[@]}" --name prosody --network pruebas \
  -p 5222:5222 \
  -v "$(pwd)/etc/prosody:/etc/prosody" \
  -v "$(pwd)/data:/var/lib/prosody" \
  unclev/prosody-docker-extended:0.10
