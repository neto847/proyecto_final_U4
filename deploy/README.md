# Despliegue de la API en AWS EC2

Igual que el blog: una EC2 Ubuntu 24.04 con IP elástica, Nginx delante, systemd para mantener la API y HTTPS con Certbot.
La base es SQLite y vive en `/var/lib/travelsnap/travelsnap.db` (con respaldo diario en `/var/backups/travelsnap`).

| Dirección | Qué sirve |
|---|---|
| `https://travelsnap.duckdns.org` | La API (puerto 3000 detrás de Nginx) y Swagger en `/docs` |

Puedes usar la misma EC2 del blog (los nombres y puertos no chocan: el blog usa 4000, 4001 y 4321) o una nueva. En el grupo de seguridad deben estar abiertos 22 (tu IP), 80 y 443.

Los comandos de la laptop son de PowerShell, desde la carpeta del proyecto.

## Antes de empezar
1. En DuckDNS crea el subdominio `travelsnap` y apunta a la IP elástica de la EC2.
2. Ten a mano el archivo `.pem` de la instancia y la clave de Firebase (`backend/firebase-cuenta.json`).

## Primera vez
1. Empaquetar:
   ```powershell
   powershell -ExecutionPolicy Bypass -File deploy/empaquetar.ps1
   ```
2. Subir el paquete y la clave de Firebase:
   ```powershell
   scp -i "$HOME\Downloads\blog-neto.pem" deploy/out/travelsnap.tar.gz backend/firebase-cuenta.json ubuntu@travelsnap.duckdns.org:~
   ```
3. Entrar al servidor:
   ```powershell
   ssh -i "$HOME\Downloads\blog-neto.pem" ubuntu@travelsnap.duckdns.org
   ```
4. Dentro del servidor:
   ```bash
   mkdir -p ~/paquete && tar -xzf ~/travelsnap.tar.gz -C ~/paquete
   sudo bash ~/paquete/deploy/server/instalar.sh travelsnap.duckdns.org
   mv ~/firebase-cuenta.json /opt/travelsnap/backend/ && chmod 600 /opt/travelsnap/backend/firebase-cuenta.json
   bash ~/paquete/deploy/server/actualizar.sh
   ```
5. Activar HTTPS (Certbot pide un correo y aceptar sus términos):
   ```bash
   sudo certbot --nginx -d travelsnap.duckdns.org --redirect
   ```
6. Probar desde la laptop: abrir `https://travelsnap.duckdns.org/docs`.

## En la app
Cambia en `android/app/build.gradle.kts`:
```
buildConfigField("String", "API_URL", "\"https://travelsnap.duckdns.org/\"")
```
y vuelve a instalar. Con HTTPS ya no hace falta la IP del `network_security_config.xml`.

## Actualizar después
Repite los pasos 1 y 3 (subiendo solo el `.tar.gz`) y en el servidor:
```bash
rm -rf ~/paquete && mkdir ~/paquete && tar -xzf ~/travelsnap.tar.gz -C ~/paquete
bash ~/paquete/deploy/server/actualizar.sh
```
La base, el `.env` y la clave de Firebase no se tocan.

## Revisar problemas
```bash
systemctl status travelsnap-api
journalctl -u travelsnap-api -n 50 --no-pager
sudo tail -n 30 /var/log/nginx/error.log
```
En el arranque debe decir "Firebase listo". Respaldo inmediato: `sudo travelsnap-respaldo`.

## AWS Academy
Al terminar la sesión del laboratorio la instancia se detiene: pulsa **Start Lab** antes de usar la API. Los servicios arrancan solos y la IP elástica se conserva.
