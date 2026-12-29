package cd.elshaddai.sysgs.recouvrement.schedulers;

import cd.elshaddai.sysgs.recouvrement.services.RecouvrementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RecouvrementScheduler {

    private final RecouvrementService recouvrementService;

    /**
     * Traitement nocturne exécuté tous les jours à 02:00 du matin[cite: 14].
     * Expression CRON : seconde, minute, heure, jour, mois, jour de la semaine
     */
    @Scheduled(cron = "0 0 2 * * *")
    public void runNightlyCollectionJob() {
        log.info("Planificateur - Lancement du job quotidien de recouvrement des créances.");
        try {
            recouvrementService.executerTraitementNocturneRecouvrement();
        } catch (Exception e) {
            log.error("Erreur critique lors de l'exécution du job nocturne de recouvrement", e);
        }
    }
}