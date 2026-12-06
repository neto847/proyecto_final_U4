# TravelSnap API

API REST del Proyecto Integrador (Unidad 4). Node + Express, SQLite, JWT y Firebase Admin SDK.

## Correr en local
```
npm install
copy .env.example .env     (y cambia JWT_SECRET)
npm start
```
- API: http://localhost:3000
- Documentación Swagger: http://localhost:3000/docs
- Pruebas: `npm test`

Necesita Node 22.13 o superior (usa el SQLite que ya trae Node).

## Roles
- `explorador`: ve lugares, hace check-in (a menos de 100 m), sube y borra sus fotos, recibe push.
- `guia`: todo lo del explorador, y además crea, edita y borra sus lugares.

Errores: siempre `{ "error": "mensaje" }` con el código HTTP correcto (400, 401, 403, 404, 409).

## Endpoints
| Método | Ruta | Quién |
|---|---|---|
| POST | /auth/register | todos |
| POST | /auth/login | todos |
| GET | /users/me | con token |
| POST | /contact | todos |
| POST | /devices | con token |
| DELETE | /devices/:token | con token |
| GET | /places?q= | con token |
| GET | /places/:id | con token |
| POST | /places | guía (manda push) |
| PUT / DELETE | /places/:id | guía dueño |
| POST | /places/:id/checkin | con token |
| GET / POST | /places/:id/photos | con token (POST pide check-in) |
| GET | /photos/:id/image | público |
| DELETE | /photos/:id | dueño de la foto |
| GET | /places/:id/comments | todos |
| POST | /places/:id/comments | con token |
| GET | /places/ratings | todos (promedio de cada lugar) |
| GET | /places/:id/rating | todos (con token incluye la mía) |
| PUT | /places/:id/rating | con token (1 a 5) |
| PUT / DELETE | /places/:id/favorite | con token |
| GET | /users/me/favorites | con token |

## Notificaciones push (Firebase)
1. En la consola de Firebase: Configuración del proyecto → Cuentas de servicio → Generar clave privada.
2. Guarda el archivo como `firebase-cuenta.json` en esta carpeta (ya está en `.gitignore`), **o** pega todo el JSON en la variable `FIREBASE_CUENTA_JSON`.
3. Sin cuenta de Firebase la API funciona igual y solo imprime la push en consola.

## Desplegar en AWS
Ver `deploy/README.md` en la raiz del repo (EC2 + Nginx + HTTPS con Certbot).
