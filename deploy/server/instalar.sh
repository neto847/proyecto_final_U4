#!/usr/bin/env bash
# Prepara una EC2 Ubuntu 24.04. Se puede repetir: no pisa secretos ni certificados.
# Si la instancia ya tiene otros sitios (como el blog), no los toca.
# Uso: sudo bash ~/paquete/deploy/server/instalar.sh travelsnap.duckdns.org
set -euo pipefail

DOMINIO="${1:?Falta el dominio}"
AQUI="$(cd "$(dirname "$0")" && pwd)"
APP=/opt/travelsnap

# 1) Memoria de intercambio (solo si no hay): la t3.micro tiene 1 GB
if ! swapon --show | grep -q swap; then
  fallocate -l 2G /swapfile
  chmod 600 /swapfile
  mkswap /swapfile
  swapon /swapfile
  grep -q '^/swapfile' /etc/fstab || echo '/swapfile none swap sw 0 0' >> /etc/fstab
fi

# 2) Programas
export DEBIAN_FRONTEND=noninteractive
apt-get update
apt-get install -y nginx curl ca-certificates openssl sqlite3 certbot python3-certbot-nginx
if ! command -v node >/dev/null || [ "$(node -p 'process.versions.node.split(".")[0]')" -lt 22 ]; then
  curl -fsSL https://deb.nodesource.com/setup_24.x | bash -
  apt-get install -y nodejs
fi

# 3) Carpetas (la base de datos vive fuera del codigo para no perderla al actualizar)
install -d -o ubuntu -g ubuntu "$APP" "$APP/backend" /var/lib/travelsnap

# 4) Variables de entorno (solo la primera vez)
if [ ! -f "$APP/backend/.env" ]; then
  ( umask 077; cat > "$APP/backend/.env" <<EOT
NODE_ENV=production
PORT=3000
JWT_SECRET=$(openssl rand -hex 48)
DB_PATH=/var/lib/travelsnap/travelsnap.db
FIREBASE_CUENTA_ARCHIVO=$APP/backend/firebase-cuenta.json
EOT
  )
  chown ubuntu:ubuntu "$APP/backend/.env"
fi

# 5) Servicios
cp "$AQUI"/systemd/travelsnap-*.service "$AQUI"/systemd/travelsnap-*.timer /etc/systemd/system/
install -m 750 "$AQUI/respaldo.sh" /usr/local/sbin/travelsnap-respaldo
systemctl daemon-reload
systemctl enable travelsnap-api
systemctl enable --now travelsnap-respaldo.timer

# 6) Nginx (si ya existe no se toca: Certbot lo modifica para HTTPS)
if [ ! -f /etc/nginx/sites-available/travelsnap ]; then
  sed "s/__DOMINIO__/$DOMINIO/g" "$AQUI/nginx.conf" > /etc/nginx/sites-available/travelsnap
fi
ln -sf /etc/nginx/sites-available/travelsnap /etc/nginx/sites-enabled/travelsnap
nginx -t
systemctl reload nginx

echo "Instalacion lista. Sigue con: bash ~/paquete/deploy/server/actualizar.sh"
