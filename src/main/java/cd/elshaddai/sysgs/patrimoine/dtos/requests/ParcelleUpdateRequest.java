package cd.elshaddai.sysgs.patrimoine.dtos.requests;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ParcelleUpdateRequest {

    @NotNull(message = "La largeur est obligatoire")
    @DecimalMin(value = "0.01")
    private BigDecimal largeur;

    @NotNull(message = "La longueur est obligatoire")
    @DecimalMin(value = "0.01")
    private BigDecimal longueur;

    @NotNull(message = "Le prix unitaire par m² est obligatoire")
    @DecimalMin(value = "0.01")
    private BigDecimal prixUnitaireM2;

    private String observations;
}

