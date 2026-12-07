const express = require('express');
const multer = require('multer');
const db = require('../db');
const { verificarToken, soloRol, usuarioOpcional } = require('../auth');
const { avisarLugarNuevo } = require('../push');

const router = express.Router();
const subir = multer({ storage: multer.memoryStorage(), limits: { fileSize: 5 * 1024 * 1024 } });

const DISTANCIA_MAXIMA = 100; // metros para poder hacer check-in

// distancia entre dos coordenadas en metros (formula de Haversine)
function distanciaMetros(lat1, lon1, lat2, lon2) {
  const rad = (g) => (g * Math.PI) / 180;
  const R = 6371000;
  const dLat = rad(lat2 - lat1);
  const dLon = rad(lon2 - lon1);
  const a = Math.sin(dLat / 2) ** 2 +
    Math.cos(rad(lat1)) * Math.cos(rad(lat2)) * Math.sin(dLon / 2) ** 2;
  return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}

function coordenadasValidas(lat, lon) {
  return typeof lat === 'number' && typeof lon === 'number' &&
    lat >= -90 && lat <= 90 && lon >= -180 && lon <= 180;
}

function buscarLugar(id) {
  return db.prepare(`
    SELECT l.*,
      (SELECT f.id FROM fotos f WHERE f.lugar_id = l.id ORDER BY f.id DESC LIMIT 1) AS portada_foto_id
    FROM lugares l WHERE l.id = ?
  `).get(id);
}

// GET /places?q=texto  (publico: permite explorar como invitado)
router.get('/', (req, res) => {
  const q = '%' + (req.query.q || '') + '%';
  const lugares = db.prepare(`
    SELECT l.*,
      (SELECT f.id FROM fotos f WHERE f.lugar_id = l.id ORDER BY f.id DESC LIMIT 1) AS portada_foto_id
    FROM lugares l
    WHERE l.nombre LIKE ?
    ORDER BY l.id DESC
  `).all(q);
  res.json(lugares);
});

// GET /places/:id  (publico)
router.get('/:id', (req, res) => {
  const lugar = buscarLugar(req.params.id);
  if (!lugar) return res.status(404).json({ error: 'Lugar no encontrado' });
  res.json(lugar);
});

// POST /places  (solo guia)
router.post('/', verificarToken, soloRol('guia'), async (req, res) => {
  const { nombre, descripcion, latitud, longitud } = req.body || {};
  if (!nombre || !descripcion) {
    return res.status(400).json({ error: 'Faltan nombre o descripcion' });
  }
  if (!coordenadasValidas(latitud, longitud)) {
    return res.status(400).json({ error: 'Coordenadas no validas' });
  }

  const r = db.prepare(
    'INSERT INTO lugares (nombre, descripcion, latitud, longitud, guia_id) VALUES (?, ?, ?, ?, ?)'
  ).run(nombre, descripcion, latitud, longitud, req.usuario.id);

  const lugar = buscarLugar(Number(r.lastInsertRowid));
  res.status(201).json(lugar);

  // evento de negocio: avisar a los exploradores (si falla no afecta la respuesta)
  avisarLugarNuevo(lugar).catch((e) => console.log('Error en push:', e.message));
});

// PUT /places/:id  (solo el guia dueno)
router.put('/:id', verificarToken, soloRol('guia'), (req, res) => {
  const lugar = buscarLugar(req.params.id);
  if (!lugar) return res.status(404).json({ error: 'Lugar no encontrado' });
  if (lugar.guia_id !== req.usuario.id) {
    return res.status(403).json({ error: 'Este lugar es de otro guia' });
  }

  const { nombre, descripcion, latitud, longitud } = req.body || {};
  if (!nombre || !descripcion) {
    return res.status(400).json({ error: 'Faltan nombre o descripcion' });
  }
  if (!coordenadasValidas(latitud, longitud)) {
    return res.status(400).json({ error: 'Coordenadas no validas' });
  }

  db.prepare('UPDATE lugares SET nombre=?, descripcion=?, latitud=?, longitud=? WHERE id=?')
    .run(nombre, descripcion, latitud, longitud, lugar.id);
  res.json(buscarLugar(lugar.id));
});

// DELETE /places/:id  (solo el guia dueno)
router.delete('/:id', verificarToken, soloRol('guia'), (req, res) => {
  const lugar = buscarLugar(req.params.id);
  if (!lugar) return res.status(404).json({ error: 'Lugar no encontrado' });
  if (lugar.guia_id !== req.usuario.id) {
    return res.status(403).json({ error: 'Este lugar es de otro guia' });
  }
  db.prepare('DELETE FROM fotos WHERE lugar_id = ?').run(lugar.id);
  db.prepare('DELETE FROM checkins WHERE lugar_id = ?').run(lugar.id);
  db.prepare('DELETE FROM comentarios WHERE lugar_id = ?').run(lugar.id);
  db.prepare('DELETE FROM calificaciones WHERE lugar_id = ?').run(lugar.id);
  db.prepare('DELETE FROM favoritos WHERE lugar_id = ?').run(lugar.id);
  db.prepare('DELETE FROM lugares WHERE id = ?').run(lugar.id);
  res.status(204).end();
});

// POST /places/:id/checkin  (con sesion)
router.post('/:id/checkin', verificarToken, (req, res) => {
  const lugar = buscarLugar(req.params.id);
  if (!lugar) return res.status(404).json({ error: 'Lugar no encontrado' });

  const { latitud, longitud } = req.body || {};
  if (!coordenadasValidas(latitud, longitud)) {
    return res.status(400).json({ error: 'Coordenadas no validas' });
  }

  const metros = Math.round(distanciaMetros(latitud, longitud, lugar.latitud, lugar.longitud));
  if (metros > DISTANCIA_MAXIMA) {
    return res.status(400).json({
      error: 'Estas a ' + metros + ' metros, acercate a menos de ' + DISTANCIA_MAXIMA,
      distancia: metros,
    });
  }

  db.prepare(`
    INSERT INTO checkins (usuario_id, lugar_id, latitud, longitud) VALUES (?, ?, ?, ?)
    ON CONFLICT (usuario_id, lugar_id) DO UPDATE SET latitud = excluded.latitud,
      longitud = excluded.longitud, fecha = CURRENT_TIMESTAMP
  `).run(req.usuario.id, lugar.id, latitud, longitud);

  res.status(201).json({ mensaje: 'Check-in registrado', distancia: metros });
});

// GET /places/:id/photos  -> fotos publicas del lugar (o ?mias=1 para solo las del usuario)
router.get('/:id/photos', (req, res) => {
  const lugar = buscarLugar(req.params.id);
  if (!lugar) return res.status(404).json({ error: 'Lugar no encontrado' });

  if (req.query.mias === '1') {
    const usuario = usuarioOpcional(req);
    if (!usuario) return res.status(401).json({ error: 'Falta el token' });
    const mias = db.prepare(`
      SELECT f.id, f.lugar_id, f.usuario_id, u.nombre AS autor, f.latitud, f.longitud, f.fecha
      FROM fotos f JOIN usuarios u ON u.id = f.usuario_id
      WHERE f.lugar_id = ? AND f.usuario_id = ?
      ORDER BY f.id DESC
    `).all(req.params.id, usuario.id);
    return res.json(mias.map((f) => ({ ...f, url: '/photos/' + f.id + '/image' })));
  }

  const fotos = db.prepare(`
    SELECT f.id, f.lugar_id, f.usuario_id, u.nombre AS autor, f.latitud, f.longitud, f.fecha
    FROM fotos f JOIN usuarios u ON u.id = f.usuario_id
    WHERE f.lugar_id = ?
    ORDER BY f.id DESC
  `).all(req.params.id);
  res.json(fotos.map((f) => ({ ...f, url: '/photos/' + f.id + '/image' })));
});

// POST /places/:id/photos  (con check-in) campo "foto"
router.post('/:id/photos', verificarToken, subir.single('foto'), (req, res) => {
  const lugar = buscarLugar(req.params.id);
  if (!lugar) return res.status(404).json({ error: 'Lugar no encontrado' });

  const hizoCheckin = db.prepare(
    'SELECT id FROM checkins WHERE usuario_id = ? AND lugar_id = ?'
  ).get(req.usuario.id, lugar.id);
  if (!hizoCheckin) {
    return res.status(403).json({ error: 'Primero haz check-in en este lugar' });
  }

  if (!req.file) return res.status(400).json({ error: 'Falta la foto (campo "foto")' });
  if (!req.file.mimetype.startsWith('image/')) {
    return res.status(400).json({ error: 'El archivo debe ser una imagen' });
  }

  const latitud = req.body.latitud !== undefined ? parseFloat(req.body.latitud) : null;
  const longitud = req.body.longitud !== undefined ? parseFloat(req.body.longitud) : null;

  const r = db.prepare(
    'INSERT INTO fotos (usuario_id, lugar_id, latitud, longitud, tipo, imagen) VALUES (?, ?, ?, ?, ?, ?)'
  ).run(req.usuario.id, lugar.id, latitud, longitud, req.file.mimetype, req.file.buffer);

  const id = Number(r.lastInsertRowid);
  res.status(201).json({ id, lugar_id: lugar.id, latitud, longitud, url: '/photos/' + id + '/image' });
});

module.exports = router;
