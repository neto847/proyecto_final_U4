// Notificaciones push con Firebase Admin SDK
// La cuenta de servicio vive solo aqui en el servidor, nunca en la app.
const fs = require('fs');
const db = require('./db');

let messaging = null;

try {
  const admin = require('firebase-admin');
  let cuenta = null;
  if (process.env.FIREBASE_CUENTA_JSON) {
    cuenta = JSON.parse(process.env.FIREBASE_CUENTA_JSON);
  } else {
    const ruta = process.env.FIREBASE_CUENTA_ARCHIVO || './firebase-cuenta.json';
    if (fs.existsSync(ruta)) cuenta = JSON.parse(fs.readFileSync(ruta, 'utf8'));
  }
  if (cuenta) {
    admin.initializeApp({ credential: admin.credential.cert(cuenta) });
    messaging = admin.messaging();
    console.log('Firebase listo');
  } else {
    console.log('Sin cuenta de Firebase: las push solo se mostraran en consola');
  }
} catch (e) {
  console.log('No se pudo iniciar Firebase:', e.message);
}

// Manda "lugar nuevo" a todos los exploradores que tengan dispositivo registrado
async function avisarLugarNuevo(lugar) {
  const filas = db.prepare(`
    SELECT d.token FROM dispositivos d
    JOIN usuarios u ON u.id = d.usuario_id
    WHERE u.rol = 'explorador'
  `).all();
  const tokens = filas.map((f) => f.token);
  if (tokens.length === 0) return;

  if (!messaging) {
    console.log('[push simulada] Lugar nuevo "' + lugar.nombre + '" para ' + tokens.length + ' dispositivos');
    return;
  }

  const respuesta = await messaging.sendEachForMulticast({
    tokens,
    notification: {
      title: 'Lugar nuevo',
      body: lugar.nombre + ' ya esta disponible',
    },
    // la app usa estos datos para abrir el detalle al tocar la notificacion
    data: { tipo: 'lugar_nuevo', lugarId: String(lugar.id) },
    android: { notification: { channelId: 'lugares_nuevos' } },
  });

  // borramos los tokens que ya no sirven
  respuesta.responses.forEach((r, i) => {
    if (!r.success) {
      const codigo = r.error && r.error.code;
      if (codigo === 'messaging/registration-token-not-registered' ||
          codigo === 'messaging/invalid-registration-token') {
        db.prepare('DELETE FROM dispositivos WHERE token = ?').run(tokens[i]);
      }
    }
  });
}

module.exports = { avisarLugarNuevo };
