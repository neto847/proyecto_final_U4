# TravelSnap

App móvil (Android) de navegación a lugares turísticos. Proyecto Integrador de la Unidad 4, Desarrollo de Dispositivos Móviles (UPChiapas).

Tiene dos roles:
- **Explorador:** ve lugares en el mapa, traza la ruta, registra su visita (check-in), toma fotos y recibe avisos de lugares nuevos.
- **Guía:** además publica, edita y borra sus propios lugares.
- **Invitado:** sin cuenta, solo ve el mapa.

## Equipo
- Luis Ernesto Díaz Díaz
- Russell Diosmany Gutiérrez

## Cómo está organizado
```
android/   app Kotlin (Jetpack Compose, MVVM + Clean Architecture, Hilt, Room)
backend/   API REST (Node, Express, SQLite, JWT, Firebase Admin)
docs/      requerimientos y diseño
```

Dentro de la app (`com.upchiapas.travelsnap`):
- `presentation/` pantallas (Compose) y ViewModels
- `domain/` modelos, interfaces de repositorios y casos de uso
- `data/` Retrofit, Room, DataStore y la implementación de los repositorios
- `di/` módulos de Hilt

## Hardware que usa la app
| Sensor | Tipo | Para qué |
|---|---|---|
| Cámara (CameraX) | flujo continuo | foto de la visita |
| GPS | respuesta única | distancia al lugar y check-in |
| Brújula | flujo continuo | flecha hacia el lugar |

Los permisos (ubicación, cámara y notificaciones) se piden con el flujo de 5 pasos: explicar, pedir, seguir sin la función si se niega y mandar a Ajustes si se niega para siempre.

## Cómo correrlo

### 1. API
Necesita Node 22.13 o superior.
```
cd backend
npm install
copy .env.example .env      (y cambia JWT_SECRET)
npm start
```
La API queda en `http://localhost:3000` y la documentación (Swagger) en `http://localhost:3000/docs`.
Pruebas de la API: `npm test`.

Para las notificaciones push guarda la clave de cuenta de servicio de Firebase como `backend/firebase-cuenta.json` (está en `.gitignore`, no se sube). Sin ella la API funciona y solo imprime la push en consola.

### 2. App
1. Abre la carpeta `android/` con Android Studio.
2. Pon el archivo `google-services.json` de Firebase en `android/app/` (ya viene en el repo).
3. (Solo si quieres usar la API local) cambia la dirección en `android/app/build.gradle.kts`:
   ```
   buildConfigField("String", "API_URL", "\"http://TU-IP:3000/\"")
   ```
   Si pruebas con el teléfono, usa la IP de tu PC en la misma Wi-Fi (`ipconfig`). Esa misma IP debe estar en `android/app/src/main/res/xml/network_security_config.xml`. Con el emulador se usa `10.0.2.2`.
4. Ejecuta la app (Run).

## API desplegada
La API corre en AWS EC2 con HTTPS: `https://travelsnap.duckdns.org` (Swagger en `/docs`). La app ya apunta ahí por defecto. Para desarrollar con la API local cambia `API_URL` a `http://TU-IP:3000/` y agrega esa IP en un `network_security_config.xml` que permita tráfico sin cifrar. Pasos de despliegue en `deploy/README.md`.

### 3. Pruebas unitarias de la app
```
cd android
gradlew testDebugUnitTest
```
Cubren validaciones, el caso de uso de login, el ViewModel de login y el de "Mis lugares", con repositorios falsos (sin red ni base de datos).

## Versiones principales
Las dependencias están en `android/gradle/libs.versions.toml`: Kotlin 2.4, Compose Material 3, Hilt, Room, Retrofit, CameraX y Firebase Messaging. El mapa es osmdroid (OpenStreetMap) y las rutas vienen de OSRM.

## API
Documentación completa en `backend/README.md` y en `/docs` (Swagger).
