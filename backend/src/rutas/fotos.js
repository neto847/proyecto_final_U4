const express = require('express');
const db = require('../db');
const { verificarToken, soloRol } = require('../auth');

const router = express.Router();

// GET /photos/:id/image  -> devuelve la imagen (publica, para que la app la cargue facil)
router.get('/:id/image', (req, res) => {
  const foto = db.prepare('SELECT tipo, imagen FROM fotos WHERE id = ?').get(req.params.id);
  if (!foto) return res.status(404).json({ error: 'Foto no encontrada' });
  res.set('Content-Type', foto.tipo);
  res.send(Buffer.from(foto.imagen));
});

// DELETE /photos/:id  (solo el viajero dueno)
router.delete('/:id', verificarToken, soloRol('viajero'), (req, res) => {
  const foto = db.prepare('SELECT usuario_id FROM fotos WHERE id = ?').get(req.params.id);
  if (!foto) return res.status(404).json({ error: 'Foto no encontrada' });
  if (foto.usuario_id !== req.usuario.id) {
    return res.status(403).json({ error: 'Esa foto no es tuya' });
  }
  db.prepare('DELETE FROM fotos WHERE id = ?').run(req.params.id);
  res.status(204).end();
});

module.exports = router;
