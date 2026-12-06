#!/usr/bin/env bash
# Instala la version del paquete descomprimido en ~/paquete y reinicia la API.
# Uso (como ubuntu): bash ~/paquete/deploy/server/actualizar.sh
set -euo pipefail

ORIGEN="$(cd "$(dirname "$0")/../.." && pwd)"
APP=/opt/travelsnap/backend

# Se reemplaza el codigo; el .env, la clave de Firebase y la base se conservan
rm -rf "$APP/src"
cp -r "$ORIGEN/backend/src" "$APP/"
cp "$ORIGEN/backend/package.json" "$ORIGEN/backend/package-lock.json" "$APP/"

cd "$APP"
npm ci --omit=dev

sudo systemctl restart travelsnap-api
sleep 4
curl -fsS -o /dev/null http://127.0.0.1:3000/docs/ && echo "OK    API en marcha" || { echo "FALLO la API"; exit 1; }
if [ ! -f "$APP/firebase-cuenta.json" ]; then
  echo "AVISO: falta $APP/firebase-cuenta.json, las push solo se imprimen en consola"
fi
