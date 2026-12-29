-- 1. Supprimer l'ancienne contrainte d'unicité globale restrictive
ALTER TABLE cli_dossier DROP CONSTRAINT IF EXISTS uk_cli_dossier_parcelle;

-- 2. Créer un index unique partiel (uniquement pour les dossiers non annulés)
CREATE UNIQUE INDEX uk_cli_dossier_parcelle
ON cli_dossier (parcelle_id)
WHERE status != 'ANNULE';