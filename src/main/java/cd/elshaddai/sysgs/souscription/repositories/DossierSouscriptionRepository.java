package cd.elshaddai.sysgs.souscription.repositories;

import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.enums.DossierStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DossierSouscriptionRepository extends JpaRepository<DossierSouscription, UUID> {

    Optional<DossierSouscription> findByNumeroDossier(String numeroDossier);

    List<DossierSouscription> findBySouscripteurId(UUID souscripteurId);

    List<DossierSouscription> findByStatus(DossierStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DossierSouscription d WHERE d.id = :id")
    Optional<DossierSouscription> findByIdWithLock(@Param("id") UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DossierSouscription d WHERE d.numeroDossier = :numeroDossier")
    Optional<DossierSouscription> findByNumeroDossierWithLock(@Param("numeroDossier") String numeroDossier);

    boolean existsByParcelleIdAndStatusNot(UUID parcelleId, DossierStatus status);

    boolean existsBySouscripteurId(UUID souscripteurId);

    boolean existsBySouscripteurIdAndStatusNot(UUID souscripteurId, DossierStatus status);
}