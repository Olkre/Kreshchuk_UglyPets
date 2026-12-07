-- Users, pets and votes for the pet-voting app.
-- Column names are camelCase to match the JSON the API sends and receives.

CREATE TABLE IF NOT EXISTS users (
  id           INTEGER PRIMARY KEY,
  username     TEXT NOT NULL UNIQUE COLLATE NOCASE,
  passwordHash TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS pets (
  id        INTEGER PRIMARY KEY,
  ownerId   INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  name      TEXT NOT NULL CHECK (length(trim(name)) BETWEEN 1 AND 40),
  rating    REAL NOT NULL DEFAULT 100.0,
  voteCount INTEGER NOT NULL DEFAULT 0,
  createdAt INTEGER NOT NULL DEFAULT (unixepoch() * 1000),

  -- path the photo is served at, e.g. /uploads/12.png
  imageName  TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS votes (
  id        INTEGER PRIMARY KEY,
  userId    INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  winnerId  INTEGER NOT NULL REFERENCES pets (id) ON DELETE CASCADE,
  loserId   INTEGER NOT NULL REFERENCES pets (id) ON DELETE CASCADE,
  createdAt INTEGER NOT NULL DEFAULT (unixepoch() * 1000),

  -- prevent dublicate votes for vote integrity
  UNIQUE (userId, winnerId, loserId),
  UNIQUE (userId, loserId, winnerId)
);

CREATE TABLE IF NOT EXISTS sessions (
  tokenHash TEXT PRIMARY KEY,
  userId    INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  expiresAt INTEGER NOT NULL
);
