const { badRequest } = require('./errors');


function requireObjectBody(body) {
  if (!body || typeof body !== 'object' || Array.isArray(body)) {
    throw badRequest('INVALID_BODY', 'The request body must be a JSON object.');
  }
  return body;
}

function requireString(value, field) {
  if (typeof value !== 'string' || value.trim() === '') {
    throw badRequest('INVALID_INPUT', `${field} must be a non-empty string.`);
  }
  return value.trim();
}


module.exports = { requireObjectBody, requireString };
