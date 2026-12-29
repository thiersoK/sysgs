package cd.elshaddai.sysgs.dashboard.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SiteVenteStatResponse {
    private String siteName;
    private long nombreParcellesVendues;
    private BigDecimal valeurTotaleVentes;
}
