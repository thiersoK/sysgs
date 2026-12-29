package cd.elshaddai.sysgs.finance.service;

import cd.elshaddai.sysgs.finance.entities.Paiement;

import java.math.BigDecimal;

public interface ReceiptGeneratorService {

    /**
     * Génère le document PDF du reçu de paiement sécurisé avec signature SHA-256 et QR Code.
     *
     * @param paiement          L'entité paiement validée
     * @param totalDejaPaye     Le cumul des paiements validés sur le dossier
     * @param soldeRestantDu    Le solde restant dû sur le dossier après ce paiement
     * @return Tableau d'octets (byte[]) représentant le fichier PDF généré
     */
    byte[] generateReceiptPdf(Paiement paiement, BigDecimal totalDejaPaye, BigDecimal soldeRestantDu);

    /**
     * Calcule l'empreinte cryptographique SHA-256 unique pour vérifier l'authenticité d'un reçu.
     *
     * @param referenceRecu Référence unique du reçu
     * @param montant       Montant transactionnel
     * @param datePaiement  Horodatage du paiement
     * @param dossierRef    Référence du dossier de souscription
     * @return Chaîne de caractères hexadécimale du Hash SHA-256
     */
    String generateReceiptHash(String referenceRecu, BigDecimal montant, String datePaiement, String dossierRef);
}
