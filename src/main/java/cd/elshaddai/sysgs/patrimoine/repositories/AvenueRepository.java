package cd.elshaddai.sysgs.patrimoine.repositories;

import cd.elshaddai.sysgs.patrimoine.entities.Avenue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AvenueRepository extends JpaRepository<Avenue, UUID> {
    List<Avenue> findByBlocId(UUID blocId);
    Optional<Avenue> findByNameAndBlocId(String name, UUID blocId);
    boolean existsByNameAndBlocId(String name, UUID blocId);
}

