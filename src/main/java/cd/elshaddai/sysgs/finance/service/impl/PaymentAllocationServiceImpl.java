//package cd.elshaddai.sysgs.finance.service.impl;
//
//import cd.elshaddai.sysgs.finance.entities.Paiement;
//import cd.elshaddai.sysgs.finance.entities.PaymentAllocation;
//import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
//import cd.elshaddai.sysgs.finance.enums.InstallmentStatus;
//import cd.elshaddai.sysgs.finance.repositories.PaymentAllocationRepository;
//import cd.elshaddai.sysgs.finance.repositories.PaymentInstallmentRepository;
//import cd.elshaddai.sysgs.finance.service.PaymentAllocationService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class PaymentAllocationServiceImpl implements PaymentAllocationService {
//
//    private final PaymentInstallmentRepository installmentRepository;
//    private final PaymentAllocationRepository allocationRepository;
//
//    @Override
//    @Transactional
//    public void allouerPaiement(Paiement paiement) {
//        log.info("Imputation du paiement {} de montant {}", paiement.getReferenceRecu(), paiement.getMontant());
//
//        List<PaymentInstallment> echeancesNonSoldees = installmentRepository
//                .findByDossierIdAndStatusNotOrderByDateEcheanceAsc(
//                        paiement.getDossier().getId(),
//                        InstallmentStatus.PAYEE
//                );
//
//        BigDecimal montantDisponible = paiement.getMontant();
//
//        for (PaymentInstallment echeance : echeancesNonSoldees) {
//            if (montantDisponible.compareTo(BigDecimal.ZERO) <= 0) {
//                break;
//            }
//
//            BigDecimal resteAPayerEcheance = echeance.getMontantPrevu().subtract(echeance.getMontantPaye());
//
//            BigDecimal montantAAllouer = montantDisponible.min(resteAPayerEcheance);
//
//            PaymentAllocation allocation = PaymentAllocation.builder()
//                    .paiement(paiement)
//                    .installment(echeance)
//                    .montantAlloue(montantAAllouer)
//                    .dateAllocation(LocalDateTime.now())
//                    .build();
//
//            allocationRepository.save(allocation);
//
//            echeance.setMontantPaye(echeance.getMontantPaye().add(montantAAllouer));
//            if (echeance.getMontantPaye().compareTo(echeance.getMontantPrevu()) >= 0) {
//                echeance.setStatus(InstallmentStatus.PAYEE);
//            } else {
//                echeance.setStatus(InstallmentStatus.PARTIELLEMENT_PAYEE);
//            }
//            installmentRepository.save(echeance);
//
//            montantDisponible = montantDisponible.subtract(montantAAllouer);
//        }
//    }
//
//    @Override
//    @Transactional
//    public void annulerAllocation(Paiement paiement) {
//        log.info("Annulation des allocations pour le paiement {}", paiement.getReferenceRecu());
//
//        List<PaymentAllocation> allocations = allocationRepository.findByPaiementId(paiement.getId());
//
//        for (PaymentAllocation allocation : allocations) {
//            PaymentInstallment echeance = allocation.getInstallment();
//            echeance.setMontantPaye(echeance.getMontantPaye().subtract(allocation.getMontantAlloue()));
//
//            if (echeance.getMontantPaye().compareTo(BigDecimal.ZERO) == 0) {
//                echeance.setStatus(InstallmentStatus.A_VENIR);
//            } else {
//                echeance.setStatus(InstallmentStatus.PARTIELLEMENT_PAYEE);
//            }
//            installmentRepository.save(echeance);
//        }
//
//        allocationRepository.deleteByPaiementId(paiement.getId());
//    }
//}

/*
*Ce service applique rigoureusement la règle du cahier des charges :
* en cas de paiement partiel ou irrégulier ("en dent de scie"),
* liquider en priorité la tranche en retard la plus ancienne avant
* d'imputer le reliquat sur les tranches futures.
 */
//package cd.elshaddai.sysgs.finance.service.impl;
//
//import cd.elshaddai.sysgs.finance.entities.Paiement;
//import cd.elshaddai.sysgs.finance.entities.PaymentAllocation;
//import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
//import cd.elshaddai.sysgs.finance.enums.InstallmentStatus;
//import cd.elshaddai.sysgs.finance.repositories.PaymentAllocationRepository;
//import cd.elshaddai.sysgs.finance.repositories.PaymentInstallmentRepository;
//import cd.elshaddai.sysgs.finance.service.PaymentAllocationService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class PaymentAllocationServiceImpl implements PaymentAllocationService {
//
//    private final PaymentInstallmentRepository installmentRepository;
//    private final PaymentAllocationRepository allocationRepository;
//
//    @Override
//    @Transactional
//    public void allouerPaiement(Paiement paiement) {
//        log.info("Imputation du paiement {} de montant {}", paiement.getReferenceRecu(), paiement.getMontant());
//
//        // Récupération des échéances non soldées triées par date croissante (la plus ancienne en premier)
//        List<PaymentInstallment> echeancesNonSoldees = installmentRepository
//                .findByDossierIdAndStatusNotOrderByDateEcheanceAsc(
//                        paiement.getDossier().getId(),
//                        InstallmentStatus.PAYEE
//                );
//
//        BigDecimal montantDisponible = paiement.getMontant();
//
//        for (PaymentInstallment echeance : echeancesNonSoldees) {
//            if (montantDisponible.compareTo(BigDecimal.ZERO) <= 0) {
//                break;
//            }
//
//            BigDecimal resteAPayerEcheance = echeance.getMontantPrevu().subtract(echeance.getMontantPaye());
//            BigDecimal montantAAllouer = montantDisponible.min(resteAPayerEcheance);
//
//            // Création de la trace d'allocation
//            PaymentAllocation allocation = PaymentAllocation.builder()
//                    .paiement(paiement)
//                    .installment(echeance)
//                    .montantAlloue(montantAAllouer)
//                    .dateAllocation(LocalDateTime.now())
//                    .build();
//
//            allocationRepository.save(allocation);
//
//            // Mise à jour de l'échéance
//            echeance.setMontantPaye(echeance.getMontantPaye().add(montantAAllouer));
//            if (echeance.getMontantPaye().compareTo(echeance.getMontantPrevu()) >= 0) {
//                echeance.setStatus(InstallmentStatus.PAYEE);
//            } else {
//                echeance.setStatus(InstallmentStatus.PARTIELLEMENT_PAYEE);
//            }
//            installmentRepository.save(echeance);
//
//            // Réduction du montant disponible pour les échéances suivantes
//            montantDisponible = montantDisponible.subtract(montantAAllouer);
//        }
//    }
//
//    @Override
//    @Transactional
//    public void annulerAllocation(Paiement paiement) {
//        log.info("Annulation des allocations pour le paiement {}", paiement.getReferenceRecu());
//
//        List<PaymentAllocation> allocations = allocationRepository.findByPaiementId(paiement.getId());
//
//        for (PaymentAllocation allocation : allocations) {
//            PaymentInstallment echeance = allocation.getInstallment();
//            echeance.setMontantPaye(echeance.getMontantPaye().subtract(allocation.getMontantAlloue()));
//
//            if (echeance.getMontantPaye().compareTo(BigDecimal.ZERO) == 0) {
//                echeance.setStatus(InstallmentStatus.A_VENIR);
//            } else {
//                echeance.setStatus(InstallmentStatus.PARTIELLEMENT_PAYEE);
//            }
//            installmentRepository.save(echeance);
//        }
//
//        allocationRepository.deleteByPaiementId(paiement.getId());
//    }
//}

/**
 * Découplage strict : Le service de paiement (PaiementServiceImpl) se contente de persister
 * le paiement et de publier l'événement (eventPublisher.publishEvent(...)).
 * Il n'a pas besoin de connaître les détails de l'algorithme d'imputation.
 */
/**
 * Automatisation transactionnelle : Dès qu'un paiement est validé, Spring intercepte
 * l'événement PaiementEnregistreEvent et exécute allouerPaiement(...),
 * ce qui insère les lignes requises dans la table fin_payment_allocation.
 */
/**
 * Gestion des annulations : En cas d'annulation via annulerPaiement(...),
 * l'événement PaiementAnnuleEvent nettoie automatiquement les allocations liées et
 * remet à jour les échéances.
 */

package cd.elshaddai.sysgs.finance.service.impl;

import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.finance.entities.Paiement;
import cd.elshaddai.sysgs.finance.entities.PaymentAllocation;
import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
import cd.elshaddai.sysgs.finance.enums.InstallmentStatus;
import cd.elshaddai.sysgs.finance.events.PaiementAnnuleEvent;
import cd.elshaddai.sysgs.finance.events.PaiementEnregistreEvent;
import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
import cd.elshaddai.sysgs.finance.repositories.PaymentAllocationRepository;
import cd.elshaddai.sysgs.finance.repositories.PaymentInstallmentRepository;
import cd.elshaddai.sysgs.finance.service.PaymentAllocationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentAllocationServiceImpl implements PaymentAllocationService {

    private final PaymentInstallmentRepository installmentRepository;
    private final PaymentAllocationRepository allocationRepository;
    private final PaiementRepository paiementRepository; // Ajouté pour recharger proprement le paiement si besoin

    @Override
    @Transactional
    public void allouerPaiement(Paiement paiement) {
        log.info("Imputation du paiement {} de montant {}", paiement.getReferenceRecu(), paiement.getMontant());

        // Récupération des échéances non soldées triées par date croissante (la plus ancienne en premier)
//        List<PaymentInstallment> echeancesNonSoldees = installmentRepository
//                .findByDossierIdAndStatusNotOrderByDateEcheanceAsc(
//                        paiement.getDossier().getId(),
//                        InstallmentStatus.PAYEE
//                );
        List<PaymentInstallment> echeancesNonSoldees = installmentRepository
                .findByNumeroDossierAndStatusNotOrderByDateEcheanceAsc(
                        paiement.getDossier().getNumeroDossier(),
                        InstallmentStatus.PAYEE
                );

        BigDecimal montantDisponible = paiement.getMontant();

        for (PaymentInstallment echeance : echeancesNonSoldees) {
            if (montantDisponible.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal resteAPayerEcheance = echeance.getMontantPrevu().subtract(echeance.getMontantPaye());
            BigDecimal montantAAllouer = montantDisponible.min(resteAPayerEcheance);

            // Création de la trace d'allocation dans la table fin_payment_allocation
            PaymentAllocation allocation = PaymentAllocation.builder()
                    .paiement(paiement)
                    .installment(echeance)
                    .montantAlloue(montantAAllouer)
                    .dateAllocation(LocalDateTime.now())
                    .build();

            allocationRepository.save(allocation);

            // Mise à jour de l'échéance
            echeance.setMontantPaye(echeance.getMontantPaye().add(montantAAllouer));
            if (echeance.getMontantPaye().compareTo(echeance.getMontantPrevu()) >= 0) {
                echeance.setStatus(InstallmentStatus.PAYEE);
            } else {
                echeance.setStatus(InstallmentStatus.PARTIELLEMENT_PAYEE);
            }
            installmentRepository.save(echeance);

            // Réduction du montant disponible pour les échéances suivantes (Mécanisme en dent de scie)
            montantDisponible = montantDisponible.subtract(montantAAllouer);
        }
    }

    @Override
    @Transactional
    public void annulerAllocation(Paiement paiement) {
        log.info("Annulation des allocations pour le paiement {}", paiement.getReferenceRecu());

        List<PaymentAllocation> allocations = allocationRepository.findByPaiementId(paiement.getId());

        for (PaymentAllocation allocation : allocations) {
            PaymentInstallment echeance = allocation.getInstallment();
            echeance.setMontantPaye(echeance.getMontantPaye().subtract(allocation.getMontantAlloue()));

            if (echeance.getMontantPaye().compareTo(BigDecimal.ZERO) == 0) {
                echeance.setStatus(InstallmentStatus.A_VENIR);
            } else {
                echeance.setStatus(InstallmentStatus.PARTIELLEMENT_PAYEE);
            }
            installmentRepository.save(echeance);
        }

        allocationRepository.deleteByPaiementId(paiement.getId());
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePaiementEnregistre(PaiementEnregistreEvent event) {
        log.info("Événement reçu : Paiement enregistré ID={}", event.getPaiement().getId());

        // Rechargement sécurisé du paiement pour éviter tout problème de proxy détaché
        Paiement paiement = paiementRepository.findById(event.getPaiement().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Paiement id"));

        allouerPaiement(paiement);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePaiementAnnule(PaiementAnnuleEvent event) {
        log.info("Événement reçu : Paiement annulé ID={}", event.getPaiement().getId());

        Paiement paiement = paiementRepository.findById(event.getPaiement().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Paiement id"));

        annulerAllocation(paiement);
    }
}
