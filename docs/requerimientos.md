# TravelSnap - Ingeniería de requerimientos

Proyecto Integrador · Unidad 4 (MVP) · Desarrollo de aplicaciones móviles
Integrantes: Luis Ernesto Díaz y Russell Diosmany Gutiérrez
Versión 2.0 · Diciembre 2026

> Cambios de la versión 2.0: la app se replantea como una **herramienta de navegación** (mapa, rutas y brújula). Los roles pasan a ser **Explorador** y **Guía**. Se agregan el modo invitado, favoritos, calificaciones, comentarios, perfil y ajustes, y los wireframes se basan en el diseño de Figma "Interfaz Movil_U4".

---

## 1. Descripción del negocio

**TravelSnap** ayuda a las personas a descubrir y llegar a lugares de interés, y a guardar sus recuerdos ahí mismo.

La app abre en un **mapa**. El **guía** publica lugares (un mirador, una cascada, una iglesia) con su descripción y su ubicación. El **explorador** ve los lugares cercanos o sugeridos, abre la ficha de uno, traza la **ruta** para llegar, se orienta con la **brújula** y, al llegar, hace **check-in** con el GPS y toma **fotos** con la cámara, que se guardan en su perfil y en la ficha del lugar. También puede calificar, comentar y guardar favoritos.

**Problema que resuelve:** las personas no siempre saben qué lugares vale la pena visitar ni cómo llegar, y sus fotos quedan regadas en la galería sin saber dónde se tomaron. Los guías locales no tienen un canal sencillo para dar a conocer sus lugares ni para avisar cuando agregan uno nuevo.

**Valor para los actores**
- Explorador: encuentra lugares, llega a ellos con ruta y brújula, y conserva sus fotos ordenadas por lugar.
- Guía: publica sus lugares y los exploradores se enteran al instante con una notificación.

**Arquitectura general:** app Android (Kotlin, Compose) + API REST propia con base de datos, desplegada en AWS con HTTPS + notificaciones push con Firebase.

---

## 2. Roles de usuario

| Rol | Qué hace |
|---|---|
| **Explorador** | Explora el mapa, traza rutas, usa la brújula, hace check-in, toma fotos, califica, comenta y guarda favoritos |
| **Guía** | Todo lo del explorador, y además crea, edita y elimina sus propios lugares desde "Mis lugares" |
| *Invitado* | No es un rol. Es el modo sin cuenta: solo puede ver el mapa y las fichas. Para cualquier otra acción se le pide iniciar sesión |

Al registrarse se elige entre Explorador y Guía. Cada rol llega a su propia pantalla de inicio.

### Matriz rol × funcionalidad

| Funcionalidad | Invitado | Explorador | Guía |
|---|:---:|:---:|:---:|
| Ver mapa y lugares | ✔ | ✔ | ✔ |
| Ver ficha de un lugar | ✔ | ✔ | ✔ |
| Registro / Login | ✔ | | |
| Cerrar sesión | | ✔ | ✔ |
| Contáctame (en Ajustes > Ayuda) | ✔ | ✔ | ✔ |
| Trazar ruta hacia un lugar | | ✔ | ✔ |
| Brújula hacia un lugar | | ✔ | ✔ |
| Check-in con GPS | | ✔ | ✔ |
| Tomar foto con la cámara | | ✔ | ✔ |
| Ver mis fotos (Publicaciones) | | ✔ | ✔ |
| Calificar y comentar | | ✔ | ✔ |
| Favoritos | | ✔ | ✔ |
| Crear, editar y eliminar lugares | | | ✔ |
| Pantalla "Mis lugares" | | | ✔ |
| Recibir push de lugar nuevo | | ✔ | |
| Ver perfil y ajustes | | ✔ | ✔ |

---

## 3. Procesos de negocio

### Proceso 1: Llegar a un lugar (navegación)
```
El usuario abre la app (con o sin sesión)
   -> Ve el mapa con los lugares (pestañas "Sugerencia" y "Cerca de ti")
   -> Toca un pin: se abre la ficha del lugar
   -> Inicia sesión si es invitado
   -> Pulsa "Cómo llegar"
        - Se pide el permiso de ubicación
        - Se dibuja la ruta en el mapa con distancia y tiempo
   -> Se orienta con la brújula mientras camina
   -> Llega al lugar
```

### Proceso 2: Registrar mi visita (check-in y fotos)
```
El explorador está en un lugar
   -> Pulsa "Check-in" (el GPS lee la posición una sola vez)
   -> ¿Está a menos de 100 m del lugar?
        No -> Mensaje "Estás a X metros, acércate más"
        Sí -> Check-in registrado en la API
   -> Pulsa "Añadir foto" (se pide el permiso de cámara)
   -> Ve la vista previa de la cámara en vivo y toma la foto
   -> La foto se sube a la API con sus coordenadas
   -> Aparece en la ficha del lugar y en "Publicaciones" de su perfil
```

### Proceso 3: Publicar un lugar (guía)
```
El guía inicia sesión (va a "Mis lugares")
   -> Pulsa "Nuevo lugar"
   -> Llena nombre, descripción y ubicación (puede usar su ubicación actual)
   -> Guarda: la API valida que el rol sea guía
   -> La API envía una notificación push a los exploradores
   -> El explorador toca la notificación y se abre la ficha del lugar nuevo
```

---

## 4. Historias de usuario

Prioridad MoSCoW: **M** = Must (entra al MVP), **S** = Should (si hay tiempo), **C** = Could, **W** = Won't (no en este MVP).

### Cuenta y acceso

**HU-01 · Registro (M)**
Como visitante, quiero registrarme con nombre, correo, contraseña y rol, para usar la app.
Criterios de aceptación:
- El correo debe tener formato válido y la contraseña mínimo 6 caracteres.
- Si el correo ya existe, se muestra el error del servidor.
- Al registrarme correctamente paso al Login.

**HU-02 · Login (M)**
Como usuario registrado, quiero iniciar sesión con correo y contraseña, para entrar a mi cuenta.
Criterios de aceptación:
- Si los datos son correctos entro a la pantalla de mi rol.
- Si son incorrectos veo el error del servidor.
- Al cerrar y abrir la app la sesión sigue iniciada.

**HU-03 · Cerrar sesión (M)**
Como usuario, quiero cerrar sesión, para proteger mi cuenta.
Criterios de aceptación:
- Se borran el token y el rol guardados, y se desasocia el dispositivo de las notificaciones.
- Regreso al Login y no puedo volver con el botón Atrás.
- Si la API responde 401, la app me manda al Login.

**HU-04 · Contáctame (M)**
Como usuario, quiero enviar un mensaje al equipo, para pedir ayuda o dar comentarios.
Criterios de aceptación:
- Se accede desde Ajustes > Ayuda, y también desde el Login.
- El formulario valida nombre, correo y mensaje, y los envía a la API.
- Hay botones para abrir correo, teléfono y WhatsApp.

**HU-05 · Explorar como invitado (S)**
Como visitante, quiero ver el mapa sin crear cuenta, para conocer la app antes de registrarme.
Criterios de aceptación:
- Puedo ver el mapa, los pines y la ficha de un lugar.
- Al intentar trazar ruta, hacer check-in, comentar o subir fotos, la app me lleva al Login.

**HU-06 · Perfil con publicaciones y favoritos (S)**
Como usuario, quiero ver mi perfil, para encontrar mis fotos y mis lugares favoritos.
Criterios de aceptación:
- Muestra mi nombre, mi rol, mis publicaciones (fotos) y mis favoritos.

**HU-07 · Eliminar mi cuenta (C)**
Como usuario, quiero eliminar mi cuenta, para borrar mis datos.
Criterios de aceptación:
- Pide confirmación antes de borrar.
- Se eliminan mi cuenta y mis fotos, y regreso al Login.

### Proceso 1: llegar a un lugar

**HU-08 · Ver lugares en el mapa (M)**
Como explorador, quiero ver los lugares en el mapa, para elegir a dónde ir.
Criterios de aceptación:
- La pestaña "Sugerencia" muestra todos los lugares y "Cerca de ti" los ordena por distancia a mi ubicación.
- Hay estados de carga, vacío y error con botón de reintentar.
- El botón de ubicación centra el mapa en mí.

**HU-09 · Ver la ficha de un lugar (M)**
Como explorador, quiero abrir la ficha de un lugar, para conocer su descripción y su calificación.
Criterios de aceptación:
- Muestra nombre, descripción, distancia desde mi posición y las fotos del lugar.
- Tiene los botones "Cómo llegar", "Añadir foto" y "Comentar".

**HU-10 · Trazar la ruta hacia un lugar (M)**
Como explorador, quiero ver la ruta hasta el lugar, para saber cómo llegar.
Criterios de aceptación:
- Pide el permiso de ubicación en el momento, con explicación si lo negué antes.
- Dibuja la ruta en el mapa y muestra distancia y tiempo estimado.
- Puedo abrir la navegación externa del teléfono.
- Si no hay internet para calcular la ruta, muestro la línea recta y lo aviso.

**HU-11 · Brújula hacia el lugar (M)**
Como explorador, quiero una flecha que apunte hacia el lugar, para orientarme mientras camino.
Criterios de aceptación:
- La flecha gira con el sensor de orientación del teléfono.
- Muestra los metros que faltan.
- Al salir de la pantalla se deja de escuchar el sensor.

**HU-12 · Buscar un lugar (S)**
Como explorador, quiero buscar por nombre, para encontrar un lugar rápido.
Criterios de aceptación:
- Se filtra la lista mientras escribo y al tocar un resultado se centra el mapa.

**HU-13 · Ver lugares sin conexión (M)**
Como explorador, quiero ver los lugares ya cargados sin internet, para no depender de la señal.
Criterios de aceptación:
- Los lugares se guardan en Room.
- Sin internet se muestran los guardados con un aviso.
- Al volver la red se actualizan.

**HU-14 · Favoritos (S)**
Como explorador, quiero marcar lugares como favoritos, para tenerlos a la mano.
Criterios de aceptación:
- Se marcan y desmarcan desde la ficha y se guardan en la API.
- Aparecen en la sección "Favoritos" de mi perfil.

**HU-15 · Calificar un lugar (S)**
Como explorador, quiero calificar con estrellas, para ayudar a otros.
Criterios de aceptación:
- Una calificación de 1 a 5 por usuario, guardada en la API.

**HU-16 · Comentar un lugar (S)**
Como explorador, quiero dejar un comentario, para compartir mi experiencia.
Criterios de aceptación:
- El comentario se guarda en la API y se ve en la ficha con el nombre del autor.

### Proceso 2: registrar mi visita

**HU-17 · Check-in con GPS (M)**
Como explorador, quiero hacer check-in, para dejar registrado que ya estoy en el lugar.
Criterios de aceptación:
- Se lee la ubicación una sola vez al pulsar el botón.
- Si estoy a menos de 100 m se registra en la API; si no, se muestra a cuántos metros estoy.
- Si negué el permiso, se explica por qué no puedo hacer check-in y, si lo negué de forma permanente, hay un botón a Ajustes.

**HU-18 · Tomar una foto (M)**
Como explorador con check-in, quiero tomar una foto con la cámara, para guardar el recuerdo.
Criterios de aceptación:
- Pide el permiso de cámara en el momento, con explicación si lo negué antes y botón a Ajustes si lo negué de forma permanente.
- Muestra la vista previa en vivo y libera la cámara al salir.
- La foto se sube a la API con sus coordenadas.
- Si no hice check-in, el botón no está disponible.

**HU-19 · Ver mis fotos (M)**
Como explorador, quiero ver mis fotos, para recordar mis visitas.
Criterios de aceptación:
- La sección "Publicaciones" de mi perfil las muestra en cuadrícula, con estados de carga, vacío y error.
- En la ficha de un lugar veo las fotos de ese lugar.

**HU-20 · Eliminar una foto (S)**
Como explorador, quiero borrar una foto mía, para quitar las que salieron mal.
Criterios de aceptación:
- Pide confirmación y solo puedo borrar mis fotos (la API responde 403 si no).

### Proceso 3: publicar un lugar

**HU-21 · Crear un lugar (M)**
Como guía, quiero crear un lugar, para que los exploradores lo conozcan.
Criterios de aceptación:
- Formulario con nombre, descripción y coordenadas, con validaciones.
- Un botón "Usar mi ubicación actual" lee el GPS una sola vez.
- Un explorador que intente crear un lugar recibe 403 de la API.

**HU-22 · Editar un lugar (M)**
Como guía, quiero editar mis lugares, para corregir datos.
Criterios de aceptación:
- Solo puedo editar los lugares que yo creé.

**HU-23 · Eliminar un lugar (S)**
Como guía, quiero eliminar un lugar mío, para quitar los que ya no existen.
Criterios de aceptación:
- Pide confirmación y la lista se actualiza.

**HU-24 · Notificación de lugar nuevo (M)**
Como explorador, quiero que me avisen cuando se publique un lugar, para enterarme al momento.
Criterios de aceptación:
- La app pide el permiso de notificaciones (Android 13+) y usa un canal propio.
- El dispositivo se registra en la API al iniciar sesión y se desasocia al cerrarla.
- La notificación la envía la API con Firebase Admin SDK cuando un guía crea un lugar.
- Al tocarla se abre la ficha de ese lugar.

**HU-25 · Mis lugares (M)**
Como guía, quiero una pantalla con mis lugares, para administrarlos.
Criterios de aceptación:
- Es el destino de inicio del guía y muestra solo los lugares que yo creé.
- Desde ahí puedo crear, editar y eliminar.

---

## 5. Priorización MoSCoW y alcance del MVP

| Prioridad | Historias |
|---|---|
| **Must** (MVP) | HU-01, 02, 03, 04, 08, 09, 10, 11, 13, 17, 18, 19, 21, 22, 24, 25 |
| **Should** (si hay tiempo) | HU-05, 06, 12, 14, 15, 16, 20, 23 |
| **Could** | HU-07 |
| **Won't** (después) | Recuperar contraseña, inicio de sesión con usuario o fecha de nacimiento (aparecen en Figma pero no se implementan) |

**Total:** 25 historias, 16 Must.

### Hardware (3 tipos, cada uno al servicio de un proceso)

| Hardware | Tipo de uso | Proceso | Historias |
|---|---|---|---|
| Cámara (CameraX) | Flujo continuo (vista previa en vivo) | Proceso 2 | HU-18 |
| GPS (ubicación) | Respuesta única (una lectura) | Procesos 1, 2 y 3 | HU-10, 17, 21 |
| Brújula (sensor de orientación) | Flujo continuo | Proceso 1 | HU-11 |

Todos los permisos siguen los 5 pasos: declarar, comprobar, explicar, pedir y reaccionar (concedido, negado con degradación y negado permanente con botón a Ajustes).

---

## 6. Wireframes de las historias Must

Basados en el diseño de Figma "Interfaz Movil_U4".

**Login (HU-02)**
```
+--------------------------+
|        Sign in           |
|  Correo     [__________] |
|  Contraseña [__________] |
|        [ Log in ]        |
|  Crear cuenta            |
|  Entrar como invitado    |
+--------------------------+
```

**Crear cuenta (HU-01)**
```
+--------------------------+
|     Create account       |
|  Nombre     [__________] |
|  Correo     [__________] |
|  Contraseña [__________] |
|  Rol  (o) Explorador     |
|       ( ) Guía           |
|    [ Create account ]    |
+--------------------------+
```

**Mapa principal (HU-08)**
```
+--------------------------+
|  [Sugerencia][Cerca de ti] (o)|
|                          |
|        [foto]            |
|          📍               |
|     📍   [foto]           |
|                          |
|                  [📷]    |
|                  [🎯]    |
|                  [🔍]    |
+--------------------------+
```

**Ficha del lugar (HU-09)**
```
+--------------------------+
| Catedral de San Marcos   |
| [foto][foto][foto][foto] |
| *****  *****  *****      |
| (o) Comentarios...       |
| [Añadir comentario]      |
| [Añadir foto] [Cómo llegar]|
| [Check-in]               |
+--------------------------+
```

**Ruta (HU-10)**
```
+--------------------------+
| Ruta hacia Catedral      |
| 1.2 km · ~15 min  [GPS][x]|
|     (mapa con línea      |
|      azul hasta el pin)  |
+--------------------------+
```

**Brújula (HU-11)**
```
+--------------------------+
|  <- Cómo llegar          |
|            ^             |
|          /   \           |
|            |             |
|      Faltan 230 m        |
+--------------------------+
```

**Cámara (HU-18)**
```
+--------------------------+
|  +--------------------+  |
|  |  vista previa      |  |
|  |  en vivo           |  |
|  +--------------------+  |
|        ( O )             |
+--------------------------+
```

**Perfil (HU-06, HU-19)**
```
+--------------------------+
| [⚙]             Juan Pérez|
| Publicaciones            |
| [foto][foto][foto]       |
| Favoritos                |
| [foto][foto][foto]       |
+--------------------------+
```

**Ajustes (HU-03, HU-04)**
```
+--------------------------+
| Ajustes                  |
| Comentarios              |
| Acerca de                |
| Cuenta                   |
| Valorar                  |
| Ayuda (Contáctame)       |
| Cerrar sesión            |
| Eliminar cuenta          |
+--------------------------+
```

**Contáctame (HU-04)**
```
+--------------------------+
|  <- Contáctame           |
|  Nombre   [____________] |
|  Correo   [____________] |
|  Mensaje  [____________] |
|        [ Enviar ]        |
|  [Correo] [Llamar] [WA]  |
+--------------------------+
```

**Mis lugares y formulario del guía (HU-21, 22, 25)**
```
+--------------------------+      +--------------------------+
| Mis lugares        [+]   |      |  <- Nuevo lugar          |
| Cascada El Chiflón  [✎][🗑]|      |  Nombre      [_________] |
| Mirador del Cañón   [✎][🗑]|      |  Descripción [_________] |
+--------------------------+      |  Latitud     [_________] |
                                  |  Longitud    [_________] |
                                  |  [ Usar mi ubicación ]   |
                                  |       [ Guardar ]        |
                                  +--------------------------+
```

**Diálogo de permiso denegado (HU-10, 17, 18)**
```
+--------------------------+
|  Necesitamos la cámara   |
|  para tomar tus fotos.   |
|  [Cancelar] [Ir a Ajustes]|
+--------------------------+
```

---

## 7. Requisitos no funcionales
- Android 8.0 (API 26) o superior.
- La comunicación con la API es por HTTPS con token JWT.
- Las contraseñas no se guardan en texto plano en el servidor.
- La cuenta de servicio de Firebase vive solo en el servidor, nunca en la app.
- La API se despliega en AWS con HTTPS y base de datos en el servidor.

## 8. Endpoints mínimos
`POST /auth/register` · `POST /auth/login` · `GET /users/me` · `POST /contact` · `POST /devices` · `DELETE /devices/{token}` · `GET/POST/PUT/DELETE /places` · `POST /places/{id}/checkin` · `GET/POST /places/{id}/photos` · `DELETE /photos/{id}` · `GET/POST /places/{id}/comments` · `PUT /places/{id}/rating` · `GET/PUT/DELETE /places/{id}/favorite` · `GET /users/me/favorites` · `GET /users/me/photos`
