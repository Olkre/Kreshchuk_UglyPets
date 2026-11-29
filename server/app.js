const Koa = require('koa');
const Router = require('@koa/router');

const app = new Koa();
const router = new Router({ prefix: '/api' });

router.get('/', (ctx) => {
  ctx.body = { message: 'Hello, world!' };
});

// API endpoints:
// POST /api/auth/register - Create an account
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
