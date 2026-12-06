// API de TravelSnap
const express = require('express');
const cors = require('cors');
const swaggerUi = require('swagger-ui-express');

const app = express();
app.use(cors());
app.use(express.json());

app.get('/', (req, res) => res.json({ api: 'TravelSnap', estado: 'ok', docs: '/docs' }));

app.use('/auth', require('./rutas/auth'));
app.use('/users', require('./rutas/usuarios'));
app.use('/contact', require('./rutas/contacto'));
app.use('/devices', require('./rutas/dispositivos'));
app.use('/places', require('./rutas/interacciones'));
app.use('/places', require('./rutas/lugares'));
app.use('/photos', require('./rutas/fotos'));

// documentacion Swagger
app.use('/docs', swaggerUi.serve, swaggerUi.setup(require('./swagger.json')));

// ruta que no existe
app.use((req, res) => res.status(404).json({ error: 'Ruta no encontrada' }));

// cualquier error inesperado
app.use((err, req, res, next) => {
  console.log(err);
  if (err.code === 'LIMIT_FILE_SIZE') {
    return res.status(400).json({ error: 'La foto pesa mas de 5 MB' });
  }
  res.status(500).json({ error: 'Error interno del servidor' });
});

const PORT = process.env.PORT || 3000;
if (require.main === module) {
  app.listen(PORT, () => console.log('API lista en el puerto ' + PORT));
}

module.exports = app;
