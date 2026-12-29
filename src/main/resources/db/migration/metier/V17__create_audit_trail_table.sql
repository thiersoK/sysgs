-- Extension pour la génération automatique des UUID (si non activée)
-- CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Table des Avenants Contractuels
CREATE TABLE IF NOT EXISTS avenants (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    dossier_id UUID NOT NULL,
    type_avenant VARCHAR(50) NOT NULL,
    ancienne_valeur TEXT,
    nouvelle_valeur TEXT NOT NULL,
    motif TEXT NOT NULL,
    date_effet DATE NOT NULL,
    created_by VARCHAR(100),
    last_modified_by VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Index pour optimiser la recherche des avenants par dossier
CREATE INDEX IF NOT EXISTS idx_avenants_dossier_id ON avenants(dossier_id);


-- Table des Contentieux et Mises en Demeure
CREATE TABLE IF NOT EXISTS contentieux (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    dossier_id UUID NOT NULL,
    type_contentieux VARCHAR(50) NOT NULL,
    statut VARCHAR(30) NOT NULL DEFAULT 'EN_COURS',
    date_emission DATE NOT NULL,
    echeance_paiement DATE,
    details_relance TEXT,
    created_by VARCHAR(100),
    last_modified_by VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Index pour optimiser la recherche des contentieux par dossier
CREATE INDEX IF NOT EXISTS idx_contentieux_dossier_id ON contentieux(dossier_id);