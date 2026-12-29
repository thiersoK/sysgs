package cd.elshaddai.sysgs.souscription.repositories;

import cd.elshaddai.sysgs.souscription.entities.Avenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AvenantRepository extends JpaRepository<Avenant, UUID> {
    List<Avenant> findByDossierId(UUID dossierId);
}
