const Koa = require('koa');
const Router = require('@koa/router');
const { bodyParser } = require('@koa/bodyparser');
const { requireObjectBody, requireString } = require('./validation');
const { openDatabase } = require('./db');

const db = openDatabase();
const app = new Koa();
app.context.db = db;
app.use(bodyParser());


const router = new Router({ prefix: '/api' });

router.get('/', (ctx) => {
  ctx.body = { message: 'Hello, world!' };
});


router.post('/auth/login', async (ctx) => {
  const body = requireObjectBody(ctx.request.body);
  const username = requireString(body.username, 'username').toLowerCase();
  if (typeof body.password !== 'string' || body.password.length === 0) {
    throw badRequest('INVALID_INPUT', 'Password must be a non-empty string.');
  }

  ctx.status = 200;

  console.log(body)
});

// POST /api/auth/register - Create an account
router.post('/auth/register', async (ctx) => {
  const body = requireObjectBody(ctx.request.body);
  const username = requireString(body.username, 'username').toLowerCase();
  const password = requireString(body.password, 'password');
  if (typeof body.password !== 'string' || body.password.length === 0) {
    throw badRequest('INVALID_INPUT', 'Password must be a non-empty string.');
  }

  // check if the username exists
  const user = ctx.db
    .prepare('SELECT username FROM users WHERE username = ?')
    .get(username);

  if (user) {
    throw badRequest('INVALID_INPUT', 'The username already exists');
  }

  const bcrypt = require('bcryptjs');
  const passwordHash = await bcrypt.hash(password, 12);

  ctx.db
    .prepare('INSERT INTO users (username, password_hash) VALUES (?, ?)')
    .run(username, passwordHash);

  ctx.status = 200;

  console.log("added user for ", username)
});

router.get('/pets', (ctx) => {
  const pets = ctx.db
    .prepare(`
      SELECT id, created_at
      FROM pets
      ORDER BY created_at DESC, id DESC
    `)
    .all();

  ctx.body = { pets };
});

// API endpoints:
// POST /api/auth/login - Sign in
// GET  /api/pets - List pets, newest first (auth required)
// POST /api/pets - Add a pet with a photo (auth required)
// PUT  /api/pets/:id/vote - Vote for a pet (auth required)
// GET  /api/leaderboard - Get the top 10 pets (auth required)
// GET  /uploads/:filename - Retrieve a photo (public)


app.use(router.routes());
app.use(router.allowedMethods());

const PORT = process.env.PORT || 3000;
if (require.main === module) {
  app.listen(PORT, () => {
    console.log(`Server running on http://localhost:${PORT}`);
  });
}

module.exports = app;
