#!/usr/bin/env bash
# Copia comprimida de la base; conserva las 7 mas recientes en /var/backups/travelsnap
set -euo pipefail

DIR=/var/backups/travelsnap
DB=/var/lib/travelsnap/travelsnap.db
install -d -m 700 "$DIR"
umask 077
sqlite3 "$DB" ".backup '$DIR/tmp.db'"
gzip -c "$DIR/tmp.db" > "$DIR/travelsnap-$(date +%F-%H%M%S).db.gz"
rm -f "$DIR/tmp.db"
ls -1t "$DIR"/*.db.gz | tail -n +8 | xargs -r rm -f
