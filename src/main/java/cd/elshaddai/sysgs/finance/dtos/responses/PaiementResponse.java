package cd.elshaddai.sysgs.finance.dtos.responses;

import cd.elshaddai.sysgs.finance.enums.ModePaiement;
import cd.elshaddai.sysgs.finance.enums.PaiementStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class PaiementResponse {
    private UUID id;
    private String referenceRecu;
    private UUID dossierId;
    private String referenceDossier;
    private String nomCompteDestinataire;
    private BigDecimal montant;
    private LocalDateTime datePaiement;
    private ModePaiement modePaiement;
        private String referenceTransaction;
    private PaiementStatus status;
    private String motif;
    private String nomAgentCaissier;
    private BigDecimal soldeRestantDu; // Recalculé après l'opération
}
