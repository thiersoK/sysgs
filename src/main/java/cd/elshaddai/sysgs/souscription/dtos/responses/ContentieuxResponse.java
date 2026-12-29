package cd.elshaddai.sysgs.souscription.dtos.responses;

import cd.elshaddai.sysgs.souscription.enums.StatutContentieux;
import cd.elshaddai.sysgs.souscription.enums.TypeContentieux;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ContentieuxResponse(
        UUID id,
        UUID dossierId,
        TypeContentieux typeContentieux,
        StatutContentieux statut,
        LocalDate dateEmission,
        LocalDate echeancePaiement,
        String detailsRelance,
        LocalDateTime createdAt
) {}
