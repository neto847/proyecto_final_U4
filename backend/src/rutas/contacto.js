const express = require('express');
const db = require('../db');

const router = express.Router();

// POST /contact  (no pide token, tambien se usa antes de entrar)
router.post('/', (req, res) => {
  const { nombre, correo, mensaje } = req.body || {};
  if (!nombre || !correo || !mensaje) {
    return res.status(400).json({ error: 'Faltan datos' });
  }
  db.prepare('INSERT INTO contactos (nombre, correo, mensaje) VALUES (?, ?, ?)')
    .run(nombre, correo, mensaje);
  res.status(201).json({ mensaje: 'Recibimos tu mensaje, gracias' });
});

module.exports = router;
