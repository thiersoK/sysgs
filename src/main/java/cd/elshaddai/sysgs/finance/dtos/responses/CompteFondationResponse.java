package cd.elshaddai.sysgs.finance.dtos.responses;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class CompteFondationResponse {
    private UUID id;
    private String nom;
    private String numeroCompte;
    private String devise;
    private BigDecimal soldeActuel;
    private Boolean isActive;
    private String description;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
}
