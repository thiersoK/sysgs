package cd.elshaddai.sysgs.souscription.service.impl;

import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
import cd.elshaddai.sysgs.finance.enums.InstallmentStatus;
import cd.elshaddai.sysgs.finance.repositories.PaymentInstallmentRepository;
import cd.elshaddai.sysgs.souscription.dtos.requests.ContentieuxCreateRequest;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.enums.DossierStatus;
import cd.elshaddai.sysgs.souscription.enums.TypeContentieux;
import cd.elshaddai.sysgs.souscription.repositories.ContentieuxRepository;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import cd.elshaddai.sysgs.souscription.service.ContentieuxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContentieuxAutomationService {

    private final PaymentInstallmentRepository installmentRepository;
    private final DossierSouscriptionRepository dossierRepository;
    private final ContentieuxRepository contentieuxRepository;
    private final ContentieuxService contentieuxService;

    /**
     * Tâche planifiée s'exécutant tous les jours à 02:00 du matin
     * Expression CRON : seconde, minute, heure, jour du mois, mois, jour de la semaine
     */
    @Scheduled(cron = "0 0 2 * * ?")
    @Transactional
    public void detecterEtTraiterRetardsPaiement() {
        log.info("Lancement de la vérification automatisée des retards de paiement et contentieux...");

        LocalDate aujourdHui = LocalDate.now();

        // 1. Récupérer toutes les échéances échues non payées
        List<PaymentInstallment> echeancesEnRetard = installmentRepository.findByDateEcheanceBeforeAndStatusNot(
                aujourdHui, InstallmentStatus.PAYEE);

        if (echeancesEnRetard.isEmpty()) {
            log.info("Aucune échéance en retard détectée.");
            return;
        }

        for (PaymentInstallment tranche : echeancesEnRetard) {
            // Mettre à jour le statut de la tranche en EN_RETARD si elle était A_VENIR
            if (tranche.getStatus() == InstallmentStatus.A_VENIR) {
                tranche.setStatus(InstallmentStatus.EN_RETARD);
                installmentRepository.save(tranche);
            }

            // Récupérer le dossier associé
            DossierSouscription dossier = dossierRepository.findByNumeroDossier(tranche.getNumeroDossier()).orElse(null);
            if (dossier == null || dossier.getStatus() == DossierStatus.SOLDE || dossier.getStatus() == DossierStatus.ANNULE) {
                continue;
            }

            // Calculer le nombre de jours de retard par rapport à l'échéance
            long joursDeRetard = ChronoUnit.DAYS.between(tranche.getDateEcheance(), aujourdHui);

            // Déterminer le type de contentieux selon les paliers réglementaires (30, 60, 90 jours)
            TypeContentieux typeCible = null;
            if (joursDeRetard >= 90) {
                typeCible = TypeContentieux.CONTENTIEUX_RESILIATION; // 90 jours et plus
            } else if (joursDeRetard >= 60) {
                typeCible = TypeContentieux.MISE_EN_DEMEURE; // 60 jours
            } else if (joursDeRetard >= 30) {
                typeCible = TypeContentieux.RAPPEL_RETARD; // 30 jours
            }

            if (typeCible != null) {
                // Vérifier si un contentieux de ce type n'a pas déjà été émis récemment pour cette tranche/dossier
                boolean existeDeja = contentieuxRepository.existsByDossierIdAndTypeContentieuxAndDateEmissionAfter(
                        dossier.getId(), typeCible, tranche.getDateEcheance());

                if (!existeDeja) {
                    log.warn("Génération automatique d'un contentieux [{}] pour le dossier {} (Retard de {} jours)",
                            typeCible, dossier.getNumeroDossier(), joursDeRetard);

                    ContentieuxCreateRequest request = new ContentieuxCreateRequest(
                            dossier.getId(),
                            typeCible,
                            aujourdHui,
                            aujourdHui.plusDays(15), // Délai accordé pour régularisation
                            "Génération automatique : Échéance n°" + tranche.getNumeroEcheance() + " impayée depuis " + joursDeRetard + " jours."
                    );

                    try {
                        contentieuxService.creerContentieux(request);
                    } catch (Exception e) {
                        log.error("Erreur lors de la création automatique du contentieux pour le dossier {}: {}", dossier.getNumeroDossier(), e.getMessage());
                    }
                }
            }
        }

        log.info("Fin de l'exécution du traitement automatisé des contentieux.");
    }
}
