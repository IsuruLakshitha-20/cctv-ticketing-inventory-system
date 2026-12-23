ALTER TABLE users ADD COLUMN username_normalized VARCHAR(80);
ALTER TABLE users ADD COLUMN email_normalized VARCHAR(254);
UPDATE users SET username_normalized = LOWER(TRIM(username));
UPDATE users SET email_normalized = LOWER(TRIM(email));
ALTER TABLE users ALTER COLUMN username_normalized SET NOT NULL;
ALTER TABLE users ALTER COLUMN email_normalized SET NOT NULL;
ALTER TABLE users ADD CONSTRAINT uq_users_username_normalized UNIQUE (username_normalized);
ALTER TABLE users ADD CONSTRAINT uq_users_email_normalized UNIQUE (email_normalized);

ALTER TABLE refresh_tokens ADD COLUMN family_id UUID;
UPDATE refresh_tokens SET family_id = id WHERE family_id IS NULL;
ALTER TABLE refresh_tokens ALTER COLUMN family_id SET NOT NULL;
CREATE INDEX idx_refresh_tokens_family_id ON refresh_tokens(family_id);
