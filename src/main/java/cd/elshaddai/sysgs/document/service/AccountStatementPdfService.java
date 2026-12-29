
package cd.elshaddai.sysgs.document.service;

import java.util.UUID;

/**
 * Contrat du service de génération des relevés individuels de compte
 * au format PDF.
 * Le relevé individuel de compte récapitule l'historique complet des souscriptions,
 * des échéances prévues/réglées et de la situation financière actualisée du souscripteur.
 */
public interface AccountStatementPdfService {

    /**
     * Génère le relevé individuel de compte d'un dossier de souscription.
     *
     * @param dossierId identifiant unique du dossier de souscription
     * @return contenu du relevé de compte au format PDF sous forme de tableau d'octets
     */
    //byte[] genererReleveComptePdf(UUID dossierId);
    byte[] genererReleveComptePdf(String numeroDossier);
}

