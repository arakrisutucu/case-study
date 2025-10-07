CREATE TABLE IF NOT EXISTS invitation (
    id                 UUID PRIMARY KEY,
    created_at         TIMESTAMPTZ NOT NULL,
    updated_at         TIMESTAMPTZ NOT NULL,
    created_by         UUID,
    updated_by         UUID,

    user_id            UUID NOT NULL,
    organization_id    UUID NOT NULL,
    invitation_message TEXT,
    status             TEXT NOT NULL DEFAULT 'PENDING'
);

ALTER TABLE invitation
    ADD CONSTRAINT fk_invitations_user
        FOREIGN KEY (user_id) REFERENCES "user"(id) ON DELETE CASCADE;

ALTER TABLE invitation
    ADD CONSTRAINT fk_invitations_org
        FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE CASCADE;

CREATE UNIQUE INDEX IF NOT EXISTS ux_invitations_pending_unique
    ON invitation (user_id, organization_id)
    WHERE status = 'PENDING';

CREATE INDEX IF NOT EXISTS idx_invitations_created_at ON invitation (created_at);
CREATE INDEX IF NOT EXISTS idx_invitations_status ON invitation (status);