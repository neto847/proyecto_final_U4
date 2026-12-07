// Middlewares de seguridad: token JWT y rol
const jwt = require('jsonwebtoken');

const SECRET = process.env.JWT_SECRET || 'clave-solo-para-desarrollo';

function crearToken(usuario) {
  return jwt.sign(
    { id: usuario.id, rol: usuario.rol },
    SECRET,
    { expiresIn: '7d' }
  );
}

// Si no manda token o es invalido -> 401
function verificarToken(req, res, next) {
  const header = req.headers.authorization || '';
  const [tipo, token] = header.split(' ');
  if (tipo !== 'Bearer' || !token) {
    return res.status(401).json({ error: 'Falta el token' });
  }
  try {
    req.usuario = jwt.verify(token, SECRET);
    next();
  } catch (e) {
    return res.status(401).json({ error: 'Token invalido o vencido' });
  }
}

// Si el rol no es el correcto -> 403
function soloRol(rol) {
  return (req, res, next) => {
    if (req.usuario.rol !== rol) {
      return res.status(403).json({ error: 'Solo el rol ' + rol + ' puede hacer esto' });
    }
    next();
  };
}

// Lee el usuario si envia token valido; si no, regresa null (modo invitado)
function usuarioOpcional(req) {
  const header = req.headers.authorization || '';
  const [tipo, token] = header.split(' ');
  if (tipo !== 'Bearer' || !token) return null;
  try {
    return jwt.verify(token, SECRET);
  } catch (e) {
    return null;
  }
}

module.exports = { crearToken, verificarToken, soloRol, usuarioOpcional };
