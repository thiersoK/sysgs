-- Création de la séquence pour les numéros de dossiers / contrats
CREATE SEQUENCE IF NOT EXISTS seq_numero_dossier
    INCREMENT BY 1
    START WITH 1
    NO CYCLE;