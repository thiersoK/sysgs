package cd.elshaddai.sysgs.souscription.dtos.responses;

import cd.elshaddai.sysgs.souscription.enums.TypeAvenant;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record AvenantResponse(
        UUID id,
        UUID dossierId,
        TypeAvenant typeAvenant,
        String ancienneValeur,
        String nouvelleValeur,
        String motif,
        LocalDate dateEffet,
        LocalDateTime createdAt
) {}
