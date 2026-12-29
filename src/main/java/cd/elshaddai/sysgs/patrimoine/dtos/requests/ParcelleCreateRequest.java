package cd.elshaddai.sysgs.patrimoine.dtos.requests;

import jakarta.persistence.Column;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class ParcelleCreateRequest {

    @NotBlank(message = "Le numéro de parcelle est obligatoire")
    @Size(max = 50)
    private String numero;

    //@NotBlank(message = "Le numéro interne est obligatoire")
    //@Size(max = 50)
    private String numeroInterne;

    @NotBlank(message = "La référence cadastrale est obligatoire")
    @Size(max = 100)
    private String referenceCadastrale;

    @NotNull(message = "La largeur est obligatoire")
    @DecimalMin(value = "0.01", message = "La largeur doit être supérieure à 0")
    private BigDecimal largeur;

    @NotNull(message = "La longueur est obligatoire")
    @DecimalMin(value = "0.01", message = "La longueur doit être supérieure à 0")
    private BigDecimal longueur;

    private Double latitude;

    private Double longitude;

    @NotNull(message = "Le prix unitaire par m² est obligatoire")
    @DecimalMin(value = "0.01", message = "Le prix unitaire doit être supérieur à 0")
    private BigDecimal prixUnitaireM2;

    @NotNull(message = "L'Avenue parente est obligatoire")
    private UUID avenueId;

    private String observations;
}

