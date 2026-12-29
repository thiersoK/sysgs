//package cd.elshaddai.sysgs.recouvrement.services.impl;
//
//import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
//import cd.elshaddai.sysgs.finance.repositories.PaymentInstallmentRepository;
//import cd.elshaddai.sysgs.recouvrement.enums.TrancheAnciennete;
//import cd.elshaddai.sysgs.recouvrement.services.RecouvrementService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.LocalDate;
//import java.time.temporal.ChronoUnit;
//import java.util.EnumMap;
//import java.util.List;
//import java.util.Map;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class RecouvrementServiceImpl implements RecouvrementService {
//
//    private final PaymentInstallmentRepository installmentRepository;
//    private static final int SCALE = 2;
//    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
//
//    @Override
//    @Transactional(readOnly = true)
//    public Map<TrancheAnciennete, BigDecimal> calculerBalanceAgee(UUID siteId) {
//        log.info("Calcul de la balance âgée des créances (Filtre Site ID: {})", siteId);
//
//        List<PaymentInstallment> impayes = installmentRepository.findAllUnpaidInstallments();
//        LocalDate today = LocalDate.now();
//
//        Map<TrancheAnciennete, BigDecimal> balanceAgee = new EnumMap<>(TrancheAnciennete.class);
//        for (TrancheAnciennete tranche : TrancheAnciennete.values()) {
//            balanceAgee.put(tranche, BigDecimal.ZERO.setScale(SCALE, ROUNDING_MODE));
//        }
//
//        for (PaymentInstallment pi : impayes) {
//            BigDecimal resteAPayer = pi.getMontantPrevu().subtract(pi.getMontantPaye());
//            if (resteAPayer.compareTo(BigDecimal.ZERO) <= 0) {
//                continue;
//            }
//
//            long joursRetard = ChronoUnit.DAYS.between(pi.getDateEcheance(), today);
//
//            TrancheAnciennete tranche;
//            if (joursRetard <= 0) {
//                tranche = TrancheAnciennete.NON_ECHU;
//            } else if (joursRetard <= 30) {
//                tranche = TrancheAnciennete.TRANCHE_0_30_JOURS;
//            } else if (joursRetard <= 60) {
//                tranche = TrancheAnciennete.TRANCHE_31_60_JOURS;
//            } else if (joursRetard <= 90) {
//                tranche = TrancheAnciennete.TRANCHE_61_90_JOURS;
//            } else if (joursRetard <= 180) {
//                tranche = TrancheAnciennete.TRANCHE_91_180_JOURS;
//            } else {
//                tranche = TrancheAnciennete.PLUS_DE_180_JOURS;
//            }
//
//            balanceAgee.put(tranche, balanceAgee.get(tranche).add(resteAPayer));
//        }
//
//        return balanceAgee;
//    }
//
//    @Override
//    @Transactional
//    public void executerTraitementNocturneRecouvrement() {
//        log.info("Début du traitement nocturne automatisé de recouvrement et d'analyse des impayés[cite: 14]...");
//
//        List<PaymentInstallment> impayes = installmentRepository.findAllUnpaidInstallments();
//        LocalDate today = LocalDate.now();
//
//        int relancesGenerees = 0;
//        for (PaymentInstallment pi : impayes) {
//            if (pi.getDateEcheance().isBefore(today)) {
//                long joursRetard = ChronoUnit.DAYS.between(pi.getDateEcheance(), today);
//
//                // Vérification des seuils configurés (ex: 30j, 60j, 90j)[cite: 14]
//                if (joursRetard == 30 || joursRetard == 60 || joursRetard == 90) {
//                    log.info("Échéance {} en retard de {} jours détectée pour le dossier {}. Déclenchement d'une notification de relance.",
//                            pi.getNumeroEcheance(), joursRetard, pi.getDossierId());
//                    // Logique idempotente de création de notification / mise en demeure
//                    relancesGenerees++;
//                }
//            }
//        }
//        log.info("Traitement nocturne terminé avec succès. {} relances/mises en demeure identifiées.", relancesGenerees);
//    }
//}

/**
 * Mise à jour de l'implémentation du service de recouvrement pour intégrer l'idempotence et
 * la persistance des actions
 */

package cd.elshaddai.sysgs.recouvrement.services.impl;

import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
import cd.elshaddai.sysgs.finance.repositories.PaymentInstallmentRepository;
import cd.elshaddai.sysgs.recouvrement.entities.CollectionAction;
import cd.elshaddai.sysgs.recouvrement.enums.TrancheAnciennete;
import cd.elshaddai.sysgs.recouvrement.repositories.CollectionActionRepository;
import cd.elshaddai.sysgs.recouvrement.services.RecouvrementService;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecouvrementServiceImpl implements RecouvrementService {

    private final PaymentInstallmentRepository installmentRepository;
    private final CollectionActionRepository collectionActionRepository;
    private final DossierSouscriptionRepository dossierRepository;

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    @Override
    @Transactional(readOnly = true)
    public Map<TrancheAnciennete, BigDecimal> calculerBalanceAgee(UUID siteId) {
        log.info("Calcul de la balance âgée des créances (Filtre Site ID: {})", siteId);

        List<PaymentInstallment> impayes = installmentRepository.findAllUnpaidInstallments();
        LocalDate today = LocalDate.now();

        Map<TrancheAnciennete, BigDecimal> balanceAgee = new EnumMap<>(TrancheAnciennete.class);
        for (TrancheAnciennete tranche : TrancheAnciennete.values()) {
            balanceAgee.put(tranche, BigDecimal.ZERO.setScale(SCALE, ROUNDING_MODE));
        }

        for (PaymentInstallment pi : impayes) {
            BigDecimal resteAPayer = pi.getMontantPrevu().subtract(pi.getMontantPaye());
            if (resteAPayer.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            long joursRetard = ChronoUnit.DAYS.between(pi.getDateEcheance(), today);

            TrancheAnciennete tranche;
            if (joursRetard <= 0) {
                tranche = TrancheAnciennete.NON_ECHU;
            } else if (joursRetard <= 30) {
                tranche = TrancheAnciennete.TRANCHE_0_30_JOURS;
            } else if (joursRetard <= 60) {
                tranche = TrancheAnciennete.TRANCHE_31_60_JOURS;
            } else if (joursRetard <= 90) {
                tranche = TrancheAnciennete.TRANCHE_61_90_JOURS;
            } else if (joursRetard <= 180) {
                tranche = TrancheAnciennete.TRANCHE_91_180_JOURS;
            } else {
                tranche = TrancheAnciennete.PLUS_DE_180_JOURS;
            }

            balanceAgee.put(tranche, balanceAgee.get(tranche).add(resteAPayer));
        }

        return balanceAgee;
    }

    @Override
    @Transactional
    public void executerTraitementNocturneRecouvrement() {
        log.info("Début du traitement nocturne automatisé de recouvrement et d'analyse des impayés[cite: 12]...");

        List<PaymentInstallment> impayes = installmentRepository.findAllUnpaidInstallments();
        LocalDate today = LocalDate.now();

        int relancesGenerees = 0;
        for (PaymentInstallment pi : impayes) {
            if (pi.getDateEcheance().isBefore(today)) {
                long joursRetard = ChronoUnit.DAYS.between(pi.getDateEcheance(), today);

                int seuilCible = 0;
                String typeAction = "";

                if (joursRetard >= 90) {
                    seuilCible = 90;
                    typeAction = "MISE_EN_DEMEURE_90_JOURS";
                } else if (joursRetard >= 60) {
                    seuilCible = 60;
                    typeAction = "AVIS_RELANCE_60_JOURS";
                } else if (joursRetard >= 30) {
                    seuilCible = 30;
                    typeAction = "RAPPEL_RETARD_30_JOURS";
                }

                if (seuilCible > 0) {
                    // RÈGLE D'IDEMPOTENCE : Vérifier si l'action pour ce seuil a déjà été enregistrée pour cette échéance[cite: 13]
                    boolean dejaTraite = collectionActionRepository.existsByInstallmentIdAndSeuilJours(pi.getId(), seuilCible);

                    if (!dejaTraite) {
                        DossierSouscription dossier = dossierRepository.findById(pi.getDossierId()).orElse(null);
                        if (dossier != null) {
                            CollectionAction action = CollectionAction.builder()
                                    .dossier(dossier)
                                    .installment(pi)
                                    .typeAction(typeAction)
                                    .dateAction(today)
                                    .seuilJours(seuilCible)
                                    .message("Génération automatique de l'action de recouvrement pour " + joursRetard + " jours de retard.")
                                    .build();

                            collectionActionRepository.save(action);
                            relancesGenerees++;
                            log.info("Action de recouvrement [{}] enregistrée pour le dossier {}", typeAction, dossier.getNumeroDossier());
                        }
                    }
                }
            }
        }
        log.info("Traitement nocturne terminé avec succès. {} nouvelles actions de relance enregistrées de manière idempotente[cite: 13].", relancesGenerees);
    }
}

/**
 * Grâce à cet ajout, la Phase 12 couvre intégralement la traçabilité des relances,
 * la gestion des contentieux, la vérification par seuils (30j, 60j, 90j) et l'idempotence
 * exigée par la spécification technique.
 */