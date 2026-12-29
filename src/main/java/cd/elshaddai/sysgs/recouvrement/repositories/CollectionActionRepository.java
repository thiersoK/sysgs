package cd.elshaddai.sysgs.recouvrement.repositories;

import cd.elshaddai.sysgs.recouvrement.entities.CollectionAction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CollectionActionRepository extends JpaRepository<CollectionAction, UUID> {

    boolean existsByInstallmentIdAndSeuilJours(UUID installmentId, int seuilJours);

    List<CollectionAction> findByDossierId(UUID dossierId);
}
