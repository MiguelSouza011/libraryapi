ALTER TABLE usuario
    ADD COLUMN IF NOT EXISTS auth_provider VARCHAR(20) NOT NULL DEFAULT 'LOCAL';

ALTER TABLE usuario
    ADD COLUMN IF NOT EXISTS provider_subject VARCHAR(255);

ALTER TABLE usuario
    ALTER COLUMN senha DROP NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uk_usuario_provider_subject
    ON usuario (auth_provider, provider_subject)
    WHERE provider_subject IS NOT NULL;