//package cd.elshaddai.sysgs.finance.listeners;
//
//import cd.elshaddai.sysgs.document.service.DocumentStorageService;
//import cd.elshaddai.sysgs.finance.entities.Paiement;
//import cd.elshaddai.sysgs.finance.events.PaiementEnregistreEvent;
//import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
//import cd.elshaddai.sysgs.finance.service.ReceiptGeneratorService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.context.event.EventListener;
//import org.springframework.scheduling.annotation.Async;
//import org.springframework.stereotype.Component;
//import org.springframework.transaction.event.TransactionPhase;
//import org.springframework.transaction.event.TransactionalEventListener;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class PaiementEventListener {
//
//    private final ReceiptGeneratorService receiptGeneratorService;
//    private final DocumentStorageService documentStorageService;
//    private final PaiementRepository paiementRepository;
//
//    @Async
//    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
//    public void handlePaiementEnregistre(PaiementEnregistreEvent event) {
//        Paiement paiement = event.getPaiement();
//        log.info("Traitement événementiel suite au paiement enregistré : {}", paiement.getReferenceRecu());
//
//        try {
//            // Calculs pour l'affichage complet dans le reçu PDF
//            BigDecimal totalDejaPaye = paiementRepository.sumMontantValideByDossierId(paiement.getDossier().getId());
//            if (totalDejaPaye == null) {
//                totalDejaPaye = BigDecimal.ZERO;
//            }
//
//            BigDecimal prixTotalDossier = paiement.getDossier().getPrixTotal();
//            BigDecimal soldeRestantDu = prixTotalDossier.subtract(totalDejaPaye).setScale(2, RoundingMode.HALF_UP);
//
//            // 1. Génération du reçu au format PDF
//            byte[] pdfBytes = receiptGeneratorService.generateReceiptPdf(paiement, totalDejaPaye, soldeRestantDu);
//
//            // 2. Stockage sécurisé dans le service documentaire (S3 / MinIO)
//            String fileName = "RECU_" + paiement.getReferenceRecu() + ".pdf";
//            documentStorageService.storeDocument(
//                    fileName,
//                    "application/pdf",
//                    pdfBytes,
//                    "PAIEMENT",
//                    paiement.getId()
//            );
//
//            log.info("Reçu PDF généré et stocké avec succès pour le paiement : {}", paiement.getReferenceRecu());
//
//        } catch (Exception e) {
//            log.error("Erreur lors du traitement asynchrone de la génération du reçu pour le paiement : {}", paiement.getReferenceRecu(), e);
//        }
//    }
//}

package cd.elshaddai.sysgs.finance.listeners;

import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.document.service.DocumentStorageService;
import cd.elshaddai.sysgs.finance.entities.Paiement;
import cd.elshaddai.sysgs.finance.events.PaiementEnregistreEvent;
import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
import cd.elshaddai.sysgs.finance.service.ReceiptGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaiementEventListener {

    private final ReceiptGeneratorService receiptGeneratorService;
    private final DocumentStorageService documentStorageService;
    private final PaiementRepository paiementRepository;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePaiementEnregistre(PaiementEnregistreEvent event) {
        // Rechargement pour garantir l'initialisation des proxies JPA dans le nouveau thread
        Paiement paiement = paiementRepository.findById(event.getPaiement().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Paiement id"));
        log.info("Traitement événementiel suite au paiement enregistré : {}", paiement.getReferenceRecu());

        try {
            // Calculs pour l'affichage complet dans le reçu PDF
            BigDecimal totalDejaPaye = paiementRepository.sumMontantValideByDossierId(paiement.getDossier().getId());
            if (totalDejaPaye == null) {
                totalDejaPaye = BigDecimal.ZERO;
            }

            BigDecimal prixTotalDossier = paiement.getDossier().getPrixTotal();
            BigDecimal soldeRestantDu = prixTotalDossier.subtract(totalDejaPaye).setScale(2, RoundingMode.HALF_UP);

            // 1. Génération du reçu au format PDF
            byte[] pdfBytes = receiptGeneratorService.generateReceiptPdf(paiement, totalDejaPaye, soldeRestantDu);

            // 2. Identification de l'auteur de l'action
            String uploadedBy = (paiement.getCreatedBy() != null && !paiement.getCreatedBy().isBlank())
                    ? paiement.getCreatedBy()
                    : "SYSTEM";

            // 3. Stockage sécurisé dans le service documentaire (S3 / MinIO)
            String fileName = "RECU_" + paiement.getReferenceRecu() + ".pdf";
            documentStorageService.storeDocument(
                    fileName,
                    "application/pdf",
                    pdfBytes,
                    "PAIEMENT",
                    paiement.getId(),
                    uploadedBy
            );

            log.info("Reçu PDF généré et stocké avec succès pour le paiement : {}", paiement.getReferenceRecu());

        } catch (Exception e) {
            log.error("Erreur lors du traitement asynchrone de la génération du reçu pour le paiement : {}", paiement.getReferenceRecu(), e);
        }
    }
}
