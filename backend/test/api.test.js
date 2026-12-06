// Prueba de punta a punta: usa una base de datos en memoria
process.env.DB_PATH = ':memory:';
process.env.JWT_SECRET = 'prueba';

const test = require('node:test');
const assert = require('node:assert');
const app = require('../src/index');

let server, base;
test.before(async () => {
  await new Promise((ok) => { server = app.listen(0, ok); });
  base = 'http://localhost:' + server.address().port;
});
test.after(() => server.close());

async function pedir(metodo, ruta, cuerpo, token) {
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers.Authorization = 'Bearer ' + token;
  const r = await fetch(base + ruta, { method: metodo, headers, body: cuerpo ? JSON.stringify(cuerpo) : undefined });
  const texto = await r.text();
  return { status: r.status, datos: texto ? JSON.parse(texto) : null };
}

test('flujo completo', async () => {
  // registro y login
  let r = await pedir('POST', '/auth/register', { nombre: 'Guia', correo: 'g@a.com', password: '123456', rol: 'guia' });
  assert.equal(r.status, 201);
  r = await pedir('POST', '/auth/register', { nombre: 'Guia', correo: 'g@a.com', password: '123456', rol: 'guia' });
  assert.equal(r.status, 409);
  r = await pedir('POST', '/auth/register', { nombre: 'Via', correo: 'v@a.com', password: '123456', rol: 'explorador' });
  assert.equal(r.status, 201);
  r = await pedir('POST', '/auth/login', { correo: 'g@a.com', password: 'mala' });
  assert.equal(r.status, 401);

  const guia = (await pedir('POST', '/auth/login', { correo: 'g@a.com', password: '123456' })).datos.token;
  const explorador = (await pedir('POST', '/auth/login', { correo: 'v@a.com', password: '123456' })).datos.token;

  // sin token -> 401, rol incorrecto -> 403
  assert.equal((await pedir('GET', '/places')).status, 401);
  const lugarBody = { nombre: 'Cascada', descripcion: 'Bonita', latitud: 16.1, longitud: -92.5 };
  assert.equal((await pedir('POST', '/places', lugarBody, explorador)).status, 403);

  // dispositivo del explorador
  assert.equal((await pedir('POST', '/devices', { token: 'abc' }, explorador)).status, 201);

  // el guia crea lugar (dispara la push simulada)
  r = await pedir('POST', '/places', lugarBody, guia);
  assert.equal(r.status, 201);
  const id = r.datos.id;
  assert.equal((await pedir('POST', '/places', { ...lugarBody, latitud: 999 }, guia)).status, 400);

  // lista y detalle
  assert.equal((await pedir('GET', '/places', null, explorador)).datos.length, 1);
  assert.equal((await pedir('GET', '/places/999', null, explorador)).status, 404);

  // foto sin check-in -> 403
  const form = new FormData();
  form.append('foto', new Blob([new Uint8Array([1, 2, 3])], { type: 'image/jpeg' }), 'a.jpg');
  let f = await fetch(base + '/places/' + id + '/photos', { method: 'POST', headers: { Authorization: 'Bearer ' + explorador }, body: form });
  assert.equal(f.status, 403);

  // check-in lejos -> 400, cerca -> 201
  assert.equal((await pedir('POST', '/places/' + id + '/checkin', { latitud: 17, longitud: -92.5 }, explorador)).status, 400);
  assert.equal((await pedir('POST', '/places/' + id + '/checkin', { latitud: 16.1001, longitud: -92.5 }, explorador)).status, 201);

  // ahora la foto si
  f = await fetch(base + '/places/' + id + '/photos', { method: 'POST', headers: { Authorization: 'Bearer ' + explorador }, body: form });
  assert.equal(f.status, 201);
  const foto = await f.json();
  assert.equal((await fetch(base + foto.url)).status, 200);
  assert.equal((await pedir('GET', '/places/' + id + '/photos', null, explorador)).datos.length, 1);
  assert.equal((await pedir('DELETE', '/photos/' + foto.id, null, explorador)).status, 204);

  // comentarios: leer es publico, escribir pide sesion
  assert.equal((await pedir('GET', '/places/' + id + '/comments')).datos.length, 0);
  assert.equal((await pedir('POST', '/places/' + id + '/comments', { texto: 'Muy bonito' })).status, 401);
  assert.equal((await pedir('POST', '/places/' + id + '/comments', { texto: '   ' }, explorador)).status, 400);
  r = await pedir('POST', '/places/' + id + '/comments', { texto: 'Muy bonito' }, explorador);
  assert.equal(r.status, 201);
  assert.equal(r.datos.autor, 'Via');
  assert.equal((await pedir('GET', '/places/' + id + '/comments')).datos[0].texto, 'Muy bonito');

  // calificaciones: promedio publico, una por usuario, de 1 a 5
  assert.equal((await pedir('PUT', '/places/' + id + '/rating', { estrellas: 6 }, explorador)).status, 400);
  await pedir('PUT', '/places/' + id + '/rating', { estrellas: 4 }, explorador);
  r = await pedir('PUT', '/places/' + id + '/rating', { estrellas: 2 }, guia);
  assert.deepEqual(r.datos, { promedio: 3, total: 2, mia: 2 });
  r = await pedir('PUT', '/places/' + id + '/rating', { estrellas: 5 }, explorador);
  assert.equal(r.datos.total, 2);
  assert.equal((await pedir('GET', '/places/' + id + '/rating')).datos.mia, 0);
  assert.equal((await pedir('GET', '/places/' + id + '/rating', null, explorador)).datos.mia, 5);

  r = await pedir('GET', '/places/ratings');
  assert.equal(r.datos[0].promedio, 3.5);

  // favoritos
  assert.equal((await pedir('PUT', '/places/' + id + '/favorite', null, explorador)).status, 204);
  assert.equal((await pedir('PUT', '/places/' + id + '/favorite', null, explorador)).status, 204);
  assert.equal((await pedir('GET', '/users/me/favorites', null, explorador)).datos.length, 1);
  assert.equal((await pedir('GET', '/users/me/favorites', null, guia)).datos.length, 0);
  assert.equal((await pedir('DELETE', '/places/' + id + '/favorite', null, explorador)).status, 204);
  assert.equal((await pedir('GET', '/users/me/favorites', null, explorador)).datos.length, 0);

  // el guia edita y borra
  assert.equal((await pedir('PUT', '/places/' + id, { ...lugarBody, nombre: 'Nueva' }, guia)).status, 200);
  assert.equal((await pedir('DELETE', '/places/' + id, null, guia)).status, 204);

  // perfil, contacto, logout de dispositivo
  assert.equal((await pedir('GET', '/users/me', null, explorador)).datos.rol, 'explorador');
  assert.equal((await pedir('POST', '/contact', { nombre: 'A', correo: 'a@a.com', mensaje: 'hola' })).status, 201);
  assert.equal((await pedir('DELETE', '/devices/abc', null, explorador)).status, 204);
});
