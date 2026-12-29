
package cd.elshaddai.sysgs.document.service;

import java.util.UUID;

/**
 * Contrat du service de génération des fiches officielles
 * de souscription au format PDF.
 * Service de Génération de la Fiche de Souscription
 */
public interface SubscriptionFormPdfService {

    /**
     * Génère la fiche officielle de souscription d'un dossier.
     *
     * @param dossierId identifiant unique du dossier de souscription
     * @return contenu du document PDF sous forme de tableau d'octets
     */
    //byte[] genererFicheSouscriptionPdf(UUID dossierId);

    byte[] genererFicheSouscriptionPdf(String numeroDossier);
}
