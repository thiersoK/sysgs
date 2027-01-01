package cd.elshaddai.sysgs.souscription.dtos.requests;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class DossierSouscriptionCreateRequest {

    @NotNull(message = "Le souscripteur est obligatoire")
    private UUID souscripteurId;

    @NotNull(message = "La parcelle sélectionnée est obligatoire")
    private UUID parcelleId;

    @NotNull(message = "La durée d'échelonnement est obligatoire")
    @Min(value = 1, message = "La durée minimale est de 1 mois")
    @Max(value = 60, message = "La durée maximale autorisée est de 60 mois")
    private Integer dureePrevueMois;

    private String notesContractuelles;
}

