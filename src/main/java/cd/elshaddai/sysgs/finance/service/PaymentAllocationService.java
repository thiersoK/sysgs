package cd.elshaddai.sysgs.finance.service;

import cd.elshaddai.sysgs.finance.entities.Paiement;
import cd.elshaddai.sysgs.finance.events.PaiementAnnuleEvent;
import cd.elshaddai.sysgs.finance.events.PaiementEnregistreEvent;

public interface PaymentAllocationService {

    /**
     * Impute un paiement validé sur les échéances non soldées d'un dossier
     * selon l'algorithme d'imputation prioritaire (méthode de la plus ancienne en premier).
     *
     * @param paiement Le paiement à imputer
     */
    void allouerPaiement(Paiement paiement);

    /**
     * Annule les allocations d'un paiement (en cas de contrepassation ou d'annulation)
     * et restaure l'état et les montants payés des échéances associées.
     *
     * @param paiement Le paiement dont les allocations doivent être annulées
     */
    void annulerAllocation(Paiement paiement);

    /**
     * Écouteur gérant l'événement de validation d'un paiement pour déclencher l'imputation.
     */
    void handlePaiementEnregistre(PaiementEnregistreEvent event);

    /**
     * Écouteur gérant l'événement d'annulation d'un paiement pour réajuster les échéances.
     */
    void handlePaiementAnnule(PaiementAnnuleEvent event);
}
