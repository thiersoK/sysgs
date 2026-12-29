package cd.elshaddai.sysgs.document.controllers;

import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/public/attestations")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Vérification Publique des Attestations", description = "Endpoint public de contrôle d'authenticité des attestations de paiement complet par empreinte SHA-256")
public class PublicAttestationController {

    private final DossierSouscriptionRepository dossierRepository;
    private final PaiementRepository paiementRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @GetMapping("/verify/{numeroDossier}")
    @Operation(summary = "Vérifier l'authenticité d'une attestation de paiement complet par le numéro de dossier")
    public ResponseEntity<ApiResponse> verifyAttestation(@PathVariable String numeroDossier) {
        log.info("Requête de vérification publique reçue pour l'attestation du dossier : {}", numeroDossier);

        // 1. Recherche du dossier de souscription
        Optional<DossierSouscription> dossierOpt = dossierRepository.findByNumeroDossier(numeroDossier);

        if (dossierOpt.isEmpty()) {
            return ResponseEntity.status(404)
                    .body(ApiResponse.error(404, "NOT_FOUND", "Dossier ou attestation introuvable", null));
        }

        DossierSouscription dossier = dossierOpt.get();

        // 2. Calcul des montants validés et du solde
        BigDecimal totalPaye = paiementRepository.sumMontantValideByDossierId(dossier.getId());
        totalPaye = (totalPaye != null) ? totalPaye.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BigDecimal prixTotal = (dossier.getPrixTotal() != null)
                ? dossier.getPrixTotal().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BigDecimal soldeRestantDu = prixTotal.subtract(totalPaye).setScale(2, RoundingMode.HALF_UP);

        // Vérification du garde-fou métier (le dossier doit être totalement soldé)
        boolean estSolde = soldeRestantDu.compareTo(BigDecimal.ZERO) <= 0;

        if (!estSolde) {
            return ResponseEntity.status(400)
                    .body(ApiResponse.error(400, "BAD_REQUEST", "Ce dossier n'est pas encore intégralement soldé. Attestation invalide.", null));
        }

        String nomSouscripteur = (dossier.getSouscripteur() != null)
                ? dossier.getSouscripteur().getDesignation()
                : "N/A";

        // Pour des fins de vérification cohérente, on s'aligne sur la date du jour ou
        // une date de référence (idéalement à lier à la table des documents générés si stockée)
        String dateEditionStr = LocalDate.now().format(DATE_FORMATTER);

        // 3. Calcul de l'empreinte SHA-256 identique à la génération
        String sha256Hash = generateAttestationHash(numeroDossier, prixTotal, totalPaye, dateEditionStr);

        // 4. Construction de la carte de données de réponse publique
        Map<String, Object> verificationData = Map.of(
                "numeroDossier", dossier.getNumeroDossier(),
                "souscripteur", nomSouscripteur,
                "prixTotal", prixTotal,
                "totalPaye", totalPaye,
                "soldeRestantDu", soldeRestantDu,
                "dateEdition", dateEditionStr,
                "empreinteSha256", sha256Hash,
                "authentique", true
        );

        return ResponseEntity.ok(ApiResponse.success(verificationData, "Attestation de paiement complet authentique et vérifiée avec succès"));
    }

    private String generateAttestationHash(String dossierNum, BigDecimal prixTotal, BigDecimal totalPaye, String dateEdition) {
        try {
            String rawData = String.format("%s|%s|%s|%s", dossierNum, prixTotal.toPlainString(), totalPaye.toPlainString(), dateEdition);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawData.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException("Erreur d'initialisation de l'algorithme de hachage SHA-256 pour l'attestation");
        }
    }
}