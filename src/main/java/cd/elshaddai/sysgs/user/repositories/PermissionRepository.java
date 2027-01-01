package cd.elshaddai.sysgs.user.repositories; // Package pour les dépôts Spring Data du domaine utilisateur

import cd.elshaddai.sysgs.user.entities.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository // Déclare l'interface comme composant Repository gere par Spring Data
public interface PermissionRepository extends JpaRepository<Permission, UUID> { // Interface d'accès aux donnees pour la table permissions

    Optional<Permission> findByCode(String code); // Methode de recherche d'une permission à partir de son code unique (ex: READ_PARCELLE)

    boolean existsByCode(String code); // Vérification de l'existence d'une permission à partir de son code
} // Fin PermissionRepository
