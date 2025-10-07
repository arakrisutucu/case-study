CREATE TABLE IF NOT EXISTS organization (
    id                      UUID PRIMARY KEY,
    created_at              TIMESTAMPTZ NOT NULL,
    updated_at              TIMESTAMPTZ NOT NULL,
    created_by              UUID,
    updated_by              UUID,

    organization_name       VARCHAR(255) NOT NULL,
    normalized_org_name     VARCHAR(255) NOT NULL,
    registry_number         VARCHAR(64)  NOT NULL,
    contact_email           VARCHAR(255),
    company_size            TEXT,
    year_founded            INTEGER
);

ALTER TABLE organization
    ADD CONSTRAINT ux_organizations_registry_number UNIQUE (registry_number);

ALTER TABLE organization
    ADD CONSTRAINT ux_organizations_normalized_name UNIQUE (normalized_org_name);


CREATE INDEX IF NOT EXISTS idx_orgs_norm_name ON organization (normalized_org_name);
CREATE INDEX IF NOT EXISTS idx_orgs_registry ON organization (registry_number);
CREATE INDEX IF NOT EXISTS idx_orgs_year ON organization (year_founded);
CREATE INDEX IF NOT EXISTS idx_orgs_company_size ON organization (company_size);


CREATE TABLE IF NOT EXISTS user_organization_memberships (
    id              UUID PRIMARY KEY,
    created_at      TIMESTAMPTZ NOT NULL,
    updated_at      TIMESTAMPTZ NOT NULL,
    created_by      UUID,
    updated_by      UUID,

    user_id         UUID NOT NULL,
    organization_id UUID NOT NULL,

    UNIQUE (user_id, organization_id)
);

ALTER TABLE user_organization_memberships
    ADD CONSTRAINT fk_membership_user
        FOREIGN KEY (user_id) REFERENCES "user"(id) ON DELETE CASCADE;

ALTER TABLE user_organization_memberships
    ADD CONSTRAINT fk_membership_org
        FOREIGN KEY (organization_id) REFERENCES organization(id) ON DELETE CASCADE;

CREATE INDEX IF NOT EXISTS idx_memberships_user ON user_organization_memberships (user_id);
CREATE INDEX IF NOT EXISTS idx_memberships_org  ON user_organization_memberships (organization_id);