package cd.elshaddai.sysgs.finance.service.impl;

import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
import cd.elshaddai.sysgs.finance.enums.InstallmentStatus;
import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
import cd.elshaddai.sysgs.finance.repositories.PaymentInstallmentRepository;
import cd.elshaddai.sysgs.finance.service.FinancialCalculationService;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FinancialCalculationServiceImpl implements FinancialCalculationService {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    private final PaiementRepository paiementRepository;
    private final PaymentInstallmentRepository installmentRepository;
    private final DossierSouscriptionRepository dossierRepository;

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculerTotalVerse(UUID dossierId) {
        BigDecimal total = paiementRepository.sumMontantValideByDossierId(dossierId);
        return total != null ? total.setScale(SCALE, ROUNDING_MODE) : BigDecimal.ZERO.setScale(SCALE, ROUNDING_MODE);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculerSoldeRestantDu(UUID dossierId) {
        DossierSouscription dossier = dossierRepository.findById(dossierId)
                .orElseThrow(() -> new ResourceNotFoundException("DossierSouscription id"));
        BigDecimal prixTotal = dossier.getPrixTotal() != null ? dossier.getPrixTotal() : BigDecimal.ZERO;
        BigDecimal totalVerse = calculerTotalVerse(dossierId);

        BigDecimal solde = prixTotal.subtract(totalVerse);
        return solde.compareTo(BigDecimal.ZERO) > 0 ? solde.setScale(SCALE, ROUNDING_MODE) : BigDecimal.ZERO.setScale(SCALE, ROUNDING_MODE);
    }

    @Override
    @Transactional(readOnly = true)
    //public BigDecimal calculerMontantEchu(UUID dossierId) {
    public BigDecimal calculerMontantEchu(String numeroDossier) {
        LocalDate today = LocalDate.now();
        //List<PaymentInstallment> installments = installmentRepository.findByDossierIdAndStatusNotOrderByDateEcheanceAsc(dossierId, InstallmentStatus.PAYEE);
        List<PaymentInstallment> installments = installmentRepository.findByNumeroDossierAndStatusNotOrderByDateEcheanceAsc(numeroDossier, InstallmentStatus.PAYEE);

        BigDecimal montantEchu = BigDecimal.ZERO;
        for (PaymentInstallment pi : installments) {
            if (!pi.getDateEcheance().isAfter(today)) {
                BigDecimal reste = pi.getMontantPrevu().subtract(pi.getMontantPaye());
                montantEchu = montantEchu.add(reste);
            }
        }
        return montantEchu.setScale(SCALE, ROUNDING_MODE);
    }

    @Override
    @Transactional(readOnly = true)
    //public BigDecimal calculerMontantEnRetard(UUID dossierId) {
    public BigDecimal calculerMontantEnRetard(String numeroDossier) {
        LocalDate today = LocalDate.now();
        List<PaymentInstallment> installments = installmentRepository.findByNumeroDossierAndStatusNotOrderByDateEcheanceAsc(numeroDossier, InstallmentStatus.PAYEE);

        BigDecimal montantRetard = BigDecimal.ZERO;
        for (PaymentInstallment pi : installments) {
            if (pi.getDateEcheance().isBefore(today)) {
                BigDecimal reste = pi.getMontantPrevu().subtract(pi.getMontantPaye());
                montantRetard = montantRetard.add(reste);
            }
        }
        return montantRetard.setScale(SCALE, ROUNDING_MODE);
    }

    @Override
    @Transactional(readOnly = true)
    //public BigDecimal calculerMontantNonEchu(UUID dossierId) {
    public BigDecimal calculerMontantNonEchu(String numeroDossier) {
        LocalDate today = LocalDate.now();
        List<PaymentInstallment> installments = installmentRepository.findByNumeroDossierAndStatusNotOrderByDateEcheanceAsc(numeroDossier, InstallmentStatus.PAYEE);

        BigDecimal montantNonEchu = BigDecimal.ZERO;
        for (PaymentInstallment pi : installments) {
            if (pi.getDateEcheance().isAfter(today)) {
                BigDecimal reste = pi.getMontantPrevu().subtract(pi.getMontantPaye());
                montantNonEchu = montantNonEchu.add(reste);
            }
        }
        return montantNonEchu.setScale(SCALE, ROUNDING_MODE);
    }

    @Override
    @Transactional(readOnly = true)
    //public BigDecimal calculerTropPercu(UUID dossierId) {
    public BigDecimal calculerTropPercu(String numeroDossier) {
//        DossierSouscription dossier = dossierRepository.findById(dossierId)
//                .orElseThrow(() -> new ResourceNotFoundException("DossierSouscription", "id", dossierId));
//        BigDecimal prixTotal = dossier.getPrixTotal() != null ? dossier.getPrixTotal() : BigDecimal.ZERO;
//        BigDecimal totalVerse = calculerTotalVerse(dossierId);
        DossierSouscription dossier = dossierRepository.findByNumeroDossier(numeroDossier)
                .orElseThrow(() -> new ResourceNotFoundException("DossierSouscription numero"));
        BigDecimal prixTotal = dossier.getPrixTotal() != null ? dossier.getPrixTotal() : BigDecimal.ZERO;
        BigDecimal totalVerse = calculerTotalVerse(dossier.getId());

        BigDecimal diff = totalVerse.subtract(prixTotal);
        return diff.compareTo(BigDecimal.ZERO) > 0 ? diff.setScale(SCALE, ROUNDING_MODE) : BigDecimal.ZERO.setScale(SCALE, ROUNDING_MODE);
    }
}