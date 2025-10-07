CREATE TABLE IF NOT EXISTS "user" (
    id                 UUID PRIMARY KEY,
    created_at         TIMESTAMPTZ NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL,
    created_by         UUID,
    updated_by         UUID,

    email              VARCHAR(255) NOT NULL,
    full_name          VARCHAR(255) NOT NULL,
    normalized_name    VARCHAR(255) NOT NULL,
    status             TEXT NOT NULL DEFAULT 'PENDING',
    role               TEXT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_users_email_lower ON "user" (lower(email));

CREATE UNIQUE INDEX IF NOT EXISTS ux_users_normalized_name ON "user" (normalized_name);

CREATE INDEX IF NOT EXISTS idx_users_status ON "user" (status);
CREATE INDEX IF NOT EXISTS idx_users_normalized_name ON "user" (normalized_name);