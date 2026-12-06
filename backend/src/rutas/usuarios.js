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

// GET /users/me/favorites -> mis lugares favoritos
router.get('/me/favorites', verificarToken, (req, res) => {
  const lugares = db.prepare(`
    SELECT l.* FROM lugares l JOIN favoritos f ON f.lugar_id = l.id
    WHERE f.usuario_id = ? ORDER BY f.id DESC
  `).all(req.usuario.id);
  res.json(lugares);
});

module.exports = router;
