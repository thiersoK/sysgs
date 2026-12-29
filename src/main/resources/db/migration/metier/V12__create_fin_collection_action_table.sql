-- =========================================================================
-- Fichier de migration Flyway : V12__create_fin_collection_action_table.sql
-- Description : Création de la table de suivi des actions de recouvrement
-- =========================================================================

CREATE TABLE IF NOT EXISTS fin_collection_action (
    id UUID PRIMARY KEY,
    dossier_id UUID NOT NULL,
    installment_id UUID,
    type_action VARCHAR(50) NOT NULL,
    date_action DATE NOT NULL,
    message TEXT,
    seuil_jours INT NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),

    -- Contraintes de clés étrangères
    CONSTRAINT fk_collection_dossier
        FOREIGN KEY (dossier_id)
        REFERENCES cli_dossier(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_collection_installment
        FOREIGN KEY (installment_id)
        REFERENCES sys_payment_installments(id)
        ON DELETE SET NULL
);

-- Création des index pour optimiser les performances des requêtes de recherche et d'idempotence
CREATE INDEX IF NOT EXISTS idx_collection_dossier ON fin_collection_action(dossier_id);
CREATE INDEX IF NOT EXISTS idx_collection_installment ON fin_collection_action(installment_id);