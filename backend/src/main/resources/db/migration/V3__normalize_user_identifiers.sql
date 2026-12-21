ALTER TABLE users ADD COLUMN username_normalized VARCHAR(80);
ALTER TABLE users ADD COLUMN email_normalized VARCHAR(254);
ALTER TABLE refresh_tokens ALTER COLUMN token_hash TYPE VARCHAR(64);

UPDATE users SET username_normalized = LOWER(TRIM(username));
UPDATE users SET email_normalized = LOWER(TRIM(email));

ALTER TABLE users ALTER COLUMN username_normalized SET NOT NULL;
ALTER TABLE users ALTER COLUMN email_normalized SET NOT NULL;

ALTER TABLE users ADD CONSTRAINT uq_users_username_normalized UNIQUE (username_normalized);
ALTER TABLE users ADD CONSTRAINT uq_users_email_normalized UNIQUE (email_normalized);

DROP INDEX uq_users_username_lower;
DROP INDEX uq_users_email_lower;
