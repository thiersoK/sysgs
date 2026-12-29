package cd.elshaddai.sysgs.user.repositories; // Package pour les dépôts Spring Data du domaine utilisateur

import cd.elshaddai.sysgs.user.entities.Permission; // Entité Permission
import org.springframework.data.jpa.repository.JpaRepository; // Interface de dépôt JPA standard
import org.springframework.stereotype.Repository; // Annotation Repository

import java.util.Optional; // Encapsulation optionnelle pour la gestion de l'absence de valeur
import java.util.UUID; // Type d'identifiant unique

@Repository // Déclare l'interface comme composant Repository gere par Spring Data
public interface PermissionRepository extends JpaRepository<Permission, UUID> { // Interface d'accès aux donnees pour la table permissions

    Optional<Permission> findByCode(String code); // Methode de recherche d'une permission à partir de son code unique (ex: READ_PARCELLE)

    boolean existsByCode(String code); // Vérification de l'existence d'une permission à partir de son code
} // Fin PermissionRepository
