const Koa = require('koa');
const { errorHandler } = require('./errors');
const { bodyParser } = require('@koa/bodyparser');
const { openDatabase } = require('./db');
const { router, upload } = require('./routes')


const db = openDatabase();
const app = new Koa();
app.context.db = db;

app.use(errorHandler);
// increase the limit because the base64 adds some overhead
app.use(bodyParser({ jsonLimit: '7mb' }));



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
