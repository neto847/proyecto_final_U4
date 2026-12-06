const express = require('express');
const multer = require('multer');
const db = require('../db');
const { verificarToken, soloRol } = require('../auth');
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
  return db.prepare('SELECT * FROM lugares WHERE id = ?').get(id);
}

router.use(verificarToken);

// GET /places?q=texto
router.get('/', (req, res) => {
  const q = '%' + (req.query.q || '') + '%';
  const lugares = db.prepare(
    'SELECT * FROM lugares WHERE nombre LIKE ? ORDER BY id DESC'
  ).all(q);
  res.json(lugares);
});

// GET /places/:id
router.get('/:id', (req, res) => {
  const lugar = buscarLugar(req.params.id);
  if (!lugar) return res.status(404).json({ error: 'Lugar no encontrado' });
  res.json(lugar);
});

// POST /places  (solo guia)
router.post('/', soloRol('guia'), async (req, res) => {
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
router.put('/:id', soloRol('guia'), (req, res) => {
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
router.delete('/:id', soloRol('guia'), (req, res) => {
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

// POST /places/:id/checkin  (cualquier usuario)
router.post('/:id/checkin', (req, res) => {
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

// GET /places/:id/photos  -> mis fotos de este lugar
router.get('/:id/photos', (req, res) => {
  const fotos = db.prepare(
    'SELECT id, lugar_id, latitud, longitud, fecha FROM fotos WHERE lugar_id = ? AND usuario_id = ? ORDER BY id DESC'
  ).all(req.params.id, req.usuario.id);
  // url relativa para que la app arme la direccion completa
  res.json(fotos.map((f) => ({ ...f, url: '/photos/' + f.id + '/image' })));
});

// POST /places/:id/photos  (con check-in) campo "foto"
router.post('/:id/photos', subir.single('foto'), (req, res) => {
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
