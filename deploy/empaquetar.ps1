# Crea deploy/out/travelsnap.tar.gz con el codigo de la API
# Uso:  powershell -ExecutionPolicy Bypass -File deploy/empaquetar.ps1
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')

New-Item -ItemType Directory -Force deploy/out | Out-Null
# Nunca se empaquetan secretos ni la base local: el servidor genera los suyos
tar -czf deploy/out/travelsnap.tar.gz `
  --exclude=node_modules --exclude=.env --exclude=firebase-cuenta.json --exclude=*.db `
  backend/package.json backend/package-lock.json backend/src deploy/server
if ($LASTEXITCODE -ne 0) { throw 'Fallo el empaquetado' }
Write-Host 'Listo: deploy/out/travelsnap.tar.gz'
