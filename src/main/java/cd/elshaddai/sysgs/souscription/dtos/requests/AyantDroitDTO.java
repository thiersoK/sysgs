package cd.elshaddai.sysgs.souscription.dtos.requests;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AyantDroitDTO {
    @NotBlank(message = "Le nom complet de l'ayant droit est obligatoire")
    private String nomComplet;

    @NotBlank(message = "Le lien de parenté est obligatoire")
    private String lienParente;

    private String telephone;

    @NotNull
    @Min(value = 1, message = "La part doit être d'au moins 1%")
    @Max(value = 100, message = "La part ne peut pas dépasser 100%")
    private Double pourcentagePart;
}

