package cd.elshaddai.sysgs.souscription.dtos.requests;

import cd.elshaddai.sysgs.souscription.enums.TypeContentieux;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record ContentieuxCreateRequest(
        @NotNull UUID dossierId,
        @NotNull TypeContentieux typeContentieux,
        @NotNull LocalDate dateEmission,
        LocalDate echeancePaiement,
        String detailsRelance
) {}
