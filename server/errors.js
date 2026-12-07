class AppError extends Error {
  constructor(status, code, message) {
    super(message);
    this.name = 'AppError';
    this.status = status;
    this.code = code;
  }
}

const badRequest = (code, message) => new AppError(400, code, message);
const unauthenticated = (message = 'Please log in to continue.') =>
  new AppError(401, 'UNAUTHENTICATED', message);
const notFound = (code, message) => new AppError(404, code, message);
const conflict = (code, message) => new AppError(409, code, message);

async function errorHandler(ctx, next) {
  try {
    await next();
    if (ctx.status === 404 && ctx.body == null) {
      throw notFound('NOT_FOUND', 'The requested resource was not found.');
    }
  } catch (error) {
    const status = error?.status ?? 500;

    console.error(error)

    ctx.status = status;
    ctx.body = {
      error: status === 500
        ? 'Something went wrong. Please try again.'
        : error.message || 'The request could not be processed.',
    };
  }
}

module.exports = { AppError, badRequest, unauthenticated, notFound, conflict, errorHandler };
