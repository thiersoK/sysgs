package cd.elshaddai.sysgs.user.repositories; // Package pour les dépôts du domaine utilisateur

import cd.elshaddai.sysgs.user.entities.Role; // Entité Role
import org.springframework.data.jpa.repository.JpaRepository; // Dépôt JPA de Spring Data
import org.springframework.stereotype.Repository; // Annotation Repository

import java.util.Optional; // Encapsulation Optional
import java.util.UUID; // Type UUID

@Repository // Indique a Spring qu'il s'agit d'un composant d'accès aux données
public interface RoleRepository extends JpaRepository<Role, UUID> { // Dépôt pour la gestion des rôles utilisateur

    Optional<Role> findByCode(String code); // Recherche d'un rôle par son code métier (ex: ADMINISTRATEUR)

    boolean existsByCode(String code); // Vérifie si un rôle possède déjà ce code en base
} // Fin RoleRepository
