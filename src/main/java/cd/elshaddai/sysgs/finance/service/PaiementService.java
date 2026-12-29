package cd.elshaddai.sysgs.finance.service;

import cd.elshaddai.sysgs.finance.dtos.requests.PaiementRequest;
import cd.elshaddai.sysgs.finance.dtos.responses.PaiementResponse;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

public interface PaiementService {

    /**
     * Enregistre un nouvel encaissement financier.
     */
    PaiementResponse enregistrerPaiement(PaiementRequest request, UUID agentId);

    /**
     * Annule ou contrepasse un paiement existant.
     */
    PaiementResponse annulerPaiement(UUID paiementId, String motifAnnulation, UUID adminId);

    /**
     * Récupère les détails d'un paiement par son identifiant unique.
     */
    PaiementResponse getPaiementById(UUID id);

    /**
     * Liste tous les paiements enregistrés pour un dossier de souscription spécifique.
     */
    //List<PaiementResponse> getPaiementsByDossierId(UUID dossierId);

    List<PaiementResponse> getPaiementsByDossierId(String numeroDossier);

    /**
     * Génère à la volée le reçu PDF d'un paiement pour impression/affichage direct.
     */
    byte[] genererRecuPdfDirect(UUID paiementId);

    // Ajout de la méthode manquante pour récupérer le reçu stocké sur Supabase S3
    ResponseEntity<InputStreamResource> recupererRecuSupabaseS3(UUID paiementId);
}