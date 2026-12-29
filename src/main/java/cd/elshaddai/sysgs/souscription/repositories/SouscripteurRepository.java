package cd.elshaddai.sysgs.souscription.repositories;

import cd.elshaddai.sysgs.souscription.entities.Souscripteur;
import cd.elshaddai.sysgs.souscription.enums.TypePieceIdentite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SouscripteurRepository extends JpaRepository<Souscripteur, UUID> {
    Optional<Souscripteur> findByMatriculeClient(String matriculeClient);
    Optional<Souscripteur> findByTelephone(String telephone);
    boolean existsByTelephone(String telephone);
    boolean existsByTelephoneAndIdNot(String telephone, UUID id);
    boolean existsByNumeroPieceIdentiteAndTypePieceIdentite(String numeroPieceIdentite, TypePieceIdentite typePieceIdentite);
    Page<Souscripteur> findAllByArchivedFalse(Pageable pageable);
}