-- =============================================================================
-- Archivage logique des souscripteurs (traçabilité / non-destruction)
-- =============================================================================

ALTER TABLE cli_souscripteur
    ADD COLUMN IF NOT EXISTS archived BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS archived_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN IF NOT EXISTS archive_motif VARCHAR(255);

CREATE INDEX IF NOT EXISTS idx_souscripteur_archived
    ON cli_souscripteur (archived);