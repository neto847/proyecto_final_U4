# TravelSnap - Ingeniería de requerimientos

Proyecto Integrador · Unidad 4 (MVP) · Desarrollo de aplicaciones móviles
Integrantes: Ernesto Díaz y (nombre de la pareja)
Versión 1.0 · Noviembre 2026

---

## 1. Descripción del negocio

**TravelSnap** es una app para viajeros que quieren guardar recuerdos de los lugares que visitan.

Un **guía** da de alta lugares turísticos (por ejemplo un mirador, una cascada, una iglesia) con su nombre, descripción y coordenadas. El **viajero** ve esos lugares, se orienta con la brújula para llegar, hace *check-in* cuando está cerca y entonces puede tomar fotos que se guardan con su ubicación.

**Problema que resuelve:** hoy las fotos de un viaje quedan regadas en la galería y no se sabe en qué lugar exacto se tomaron. Además, los guías no tienen un lugar sencillo para dar a conocer sus puntos de interés.

**Valor para los actores**
- Viajero: encuentra lugares, llega a ellos y guarda sus fotos ordenadas por lugar.
- Guía: publica sus lugares y los viajeros se enteran con una notificación.

**Arquitectura general:** app Android (Kotlin, Compose) + API REST propia con base de datos + notificaciones push con Firebase.

---

## 2. Roles de usuario

| Rol | Qué hace |
|---|---|
| Viajero | Explora lugares, hace check-in, toma fotos, ve su galería |
| Guía | Crea, edita y elimina lugares; los publica |

Los dos roles se registran en la app. Al registrarse se elige el rol.

### Matriz rol × funcionalidad

| Funcionalidad | Viajero | Guía |
|---|:---:|:---:|
| Registro / Login / Logout | ✔ | ✔ |
| Contáctame | ✔ | ✔ |
| Ver lista de lugares | ✔ | ✔ |
| Ver detalle de un lugar | ✔ | ✔ |
| Ver lugares sin conexión | ✔ | ✔ |
| Brújula hacia un lugar | ✔ | |
| Check-in con GPS | ✔ | |
| Tomar foto con la cámara | ✔ | |
| Ver mis fotos de un lugar | ✔ | |
| Crear lugar | | ✔ |
| Editar lugar | | ✔ |
| Eliminar lugar | | ✔ |
| Recibir push de lugar nuevo | ✔ | |
| Ver perfil | ✔ | ✔ |

---

## 3. Procesos de negocio

### Proceso 1: Visitar un lugar (viajero)
Va desde que el viajero busca un lugar hasta que llega y confirma que está ahí.

```
Viajero abre la app
   -> Inicia sesión
   -> Ve la lista de lugares
   -> Abre el detalle de un lugar
   -> Pulsa "Cómo llegar" (se abre la brújula, pide permiso de ubicación)
   -> Camina siguiendo la flecha de la brújula
   -> Pulsa "Check-in" (el GPS lee su posición una sola vez)
   -> ¿Está a menos de 100 m del lugar?
        Sí -> Check-in registrado en la API
        No -> Mensaje "Estás a X metros, acércate más"
```

### Proceso 2: Registrar fotos del viaje (viajero)
Se hace después del check-in.

```
Viajero con check-in hecho en un lugar
   -> Pulsa "Tomar foto" (pide permiso de cámara)
   -> Ve la vista previa de la cámara en vivo
   -> Toma la foto
   -> La app agrega las coordenadas y la sube a la API
   -> La foto aparece en "Mis fotos" de ese lugar
```

### Proceso 3: Publicar un lugar (guía)
Del guía al viajero, termina en una notificación.

```
Guía inicia sesión
   -> Pulsa "Nuevo lugar"
   -> Llena nombre, descripción y coordenadas (puede usar su ubicación actual)
   -> Guarda el lugar (la API valida que sea rol guía)
   -> La API manda una notificación push a todos los viajeros
   -> Los viajeros tocan la notificación y se abre el detalle del lugar nuevo
```

---

## 4. Historias de usuario

Prioridad con MoSCoW: **M** = Must, **S** = Should, **C** = Could, **W** = Won't (no en este MVP).

### Cuenta y acceso

**HU-01 · Registro (M)**
Como visitante, quiero registrarme con nombre, correo, contraseña y rol, para poder usar la app.
Criterios de aceptación:
- El correo debe tener formato válido y la contraseña mínimo 6 caracteres.
- Si el correo ya existe, se muestra el error que manda el servidor.
- Al registrarme correctamente paso al Login.

**HU-02 · Login (M)**
Como usuario registrado, quiero iniciar sesión con correo y contraseña, para entrar a mi cuenta.
Criterios de aceptación:
- Si los datos son correctos entro a la pantalla de mi rol.
- Si son incorrectos veo el mensaje de error.
- Al cerrar y abrir la app sigo con la sesión iniciada.

**HU-03 · Cerrar sesión (M)**
Como usuario, quiero cerrar sesión, para que nadie más use mi cuenta.
Criterios de aceptación:
- Se borra el token y el rol guardados.
- No puedo regresar con el botón Atrás.
- Si la API responde 401, la app me manda al Login.

**HU-04 · Contáctame (M)**
Como usuario, quiero enviar un mensaje al equipo, para pedir ayuda o dar comentarios.
Criterios de aceptación:
- El formulario tiene nombre, correo y mensaje, y valida que no estén vacíos.
- El mensaje se envía a la API y veo confirmación.
- Hay botones para abrir correo, teléfono y WhatsApp.

**HU-05 · Ver mi perfil (S)**
Como usuario, quiero ver mis datos, para confirmar con qué cuenta estoy.
Criterios de aceptación:
- Muestra nombre, correo y rol, tomados de la API (`users/me`).

### Proceso 1: visitar un lugar

**HU-06 · Ver lista de lugares (M)**
Como viajero, quiero ver los lugares publicados, para elegir cuál visitar.
Criterios de aceptación:
- Muestra estado de carga, lista vacía y error con botón de reintentar.
- Cada elemento muestra nombre y una descripción corta.

**HU-07 · Ver detalle de un lugar (M)**
Como viajero, quiero abrir un lugar, para leer su descripción y ver su ubicación.
Criterios de aceptación:
- Muestra nombre, descripción, coordenadas y los botones "Cómo llegar" y "Check-in" (solo viajero).

**HU-08 · Ver lugares sin internet (M)**
Como viajero, quiero ver los lugares ya cargados aunque no tenga conexión, para no depender de la señal en el viaje.
Criterios de aceptación:
- La lista se guarda en Room.
- Sin internet, se muestra lo guardado.
- Al volver la red, se actualiza.

**HU-09 · Brújula hacia el lugar (M)**
Como viajero, quiero una flecha que me indique la dirección del lugar, para saber hacia dónde caminar.
Criterios de aceptación:
- Pide permiso de ubicación antes de usarla.
- La flecha gira con el sensor de orientación del teléfono.
- Al salir de la pantalla se deja de escuchar el sensor.

**HU-10 · Check-in con GPS (M)**
Como viajero, quiero hacer check-in, para dejar registrado que ya estoy en el lugar.
Criterios de aceptación:
- Se lee la ubicación una sola vez al pulsar el botón.
- Si estoy a menos de 100 m se registra en la API.
- Si estoy lejos, se muestra a cuántos metros estoy.
- Si negué el permiso, se explica por qué no puedo hacer check-in.

### Proceso 2: registrar fotos

**HU-11 · Tomar foto (M)**
Como viajero con check-in, quiero tomar una foto con la cámara, para guardar el recuerdo.
Criterios de aceptación:
- Pide permiso de cámara en el momento, con explicación si lo negué antes.
- Muestra la vista previa en vivo.
- La foto se envía a la API con las coordenadas.
- Si no hice check-in, el botón no está disponible.

**HU-12 · Ver mis fotos de un lugar (M)**
Como viajero, quiero ver las fotos que tomé en un lugar, para recordar mi visita.
Criterios de aceptación:
- Muestra las fotos en cuadrícula, con estados de carga, vacío y error.

**HU-13 · Eliminar una foto (S)**
Como viajero, quiero borrar una foto, para quitar las que salieron mal.
Criterios de aceptación:
- Pide confirmación antes de borrar.
- Solo puedo borrar mis propias fotos (la API responde 403 si no).

### Proceso 3: publicar un lugar

**HU-14 · Crear lugar (M)**
Como guía, quiero crear un lugar, para que los viajeros lo conozcan.
Criterios de aceptación:
- Formulario con nombre, descripción, latitud y longitud, con validaciones.
- Hay un botón "Usar mi ubicación actual" (GPS, una lectura).
- Un viajero que intente crear un lugar recibe 403 de la API.

**HU-15 · Editar lugar (M)**
Como guía, quiero editar mis lugares, para corregir datos.
Criterios de aceptación:
- Solo puedo editar los lugares que yo creé.

**HU-16 · Eliminar lugar (S)**
Como guía, quiero eliminar un lugar, para quitar los que ya no existen.
Criterios de aceptación:
- Pide confirmación y la lista se actualiza.

**HU-17 · Recibir notificación de lugar nuevo (M)**
Como viajero, quiero que me avisen cuando se publique un lugar, para enterarme al momento.
Criterios de aceptación:
- La app pide el permiso de notificaciones (Android 13+).
- El dispositivo se registra en la API al iniciar sesión y se desasocia al cerrarla.
- La notificación la manda la API con Firebase Admin SDK.
- Al tocarla, abre el detalle del lugar.

### Extras

**HU-18 · Buscar lugar por nombre (S)**
Como viajero, quiero buscar en la lista, para encontrar un lugar rápido.
Criterios de aceptación:
- Se filtra la lista mientras escribo.

**HU-19 · Marcar favoritos (C)**
Como viajero, quiero marcar lugares favoritos, para tenerlos a la mano.

**HU-20 · Compartir foto en redes (W)**
Fuera del MVP. Queda para una versión futura.

---

## 5. Priorización MoSCoW y alcance del MVP

| Prioridad | Historias |
|---|---|
| **Must** (entra al MVP) | HU-01, 02, 03, 04, 06, 07, 08, 09, 10, 11, 12, 14, 15, 17 |
| **Should** (si hay tiempo) | HU-05, 13, 16, 18 |
| **Could** | HU-19 |
| **Won't** (después) | HU-20 |

**Total:** 20 historias, de las cuales 14 son Must. El MVP se queda con las Must. Las Should se hacen solo si sobra tiempo.

### Hardware usado (3 tipos, cada uno ligado a un proceso)

| Hardware | Tipo de uso | Proceso | Historias |
|---|---|---|---|
| Cámara (CameraX) | Flujo continuo (vista previa en vivo) | Proceso 2 | HU-11 |
| GPS (ubicación) | Respuesta única (una lectura) | Procesos 1 y 3 | HU-10, HU-14 |
| Brújula (sensor de orientación) | Flujo continuo | Proceso 1 | HU-09 |

---

## 6. Wireframes de las historias Must

**Login (HU-02)**
```
+--------------------------+
|        TravelSnap        |
|                          |
|  Correo     [__________] |
|  Contraseña [__________] |
|                          |
|        [ Entrar ]        |
|  ¿No tienes cuenta?      |
|        Regístrate        |
|          Contáctanos     |
+--------------------------+
```

**Registro (HU-01)**
```
+--------------------------+
|  <- Crear cuenta         |
|  Nombre     [__________] |
|  Correo     [__________] |
|  Contraseña [__________] |
|  Rol   (o) Viajero       |
|        ( ) Guía         |
|       [ Registrarme ]    |
+--------------------------+
```

**Contáctame (HU-04)**
```
+--------------------------+
|  <- Contáctame           |
|  Nombre   [____________] |
|  Correo   [____________] |
|  Mensaje  [____________] |
|           [____________] |
|        [ Enviar ]        |
|  [Correo] [Llamar] [WA]  |
+--------------------------+
```

**Lista de lugares (HU-06, HU-08)**
```
+--------------------------+
|  Lugares        [perfil] |
| +----------------------+ |
| | Cascada El Chiflón   | |
| | Cascada de 70 m...   | |
| +----------------------+ |
| | Mirador del Cañón    | |
| | Vista panorámica...  | |
| +----------------------+ |
|            [ + ] (guía)  |
+--------------------------+
```

**Detalle de lugar (HU-07, HU-09, HU-10, HU-11)**
```
+--------------------------+
|  <- Cascada El Chiflón   |
|  Descripción del lugar   |
|  Lat: 16.1  Lon: -92.5   |
|                          |
|  [ Cómo llegar ]         |
|  [ Check-in ]            |
|  [ Tomar foto ]          |
|  [ Mis fotos ]           |
+--------------------------+
```

**Brújula (HU-09)**
```
+--------------------------+
|  <- Cómo llegar          |
|            ^             |
|          /   \           |
|            |             |
|      Faltan 230 m        |
+--------------------------+
```

**Cámara (HU-11)**
```
+--------------------------+
|  +--------------------+  |
|  |                    |  |
|  |  vista previa      |  |
|  |  en vivo           |  |
|  |                    |  |
|  +--------------------+  |
|        ( O )             |
+--------------------------+
```

**Mis fotos (HU-12)**
```
+--------------------------+
|  <- Mis fotos            |
|  [foto][foto][foto]      |
|  [foto][foto]            |
+--------------------------+
```

**Crear / editar lugar (HU-14, HU-15)**
```
+--------------------------+
|  <- Nuevo lugar          |
|  Nombre      [_________] |
|  Descripción [_________] |
|  Latitud     [_________] |
|  Longitud    [_________] |
|  [ Usar mi ubicación ]   |
|       [ Guardar ]        |
+--------------------------+
```

**Diálogo de permiso denegado (HU-09, 10, 11)**
```
+--------------------------+
|  Necesitamos la cámara   |
|  para tomar tus fotos.   |
|  [Cancelar] [Ir a Ajustes]|
+--------------------------+
```

---

## 7. Requisitos no funcionales (resumen)
- Android 8.0 (API 26) o superior.
- La comunicación con la API es por HTTPS con token JWT.
- Las contraseñas no se guardan en texto plano en el servidor.
- La cuenta de servicio de Firebase vive solo en el servidor, nunca en la app.

## 8. Endpoints mínimos que saldrán de este documento
`POST /auth/register` · `POST /auth/login` · `GET /users/me` · `POST /contact` · `POST /devices` · `DELETE /devices/{token}` · `GET/POST/PUT/DELETE /places` · `POST /places/{id}/checkin` · `GET/POST/DELETE /places/{id}/photos`
