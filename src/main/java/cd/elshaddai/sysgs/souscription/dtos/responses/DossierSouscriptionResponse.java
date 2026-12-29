package cd.elshaddai.sysgs.souscription.dtos.responses;

import cd.elshaddai.sysgs.souscription.enums.DossierStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class DossierSouscriptionResponse {
    private UUID id;
    private String numeroDossier;
    private UUID souscripteurId;
    private String souscripteurDesignation;
    private UUID parcelleId;
    private String parcelleMatricule;
    private BigDecimal prixTotal;
    private Integer dureePrevueMois;
    private LocalDate dateOuverture;
    private DossierStatus status;
    private String notesContractuelles;
    private String agentInitiateurName;
    private LocalDateTime createdAt;
}

