// Comentarios, calificaciones y favoritos de los lugares.
// Se monta antes que /places para que leer comentarios y promedio sea publico (invitados).
const express = require('express');
const jwt = require('jsonwebtoken');
const db = require('../db');
const { verificarToken } = require('../auth');

const router = express.Router();

function existeLugar(id) {
  return db.prepare('SELECT id FROM lugares WHERE id = ?').get(id);
}

// si mandan token valido se sabe quien es; si no, sigue como invitado
function usuarioOpcional(req) {
  const [tipo, token] = (req.headers.authorization || '').split(' ');
  if (tipo !== 'Bearer' || !token) return null;
  try {
    return jwt.verify(token, process.env.JWT_SECRET || 'clave-solo-para-desarrollo');
  } catch (e) {
    return null;
  }
}

function resumenCalificacion(lugarId, usuarioId) {
  const r = db.prepare(
    'SELECT AVG(estrellas) AS promedio, COUNT(*) AS total FROM calificaciones WHERE lugar_id = ?'
  ).get(lugarId);
  const mia = usuarioId
    ? db.prepare('SELECT estrellas FROM calificaciones WHERE lugar_id = ? AND usuario_id = ?').get(lugarId, usuarioId)
    : null;
  return {
    promedio: r.total ? Math.round(r.promedio * 10) / 10 : 0,
    total: r.total,
    mia: mia ? mia.estrellas : 0,
  };
}

// GET /places/ratings  (publico) -> promedio de cada lugar calificado, en una sola llamada
router.get('/ratings', (req, res) => {
  const filas = db.prepare(
    'SELECT lugar_id, ROUND(AVG(estrellas), 1) AS promedio, COUNT(*) AS total FROM calificaciones GROUP BY lugar_id'
  ).all();
  res.json(filas);
});

// GET /places/:id/comments  (publico)
router.get('/:id/comments', (req, res) => {
  if (!existeLugar(req.params.id)) return res.status(404).json({ error: 'Lugar no encontrado' });
  const comentarios = db.prepare(`
    SELECT c.id, c.texto, c.fecha, u.nombre AS autor
    FROM comentarios c JOIN usuarios u ON u.id = c.usuario_id
    WHERE c.lugar_id = ? ORDER BY c.id DESC
  `).all(req.params.id);
  res.json(comentarios);
});

// POST /places/:id/comments  (con sesion)
router.post('/:id/comments', verificarToken, (req, res) => {
  if (!existeLugar(req.params.id)) return res.status(404).json({ error: 'Lugar no encontrado' });
  const texto = String((req.body || {}).texto || '').trim();
  if (!texto) return res.status(400).json({ error: 'Escribe el comentario' });
  if (texto.length > 500) return res.status(400).json({ error: 'El comentario es muy largo (maximo 500)' });

  const r = db.prepare('INSERT INTO comentarios (usuario_id, lugar_id, texto) VALUES (?, ?, ?)')
    .run(req.usuario.id, req.params.id, texto);
  const comentario = db.prepare(`
    SELECT c.id, c.texto, c.fecha, u.nombre AS autor
    FROM comentarios c JOIN usuarios u ON u.id = c.usuario_id WHERE c.id = ?
  `).get(Number(r.lastInsertRowid));
  res.status(201).json(comentario);
});

// GET /places/:id/rating  (publico; si mandan token incluye mi calificacion)
router.get('/:id/rating', (req, res) => {
  if (!existeLugar(req.params.id)) return res.status(404).json({ error: 'Lugar no encontrado' });
  const usuario = usuarioOpcional(req);
  res.json(resumenCalificacion(req.params.id, usuario && usuario.id));
});

// PUT /places/:id/rating  (con sesion) { estrellas: 1 a 5 }
router.put('/:id/rating', verificarToken, (req, res) => {
  if (!existeLugar(req.params.id)) return res.status(404).json({ error: 'Lugar no encontrado' });
  const estrellas = (req.body || {}).estrellas;
  if (!Number.isInteger(estrellas) || estrellas < 1 || estrellas > 5) {
    return res.status(400).json({ error: 'Las estrellas van de 1 a 5' });
  }
  db.prepare(`
    INSERT INTO calificaciones (usuario_id, lugar_id, estrellas) VALUES (?, ?, ?)
    ON CONFLICT (usuario_id, lugar_id) DO UPDATE SET estrellas = excluded.estrellas
  `).run(req.usuario.id, req.params.id, estrellas);
  res.json(resumenCalificacion(req.params.id, req.usuario.id));
});

// PUT /places/:id/favorite  (con sesion)
router.put('/:id/favorite', verificarToken, (req, res) => {
  if (!existeLugar(req.params.id)) return res.status(404).json({ error: 'Lugar no encontrado' });
  db.prepare('INSERT OR IGNORE INTO favoritos (usuario_id, lugar_id) VALUES (?, ?)')
    .run(req.usuario.id, req.params.id);
  res.status(204).end();
});

// DELETE /places/:id/favorite  (con sesion)
router.delete('/:id/favorite', verificarToken, (req, res) => {
  db.prepare('DELETE FROM favoritos WHERE usuario_id = ? AND lugar_id = ?')
    .run(req.usuario.id, req.params.id);
  res.status(204).end();
});

// Las rutas que no son de este archivo siguen a lugares.js
module.exports = router;
