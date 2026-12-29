package cd.elshaddai.sysgs.patrimoine.service;

/**
* Machine à États du Domaine Foncier
 */

//import cd.elshaddai.sysgs.common.exception.InvalidStateTransitionException;
//import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
//import org.springframework.stereotype.Service;
//
//import java.util.EnumSet;
//import java.util.Map;
//import java.util.Set;
//
//@Service
//public class ParcelleStateMachineService {
//
//    private static final Map<ParcelleStatus, Set<ParcelleStatus>> ALLOWED_TRANSITIONS = Map.of(
//            ParcelleStatus.DISPONIBLE, EnumSet.of(ParcelleStatus.RESERVEE, ParcelleStatus.SOUS_COMPROMIS, ParcelleStatus.LITIGIEUSE, ParcelleStatus.INACTIF),
//            ParcelleStatus.RESERVEE, EnumSet.of(ParcelleStatus.SOUS_COMPROMIS, ParcelleStatus.DISPONIBLE, ParcelleStatus.LITIGIEUSE),
//            ParcelleStatus.SOUS_COMPROMIS, EnumSet.of(ParcelleStatus.VENDUE, ParcelleStatus.DISPONIBLE, ParcelleStatus.LITIGIEUSE),
//            ParcelleStatus.VENDUE, EnumSet.of(ParcelleStatus.LITIGIEUSE),
//            ParcelleStatus.LITIGIEUSE, EnumSet.of(ParcelleStatus.DISPONIBLE, ParcelleStatus.INACTIF),
//            ParcelleStatus.INACTIF, EnumSet.of(ParcelleStatus.DISPONIBLE)
//    );
//
//    public void validateTransition(ParcelleStatus currentStatus, ParcelleStatus targetStatus) {
//        if (currentStatus == targetStatus) {
//            return;
//        }
//
//        Set<ParcelleStatus> validTargets = ALLOWED_TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(ParcelleStatus.class));
//        if (!validTargets.contains(targetStatus)) {
//            throw new InvalidStateTransitionException(
//                    String.format("Transition de statut de parcelle interdite: %s -> %s", currentStatus, targetStatus)
//            );
//        }
//    }
//}



//Correction de l'appel d'exception, ajout du contrôle null, logging d'audit, et exposition de la méthode booléenne isTransitionAllowed.
//==================================================================================
import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.InvalidStateTransitionException;
import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Service gérant la machine à états et les transitions légales des parcelles du domaine foncier.
 */
@Service
@Slf4j
public class ParcelleStateMachineService {

    // Matrice des transitions autorisées entre les statuts de parcelles
    private static final Map<ParcelleStatus, Set<ParcelleStatus>> ALLOWED_TRANSITIONS = Map.of(
            ParcelleStatus.DISPONIBLE, EnumSet.of(ParcelleStatus.RESERVEE, ParcelleStatus.SOUS_COMPROMIS, ParcelleStatus.LITIGIEUSE, ParcelleStatus.INACTIF),
            ParcelleStatus.RESERVEE, EnumSet.of(ParcelleStatus.SOUS_COMPROMIS, ParcelleStatus.DISPONIBLE, ParcelleStatus.LITIGIEUSE),
            ParcelleStatus.SOUS_COMPROMIS, EnumSet.of(ParcelleStatus.VENDUE, ParcelleStatus.DISPONIBLE, ParcelleStatus.LITIGIEUSE),
            ParcelleStatus.VENDUE, EnumSet.of(ParcelleStatus.LITIGIEUSE),
            ParcelleStatus.LITIGIEUSE, EnumSet.of(ParcelleStatus.DISPONIBLE, ParcelleStatus.INACTIF),
            ParcelleStatus.INACTIF, EnumSet.of(ParcelleStatus.DISPONIBLE)
    );

    /**
     * Valide si la transition de statut est autorisée. Lève une exception si la transition est illégale.
     *
     * @param currentStatus Statut actuel de la parcelle
     * @param targetStatus  Statut cible souhaité
     */
    public void validateTransition(ParcelleStatus currentStatus, ParcelleStatus targetStatus) {
        // 1. Contrôle de non-nullité des paramètres
        if (currentStatus == null || targetStatus == null) {
            log.error("Tentative de validation de transition avec statut nul. Actuel: {}, Cible: {}", currentStatus, targetStatus);
            throw new BusinessException("Les statuts source et cible ne peuvent pas être nuls.");
        }

        // 2. Si le statut ne change pas, la transition est idempotente et valide
        if (currentStatus == targetStatus) {
            return;
        }

        // 3. Vérification de l'autorisation de transition
        if (!isTransitionAllowed(currentStatus, targetStatus)) {
            log.warn("Transition de statut de parcelle refusée : {} -> {}", currentStatus, targetStatus);
            throw new InvalidStateTransitionException("Transition de statut de parcelle refusée"); // Invocations correctes du constructeur
        }

        log.info("Transition d'état de parcelle validée : {} -> {}", currentStatus, targetStatus);
    }

    /**
     * Vérifie si le passage du statut actuel vers le statut cible est autorisé.
     *
     * @param currentStatus Statut actuel
     * @param targetStatus  Statut cible
     * @return true si la transition est valide ou idempotente, false sinon.
     */
    public boolean isTransitionAllowed(ParcelleStatus currentStatus, ParcelleStatus targetStatus) {
        if (currentStatus == null || targetStatus == null) {
            return false;
        }
        if (currentStatus == targetStatus) {
            return true;
        }

        Set<ParcelleStatus> validTargets = ALLOWED_TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(ParcelleStatus.class));
        return validTargets.contains(targetStatus);
    }
}
