package cd.elshaddai.sysgs.patrimoine.dtos.filters;

import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class ParcelleSearchFilter {
    private UUID siteId;
    private UUID concessionId;
    private UUID blocId;
    private UUID avenueId;
    private ParcelleStatus status;
    private BigDecimal minPrix;
    private BigDecimal maxPrix;
    private BigDecimal minSuperficie;
    private BigDecimal maxSuperficie;
    private String searchKeyword; // Matricule, Référence ou Numéro
}

