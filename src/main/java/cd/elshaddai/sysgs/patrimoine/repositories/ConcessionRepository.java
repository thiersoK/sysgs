package cd.elshaddai.sysgs.patrimoine.repositories;

import cd.elshaddai.sysgs.patrimoine.entities.Concession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConcessionRepository extends JpaRepository<Concession, UUID> {
    List<Concession> findBySiteId(UUID siteId);
    Optional<Concession> findByCodeAndSiteId(String code, UUID siteId);
    Optional<Concession> findByNameAndSiteId(String name, UUID siteId);
    boolean existsByNameAndSiteId(String name, UUID siteId);
}

