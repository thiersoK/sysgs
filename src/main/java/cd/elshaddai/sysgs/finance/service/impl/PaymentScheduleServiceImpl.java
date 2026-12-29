//package cd.elshaddai.sysgs.finance.service.impl;
//
//import cd.elshaddai.sysgs.common.exception.BusinessException;
//import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
//import cd.elshaddai.sysgs.finance.enums.InstallmentStatus;
//import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
//import cd.elshaddai.sysgs.finance.repositories.PaymentInstallmentRepository;
//import cd.elshaddai.sysgs.finance.service.PaymentScheduleService;
//import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.time.LocalDate;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class PaymentScheduleServiceImpl implements PaymentScheduleService {
//
//    private static final int SCALE = 2;
//    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
//
//    private final PaymentInstallmentRepository installmentRepository;
//    private final PaiementRepository paiementRepository; // 👈 Assurez-vous d'injecter ce repository
//
////    @Override
////    @Transactional
////    public List<PaymentInstallment> genererEcheancierMensuel(DossierSouscription dossier, int nombreMois, LocalDate datePremiereEcheance) {
////        log.info("Génération de l'échéancier mensuel pour le dossier {} sur {} mois", dossier.getNumeroDossier(), nombreMois);
////
////        if (nombreMois <= 0) {
////            throw new BusinessException("Le nombre de mois pour l'échéancier doit être supérieur à zéro.");
////        }
////
////        BigDecimal montantTotal = dossier.getPrixTotal() != null ? dossier.getPrixTotal() : BigDecimal.ZERO;
////        if (montantTotal.compareTo(BigDecimal.ZERO) <= 0) {
////            throw new BusinessException("Le prix total du dossier doit être supérieur à zéro pour générer un échéancier.");
////        }
////
////        // Suppression d'un éventuel ancien échéancier non réglé
////        //List<PaymentInstallment> existantes = installmentRepository.findByDossierIdAndStatusNotOrderByDateEcheanceAsc(dossier.getId(), InstallmentStatus.PAYEE);
////        List<PaymentInstallment> existantes = installmentRepository.findByNumeroDossierAndStatusNotOrderByDateEcheanceAsc(dossier.getNumeroDossier(), InstallmentStatus.PAYEE);
////        if (!existantes.isEmpty()) {
////            log.warn("Un échéancier existe déjà pour ce dossier. Nettoyage des anciennes tranches non soldées.");
////            installmentRepository.deleteAll(existantes);
////        }
////
////        BigDecimal montantMensuelBase = montantTotal.divide(BigDecimal.valueOf(nombreMois), SCALE, ROUNDING_MODE);
////        BigDecimal sommeIntermediaire = montantMensuelBase.multiply(BigDecimal.valueOf(nombreMois));
////        BigDecimal residu = montantTotal.subtract(sommeIntermediaire); // Ajustement de centimes sur la dernière tranche
////
////        List<PaymentInstallment> echeances = new ArrayList<>();
////        LocalDate dueDate = datePremiereEcheance != null ? datePremiereEcheance : LocalDate.now().plusMonths(1);
////
////        for (int i = 1; i <= nombreMois; i++) {
////            BigDecimal montantTranche = montantMensuelBase;
////            // S'il y a un résidu d'arrondi, on l'ajoute sur la dernière échéance
////            if (i == nombreMois && residu.compareTo(BigDecimal.ZERO) != 0) {
////                montantTranche = montantTranche.add(residu);
////            }
////
////            PaymentInstallment installment = PaymentInstallment.builder()
////                    .numeroEcheance(i)
////                    .dateEcheance(dueDate)
////                    .montantPrevu(montantTranche)
////                    .montantPaye(BigDecimal.ZERO.setScale(SCALE, ROUNDING_MODE))
////                    .status(InstallmentStatus.A_VENIR)
////                    .dossierId(dossier.getId())
////                    .numeroDossier(dossier.getNumeroDossier()) // ✅ Ajout indispensable
////                    .build();
////
////            echeances.add(installment);
////            dueDate = dueDate.plusMonths(1);
////        }
////
////        List<PaymentInstallment> savedInstallments = installmentRepository.saveAll(echeances);
////        log.info("{} échéances générées et enregistrées avec succès pour le dossier {}", savedInstallments.size(), dossier.getNumeroDossier());
////
////        return savedInstallments;
////    }
//
//    @Override
//    @Transactional
//    public List<PaymentInstallment> genererEcheancierMensuel(DossierSouscription dossier, int nombreMois, LocalDate datePremiereEcheance) {
//        log.info("Génération de l'échéancier mensuel pour le dossier {} sur {} mois", dossier.getNumeroDossier(), nombreMois);
//
//        if (nombreMois <= 0) {
//            throw new BusinessException("Le nombre de mois pour l'échéancier doit être supérieur à zéro.");
//        }
//
//        BigDecimal prixTotalDossier = dossier.getPrixTotal() != null ? dossier.getPrixTotal() : BigDecimal.ZERO;
//        if (prixTotalDossier.compareTo(BigDecimal.ZERO) <= 0) {
//            throw new BusinessException("Le prix total du dossier doit être supérieur à zéro pour générer un échéancier.");
//        }
//
//        // 1. Calculer ce qui a déjà été réellement payé sur ce dossier pour déduire du montant à répartir
//        BigDecimal totalDejaPaye = paiementRepository.sumMontantValideByDossierId(dossier.getId());
//        if (totalDejaPaye == null) {
//            totalDejaPaye = BigDecimal.ZERO;
//        }
//
//        // 2. Le montant à financer sur les nouvelles tranches est strictement le Solde Restant Dû
//        BigDecimal soldeRestantDu = prixTotalDossier.subtract(totalDejaPaye).setScale(SCALE, ROUNDING_MODE);
//
//        if (soldeRestantDu.compareTo(BigDecimal.ZERO) <= 0) {
//            throw new BusinessException("Impossible de générer un échéancier : le dossier est déjà entièrement soldé.");
//        }
//
//        // 3. Nettoyage des anciennes tranches non réglées (conserve uniquement les tranches déjà payées)
//        List<PaymentInstallment> existantes = installmentRepository.findByNumeroDossierAndStatusNotOrderByDateEcheanceAsc(dossier.getNumeroDossier(), InstallmentStatus.PAYEE);
//        if (!existantes.isEmpty()) {
//            log.warn("Un échéancier existe déjà pour ce dossier. Nettoyage des anciennes tranches non soldées.");
//            installmentRepository.deleteAll(existantes);
//        }
//
//        // 4. Calcul basé sur le Solde Restant Dû et non sur le prix total initial
//        BigDecimal montantMensuelBase = soldeRestantDu.divide(BigDecimal.valueOf(nombreMois), SCALE, ROUNDING_MODE);
//        BigDecimal sommeIntermediaire = montantMensuelBase.multiply(BigDecimal.valueOf(nombreMois));
//        BigDecimal residu = soldeRestantDu.subtract(sommeIntermediaire); // Ajustement des centimes sur la dernière tranche
//
//        List<PaymentInstallment> echeances = new ArrayList<>();
//        LocalDate dueDate = datePremiereEcheance != null ? datePremiereEcheance : LocalDate.now().plusMonths(1);
//
//        for (int i = 1; i <= nombreMois; i++) {
//            BigDecimal montantTranche = montantMensuelBase;
//            if (i == nombreMois && residu.compareTo(BigDecimal.ZERO) != 0) {
//                montantTranche = montantTranche.add(residu);
//            }
//
//            PaymentInstallment installment = PaymentInstallment.builder()
//                    .numeroEcheance(i)
//                    .dateEcheance(dueDate)
//                    .montantPrevu(montantTranche)
//                    .montantPaye(BigDecimal.ZERO.setScale(SCALE, ROUNDING_MODE))
//                    .status(InstallmentStatus.A_VENIR)
//                    .dossierId(dossier.getId())
//                    .numeroDossier(dossier.getNumeroDossier())
//                    .build();
//
//            echeances.add(installment);
//            dueDate = dueDate.plusMonths(1);
//        }
//
//        List<PaymentInstallment> savedInstallments = installmentRepository.saveAll(echeances);
//        log.info("{} échéances générées et enregistrées avec succès pour le dossier {} sur la base d'un solde restant dû de {}", savedInstallments.size(), dossier.getNumeroDossier(), soldeRestantDu);
//
//        return savedInstallments;
//    }
//
//    @Override
//    @Transactional
//    public List<PaymentInstallment> genererEcheancierPersonnalise(DossierSouscription dossier, List<PaymentInstallment> tranchesPersonnalisees) {
//        log.info("Validation et enregistrement d'un échéancier personnalisé pour le dossier {}", dossier.getNumeroDossier());
//
//        BigDecimal montantTotalDossier = dossier.getPrixTotal() != null ? dossier.getPrixTotal() : BigDecimal.ZERO;
//        BigDecimal sommeTranches = tranchesPersonnalisees.stream()
//                .map(PaymentInstallment::getMontantPrevu)
//                .reduce(BigDecimal.ZERO, BigDecimal::add)
//                .setScale(SCALE, ROUNDING_MODE);
//
//        // Règle métier : La somme exacte des tranches personnalisées doit être égale au Solde Restant Dû / Prix Total[cite: 15]
//        if (sommeTranches.compareTo(montantTotalDossier) != 0) {
//            throw new BusinessException("La somme des tranches personnalisées (" + sommeTranches +
//                    ") ne correspond pas exactement au montant total du dossier (" + montantTotalDossier + ")");
//        }
//
//        for (PaymentInstallment tr : tranchesPersonnalisees) {
//            tr.setDossierId(dossier.getId());
//            tr.setMontantPaye(BigDecimal.ZERO.setScale(SCALE, ROUNDING_MODE));
//            tr.setStatus(InstallmentStatus.A_VENIR);
//        }
//
//        return installmentRepository.saveAll(tranchesPersonnalisees);
//    }
//
////    @Override
////    @Transactional(readOnly = true)
////    public List<PaymentInstallment> getEcheancierByDossierId(UUID dossierId) {
////        return installmentRepository.findByDossierIdAndStatusNotOrderByDateEcheanceAsc(dossierId, InstallmentStatus.PAYEE);
////    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<PaymentInstallment> getEcheancierByNumeroDossier(String numeroDossier) {
//        return installmentRepository.findByNumeroDossierAndStatusNotOrderByDateEcheanceAsc(numeroDossier, InstallmentStatus.PAYEE);
//    }
//}

package cd.elshaddai.sysgs.finance.service.impl;

import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
import cd.elshaddai.sysgs.finance.enums.InstallmentStatus;
import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
import cd.elshaddai.sysgs.finance.repositories.PaymentInstallmentRepository;
import cd.elshaddai.sysgs.finance.service.PaymentScheduleService;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentScheduleServiceImpl implements PaymentScheduleService {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    private final PaymentInstallmentRepository installmentRepository;
    private final PaiementRepository paiementRepository;

    @Override
    @Transactional
    public List<PaymentInstallment> genererEcheancierMensuel(DossierSouscription dossier, int nombreMois, LocalDate datePremiereEcheance) {
        log.info("Génération / Ajustement de l'échéancier mensuel pour le dossier {} sur {} mois", dossier.getNumeroDossier(), nombreMois);

        if (nombreMois <= 0) {
            throw new BusinessException("Le nombre de mois pour l'échéancier doit être supérieur à zéro.");
        }

        BigDecimal prixTotalDossier = dossier.getPrixTotal() != null ? dossier.getPrixTotal() : BigDecimal.ZERO;
        if (prixTotalDossier.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Le prix total du dossier doit être supérieur à zéro pour générer un échéancier.");
        }

        // 1. Calcul du total déjà réellement payé
        BigDecimal totalDejaPaye = paiementRepository.sumMontantValideByDossierId(dossier.getId());
        if (totalDejaPaye == null) {
            totalDejaPaye = BigDecimal.ZERO;
        }

        // 2. Le montant restant à financer sur les nouvelles tranches
        BigDecimal soldeRestantDu = prixTotalDossier.subtract(totalDejaPaye).setScale(SCALE, ROUNDING_MODE);

        if (soldeRestantDu.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Impossible de générer un échéancier : le dossier est déjà intégralement soldé.");
        }

        // 3. Récupération de l'échéancier existant
        List<PaymentInstallment> echeancesExistantes = installmentRepository.findByNumeroDossierAndStatusNotOrderByDateEcheanceAsc(
                dossier.getNumeroDossier(), InstallmentStatus.PAYEE);

        // Separer les tranches ayant déjà reçu des imputations (PARTIELLEMENT_PAYEE) de celles totalement vierges (A_VENIR, EN_RETARD sans versement)
        List<PaymentInstallment> aConserver = new ArrayList<>();
        List<PaymentInstallment> aSupprimer = new ArrayList<>();

        for (PaymentInstallment inst : echeancesExistantes) {
            // Si la tranche a reçu un paiement partiel (montantPaye > 0), on la conserve impérativement pour respecter la FK
            if (inst.getMontantPaye() != null && inst.getMontantPaye().compareTo(BigDecimal.ZERO) > 0) {
                aConserver.add(inst);
            } else {
                aSupprimer.add(inst);
            }
        }

        // Suppression uniquement des tranches vierges d'allocations
        if (!aSupprimer.isEmpty()) {
            log.info("Suppression de {} tranches non entamées sans allocations rattachées.", aSupprimer.size());
            installmentRepository.deleteAll(aSupprimer);
        }

        // 4. Calcul du montant par tranche restant
        int nbNouvellesTranches = nombreMois - aConserver.size();
        if (nbNouvellesTranches <= 0) {
            nbNouvellesTranches = 1; // Garde-fou si la durée est trop courte par rapport aux tranches déjà entamées
        }

        BigDecimal montantMensuelBase = soldeRestantDu.divide(BigDecimal.valueOf(nbNouvellesTranches), SCALE, ROUNDING_MODE);
        BigDecimal sommeIntermediaire = montantMensuelBase.multiply(BigDecimal.valueOf(nbNouvellesTranches));
        BigDecimal residu = soldeRestantDu.subtract(sommeIntermediaire);

        List<PaymentInstallment> nouvellesEcheances = new ArrayList<>();

        // La première date d'échéance reprend soit la date spécifiée, soit un mois après aujourd'hui
        LocalDate dueDate = datePremiereEcheance != null ? datePremiereEcheance : LocalDate.now().plusMonths(1);

        // Retrouver le numéro d'échéance de départ
        int startNumero = aConserver.stream()
                .mapToInt(PaymentInstallment::getNumeroEcheance)
                .max()
                .orElse(0) + 1;

        for (int i = 1; i <= nbNouvellesTranches; i++) {
            BigDecimal montantTranche = montantMensuelBase;
            if (i == nbNouvellesTranches && residu.compareTo(BigDecimal.ZERO) != 0) {
                montantTranche = montantTranche.add(residu);
            }

            PaymentInstallment installment = PaymentInstallment.builder()
                    .numeroEcheance(startNumero++)
                    .dateEcheance(dueDate)
                    .montantPrevu(montantTranche)
                    .montantPaye(BigDecimal.ZERO.setScale(SCALE, ROUNDING_MODE))
                    .status(InstallmentStatus.A_VENIR)
                    .dossierId(dossier.getId())
                    .numeroDossier(dossier.getNumeroDossier())
                    .build();

            nouvellesEcheances.add(installment);
            dueDate = dueDate.plusMonths(1);
        }

        List<PaymentInstallment> savedInstallments = installmentRepository.saveAll(nouvellesEcheances);
        log.info("{} nouvelles échéances enregistrées avec succès pour le dossier {}", savedInstallments.size(), dossier.getNumeroDossier());

        return savedInstallments;
    }

    @Override
    @Transactional
    public List<PaymentInstallment> genererEcheancierPersonnalise(DossierSouscription dossier, List<PaymentInstallment> tranchesPersonnalisees) {
        log.info("Validation et enregistrement d'un échéancier personnalisé pour le dossier {}", dossier.getNumeroDossier());

        BigDecimal montantTotalDossier = dossier.getPrixTotal() != null ? dossier.getPrixTotal() : BigDecimal.ZERO;
        BigDecimal sommeTranches = tranchesPersonnalisees.stream()
                .map(PaymentInstallment::getMontantPrevu)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(SCALE, ROUNDING_MODE);

        if (sommeTranches.compareTo(montantTotalDossier) != 0) {
            throw new BusinessException("La somme des tranches personnalisées (" + sommeTranches +
                    ") ne correspond pas exactement au montant total du dossier (" + montantTotalDossier + ")");
        }

        for (PaymentInstallment tr : tranchesPersonnalisees) {
            tr.setDossierId(dossier.getId());
            tr.setMontantPaye(BigDecimal.ZERO.setScale(SCALE, ROUNDING_MODE));
            tr.setStatus(InstallmentStatus.A_VENIR);
        }

        return installmentRepository.saveAll(tranchesPersonnalisees);
    }

    @Override
    @Transactional
    public void appliquerPaiementSurEcheancier(DossierSouscription dossierCible, cd.elshaddai.sysgs.finance.entities.Paiement paiement) {
        log.info("Imputation du paiement transféré (Montant: {}) sur l'échéancier du dossier cible {}",
                paiement.getMontant(), dossierCible.getNumeroDossier());

        BigDecimal montantRestanteAPayer = paiement.getMontant();
        if (montantRestanteAPayer == null || montantRestanteAPayer.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        // Récupérer les échéances non encore soldées du dossier cible triées par date
        List<PaymentInstallment> echeancesOuvertes = installmentRepository
                .findByNumeroDossierAndStatusNotOrderByDateEcheanceAsc(dossierCible.getNumeroDossier(), InstallmentStatus.PAYEE);

        for (PaymentInstallment echeance : echeancesOuvertes) {
            if (montantRestanteAPayer.compareTo(BigDecimal.ZERO) <= 0) {
                break; // Plus rien à imputer
            }

            BigDecimal montantPrevu = echeance.getMontantPrevu() != null ? echeance.getMontantPrevu() : BigDecimal.ZERO;
            BigDecimal montantPayeActuel = echeance.getMontantPaye() != null ? echeance.getMontantPaye() : BigDecimal.ZERO;
            BigDecimal resteSurEcheance = montantPrevu.subtract(montantPayeActuel);

            if (resteSurEcheance.compareTo(BigDecimal.ZERO) <= 0) {
                continue; // Cette échéance est déjà totalement couverte
            }

            // Calcul de la portion à imputer sur cette échéance
            BigDecimal montantAImputer = montantRestanteAPayer.min(resteSurEcheance);

            // Mise à jour de l'échéance
            echeance.setMontantPaye(montantPayeActuel.add(montantAImputer).setScale(SCALE, ROUNDING_MODE));
            montantRestanteAPayer = montantRestanteAPayer.subtract(montantAImputer).setScale(SCALE, ROUNDING_MODE);

            // Mise à jour du statut de l'échéance
            if (echeance.getMontantPaye().compareTo(montantPrevu) >= 0) {
                echeance.setStatus(InstallmentStatus.PAYEE);
            } else {
                echeance.setStatus(InstallmentStatus.PARTIELLEMENT_PAYEE);
            }

            installmentRepository.save(echeance);
        }

        // Si le montant du transfert dépasse le total des échéances ouvertes, le surplus peut optionnellement être géré ou absorbé.
        if (montantRestanteAPayer.compareTo(BigDecimal.ZERO) > 0) {
            log.warn("Le montant transféré dépasse le solde théorique des échéances ouvertes du dossier cible {} de {} $.",
                    dossierCible.getNumeroDossier(), montantRestanteAPayer);
        }

        // Vérification globale : si toutes les tranches sont payées, basculer éventuellement le dossier cible en statut SOLDE
        // (Optionnel selon vos règles métier)
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentInstallment> getEcheancierByNumeroDossier(String numeroDossier) {
        return installmentRepository.findByNumeroDossierAndStatusNotOrderByDateEcheanceAsc(numeroDossier, InstallmentStatus.PAYEE);
    }
}