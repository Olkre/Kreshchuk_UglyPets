-- Users and hashed login sessions for the pet-voting app.

CREATE TABLE IF NOT EXISTS users (
  id            INTEGER PRIMARY KEY,
  username      TEXT NOT NULL UNIQUE COLLATE NOCASE,
  password_hash TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS pets (
  id             INTEGER PRIMARY KEY,
  user_id        INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  name           TEXT NOT NULL CHECK (length(trim(name)) BETWEEN 1 AND 40),
  rating         REAL NOT NULL DEFAULT 100.0,
  votes_count    INTEGER NOT NULL DEFAULT 0,
  created_at     INTEGER NOT NULL DEFAULT (unixepoch() * 1000),

  photo_filename TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS votes (
  id             INTEGER PRIMARY KEY,
  user_id        INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  winner_id      INTEGER NOT NULL REFERENCES pets (id) ON DELETE CASCADE,
  loser_id       INTEGER NOT NULL REFERENCES pets (id) ON DELETE CASCADE,
  created_at     INTEGER NOT NULL DEFAULT (unixepoch() * 1000),

  -- prevent dublicate votes for vote integrity
  UNIQUE (user_id, winner_id, loser_id),
  UNIQUE (user_id, loser_id, winner_id)
);


CREATE TABLE IF NOT EXISTS sessions (
  token_hash TEXT PRIMARY KEY,
  user_id    INTEGER NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  expires_at INTEGER NOT NULL
);
