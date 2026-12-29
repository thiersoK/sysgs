package cd.elshaddai.sysgs.dashboard.dtos.responses;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardKpiResponse {
    private long totalSites;
    private long totalParcelles;
    private long parcellesDisponibles;
    private long parcellesReservees;
    private long parcellesSousCompromis;
    private long parcellesVendues;
    private long parcellesLitigieuses;
    private long totalSouscripteurs;
    private long contratsActifs;
    private BigDecimal caEngage;
    private BigDecimal caEncaisse;
    private BigDecimal soldeRestantDu;
    private BigDecimal tauxRecouvrementGlobal;
    private List<SiteVenteStatResponse> ventesParSite;
}
