package cd.elshaddai.sysgs.patrimoine.repositories;

import cd.elshaddai.sysgs.patrimoine.entities.Site;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SiteRepository extends JpaRepository<Site, UUID> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByCodeIgnoreCase(String code);
    Optional<Site> findByCodeIgnoreCase(String code);
}