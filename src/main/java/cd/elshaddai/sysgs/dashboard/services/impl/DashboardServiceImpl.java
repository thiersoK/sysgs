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

    private static final int MONEY_SCALE = 2;
    private static final int RATE_SCALE = 2;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public DashboardKpiResponse getDashboardKpis() {
        log.info("Récupération des KPIs du tableau de bord décisionnel (BI)");

        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = entityManager.createNativeQuery(
                    "SELECT total_sites, total_parcelles, parcelles_disponibles, parcelles_reservees, " +
                            "parcelles_sous_compromis, parcelles_vendues, parcelles_litigieuses, " +
                            "total_souscripteurs, contrats_actifs, ca_engage, ca_encaisse " +
                            "FROM mv_dashboard_kpis LIMIT 1"
            ).getResultList();

            Object[] result = rows.isEmpty() ? null : rows.get(0);

            BigDecimal caEngage = result != null ? toBigDecimal(result[9]) : BigDecimal.ZERO;
            BigDecimal caEncaisse = result != null ? toBigDecimal(result[10]) : BigDecimal.ZERO;
            BigDecimal soldeRestantDu = caEngage.subtract(caEncaisse).setScale(MONEY_SCALE, RoundingMode.HALF_UP);

            // Taux de recouvrement global = (CA Encaissé / CA Engagé) * 100
            BigDecimal tauxRecouvrementGlobal = BigDecimal.ZERO.setScale(RATE_SCALE, RoundingMode.HALF_UP);
            if (caEngage.compareTo(BigDecimal.ZERO) > 0) {
                tauxRecouvrementGlobal = caEncaisse
                        .multiply(BigDecimal.valueOf(100))
                        .divide(caEngage, RATE_SCALE, RoundingMode.HALF_UP);
            }

            @SuppressWarnings("unchecked")
            List<Object[]> ventesParSiteRows = entityManager.createNativeQuery(
                    "SELECT site_name, volume_parcelles_vendues, valeur_totale_ventes " +
                            "FROM mv_parcelles_vendues_par_site"
            ).getResultList();

            List<SiteVenteStatResponse> ventesParSiteList = new ArrayList<>(ventesParSiteRows.size());
            for (Object[] row : ventesParSiteRows) {
                ventesParSiteList.add(SiteVenteStatResponse.builder()
                        .siteName(row[0] != null && !row[0].toString().isBlank()
                                ? row[0].toString().trim()
                                : "Site non spécifié")
                        .nombreParcellesVendues(toLong(row[1]))
                        .valeurTotaleVentes(toBigDecimal(row[2]))
                        .build());
            }

            return DashboardKpiResponse.builder()
                    .totalSites(result != null ? toLong(result[0]) : 0L)
                    .totalParcelles(result != null ? toLong(result[1]) : 0L)
                    .parcellesDisponibles(result != null ? toLong(result[2]) : 0L)
                    .parcellesReservees(result != null ? toLong(result[3]) : 0L)
                    .parcellesSousCompromis(result != null ? toLong(result[4]) : 0L)
                    .parcellesVendues(result != null ? toLong(result[5]) : 0L)
                    .parcellesLitigieuses(result != null ? toLong(result[6]) : 0L)
                    .totalSouscripteurs(result != null ? toLong(result[7]) : 0L)
                    .contratsActifs(result != null ? toLong(result[8]) : 0L)
                    .caEngage(caEngage.setScale(MONEY_SCALE, RoundingMode.HALF_UP))
                    .caEncaisse(caEncaisse.setScale(MONEY_SCALE, RoundingMode.HALF_UP))
                    .soldeRestantDu(soldeRestantDu)
                    .tauxRecouvrementGlobal(tauxRecouvrementGlobal)
                    .ventesParSite(ventesParSiteList)
                    .build();

        } catch (Exception e) {
            log.error("Erreur lors de la lecture des KPIs du dashboard (vues matérialisées BI)", e);
            return DashboardKpiResponse.builder()
                    .caEngage(BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP))
                    .caEncaisse(BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP))
                    .soldeRestantDu(BigDecimal.ZERO.setScale(MONEY_SCALE, RoundingMode.HALF_UP))
                    .tauxRecouvrementGlobal(BigDecimal.ZERO.setScale(RATE_SCALE, RoundingMode.HALF_UP))
                    .ventesParSite(new ArrayList<>())
                    .build();
        }
    }

    @Override
    @Transactional
    public void refreshMaterializedView() {
        log.info("Rafraîchissement des vues matérialisées BI");
        entityManager.createNativeQuery("REFRESH MATERIALIZED VIEW mv_dashboard_kpis").executeUpdate();
        entityManager.createNativeQuery("REFRESH MATERIALIZED VIEW mv_parcelles_vendues_par_site").executeUpdate();
    }

    private long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(value.toString().trim());
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal bd) {
            return bd;
        }
        if (value instanceof BigDecimal || value instanceof Long || value instanceof Integer || value instanceof Short || value instanceof Byte) {
            return new BigDecimal(value.toString());
        }
        if (value instanceof Number number) {
            return BigDecimal.valueOf(number.doubleValue());
        }
        return new BigDecimal(value.toString().trim());
    }
}