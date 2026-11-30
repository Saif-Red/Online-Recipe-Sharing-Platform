-- Run this once against an existing RecipeHub database before deploying
-- the PBKDF2 authentication update. Existing SHA-256 hashes remain valid
-- and are upgraded automatically when each user next logs in.

USE recipehub;

ALTER TABLE users
    MODIFY COLUMN password_hash VARCHAR(255) NOT NULL;
