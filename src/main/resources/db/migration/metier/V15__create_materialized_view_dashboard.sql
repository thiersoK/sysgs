-- =========================================================================
-- Fichier de migration Flyway : V15__create_materialized_view_dashboard.sql
-- Description : Vues matérialisées pour le tableau de bord décisionnel (BI)
-- =========================================================================

-- Nettoyage préalable si relance de migration en mode dev
DROP MATERIALIZED VIEW IF EXISTS mv_parcelles_vendues_par_site CASCADE;
DROP MATERIALIZED VIEW IF EXISTS mv_dashboard_kpis CASCADE;

-- 1. Vue globale des KPIs financiers et administratifs (avec colonne dummy_id pour indexation unique)
CREATE MATERIALIZED VIEW mv_dashboard_kpis AS
SELECT
    1 AS dummy_id,
    (SELECT COUNT(*) FROM pat_site) AS total_sites,
    (SELECT COUNT(*) FROM pat_parcelle) AS total_parcelles,
    (SELECT COUNT(*) FROM pat_parcelle WHERE status = 'DISPONIBLE') AS parcelles_disponibles,
    (SELECT COUNT(*) FROM pat_parcelle WHERE status = 'RESERVEE') AS parcelles_reservees,
    (SELECT COUNT(*) FROM pat_parcelle WHERE status = 'SOUS_COMPROMIS') AS parcelles_sous_compromis,
    (SELECT COUNT(*) FROM pat_parcelle WHERE status = 'VENDUE') AS parcelles_vendues,
    (SELECT COUNT(*) FROM pat_parcelle WHERE status = 'LITIGIEUSE') AS parcelles_litigieuses,
    (SELECT COUNT(*) FROM cli_souscripteur) AS total_souscripteurs,
    (SELECT COUNT(*) FROM cli_dossier WHERE status != 'ANNULE') AS contrats_actifs,

    -- CA Engagé = Somme des montants totaux des contrats signés non annulés
    COALESCE((SELECT SUM(prix_total) FROM cli_dossier WHERE status != 'ANNULE'), 0.00) AS ca_engage,

    -- CA Encaissé = Somme des paiements perçus
    COALESCE((SELECT SUM(montant) FROM fin_paiement WHERE status = 'VALIDE'), 0.00) AS ca_encaisse;

-- Index unique requis pour permettre le REFRESH CONCURRENTLY sur la vue des KPIs
CREATE UNIQUE INDEX idx_mv_dashboard_kpis_unique ON mv_dashboard_kpis (dummy_id);

-- 2. Vue agrégée : Volume et Valeur totale des parcelles vendues par site
CREATE MATERIALIZED VIEW mv_parcelles_vendues_par_site AS
SELECT
    s.id AS site_id,
    s.name AS site_name,
    s.code AS site_code,
    COUNT(p.id) AS volume_parcelles_vendues,
    COALESCE(SUM(d.prix_total), 0.00) AS valeur_totale_ventes
FROM pat_site s
JOIN pat_concession c ON c.site_id = s.id
JOIN pat_bloc b ON b.concession_id = c.id
JOIN pat_avenue av ON av.bloc_id = b.id
JOIN pat_parcelle p ON p.avenue_id = av.id
LEFT JOIN cli_dossier d ON d.parcelle_id = p.id AND d.status != 'ANNULE'
WHERE p.status = 'VENDUE'
GROUP BY s.id, s.name, s.code;

-- Index unique sur site_id pour la seconde vue matérialisée
CREATE UNIQUE INDEX idx_mv_parcelles_vendues_site_unique
ON mv_parcelles_vendues_par_site (site_id);