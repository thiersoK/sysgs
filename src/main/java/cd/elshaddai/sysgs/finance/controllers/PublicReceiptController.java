package cd.elshaddai.sysgs.finance.controllers;

import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.finance.entities.Paiement;
import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
import cd.elshaddai.sysgs.finance.service.ReceiptGeneratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/public/receipts")
@RequiredArgsConstructor
@Tag(name = "Vérification Publique des Reçus", description = "Endpoint public de contrôle d'authenticité des reçus par empreinte SHA-256")
public class PublicReceiptController {

    private final PaiementRepository paiementRepository;
    private final ReceiptGeneratorService receiptGeneratorService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @GetMapping("/verify/{reference}")
    @Operation(summary = "Vérifier l'authenticité d'un reçu de paiement par sa référence")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifyReceipt(@PathVariable String reference) {
        Optional<Paiement> paiementOpt = paiementRepository.findByReferenceRecu(reference);

        if (paiementOpt.isEmpty()) {
            return ResponseEntity.status(404)
                    .body(ApiResponse.error(404, "NOT_FOUND", "Reçu introuvable ou invalide", null));
        }

        Paiement paiement = paiementOpt.get();
        String dateStr = paiement.getDatePaiement() != null ? paiement.getDatePaiement().format(DATE_FORMATTER) : "N/A";
        String dossierNum = paiement.getDossier() != null ? paiement.getDossier().getNumeroDossier() : "N/A";

        String hash = receiptGeneratorService.generateReceiptHash(
                paiement.getReferenceRecu(),
                paiement.getMontant(),
                dateStr,
                dossierNum
        );

        Map<String, Object> verificationData = Map.of(
                "referenceRecu", paiement.getReferenceRecu(),
                "datePaiement", dateStr,
                "montant", paiement.getMontant(),
                "dossier", dossierNum,
                "status", paiement.getStatus().name(),
                "empreinteSha256", hash,
                "authentique", true
        );

        return ResponseEntity.ok(ApiResponse.success(verificationData, "Reçu authentique et vérifié avec succès"));
    }
}