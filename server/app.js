const Koa = require('koa');
const Router = require('@koa/router');
const { requireObjectBody, requireString } = require('./validation');
const { badRequest, unauthenticated } = require('./errors');
const { bodyParser } = require('@koa/bodyparser');
const { openDatabase } = require('./db');

const pictures = require("./pictures");

const { createToken, requireAuth } = require('./auth');

const db = openDatabase();
const app = new Koa();
app.context.db = db;
app.use(bodyParser());


const router = new Router({ prefix: '/api' });
const upload = new Router({ prefix: '/uploads' });

router.get('/', (ctx) => {
  ctx.body = { message: 'Hello, world!' };
});

// POST /api/auth/login - Sign in
router.post('/auth/login', async (ctx) => {
  const body = requireObjectBody(ctx.request.body);

  const username = requireString(body.username, 'username').toLowerCase();
  const password = requireString(body.password, 'password');

  if (typeof body.password !== 'string' || body.password.length === 0) {
    // throw badRequest('INVALID_INPUT', 'Password must be a non-empty string.');
    ctx.status = 401;
    ctx.body = { error: 'Please include at least 1 character in the password' };
    return;
  }

  // check if the username exists
  const user = ctx.db
    .prepare('SELECT id, username, password_hash FROM users WHERE username = ?')
    .get(username);

  if (!user) {
    //throw unauthenticated('This username doesnt exist');
    ctx.status = 401;
    ctx.body = { error: 'User with this username doesnt exist' };
    return;
  }

  const bcrypt = require('bcryptjs');

  if (!(await bcrypt.compare(password, user.password_hash))) {
    // throw unauthenticated('Wrong username or password.');
    ctx.status = 401;
    ctx.body = { error: 'Wrong username or password' };
    return;
  }

  console.log(username + " signed in successfully")

  ctx.body = {
    token: createToken(user.id),
    user: { id: user.id, username: user.username },
  };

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
  const existingUser = ctx.db
    .prepare('SELECT username FROM users WHERE username = ?')
    .get(username);

  if (existingUser) {
    throw badRequest('INVALID_INPUT', 'The username already exists');
  }

  const bcrypt = require('bcryptjs');
  const passwordHash = await bcrypt.hash(password, 12);

  const user = ctx.db
    .prepare('INSERT INTO users (username, password_hash) VALUES (?, ?) RETURNING id, username')
    .get(username, passwordHash);

  ctx.body = {
    token: createToken(user.id),
    user: { id: user.id, username: user.username },
  };

});

// GET  /api/pets - List pets, newest first (auth required)
router.get('/pets', (ctx) => {
  const pets = ctx.db
    .prepare(`
      SELECT id, name, rating, created_at
      FROM pets
      ORDER BY rating DESC, id DESC
    `)
    .all();

  ctx.body = { pets };
});

router.get('/feed', (ctx) => {
  // find a pair of pets
  const pets = ctx.db
    .prepare(`
      SELECT id, name
      FROM pets
      ORDER BY RANDOM()
      LIMIT 2
    `)
    .all();

  ctx.body = { pets };
});

// POST /api/pets - Add a pet with a photo (auth required)
router.post('/pets', requireAuth, async (ctx) => {
  const body = requireObjectBody(ctx.request.body);
  const name = requireString(body.name, 'name').trim();
  const photo = requireString(body.photo, 'photo');
  const filetype = requireString(body.filetype, 'filetype');

  if (name.length > 40) {
    throw badRequest('INVALID_INPUT', 'Pet name must be 40 characters or less.');
  }

  const initialScore = 100;

  const pet = ctx.db
    .prepare('INSERT INTO pets (name, user_id, rating, votes_count) VALUES (?, ?, ?, 0) RETURNING id, created_at')
    .get(name, ctx.state.userId, initialScore);

  await pictures.save(pet.id, photo, filetype);

  ctx.status = 201;
  ctx.body = {
    id: pet.id
  };
});


// PUT  /api/pets/:id/vote - Vote for a pet (auth required)
router.post('/vote', requireAuth, async (ctx) => {
  const body = requireObjectBody(ctx.request.body);
  const winnerId = requireString(body.winnerId, 'winnerId');
  const loserId = requireString(body.loserId, 'loserId');

  const pet = ctx.db
    .prepare('INSERT INTO votes (user_id, winner_id, loser_id) VALUES (?, ?, ?) RETURNING id, created_at')
    .get(ctx.state.userId, winnerId, loserId);

  // get pet1
  const winnerPet = ctx.db
    .prepare(`
      SELECT id, rating, votes_count
      FROM pets WHERE id = ?
    `)
    .get(winnerId);

  // get pet2
  const loserPet = ctx.db
    .prepare(`
      SELECT id, rating, votes_count
      FROM pets WHERE id = ?
    `)
    .get(loserId);

  // calculate the ELO score:
  const exponent = (loserPet.rating - winnerPet.rating) / 400
  // probability petA wins = 1 / (1 + 10 ^ exponent)
  const probability = 1 / (1 + Math.pow(10, exponent))

  const k = 20
  const ratingChange = k * (1 - probability)

  console.log("pet " + winnerPet.name + " won and its new rating is " + winnerPet.rating + " + " + ratingChange)

  // apply rating to loser
  ctx.db
    .prepare(`
      UPDATE pets SET rating = rating - ?, votes_count = votes_count + 1 WHERE id = ?
    `)
    .run(ratingChange, loserId);

  // apply rating to winner
  ctx.db
    .prepare(`
      UPDATE pets SET rating = rating + ?, votes_count = votes_count + 1 WHERE id = ?
    `)
    .run(ratingChange, winnerId);


  ctx.status = 201;
  ctx.body = {
    id: pet.id
  };
});

// GET  /api/leaderboard - Get the top 10 pets (auth required)
router.get('/leaderboard', (ctx) => {
  const pets = ctx.db
    .prepare(`
      SELECT id, name, rating, created_at
      FROM pets
      ORDER BY rating DESC, id DESC limit 10
    `)
    .all();

  ctx.body = { pets };
});



// GET  /uploads/:filename - Retrieve a photo (public)
upload.get("/:filename", (ctx) => {
  const picture = pictures.open(ctx.params.filename);

  if (!picture) {
    ctx.status = 404;
    ctx.body = { error: "Photo not found." };
    return;
  }

  ctx.type = picture.type;
  ctx.body = picture.stream;
});



app.use(router.routes());
app.use(router.allowedMethods());

app.use(upload.routes());
app.use(upload.allowedMethods());

const PORT = process.env.PORT || 3000;
if (require.main === module) {
  app.listen(PORT, () => {
    console.log(`Server running on http://localhost:${PORT}`);
  });
}

module.exports = app;
