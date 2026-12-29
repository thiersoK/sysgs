package cd.elshaddai.sysgs.patrimoine.repositories;

import cd.elshaddai.sysgs.patrimoine.entities.Bloc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BlocRepository extends JpaRepository<Bloc, UUID> {
    List<Bloc> findByConcessionId(UUID concessionId);
    Optional<Bloc> findByNameAndConcessionId(String name, UUID concessionId);
    boolean existsByNameAndConcessionId(String name, UUID concessionId);
}
