package cd.elshaddai.sysgs.patrimoine.repositories;

import cd.elshaddai.sysgs.patrimoine.entities.Parcelle;
import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ParcelleRepository extends JpaRepository<Parcelle, UUID>, JpaSpecificationExecutor<Parcelle> {

    Optional<Parcelle> findByMatricule(String matricule);

    // 🎯 AJOUTÉ : Permet de retrouver une parcelle directement via son numéro interne
    Optional<Parcelle> findByNumeroInterne(String numeroInterne);

    boolean existsByReferenceCadastrale(String referenceCadastrale);

    boolean existsByNumeroInterne(String numeroInterne);

    boolean existsByNumeroAndAvenueId(String numero, UUID avenueId);

    // 🎯 AJOUTÉ : Vérifie si une parcelle liée à un site possède un statut différent de DISPONIBLE (ex: VENDUE, RESERVEE, etc.)
    boolean existsByAvenue_Bloc_Concession_SiteIdAndStatusNot(UUID siteId, ParcelleStatus status);

    // Verrouillage pessimiste pour garantir la réservation atomique anti-concurrence
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Parcelle p WHERE p.id = :id")
    Optional<Parcelle> findByIdForUpdate(@Param("id") UUID id);

    long countByStatus(ParcelleStatus status);

    // 🎯 AJOUTÉ : Vérifie si une parcelle liée au site possède un statut exclu de la liste autorisée (ex: RESERVEE, SOUS_COMPROMIS, VENDUE, LITIGIEUSE)
    boolean existsByAvenue_Bloc_Concession_SiteIdAndStatusNotIn(UUID siteId, List<ParcelleStatus> statuses);
}