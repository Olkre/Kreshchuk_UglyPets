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
    jwt.verify(token, JWT_SECRET, { algorithm: 'HS256' })
  } catch {
    throw unauthenticated;
    return null;
  }
}

module.exports = { createToken, validateToken };
