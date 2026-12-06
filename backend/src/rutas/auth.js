const express = require('express');
const bcrypt = require('bcryptjs');
const db = require('../db');
const { crearToken } = require('../auth');

const router = express.Router();
const correoValido = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

// POST /auth/register
router.post('/register', (req, res) => {
  const { nombre, correo, password, rol } = req.body || {};

  if (!nombre || !correo || !password || !rol) {
    return res.status(400).json({ error: 'Faltan datos' });
  }
  if (!correoValido.test(correo)) {
    return res.status(400).json({ error: 'Correo no valido' });
  }
  if (password.length < 6) {
    return res.status(400).json({ error: 'La contrasena debe tener minimo 6 caracteres' });
  }
  if (rol !== 'explorador' && rol !== 'guia') {
    return res.status(400).json({ error: 'El rol debe ser explorador o guia' });
  }

  const existe = db.prepare('SELECT id FROM usuarios WHERE correo = ?').get(correo.toLowerCase());
  if (existe) {
    return res.status(409).json({ error: 'Ese correo ya esta registrado' });
  }

  const hash = bcrypt.hashSync(password, 10);
  const r = db.prepare(
    'INSERT INTO usuarios (nombre, correo, password, rol) VALUES (?, ?, ?, ?)'
  ).run(nombre, correo.toLowerCase(), hash, rol);

  res.status(201).json({ id: Number(r.lastInsertRowid), nombre, correo: correo.toLowerCase(), rol });
});

// POST /auth/login
router.post('/login', (req, res) => {
  const { correo, password } = req.body || {};
  if (!correo || !password) {
    return res.status(400).json({ error: 'Faltan datos' });
  }

  const u = db.prepare('SELECT * FROM usuarios WHERE correo = ?').get(correo.toLowerCase());
  if (!u || !bcrypt.compareSync(password, u.password)) {
    return res.status(401).json({ error: 'Correo o contrasena incorrectos' });
  }

  res.json({
    token: crearToken(u),
    usuario: { id: u.id, nombre: u.nombre, correo: u.correo, rol: u.rol },
  });
});

module.exports = router;
