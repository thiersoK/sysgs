package cd.elshaddai.sysgs.souscription.dtos.requests;

import cd.elshaddai.sysgs.souscription.enums.TypeAvenant;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record AvenantCreateRequest(
        @NotNull UUID dossierId,
        @NotNull TypeAvenant typeAvenant,
        String ancienneValeur,
        @NotNull String nouvelleValeur,
        @NotNull String motif,
        @NotNull LocalDate dateEffet
) {}
