const express = require('express');
const db = require('../db');
const { verificarToken } = require('../auth');

const router = express.Router();

// GET /users/me
router.get('/me', verificarToken, (req, res) => {
  const u = db.prepare('SELECT id, nombre, correo, rol FROM usuarios WHERE id = ?').get(req.usuario.id);
  if (!u) return res.status(401).json({ error: 'El usuario ya no existe' });
  res.json(u);
});

// PUT /users/me -> editar nombre del perfil
router.put('/me', verificarToken, (req, res) => {
  const nombre = String((req.body || {}).nombre || '').trim();
  if (nombre.length < 2) {
    return res.status(400).json({ error: 'El nombre debe tener al menos 2 caracteres' });
  }
  const u = db.prepare('SELECT id FROM usuarios WHERE id = ?').get(req.usuario.id);
  if (!u) return res.status(401).json({ error: 'El usuario ya no existe' });

  db.prepare('UPDATE usuarios SET nombre = ? WHERE id = ?').run(nombre, req.usuario.id);
  const actualizado = db.prepare('SELECT id, nombre, correo, rol FROM usuarios WHERE id = ?').get(req.usuario.id);
  res.json(actualizado);
});

// DELETE /users/me -> eliminar cuenta y todos los datos asociados
router.delete('/me', verificarToken, (req, res) => {
  const uid = req.usuario.id;
  const u = db.prepare('SELECT id FROM usuarios WHERE id = ?').get(uid);
  if (!u) return res.status(404).json({ error: 'Usuario no encontrado' });

  // si era guia, borrar dependientes de sus lugares publicados
  const misLugares = db.prepare('SELECT id FROM lugares WHERE guia_id = ?').all(uid);
  for (const l of misLugares) {
    db.prepare('DELETE FROM fotos WHERE lugar_id = ?').run(l.id);
    db.prepare('DELETE FROM checkins WHERE lugar_id = ?').run(l.id);
    db.prepare('DELETE FROM comentarios WHERE lugar_id = ?').run(l.id);
    db.prepare('DELETE FROM calificaciones WHERE lugar_id = ?').run(l.id);
    db.prepare('DELETE FROM favoritos WHERE lugar_id = ?').run(l.id);
    db.prepare('DELETE FROM lugares WHERE id = ?').run(l.id);
  }

  db.prepare('DELETE FROM dispositivos WHERE usuario_id = ?').run(uid);
  db.prepare('DELETE FROM favoritos WHERE usuario_id = ?').run(uid);
  db.prepare('DELETE FROM calificaciones WHERE usuario_id = ?').run(uid);
  db.prepare('DELETE FROM comentarios WHERE usuario_id = ?').run(uid);
  db.prepare('DELETE FROM fotos WHERE usuario_id = ?').run(uid);
  db.prepare('DELETE FROM checkins WHERE usuario_id = ?').run(uid);
  db.prepare('DELETE FROM usuarios WHERE id = ?').run(uid);
  res.status(204).end();
});

// GET /users/me/favorites -> mis lugares favoritos
router.get('/me/favorites', verificarToken, (req, res) => {
  const lugares = db.prepare(`
    SELECT l.*,
      (SELECT pf.id FROM fotos pf WHERE pf.lugar_id = l.id ORDER BY pf.id DESC LIMIT 1) AS portada_foto_id
    FROM lugares l JOIN favoritos f ON f.lugar_id = l.id
    WHERE f.usuario_id = ? ORDER BY f.id DESC
  `).all(req.usuario.id);
  res.json(lugares);
});

// GET /users/me/photos -> todas mis fotos publicadas
router.get('/me/photos', verificarToken, (req, res) => {
  const fotos = db.prepare(`
    SELECT f.id, f.lugar_id, l.nombre AS lugar_nombre, f.usuario_id, f.latitud, f.longitud, f.fecha
    FROM fotos f JOIN lugares l ON l.id = f.lugar_id
    WHERE f.usuario_id = ?
    ORDER BY f.id DESC
  `).all(req.usuario.id);
  res.json(fotos.map((f) => ({ ...f, url: '/photos/' + f.id + '/image' })));
});

module.exports = router;
