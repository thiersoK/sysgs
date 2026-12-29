package cd.elshaddai.sysgs.document.service;

import java.util.UUID;

public interface AttestationPaiementService {

    /**
     * Génère l'attestation de paiement complet au format PDF.
     * Applique le garde-fou obligatoire : impossible d'imprimer si le solde restant dû > 0.
     */
    //byte[] genererAttestationPaiementCompletPdf(UUID dossierId);

    byte[] genererAttestationPaiementCompletPdf(String numeroDossier);
}