package cd.elshaddai.sysgs.recouvrement.services;

import cd.elshaddai.sysgs.recouvrement.enums.TrancheAnciennete;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public interface RecouvrementService {
    /**
     * Calcule la balance âgée globale ou filtrée par site / souscripteur.
     */
    Map<TrancheAnciennete, BigDecimal> calculerBalanceAgee(UUID siteId);

    /**
     * Exécute le traitement quotidien des impayés et génère les notifications de relance selon les seuils[cite: 14].
     */
    void executerTraitementNocturneRecouvrement();
}