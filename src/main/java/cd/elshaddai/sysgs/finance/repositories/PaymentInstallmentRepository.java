package cd.elshaddai.sysgs.finance.repositories;

import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
import cd.elshaddai.sysgs.finance.enums.InstallmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface PaymentInstallmentRepository extends JpaRepository<PaymentInstallment, UUID> {

    // 1. Méthode avec exclusion de statut (utilisée pour les calculs d'impayés / échus)
    @Query("SELECT pi FROM PaymentInstallment pi WHERE pi.numeroDossier = :numeroDossier AND pi.status != :status ORDER BY pi.dateEcheance ASC")
    List<PaymentInstallment> findByNumeroDossierAndStatusNotOrderByDateEcheanceAsc(
            @Param("numeroDossier") String numeroDossier,
            @Param("status") InstallmentStatus status
    );

    // 2. Méthode exhaustive pour le relevé de compte PDF (tous les statuts inclus)
    @Query("SELECT pi FROM PaymentInstallment pi WHERE pi.numeroDossier = :numeroDossier ORDER BY pi.dateEcheance ASC, pi.numeroEcheance ASC")
    List<PaymentInstallment> findByNumeroDossierOrderByDateEcheanceAsc(@Param("numeroDossier") String numeroDossier);

    // Requête JPQL pointant sur dossierId, dateEcheance et numeroEcheance
    @Query("SELECT pi FROM PaymentInstallment pi WHERE pi.dossierId = :dossierId AND pi.status != cd.elshaddai.sysgs.finance.enums.InstallmentStatus.PAYEE ORDER BY pi.dateEcheance ASC, pi.numeroEcheance ASC")
    List<PaymentInstallment> findUnpaidInstallmentsOrdered(@Param("dossierId") UUID dossierId);

    // Requête pour la balance âgée et le recouvrement
    @Query("SELECT pi FROM PaymentInstallment pi WHERE pi.status != cd.elshaddai.sysgs.finance.enums.InstallmentStatus.PAYEE AND pi.montantPaye < pi.montantPrevu")
    List<PaymentInstallment> findAllUnpaidInstallments();

    // 🎯 AJOUTÉ : Méthode dérivée Spring Data pour récupérer les tranches échues non soldées
    List<PaymentInstallment> findByDateEcheanceBeforeAndStatusNot(LocalDate dateEcheance, InstallmentStatus status);

}