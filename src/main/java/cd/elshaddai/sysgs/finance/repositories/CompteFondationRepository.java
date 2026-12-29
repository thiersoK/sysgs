package cd.elshaddai.sysgs.finance.repositories;

import cd.elshaddai.sysgs.finance.entities.CompteFondation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CompteFondationRepository extends JpaRepository<CompteFondation, UUID> {
    Optional<CompteFondation> findByNumeroCompte(String numeroCompte);
    List<CompteFondation> findByIsActiveTrue();
}


