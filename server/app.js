const Koa = require('koa');
const Router = require('@koa/router');
const { requireObjectBody, requireString } = require('./validation');
const { badRequest, unauthenticated, notFound, errorHandler, conflict } = require('./errors');
const { bodyParser } = require('@koa/bodyparser');
const { openDatabase } = require('./db');

const pictures = require("./pictures");

const { createToken, requireAuth } = require('./auth');

const db = openDatabase();
const app = new Koa();
app.context.db = db;

app.use(errorHandler);
app.use(bodyParser({ jsonLimit: '7mb' }));


const router = new Router({ prefix: '/api' });
const upload = new Router({ prefix: '/uploads' });


// mapping helper method to transofmr the db row into proper api object
function sqlToPetObject(row) {
  return {
    id: row.id,
    name: row.name,
    imageUrl: "/uploads/" + row.imageName,
    owner: { id: row.ownerId, username: row.username },
    voteCount: row.voteCount,
    createdAt: new Date(row.createdAt).toISOString(),
  };
}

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
    .prepare('SELECT id, username, passwordHash FROM users WHERE username = ?')
    .get(username);

  if (!user) {
    //throw unauthenticated('This username doesnt exist');
    ctx.status = 401;
    ctx.body = { error: 'User with this username doesnt exist' };
    return;
  }

  const bcrypt = require('bcryptjs');

  if (!(await bcrypt.compare(password, user.passwordHash))) {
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

  if (username.length < 3 || username.length > 20) {
    throw badRequest("INVALID_INPUT", "The username has to be from 3 to 20 characters")
  }

  if (password.length < 8) {
    throw badRequest("INVALID_INPUT", "The password needs to be at least 8 characters long")
  }

  // check if the username exists
  const existingUser = ctx.db
    .prepare('SELECT username FROM users WHERE username = ?')
    .get(username);

  if (existingUser) {
    throw conflict('USERNAME_TAKEN', 'That username is already taken.');
  }

  const bcrypt = require('bcryptjs');
  const passwordHash = await bcrypt.hash(password, 12);

  const user = ctx.db
    .prepare('INSERT INTO users (username, passwordHash) VALUES (?, ?) RETURNING id, username')
    .get(username, passwordHash);

  ctx.status = 201
  ctx.body = {
    token: createToken(user.id),
    user: { id: user.id, username: user.username },
  };

});

// GET  /api/pets - Lists a pair pets  (auth required)
// NOTE: different from requirements bc its not using a long feed but pair for comparison for tinder-like approach
router.get('/pets', requireAuth, (ctx) => {

  // find a pair of pets
  const items = ctx.db
    .prepare(`
      SELECT p.id, p.name, p.imageName, p.ownerId, p.voteCount, p.createdAt, u.username
      FROM pets AS p
      JOIN users AS u ON u.id = p.ownerId
      ORDER BY RANDOM()
      LIMIT 2
    `)
    .all();

  // future improvement: instead of taking two random objects, verify if user have already voted for them and also try to find someone with a similar rating

  ctx.body = { items: items.map(sqlToPetObject) };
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

  var filename = "";

  filename = await pictures.save(photo, filetype);

  const { id } = ctx.db
      .prepare('INSERT INTO pets (name, ownerId, rating, voteCount, imageName) VALUES (?, ?, ?, 0, ?) RETURNING id')
      .get(name, ctx.state.userId, initialScore, filename);

  const pet = ctx.db.prepare(`
    SELECT p.id, p.name, p.imageName, p.ownerId, p.voteCount, p.createdAt, u.username
    FROM pets AS p JOIN users AS u ON u.id = p.ownerId
    WHERE p.id = ?
  `).get(id);

  console.log("added a pet " + name)


  ctx.status = 201;
  ctx.body = sqlToPetObject(pet);
});


// PUT  /api/pets/:id/vote - Vote for a pet (auth required)
router.post('/vote', requireAuth, async (ctx) => {
  const body = requireObjectBody(ctx.request.body);
  const winnerId = requireString(body.winnerId, 'winnerId');
  const loserId = requireString(body.loserId, 'loserId');

  // check if pets exist

  // get pet1
  const winnerPet = ctx.db.prepare(`
    SELECT p.id, p.name, p.imageName, p.ownerId, p.voteCount, p.rating, p.createdAt, u.username
    FROM pets AS p JOIN users AS u ON u.id = p.ownerId
    WHERE p.id = ?
  `).get(winnerId);

  // get pet2
  const loserPet = ctx.db
    .prepare(`
      SELECT id, rating, voteCount
      FROM pets WHERE id = ?
    `)
    .get(loserId);

  if (winnerId === loserId) {
    throw badRequest('INVALID_INPUT', "Can't compare the same pets");
  }
  if (winnerPet == null || loserPet == null) {
    throw notFound('NOT_FOUND', "One of the pets does not exist. Please verify");
  }

  // check if the vote is unique:
  const previousVote = ctx.db
    .prepare('SELECT id FROM votes WHERE userId = ? AND winnerId = ? AND loserId = ?')
    .get(ctx.state.userId, winnerId, loserId);

  const previousVoteFlipped = ctx.db
    .prepare('SELECT id FROM votes WHERE userId = ? AND winnerId = ? AND loserId = ?')
    .get(ctx.state.userId, loserId, winnerId);

  if (previousVote != null || previousVoteFlipped != null) {
    //throw conflict('ALREADY_VOTED', "You already voted for this pair before");
    ctx.status = 200;
    ctx.body = {};
    return;
  }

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
      UPDATE pets SET rating = rating - ?, voteCount = voteCount + 1 WHERE id = ?
    `)
    .run(ratingChange, loserId);

  // apply rating to winner
  ctx.db
    .prepare(`
      UPDATE pets SET rating = rating + ?, voteCount = voteCount + 1 WHERE id = ?
    `)
    .run(ratingChange, winnerId);

  // store the vote itself
  const vote = ctx.db
      .prepare('INSERT INTO votes (userId, winnerId, loserId) VALUES (?, ?, ?) RETURNING id, createdAt')
      .get(ctx.state.userId, winnerId, loserId);

  ctx.status = 200;
  ctx.body = sqlToPetObject(winnerPet);
});

// GET  /api/leaderboard -  Get the top 10 pets (auth required)
router.get('/leaderboard', requireAuth, (ctx) => {
  const items = ctx.db.prepare(`
    SELECT p.id, p.name, p.voteCount, p.createdAt, p.imageName,
           owner.username, p.ownerId
    FROM pets AS p
    JOIN users AS owner ON owner.id = p.ownerId
    ORDER BY p.rating DESC,
    p.createdAt ASC
    LIMIT 10
  `).all();

  ctx.body = { items: items.map(sqlToPetObject) };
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
