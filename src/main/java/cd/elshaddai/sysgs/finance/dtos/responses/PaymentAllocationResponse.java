package cd.elshaddai.sysgs.finance.dtos.responses;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;


@Data
@Builder
public class PaymentAllocationResponse {
    private UUID id;
    private UUID paiementId;
    private String referenceRecu;
    private UUID installmentId;
    private Integer numeroEcheance;
    private BigDecimal montantAlloue;
    private LocalDateTime dateAllocation;
}

