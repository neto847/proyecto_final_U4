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

module.exports = router;
