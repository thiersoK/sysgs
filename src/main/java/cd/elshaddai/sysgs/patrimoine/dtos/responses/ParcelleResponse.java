package cd.elshaddai.sysgs.patrimoine.dtos.responses;

import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ParcelleResponse {
    private UUID id;
    private String matricule;
    private String numero;
    private String numeroInterne;
    private String referenceCadastrale;
    private BigDecimal largeur;
    private BigDecimal longueur;
    private BigDecimal superficie;
    private BigDecimal prixUnitaireM2;
    private BigDecimal prixTotal;
    private ParcelleStatus status;
    private String observations;
    private UUID avenueId;
    private String avenueName;
    private String blocName;
    private String concessionName;
    private String siteName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

