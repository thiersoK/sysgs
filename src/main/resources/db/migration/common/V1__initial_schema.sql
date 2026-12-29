-- ==============================================================================
-- PROJET : SYS-GS (Fondation EL-SHADDAÏ/MBA)
-- SCRIPT : V1__init_schema.sql
-- DESC   : Initialisation du schéma de la base de données PostgreSQL
-- ==============================================================================

-- Extension pour la génération d'UUID
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ==========================================
-- 1. MODULE SÉCURITÉ & UTILISATEURS
-- ==========================================

-- Activer l'extension UUID (PostgreSQL v13+)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Table : sys_role (Rôles)
CREATE TABLE IF NOT EXISTS sys_role (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(50) NOT NULL,
    libelle VARCHAR(100) NOT NULL,
    description VARCHAR(255),

    -- Contrainte d'unicité sur le code métier du rôle
    CONSTRAINT uk_role_code UNIQUE (code)
);


-- Table : sys_permission (Permissions système)
CREATE TABLE IF NOT EXISTS sys_permission (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    module VARCHAR(50) NOT NULL,

    -- Contrainte d'unicité sur le code métier
    CONSTRAINT uk_permission_code UNIQUE (code)
);

-- Index pour optimiser les requêtes de filtrage par module
CREATE INDEX IF NOT EXISTS idx_permission_module ON sys_permission(module);

-- Table principal : sys_user
CREATE TABLE IF NOT EXISTS sys_user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    telephone VARCHAR(20),
    statut VARCHAR(20) NOT NULL DEFAULT 'ACTIF',
    derniere_connexion TIMESTAMP WITH TIME ZONE,
    date_creation TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP WITH TIME ZONE
);

-- Index pour optimiser la recherche par nom d'utilisateur et email
CREATE INDEX IF NOT EXISTS idx_sys_user_username ON sys_user(username);
CREATE INDEX IF NOT EXISTS idx_sys_user_email ON sys_user(email);

-- Table d'association : user_roles (Relation @ManyToMany avec Role)
CREATE TABLE IF NOT EXISTS user_roles (
    user_id UUID NOT NULL REFERENCES sys_user(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES sys_role(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- Table d'association : role_permissions (Relation ManyToMany)
CREATE TABLE IF NOT EXISTS role_permissions (
    role_id UUID NOT NULL REFERENCES sys_role(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES sys_permission(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- Index pour optimiser les performances des jointures de la table d'association
CREATE INDEX IF NOT EXISTS idx_role_permissions_role_id ON role_permissions(role_id);
CREATE INDEX IF NOT EXISTS idx_role_permissions_permission_id ON role_permissions(permission_id);



CREATE TABLE sys_user_role (
    user_id UUID NOT NULL REFERENCES sys_user(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES sys_role(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE sys_role_permission (
    role_id UUID NOT NULL REFERENCES sys_role(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES sys_permission(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- 1. SITES
-- Table : pat_site (Sites du patrimoine)
CREATE TABLE IF NOT EXISTS pat_site (
    -- Clé primaire UUID
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Attributs propres à l'entité Site
    name VARCHAR(100) NOT NULL,
    code VARCHAR(10) NOT NULL,
    description VARCHAR(255),

    -- Champs de gestion d'audit (BaseEntity)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_modified_by VARCHAR(100),

    -- Contraintes d'unicité (unique = true)
    CONSTRAINT uk_pat_site_name UNIQUE (name),
    CONSTRAINT uk_pat_site_code UNIQUE (code)
);

-- 2. CONCESSIONS
-- Table : pat_concession (Concessions du patrimoine)
CREATE TABLE IF NOT EXISTS pat_concession (
    -- Clé primaire UUID
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Attributs de la classe Concession
    name VARCHAR(100) NOT NULL,
    code VARCHAR(10) NOT NULL,

    -- Clé étrangère vers Site (Relation @ManyToOne)
    site_id UUID NOT NULL,

    -- Champs hérités de BaseEntity (Auditing Spring Data JPA)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE,
    last_modified_by VARCHAR(100),

    -- Contrainte d'unicité composée (@UniqueConstraint)
    CONSTRAINT uk_pat_concession_name_site UNIQUE (name, site_id),

    -- Clé étrangère (Adaptez le nom de la table 'pat_site' si nécessaire)
    CONSTRAINT fk_pat_concession_site FOREIGN KEY (site_id) REFERENCES pat_site (id) ON DELETE RESTRICT
);

-- Index pour optimiser les jointures sur le site
CREATE INDEX IF NOT EXISTS idx_pat_concession_site_id ON pat_concession(site_id);

-- 3. BLOCS
-- Activer l'extension UUID si nécessaire (PostgreSQL < 13)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Table : pat_bloc (Blocs du patrimoine)
CREATE TABLE IF NOT EXISTS pat_bloc (
    -- Clé primaire UUID
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Attributs de la classe Bloc
    name VARCHAR(100) NOT NULL,
    code VARCHAR(10) NOT NULL,

    -- Relation ManyToOne vers Concession
    concession_id UUID NOT NULL REFERENCES pat_concession(id) ON DELETE CASCADE,

    -- Champs d'audit hérités de BaseEntity (Spring Data JPA Auditing)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE,
    last_modified_by VARCHAR(100),

    -- Contrainte d'unicité composée sur (name, concession_id)
    CONSTRAINT uk_pat_bloc_name_concession UNIQUE (name, concession_id)
);

-- Index pour optimiser les performances des requêtes filtrées par concession
CREATE INDEX IF NOT EXISTS idx_pat_bloc_concession_id ON pat_bloc(concession_id);

-- 4. AVENUES
-- Table : pat_avenue (Avenues du patrimoine)
CREATE TABLE IF NOT EXISTS pat_avenue (
    -- Clé primaire UUID
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Attributs de la classe Avenue
    name VARCHAR(100) NOT NULL,
    code VARCHAR(10) NOT NULL,
    bloc_id UUID NOT NULL,

    -- Champs d'audit hérités de BaseEntity (Spring Data JPA Auditing)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE,
    last_modified_by VARCHAR(100),

    -- Clé étrangère vers la table pat_bloc
    CONSTRAINT fk_pat_avenue_bloc FOREIGN KEY (bloc_id)
        REFERENCES pat_bloc(id) ON DELETE RESTRICT,

    -- Contrainte d'unicité composée : une avenue doit avoir un nom unique au sein d'un même bloc
    CONSTRAINT uk_pat_avenue_name_bloc UNIQUE (name, bloc_id)
);

-- Index pour optimiser les performances des requêtes filtrées par bloc
CREATE INDEX IF NOT EXISTS idx_pat_avenue_bloc_id ON pat_avenue(bloc_id);

-- 5. PARCELLES (Le script fourni précédemment, maintenant sécurisé)
-- Table : pat_parcelle (Gestion des parcelles)
CREATE TABLE IF NOT EXISTS pat_parcelle (
    -- Clé primaire UUID
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Attributs de la parcelle
    numero VARCHAR(50) NOT NULL,
    numero_interne VARCHAR(255),
    reference_cadastrale VARCHAR(100) NOT NULL,
    matricule VARCHAR(100) NOT NULL,
    largeur NUMERIC(10, 2) NOT NULL,
    longueur NUMERIC(10, 2) NOT NULL,
    superficie NUMERIC(12, 2) NOT NULL,
    prix_unitaire_m2 NUMERIC(15, 2) NOT NULL,
    prix_total NUMERIC(15, 2) NOT NULL,

    -- Coordonnées GPS
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,

    -- Statut, observations et verrouillage optimiste
    status VARCHAR(30) NOT NULL DEFAULT 'DISPONIBLE',
    observations TEXT,
    version BIGINT,

    -- Clé étrangère
    avenue_id UUID NOT NULL REFERENCES pat_avenue(id),

    -- Champs d'audit (BaseEntity)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE,
    last_modified_by VARCHAR(100),

    -- Contraintes d'unicité (@UniqueConstraint)
    CONSTRAINT uk_parcelle_matricule UNIQUE (matricule),
    CONSTRAINT uk_parcelle_numero_avenue UNIQUE (numero, avenue_id),
    CONSTRAINT uk_parcelle_ref_cadastrale UNIQUE (reference_cadastrale),
    CONSTRAINT uk_parcelle_num_interne UNIQUE (numero_interne)
);

-- Index d'optimisation des requêtes (@Index)
CREATE INDEX IF NOT EXISTS idx_parcelle_matricule ON pat_parcelle(matricule);
CREATE INDEX IF NOT EXISTS idx_parcelle_status ON pat_parcelle(status);
CREATE INDEX IF NOT EXISTS idx_parcelle_prix_total ON pat_parcelle(prix_total);
CREATE INDEX IF NOT EXISTS idx_parcelle_superficie ON pat_parcelle(superficie);

-- Index recommandé sur la clé étrangère pour optimiser les jointures
CREATE INDEX IF NOT EXISTS idx_parcelle_avenue_id ON pat_parcelle(avenue_id);

-- Migration Flyway : Création de la table des métadonnées documentaires
CREATE TABLE IF NOT EXISTS sys_documents (
    id UUID PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    storage_key VARCHAR(500) NOT NULL UNIQUE,
    entity_type VARCHAR(100) NOT NULL,
    entity_id UUID NOT NULL,
    uploaded_by VARCHAR(100),
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexation pour accélérer les requêtes de recherche multicritère par entité liée
CREATE INDEX IF NOT EXISTS idx_doc_entity ON sys_documents(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_doc_storage_key ON sys_documents(storage_key);

-- =============================================================================
-- 1. DOMAINE CLIENT :
-- Table "cli_souscripteur"
-- =============================================================================

-- Activer l'extension UUID si vous utilisez une version de PostgreSQL antérieure à la v13
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Table : cli_souscripteur (Souscripteurs)
CREATE TABLE IF NOT EXISTS cli_souscripteur (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    matricule_client VARCHAR(30) NOT NULL,
    type_souscripteur VARCHAR(30) NOT NULL,

    -- Champs Personne Physique
    nom VARCHAR(100),
    postnom VARCHAR(100),
    prenom VARCHAR(100),
    date_naissance DATE,
    lieu_naissance VARCHAR(100),
    type_piece_identite VARCHAR(50),
    numero_piece_identite VARCHAR(50),
    profession VARCHAR(150),

    -- Champs Personne Morale
    raison_sociale VARCHAR(150),
    forme_juridique VARCHAR(50),
    rccm VARCHAR(50),
    numero_impot VARCHAR(50),
    representant_legal VARCHAR(150),
    fonction_representant VARCHAR(100),

    -- Coordonnées communes
    telephone VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    adresse TEXT,

    -- Traçabilité (Héritée de BaseEntity)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE,
    created_by VARCHAR(100),
    last_modified_by VARCHAR(100),

    -- Contraintes d'unicité (PostgreSQL crée automatiquement un index B-Tree pour chaque contrainte UNIQUE)
    CONSTRAINT uk_souscripteur_matricule UNIQUE (matricule_client),
    CONSTRAINT uk_souscripteur_telephone UNIQUE (telephone)
);


-- =============================================================================
-- 2. DOMAINE CLIENT : Ayants droit et Documents Souscripteur
-- (Dépend de : cli_souscripteur)
-- =============================================================================


-- Table : cli_ayant_droit
-- Table : cli_ayant_droit (Ayants droit des souscripteurs)
CREATE TABLE IF NOT EXISTS cli_ayant_droit (
    -- Clé primaire UUID
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Attributs de la classe AyantDroit (Conversion CamelCase -> snake_case)
    nom_complet VARCHAR(100) NOT NULL,
    lien_parente VARCHAR(50) NOT NULL,
    telephone VARCHAR(20),
    pourcentage_part DOUBLE PRECISION NOT NULL, -- Mappé sur Double Java

    -- Clé étrangère ManyToOne vers le Souscripteur
    souscripteur_id UUID NOT NULL REFERENCES cli_souscripteur(id) ON DELETE CASCADE,

    -- Champs d'audit hérités de BaseEntity (Spring Data JPA)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE,
    last_modified_by VARCHAR(100)
);

-- Index pour optimiser les jointures sur la clé étrangère
CREATE INDEX IF NOT EXISTS idx_cli_ayant_droit_souscripteur_id
ON cli_ayant_droit(souscripteur_id);

COMMENT ON TABLE cli_ayant_droit IS 'Table stockant les ayants droit / bénéficiaires rattachés aux souscripteurs';
COMMENT ON COLUMN cli_ayant_droit.id IS 'Identifiant unique (UUID)';
COMMENT ON COLUMN cli_ayant_droit.nom_complet IS 'Nom complet de l''ayant droit';
COMMENT ON COLUMN cli_ayant_droit.lien_parente IS 'Lien de parenté avec le souscripteur';
COMMENT ON COLUMN cli_ayant_droit.telephone IS 'Numéro de téléphone de contact';
COMMENT ON COLUMN cli_ayant_droit.pourcentage_part IS 'Pourcentage attribué de la part de succession';
COMMENT ON COLUMN cli_ayant_droit.souscripteur_id IS 'Clé étrangère référençant le souscripteur principal';


-- =============================================================================
-- 3. DOMAINE DOSSIER : Dossier de souscription
-- (Dépend de : cli_souscripteur, pat_parcelle, sys_user)
-- =============================================================================

-- Table : cli_dossier (Dossiers de souscription)
CREATE TABLE IF NOT EXISTS cli_dossier (
    -- Clé primaire UUID avec génération automatique
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Attributs de DossierSouscription
    numero_dossier VARCHAR(50) NOT NULL,
    souscripteur_id UUID NOT NULL REFERENCES cli_souscripteur(id),
    parcelle_id UUID NOT NULL REFERENCES pat_parcelle(id),
    agent_id UUID REFERENCES sys_user(id),
    prix_total NUMERIC(15, 2) NOT NULL,
    duree_prevue_mois INTEGER NOT NULL,
    date_ouverture DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE_VALIDATION',
    notes_contractuelles TEXT,

    -- Champs d'audit hérités de BaseEntity (Spring Data JPA)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE,
    last_modified_by VARCHAR(100),

    -- Contraintes d'unicité (@UniqueConstraint & @OneToOne)
    CONSTRAINT uk_cli_dossier_numero UNIQUE (numero_dossier),
    CONSTRAINT uk_cli_dossier_parcelle UNIQUE (parcelle_id)
);

-- Index explicites (@Table(indexes = ...))
CREATE INDEX IF NOT EXISTS idx_dossier_numero ON cli_dossier(numero_dossier);
CREATE INDEX IF NOT EXISTS idx_dossier_status ON cli_dossier(status);

-- Index recommandés sur les clés étrangères (Optimisation des performances)
CREATE INDEX IF NOT EXISTS idx_dossier_souscripteur ON cli_dossier(souscripteur_id);
CREATE INDEX IF NOT EXISTS idx_dossier_agent ON cli_dossier(agent_id);


-- Table : sys_payment_installments (Échéances de paiement)
CREATE TABLE IF NOT EXISTS sys_payment_installments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    installment_number INTEGER NOT NULL,
    due_date DATE NOT NULL,
    expected_amount NUMERIC(15, 2) NOT NULL DEFAULT 0.00,
    paid_amount NUMERIC(15, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(30) NOT NULL DEFAULT 'A_VENIR' CHECK (status IN ('A_VENIR', 'PAYEE', 'PARTIELLEMENT_PAYEE', 'EN_RETARD')),
    dossier_id UUID NOT NULL REFERENCES cli_dossier(id),
    numero_dossier VARCHAR(30) NOT NULL,

    -- Traçabilité (Héritée de BaseEntity)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE,
    created_by VARCHAR(100),
    last_modified_by VARCHAR(100),

    -- Contraintes d'intégrité
    CONSTRAINT chk_expected_amount_positive CHECK (expected_amount >= 0),
    CONSTRAINT chk_paid_amount_positive CHECK (paid_amount >= 0)
);

-- Index pour optimiser les recherches par dossier, date d'échéance et statut
CREATE INDEX IF NOT EXISTS idx_payment_installments_dossier ON sys_payment_installments(dossier_id);
CREATE INDEX IF NOT EXISTS idx_payment_installments_due_date ON sys_payment_installments(due_date);
CREATE INDEX IF NOT EXISTS idx_payment_installments_status ON sys_payment_installments(status);

-- =============================================================================
-- 4. DOMAINE FINANCES : Comptes, Paiements et Allocations
-- (Dépend de : cli_dossier, sys_user, sys_payment_installments)
-- =============================================================================

-- Table : fin_compte (Comptes de la fondation)
CREATE TABLE IF NOT EXISTS fin_compte (
    -- Clé primaire UUID
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    -- Attributs de la classe CompteFondation
    nom VARCHAR(100) NOT NULL,
    numero_compte VARCHAR(50),
    devise VARCHAR(50),
    solde_actuel NUMERIC(15, 2) NOT NULL DEFAULT 0.00,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    description VARCHAR(255),

    -- Champs hérités de BaseEntity (Auditing Spring Data JPA)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE,
    last_modified_by VARCHAR(100),

    -- Contraintes d'unicité (@UniqueConstraint)
    CONSTRAINT uk_fin_compte_nom UNIQUE (nom),
    CONSTRAINT uk_fin_compte_numero_compte UNIQUE (numero_compte)
);

-- 1. Séquence requise pour la génération des références de reçus (ReferenceGeneratorService)
CREATE SEQUENCE IF NOT EXISTS seq_rec START WITH 1 INCREMENT BY 1;

-- 2. Table : fin_paiement (Paiements)
CREATE TABLE IF NOT EXISTS fin_paiement (
    id UUID PRIMARY KEY,
    reference_recu VARCHAR(50) NOT NULL UNIQUE,
    dossier_id UUID NOT NULL REFERENCES cli_dossier(id),
    compte_id UUID NOT NULL REFERENCES fin_compte(id),
    agent_caissier_id UUID NOT NULL REFERENCES sys_user(id),
    montant NUMERIC(12, 2) NOT NULL CHECK (montant > 0),
    date_paiement TIMESTAMP WITH TIME ZONE NOT NULL,
    mode_paiement VARCHAR(30) NOT NULL CHECK (mode_paiement IN ('ESPECES', 'VIREMENT_BANCAIRE', 'CHEQUE', 'MOBILE_MONEY')),
    status VARCHAR(20) NOT NULL DEFAULT 'VALIDE' CHECK (status IN ('VALIDE', 'ANNULE', 'EN_ATTENTE')),
    reference_transaction VARCHAR(100),
    motif TEXT,

    -- Traçabilité (Héritée de BaseEntity)
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE,
    created_by VARCHAR(100),
    last_modified_by VARCHAR(100)
);

-- 3. Index pour les clés étrangères et requêtes fréquentes
CREATE INDEX IF NOT EXISTS idx_paiement_date ON fin_paiement(date_paiement);
CREATE INDEX IF NOT EXISTS idx_paiement_dossier ON fin_paiement(dossier_id);
CREATE INDEX IF NOT EXISTS idx_paiement_compte ON fin_paiement(compte_id);
CREATE INDEX IF NOT EXISTS idx_paiement_agent ON fin_paiement(agent_caissier_id);

-- Table : fin_payment_allocation (Imputations d'échéances)
CREATE TABLE IF NOT EXISTS fin_payment_allocation (
    id UUID PRIMARY KEY,
    paiement_id UUID NOT NULL REFERENCES fin_paiement(id) ON DELETE CASCADE,
    installment_id UUID NOT NULL REFERENCES sys_payment_installments(id),
    montant_alloue NUMERIC(15, 2) NOT NULL CHECK (montant_alloue > 0),
    date_allocation TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Traçabilité (champs hérités de BaseEntity)
    created_by VARCHAR(100),
    last_modified_by VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_allocation_paiement ON fin_payment_allocation(paiement_id);
CREATE INDEX IF NOT EXISTS idx_allocation_installment ON fin_payment_allocation(installment_id);





