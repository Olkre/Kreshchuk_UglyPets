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
    const isAppError = error instanceof AppError;
    const status = isAppError ? error.status : 500;
    if (!isAppError) console.error(error);
    ctx.status = status;
    ctx.body = {
      error: {
        code: isAppError ? error.code : 'INTERNAL_ERROR',
        message: isAppError ? error.message : 'An unexpected error occurred.',
      },
    };
  }
}

module.exports = { AppError, badRequest, unauthenticated, notFound, conflict, errorHandler };
