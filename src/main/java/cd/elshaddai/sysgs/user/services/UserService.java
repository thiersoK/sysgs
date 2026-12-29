package cd.elshaddai.sysgs.user.services; // Package de définition des services utilisateurs

import cd.elshaddai.sysgs.user.dtos.requests.ChangePasswordRequest;
import cd.elshaddai.sysgs.user.enums.UserStatus; // Statut de l'utilisateur
import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse; // DTO de réponse des rôles
import cd.elshaddai.sysgs.user.dtos.requests.UserCreateRequest; // DTO de demande de création d'utilisateur
import cd.elshaddai.sysgs.user.dtos.responses.UserResponse; // DTO de réponse utilisateur
import cd.elshaddai.sysgs.user.dtos.requests.UserUpdateRequest; // DTO de demande de mise à jour d'utilisateur
import org.springframework.data.domain.Page; // Objet de pagination Spring Data
import org.springframework.data.domain.Pageable; // Paramètres de pagination

import java.util.List; // Collection List
import java.util.UUID; // Type d'identifiant unique

public interface UserService { // Interface de contrat du service de gestion des utilisateurs

    UserResponse createUser(UserCreateRequest createRequest); // Méthode de création d'un utilisateur avec encodage du mot de passe et rôles

    UserResponse updateUser(UUID id, UserUpdateRequest updateRequest); // Méthode de mise à jour des données d'un utilisateur existant

    UserResponse getUserById(UUID id); // Méthode de recherche d'un utilisateur par son UUID

    UserResponse getUserByUsername(String username); // Méthode de recherche d'un utilisateur par son nom d'utilisateur

    Page<UserResponse> getAllUsers(Pageable pageable); // Méthode d'obtention de la liste paginée de tous les utilisateurs

    Page<UserResponse> getUsersByStatut(UserStatus statut, Pageable pageable); // Méthode de filtrage paginé des utilisateurs par statut

    void changeUserStatus(UUID id, UserStatus newStatus); // Méthode pour changer le statut d'un utilisateur (ex: le bloquer ou le réactiver)

    void deleteUser(UUID id); // Méthode de suppression ou désactivation logique d'un compte utilisateur

    List<RoleResponse> getAllRoles(); // Méthode de récupération de l'ensemble des rôles configurés dans le système

    /**
     * Permet à un utilisateur connecté de modifier son propre mot de passe.
     */
    void changePassword(UUID userId, ChangePasswordRequest request);

    /**
     * Permet à un administrateur de réinitialiser le mot de passe d'un utilisateur.
     */
    void resetPasswordByAdmin(UUID userId, String newPassword);

} // Fin de l'interface UserService
