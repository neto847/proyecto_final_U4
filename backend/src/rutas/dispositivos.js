const express = require('express');
const db = require('../db');
const { verificarToken } = require('../auth');

const router = express.Router();
router.use(verificarToken);

// POST /devices  -> registra el token FCM del telefono al iniciar sesion
router.post('/', (req, res) => {
  const { token } = req.body || {};
  if (!token) return res.status(400).json({ error: 'Falta el token del dispositivo' });

  // si el token ya existia (otro usuario en el mismo telefono) se pasa al usuario actual
  db.prepare('DELETE FROM dispositivos WHERE token = ?').run(token);
  db.prepare('INSERT INTO dispositivos (usuario_id, token) VALUES (?, ?)').run(req.usuario.id, token);
  res.status(201).json({ mensaje: 'Dispositivo registrado' });
});

// DELETE /devices/:token  -> se llama al cerrar sesion
router.delete('/:token', (req, res) => {
  db.prepare('DELETE FROM dispositivos WHERE token = ? AND usuario_id = ?')
    .run(req.params.token, req.usuario.id);
  res.status(204).end();
});

module.exports = router;
