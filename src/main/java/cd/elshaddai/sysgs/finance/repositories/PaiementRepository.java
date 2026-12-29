package cd.elshaddai.sysgs.finance.repositories;

import cd.elshaddai.sysgs.finance.entities.Paiement;
import cd.elshaddai.sysgs.finance.enums.PaiementStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaiementRepository extends JpaRepository<Paiement, UUID> {
    Optional<Paiement> findByReferenceRecu(String referenceRecu);

    List<Paiement> findByDossierIdOrderByDatePaiementDesc(UUID dossierId);

    List<Paiement> findByCompteDestinataireId(UUID compteId);

    //Optional<Paiement> findByTransactionNumber(String referenceTransaction);

    //Optional<Paiement> findByReceiptNumber(String receiptNumber);

   // Page<Paiement> findByContractId(UUID contractId, Pageable pageable);

    //Page<Paiement> findBySubscriberId(UUID subscriberId, Pageable pageable);

    //List<Paiement> findByContractIdAndStatus(UUID contractId, PaiementStatus status);

    @Query("SELECT COALESCE(SUM(p.montant), 0) FROM Paiement p WHERE p.dossier.id = :dossierId AND p.status = 'VALIDE'")
    BigDecimal sumMontantValideByDossierId(@Param("dossierId") UUID dossierId);

    // ➕ Ajout pour la régulation lors de l'annulation d'un dossier
    List<Paiement> findByDossierIdAndStatus(UUID dossierId, PaiementStatus status);


}