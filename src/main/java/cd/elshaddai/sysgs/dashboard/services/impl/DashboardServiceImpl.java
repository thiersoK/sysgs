///**
// * Implémentation du Service BI
// */
//
//package cd.elshaddai.sysgs.dashboard.services.impl;
//
//import cd.elshaddai.sysgs.dashboard.services.DashboardService;
//import jakarta.persistence.EntityManager;
//import jakarta.persistence.PersistenceContext;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class DashboardServiceImpl implements DashboardService {
//
//    @PersistenceContext
//    private EntityManager entityManager;
//
//    @Override
//    @Transactional(readOnly = true)
//    public Map<String, Object> getDashboardKpis() {
//        log.info("Récupération des KPIs du tableau de bord décisionnel (BI)");
//
//        Map<String, Object> dashboardData = new HashMap<>();
//
//        try {
//            // 1. Récupération des KPIs globaux
//            Object[] result = (Object[]) entityManager.createNativeQuery(
//                    "SELECT total_sites, total_parcelles, parcelles_disponibles, parcelles_reservees, " +
//                            "parcelles_sous_compromis, parcelles_vendues, parcelles_litigieuses, " +
//                            "total_souscripteurs, contrats_actifs, ca_engage, ca_encaisse " +
//                            "FROM mv_dashboard_kpis"
//            ).getSingleResult();
//
//            BigDecimal caEngage = (BigDecimal) result[9];
//            BigDecimal caEncaisse = (BigDecimal) result[10];
//            BigDecimal soldeRestantDu = caEngage.subtract(caEncaisse).setScale(2, RoundingMode.HALF_UP);
//
//            // Calcul du taux de recouvrement global = (CA Encaissé / CA Engagé) * 100[cite: 1]
//            BigDecimal tauxRecouvrementGlobal = BigDecimal.ZERO;
//            if (caEngage.compareTo(BigDecimal.ZERO) > 0) {
//                tauxRecouvrementGlobal = caEncaisse
//                        .divide(caEngage, 4, RoundingMode.HALF_UP)
//                        .multiply(BigDecimal.valueOf(100))
//                        .setScale(2, RoundingMode.HALF_UP);
//            }
//
//            dashboardData.put("totalSites", result[0]);
//            dashboardData.put("totalParcelles", result[1]);
//            dashboardData.put("parcellesDisponibles", result[2]);
//            dashboardData.put("parcellesReservees", result[3]);
//            dashboardData.put("parcellesSousCompromis", result[4]);
//            dashboardData.put("parcellesVendues", result[5]);
//            dashboardData.put("parcellesLitigieuses", result[6]);
//            dashboardData.put("totalSouscripteurs", result[7]);
//            dashboardData.put("contratsActifs", result[8]);
//            dashboardData.put("caEngage", caEngage);
//            dashboardData.put("caEncaisse", caEncaisse);
//            dashboardData.put("soldeRestantDu", soldeRestantDu);
//            dashboardData.put("tauxRecouvrementGlobal", tauxRecouvrementGlobal);
//
//            // 2. Volume de parcelles vendues par site[cite: 1]
//            List<Object[]> ventesParSiteRows = entityManager.createNativeQuery(
//                    "SELECT site_id, site_name, site_code, volume_parcelles_vendues FROM mv_parcelles_vendues_par_site"
//            ).getResultList();
//
//            dashboardData.put("ventesParSite", ventesParSiteRows);
//
//        } catch (Exception e) {
//            log.error("Erreur lors de la lecture des KPIs du dashboard", e);
//        }
//
//        return dashboardData;
//    }
//
//    @Override
//    @Transactional
//    public void refreshMaterializedView() {
//        log.info("Rafraîchissement périodique des vues matérialisées BI");
//        entityManager.createNativeQuery("REFRESH MATERIALIZED VIEW CONCURRENTLY mv_dashboard_kpis").executeUpdate();
//        entityManager.createNativeQuery("REFRESH MATERIALIZED VIEW CONCURRENTLY mv_parcelles_vendues_par_site").executeUpdate();
//    }
//}

package cd.elshaddai.sysgs.dashboard.services.impl;

import cd.elshaddai.sysgs.dashboard.dtos.responses.DashboardKpiResponse;
import cd.elshaddai.sysgs.dashboard.dtos.responses.SiteVenteStatResponse;
import cd.elshaddai.sysgs.dashboard.services.DashboardService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardServiceImpl implements DashboardService {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public DashboardKpiResponse getDashboardKpis() {
        log.info("Récupération des KPIs du tableau de bord décisionnel (BI)");

        try {
            // 1. Récupération des KPIs globaux depuis la vue matérialisée
            Object[] result = (Object[]) entityManager.createNativeQuery(
                    "SELECT total_sites, total_parcelles, parcelles_disponibles, parcelles_reservees, " +
                            "parcelles_sous_compromis, parcelles_vendues, parcelles_litigieuses, " +
                            "total_souscripteurs, contrats_actifs, ca_engage, ca_encaisse " +
                            "FROM mv_dashboard_kpis"
            ).getSingleResult();

            BigDecimal caEngage = result[9] != null ? (BigDecimal) result[9] : BigDecimal.ZERO;
            BigDecimal caEncaisse = result[10] != null ? (BigDecimal) result[10] : BigDecimal.ZERO;
            BigDecimal soldeRestantDu = caEngage.subtract(caEncaisse).setScale(2, RoundingMode.HALF_UP);

            // Taux de recouvrement global = (CA Encaissé / CA Engagé) * 100[cite: 1]
            BigDecimal tauxRecouvrementGlobal = BigDecimal.ZERO;
            if (caEngage.compareTo(BigDecimal.ZERO) > 0) {
                tauxRecouvrementGlobal = caEncaisse
                        .divide(caEngage, 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP);
            }

            // 2. Récupération de la répartition analytique par site
            @SuppressWarnings("unchecked")
            List<Object[]> ventesParSiteRows = entityManager.createNativeQuery(
                    "SELECT site_name, volume_parcelles_vendues, valeur_totale_ventes " +
                            "FROM mv_parcelles_vendues_par_site"
            ).getResultList();

            List<SiteVenteStatResponse> ventesParSiteList = new ArrayList<>();
            for (Object[] row : ventesParSiteRows) {
                ventesParSiteList.add(SiteVenteStatResponse.builder()
                        .siteName(row[0] != null ? row[0].toString() : "Site non spécifié")
                        .nombreParcellesVendues(row[1] != null ? ((Number) row[1]).longValue() : 0L)
                        .valeurTotaleVentes(row[2] != null ? (BigDecimal) row[2] : BigDecimal.ZERO)
                        .build());
            }

            // 3. Construction du DTO de réponse fortement typé
            return DashboardKpiResponse.builder()
                    .totalSites(result[0] != null ? ((Number) result[0]).longValue() : 0L)
                    .totalParcelles(result[1] != null ? ((Number) result[1]).longValue() : 0L)
                    .parcellesDisponibles(result[2] != null ? ((Number) result[2]).longValue() : 0L)
                    .parcellesReservees(result[3] != null ? ((Number) result[3]).longValue() : 0L)
                    .parcellesSousCompromis(result[4] != null ? ((Number) result[4]).longValue() : 0L)
                    .parcellesVendues(result[5] != null ? ((Number) result[5]).longValue() : 0L)
                    .parcellesLitigieuses(result[6] != null ? ((Number) result[6]).longValue() : 0L)
                    .totalSouscripteurs(result[7] != null ? ((Number) result[7]).longValue() : 0L)
                    .contratsActifs(result[8] != null ? ((Number) result[8]).longValue() : 0L)
                    .caEngage(caEngage)
                    .caEncaisse(caEncaisse)
                    .soldeRestantDu(soldeRestantDu)
                    .tauxRecouvrementGlobal(tauxRecouvrementGlobal)
                    .ventesParSite(ventesParSiteList)
                    .build();

        } catch (Exception e) {
            log.error("Erreur lors de la lecture des KPIs du dashboard", e);
            // En cas d'erreur ou si les vues sont vides, renvoyer un DTO par défaut avec des listes non nulles
            return DashboardKpiResponse.builder()
                    .caEngage(BigDecimal.ZERO)
                    .caEncaisse(BigDecimal.ZERO)
                    .soldeRestantDu(BigDecimal.ZERO)
                    .tauxRecouvrementGlobal(BigDecimal.ZERO)
                    .ventesParSite(new ArrayList<>())
                    .build();
        }
    }

    @Override
    @Transactional
    public void refreshMaterializedView() {
        log.info("Rafraîchissement périodique des vues matérialisées BI");
//        entityManager.createNativeQuery("REFRESH MATERIALIZED VIEW CONCURRENTLY mv_dashboard_kpis").executeUpdate();
//        entityManager.createNativeQuery("REFRESH MATERIALIZED VIEW CONCURRENTLY mv_parcelles_vendues_par_site").executeUpdate();

        // Correction : Suppression du CONCURRENTLY pour mv_dashboard_kpis (vue globale à ligne unique)
        entityManager.createNativeQuery("REFRESH MATERIALIZED VIEW mv_dashboard_kpis").executeUpdate();

        // On peut conserver CONCURRENTLY pour la vue par site si l'index unique est bien en place, ou l'enlever par sécurité
        entityManager.createNativeQuery("REFRESH MATERIALIZED VIEW CONCURRENTLY mv_parcelles_vendues_par_site").executeUpdate();
    }
}