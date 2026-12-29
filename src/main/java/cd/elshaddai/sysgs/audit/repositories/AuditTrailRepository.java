package cd.elshaddai.sysgs.audit.repositories;

import cd.elshaddai.sysgs.audit.entities.AuditTrail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AuditTrailRepository extends JpaRepository<AuditTrail, UUID> {

    /**
     * Recherche les traces d'audit par nom d'utilisateur avec pagination (insensible à la casse).
     */
    Page<AuditTrail> findByUsernameContainingIgnoreCase(String username, Pageable pageable);

    /**
     * Recherche les traces d'audit par nom d'entité métier avec pagination.
     */
    Page<AuditTrail> findByEntite(String entite, Pageable pageable);

    /**
     * Recherche combinée par nom d'utilisateur (insensible à la casse) et par entité avec pagination.
     */
    Page<AuditTrail> findByUsernameContainingIgnoreCaseAndEntite(String username, String entite, Pageable pageable);
}
