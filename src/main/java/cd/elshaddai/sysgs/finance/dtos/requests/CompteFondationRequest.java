package cd.elshaddai.sysgs.finance.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CompteFondationRequest {

    @NotBlank(message = "Le nom du compte est obligatoire")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    private String nom;

    @Size(max = 50, message = "Le numéro de compte ne doit pas dépasser 50 caractères")
    private String numeroCompte;

    @NotBlank(message = "La devise est obligatoire")
    @Size(max = 10, message = "La devise ne doit pas dépasser 10 caractères")
    private String devise;

    @NotNull(message = "Le solde initial est obligatoire")
    private BigDecimal soldeActuel;

    private Boolean isActive = true;

    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
    private String description;
}

