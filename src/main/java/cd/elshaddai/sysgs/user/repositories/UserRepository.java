package cd.elshaddai.sysgs.user.repositories; // Package pour le repository des utilisateurs

import cd.elshaddai.sysgs.user.entities.User;
import cd.elshaddai.sysgs.user.enums.UserStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository // Déclare ce composant comme étant un Repository Spring Data JPA
public interface UserRepository extends JpaRepository<User, UUID> { // Dépôt d'accès aux utilisateurs avec pagination et specifications

    Optional<User> findByUsername(String username); // Recherche un utilisateur par son login unique

    Optional<User> findByEmail(String email); // Recherche un utilisateur par son adresse email unique

    Optional<User> findByUsernameOrEmail(String username, String email); // Recherche par nom d'utilisateur ou adresse mail

    Boolean existsByUsername(String username); // Vérifie si un nom d'utilisateur existe déjà en base de donnees

    Boolean existsByEmail(String email); // Vérifie si une adresse email est déjà enregistree dans la base

    Page<User> findByStatut(UserStatus statut, Pageable pageable); // Permet de lister de façon paginée les utilisateurs filtrés par statut
} // Fin UserRepository
