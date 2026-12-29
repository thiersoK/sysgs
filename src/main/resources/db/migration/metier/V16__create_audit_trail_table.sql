-- =========================================================================
-- Fichier de migration Flyway : V16__create_audit_trail_table.sql
-- Description : Création de la table d'audit append-only et immuable
-- =========================================================================

-- Ce script crée la table audit_trail et met en place un déclencheur (trigger)
-- PostgreSQL bloquant systématiquement toute tentative de modification (UPDATE) ou de suppression (DELETE).

CREATE TABLE IF NOT EXISTS audit_trail (
    id UUID PRIMARY KEY,
    date_action TIMESTAMP NOT NULL,
    username VARCHAR(255) NOT NULL,
    adresse_ip VARCHAR(50),
    action VARCHAR(50) NOT NULL,
    entite VARCHAR(100) NOT NULL,
    entity_id UUID,
    etat_avant TEXT, -- Stockage JSON de l'état avant modification
    etat_apres TEXT, -- Stockage JSON de l'état après modification[cite: 1]
    resultat VARCHAR(50) NOT NULL
);

-- Index pour optimiser les recherches par utilisateur, entité et date
CREATE INDEX IF NOT EXISTS idx_audit_username ON audit_trail(username);
CREATE INDEX IF NOT EXISTS idx_audit_entite ON audit_trail(entite);
CREATE INDEX IF NOT EXISTS idx_audit_date ON audit_trail(date_action);

-- Fonction PL/pgSQL pour garantir l'immuabilité absolue (Append-Only)
CREATE OR REPLACE FUNCTION prevent_audit_tampering()
RETURNS TRIGGER AS $$
BEGIN
    RAISE EXCEPTION 'SÉCURITÉ CRITIQUE : La table d''audit est en écriture seule (Append-Only). Toute modification ou suppression est strictement interdite.';
END;
$$ LANGUAGE plpgsql;

-- Déclencheur s'appliquant avant tout UPDATE ou DELETE sur la table d'audit
CREATE TRIGGER trg_audit_immuable
BEFORE UPDATE OR DELETE ON audit_trail
FOR EACH ROW
EXECUTE FUNCTION prevent_audit_tampering();