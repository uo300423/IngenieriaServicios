#!/usr/bin/env bash
# Apartados 2.2 y 2.2.1. Se ejecuta UNA sola vez, desde PL6.
# Uso: ./preparar-prosody.sh ingserv00
set -euo pipefail
cd -- "$(dirname -- "$0")"
DOMINIO="${1:-ingserv00}"
IMAGEN=unclev/prosody-docker-extended:0.10
PLATAFORMA=()
[ "$(uname -m)" = "aarch64" ] && PLATAFORMA=(--platform linux/amd64)

if [ -e etc ]; then
  echo "Ya existe ./etc: no se sobrescribe la configuración."
  exit 1
fi

docker pull "${PLATAFORMA[@]}" "$IMAGEN"
docker run --rm -d "${PLATAFORMA[@]}" --name prosody "$IMAGEN"
mkdir -p etc data
docker cp prosody:/etc/prosody etc
docker stop prosody
sed -i "s/^VirtualHost \"localhost\"/VirtualHost \"$DOMINIO\"/" etc/prosody/prosody.cfg.lua
grep -n '^VirtualHost' etc/prosody/prosody.cfg.lua
