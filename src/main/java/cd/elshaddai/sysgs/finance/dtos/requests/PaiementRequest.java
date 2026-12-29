package cd.elshaddai.sysgs.finance.dtos.requests;

import cd.elshaddai.sysgs.finance.enums.ModePaiement;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class PaiementRequest {

//    @NotNull(message = "L'ID du dossier est obligatoire")
//    private UUID dossierId;

    @NotNull(message = "Le Numéro du dossier est obligatoire")
    private String numeroDossier; //DOS-MKG-C1-B1-LUM-01

    @NotNull(message = "L'ID du compte de destination est obligatoire")
    private UUID compteDestinataireId;

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "1.00", message = "Le montant doit être supérieur à zéro")
    private BigDecimal montant;

    @NotNull(message = "La date de paiement est obligatoire")
    private LocalDateTime datePaiement;

    @NotNull(message = "Le mode de paiement est obligatoire")
    private ModePaiement modePaiement;

//    @Size(max = 100, message = "La référence de transaction ne doit pas dépasser 100 caractères")
//    private String referenceTransaction;

    private String motif;
}

