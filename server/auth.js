const jwt = require('jsonwebtoken');
const { unauthenticated } = require('./errors');
const { configDotenv } = require('dotenv');

const JWT_SECRET = process.env.JWT_SECRET;

// make sure that the jwt secret exists
if (!JWT_SECRET) {
  throw new Error('JWT_SECRET must be set to a random value of at least 32 bytes.');
}

// generates a token for a user
function createToken(userId) {
  return jwt.sign({}, JWT_SECRET, {
    algorithm: 'HS256',
    subject: String(userId),
    expiresIn: '7d',
  });
}

function validateToken(token) {
  try {
    return jwt.verify(token, JWT_SECRET, { algorithms: ['HS256'] });
  } catch {
    throw unauthenticated();
  }
}

async function requireAuth(ctx, next) {
  // break down the saved token into props
  const [scheme, token, ...extra] = ctx.get('authorization').trim().split(/\s+/);

  if (scheme?.toLowerCase() !== 'bearer' || !token || extra.length > 0) {
    throw unauthenticated();
  }

  // extract the user id from the token
  const claims = validateToken(token);
  ctx.state.userId = Number(claims.sub);

  await next();
}

module.exports = { createToken, validateToken, requireAuth };
