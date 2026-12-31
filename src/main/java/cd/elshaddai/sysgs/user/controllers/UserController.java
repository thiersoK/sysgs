// package cd.elshaddai.sysgs.user.controllers; // Package du contrôleur REST des utilisateurs

// import cd.elshaddai.sysgs.exceptions.responses.ApiResponse; // Structure universelle de réponse de l'API
// import cd.elshaddai.sysgs.security.CustomUserDetails;
// import cd.elshaddai.sysgs.user.dtos.requests.AdminResetPasswordRequest;
// import cd.elshaddai.sysgs.user.dtos.requests.ChangePasswordRequest;
// import cd.elshaddai.sysgs.user.enums.UserStatus; // Enum de statut utilisateur
// import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse; // DTO RoleResponse
// import cd.elshaddai.sysgs.user.dtos.requests.UserCreateRequest; // DTO de création
// import cd.elshaddai.sysgs.user.dtos.responses.UserResponse; // DTO de réponse utilisateur
// import cd.elshaddai.sysgs.user.dtos.requests.UserUpdateRequest; // DTO de mise à jour
// import cd.elshaddai.sysgs.user.services.UserService; // Interface du service utilisateur
// import io.swagger.v3.oas.annotations.Operation; // Annotation Swagger de description de méthode
// import io.swagger.v3.oas.annotations.tags.Tag; // Annotation Swagger de regroupement des endpoints
// import jakarta.validation.Valid; // Annotation pour activer la validation des champs DTO
// import lombok.RequiredArgsConstructor; // Constructeur avec dépendances finales
// import org.springframework.data.domain.Page; // Objet Page de Spring Data
// import org.springframework.data.domain.PageRequest; // Classe de construction d'une requête de page
// import org.springframework.data.domain.Pageable; // Interface de paramètres de pagination
// import org.springframework.data.domain.Sort; // Classe de gestion des tri de colonnes
// import org.springframework.http.HttpStatus; // Enumérations des codes statut HTTP
// import org.springframework.http.ResponseEntity; // Objet d'enveloppe de réponse HTTP Spring
// import org.springframework.security.access.prepost.PreAuthorize; // Annotation de contrôle des permissions fines RBAC
// import org.springframework.security.core.annotation.AuthenticationPrincipal;
// import org.springframework.web.bind.annotation.*; // Ensemble des annotations REST Spring Web

// import java.util.List; // Collection de liste
// import java.util.UUID; // Type UUID

// @RestController // Indique qu'il s'agit d'un composant contrôleur REST fournissant des données au format JSON
// @RequestMapping("/api/v1/users") // Définition du préfixe des URLs REST pour ce module
// @RequiredArgsConstructor // Génération automatique du constructeur pour l'injection du service
// @Tag(name = "Utilisateurs", description = "Endpoints de gestion des utilisateurs, des rôles et des permissions") // Annotation Swagger UI
// public class UserController { // Contrôleur exposant les opérations de création, recherche, mise à jour et suppression des utilisateurs

//     private final UserService userService; // Service métier de gestion des utilisateurs

//     @PostMapping // Endpoint HTTP POST sur /api/v1/users pour créer un utilisateur
//     @PreAuthorize("hasAuthority('CREATE_USER') or hasRole('ADMINISTRATEUR')") // Seuls les utilisateurs autorisés peuvent créer des comptes
//     @Operation(summary = "Créer un nouvel utilisateur", description = "Permet de créer un nouvel utilisateur du système avec attribution de ses rôles") // OpenAPI
//     public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody UserCreateRequest createRequest) { // Méthode de création
//         UserResponse createdUser = userService.createUser(createRequest); // Appelle la méthode de création du service métier
//         return ResponseEntity.status(HttpStatus.CREATED) // Retourne un code HTTP 201 Created
//                 .body(ApiResponse.success(createdUser, "Utilisateur créé avec succès")); // Corps de réponse enveloppé
//     } // Fin createUser

//     @GetMapping // Endpoint HTTP GET sur /api/v1/users pour la liste paginée de tous les utilisateurs
//     @PreAuthorize("hasAuthority('READ_USER') or hasRole('ADMINISTRATEUR')") // Contrôle d'accès RBAC
//     @Operation(summary = "Lister les utilisateurs", description = "Retourne la liste paginée des utilisateurs du système avec options de tri et filtrage") // OpenAPI
//     public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers( // Méthode d'obtention de la liste des utilisateurs
//                                                                         @RequestParam(defaultValue = "0") int page, // Numéro de la page demandée (par défaut 0)
//                                                                         @RequestParam(defaultValue = "20") int size, // Nombre d'éléments par page (par défaut 20)
//                                                                         @RequestParam(defaultValue = "dateCreation") String sortBy, // Champ d'application du tri
//                                                                         @RequestParam(defaultValue = "desc") String sortDir, // Direction du tri (asc ou desc)
//                                                                         @RequestParam(required = false) UserStatus statut // Filtre optionnel sur le statut
//     ) { // Début du corps de la méthode
//         Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending(); // Construction du tri Spring Data
//         Pageable pageable = PageRequest.of(page, size, sort); // Instanciation de l'objet Pageable

//         Page<UserResponse> users; // Variable pour la page d'utilisateurs
//         if (statut != null) { // Si un filtre de statut est présent dans la requête
//             users = userService.getUsersByStatut(statut, pageable); // Recherche filtrée par statut
//         } else { // Si aucun statut n'est précisé
//             users = userService.getAllUsers(pageable); // Recherche globale
//         } // Fin de condition de filtre

//         return ResponseEntity.ok(ApiResponse.success(users, "Liste des utilisateurs récupérée avec succès")); // Retourne la liste paginée
//     } // Fin getAllUsers

//     @GetMapping("/{id}") // Endpoint HTTP GET sur /api/v1/users/{id} pour lire un utilisateur par son identifiant
//     @PreAuthorize("hasAuthority('READ_USER') or hasRole('ADMINISTRATEUR')") // Contrôle d'accès RBAC
//     @Operation(summary = "Obtenir un utilisateur par ID", description = "Retourne le détail complet d'un utilisateur à partir de son identifiant UUID") // OpenAPI
//     public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable UUID id) { // Extrait l'UUID de l'URL
//         UserResponse user = userService.getUserById(id); // Récupère l'utilisateur
//         return ResponseEntity.ok(ApiResponse.success(user, "Utilisateur trouvé avec succès")); // Retourne la réponse 200 OK
//     } // Fin getUserById

//     @PutMapping("/{id}") // Endpoint HTTP PUT sur /api/v1/users/{id} pour modifier un utilisateur
//     @PreAuthorize("hasAuthority('UPDATE_USER') or hasRole('ADMINISTRATEUR')") // Contrôle d'accès RBAC
//     @Operation(summary = "Mettre à jour un utilisateur", description = "Permet de modifier les informations personnelles, le statut ou les rôles d'un utilisateur") // OpenAPI
//     public ResponseEntity<ApiResponse<UserResponse>> updateUser( // Méthode de mise à jour
//                                                                  @PathVariable UUID id, // UUID de l'utilisateur extrait de l'URL
//                                                                  @Valid @RequestBody UserUpdateRequest updateRequest // DTO validé contenant les modifications à apporter
//     ) { // Début de la méthode de mise à jour
//         UserResponse updatedUser = userService.updateUser(id, updateRequest); // Exécution de la mise à jour par le service
//         return ResponseEntity.ok(ApiResponse.success(updatedUser, "Utilisateur mis à jour avec succès")); // Retour de la réponse
//     } // Fin updateUser

//     @PatchMapping("/{id}/status") // Endpoint HTTP PATCH sur /api/v1/users/{id}/status pour changer le statut
//     @PreAuthorize("hasAuthority('UPDATE_USER') or hasRole('ADMINISTRATEUR')") // Contrôle d'accès RBAC
//     @Operation(summary = "Modifier le statut d'un utilisateur", description = "Permet d'activer, bloquer ou suspendre un compte utilisateur") // OpenAPI
//     public ResponseEntity<ApiResponse<Void>> changeStatus( // Méthode de changement de statut
//                                                            @PathVariable UUID id, // UUID de l'utilisateur
//                                                            @RequestParam UserStatus status // Nouveau statut à appliquer
//     ) { // Début de la méthode de mise à jour de statut
//         userService.changeUserStatus(id, status); // Applique le nouveau statut
//         return ResponseEntity.ok(ApiResponse.success(null, "Statut de l'utilisateur modifié avec succès")); // Confirmation de la mise à jour
//     } // Fin changeStatus

//     @DeleteMapping("/{id}") // Endpoint HTTP DELETE sur /api/v1/users/{id} pour désactiver un utilisateur
//     @PreAuthorize("hasAuthority('DELETE_USER') or hasRole('ADMINISTRATEUR')") // Contrôle d'accès RBAC
//     @Operation(summary = "Désactiver un utilisateur", description = "Passe le compte d'un utilisateur au statut INACTIF sans supprimer physiquement ses données") // OpenAPI
//     public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable UUID id) { // Suppression/désactivation logique de l'utilisateur
//         userService.deleteUser(id); // Désactivation logique de l'utilisateur
//         return ResponseEntity.ok(ApiResponse.success(null, "Compte utilisateur désactivé avec succès")); // Confirmation de désactivation
//     } // Fin deleteUser

//     @GetMapping("/roles") // Endpoint HTTP GET sur /api/v1/users/roles pour lister les rôles configurés
//     @PreAuthorize("hasAuthority('READ_ROLE') or hasRole('ADMINISTRATEUR')") // Contrôle d'accès RBAC
//     @Operation(summary = "Lister tous les rôles", description = "Retourne la liste complète des rôles et de leurs permissions associées") // OpenAPI
//     public ResponseEntity<ApiResponse<List<RoleResponse>>> getAllRoles() { // Récupération de tous les rôles
//         List<RoleResponse> roles = userService.getAllRoles(); // Récupère les rôles configurés en base
//         return ResponseEntity.ok(ApiResponse.success(roles, "Liste des rôles récupérée avec succès")); // Retourne la liste des rôles
//     } // Fin getAllRoles

//     @PatchMapping("/change-password") // Endpoint HTTP PATCH pour modifier son propre mot de passe
//     @Operation(summary = "Changer mon mot de passe", description = "Permet à l'utilisateur actuellement connecté de modifier son mot de passe")
//     public ResponseEntity<ApiResponse<Void>> changePassword(
//             @AuthenticationPrincipal CustomUserDetails currentUser, // Injection de l'utilisateur connecté depuis le contexte de sécurité
//             @Valid @RequestBody ChangePasswordRequest request) { // DTO validé contenant ancien et nouveau mot de passe

//         userService.changePassword(currentUser.getId(), request); // Appel du service avec l'ID extrait du token JWT
//         return ResponseEntity.ok(ApiResponse.success(null, "Mot de passe modifié avec succès")); // Réponse standardisée 200 OK
//     } // Fin changePassword

//     @PatchMapping("/{id}/reset-password") // Endpoint HTTP PATCH réservé aux administrateurs
//     @PreAuthorize("hasAuthority('ADMINISTRATEUR') or hasRole('ADMINISTRATEUR') or hasAuthority('RESET_PASSWORD')") // Restriction aux utilisateurs ayant le rôle ADMINISTRATEUR
//     @Operation(summary = "Réinitialiser le mot de passe d'un utilisateur", description = "Permet à un administrateur de réinitialiser le mot de passe d'un utilisateur cible")
//     public ResponseEntity<ApiResponse<Void>> resetPasswordByAdmin(
//             @PathVariable UUID id, // UUID de l'utilisateur cible
//             @Valid @RequestBody AdminResetPasswordRequest request) { // Nouveau mot de passe fourni par l'admin

//         userService.resetPasswordByAdmin(id, request.getNewPassword()); // Réinitialisation forcée
//         return ResponseEntity.ok(ApiResponse.success(null, "Mot de passe réinitialisé avec succès par l'administrateur")); // Réponse success
//     } // Fin resetPasswordByAdmin
// } // Fin du contrôleur UserController
package cd.elshaddai.sysgs.user.controllers; // Package du contrôleur REST des utilisateurs

import cd.elshaddai.sysgs.exceptions.responses.ApiResponse; // Structure universelle de réponse de l'API
import cd.elshaddai.sysgs.security.CustomUserDetails;
import cd.elshaddai.sysgs.user.dtos.requests.AdminResetPasswordRequest;
import cd.elshaddai.sysgs.user.dtos.requests.ChangePasswordRequest;
import cd.elshaddai.sysgs.user.enums.UserStatus; // Enum de statut utilisateur
import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse; // DTO RoleResponse
import cd.elshaddai.sysgs.user.dtos.requests.UserCreateRequest; // DTO de création
import cd.elshaddai.sysgs.user.dtos.responses.UserResponse; // DTO de réponse utilisateur
import cd.elshaddai.sysgs.user.dtos.requests.UserUpdateRequest; // DTO de mise à jour
import cd.elshaddai.sysgs.user.services.UserService; // Interface du service utilisateur
import io.swagger.v3.oas.annotations.Operation; // Annotation Swagger de description de méthode
import io.swagger.v3.oas.annotations.tags.Tag; // Annotation Swagger de regroupement des endpoints
import jakarta.validation.Valid; // Annotation pour activer la validation des champs DTO
import lombok.RequiredArgsConstructor; // Constructeur avec dépendances finales
import org.springframework.data.domain.Page; // Objet Page de Spring Data
import org.springframework.data.domain.PageRequest; // Classe de construction d'une requête de page
import org.springframework.data.domain.Pageable; // Interface de paramètres de pagination
import org.springframework.data.domain.Sort; // Classe de gestion des tri de colonnes
import org.springframework.http.HttpStatus; // Enumérations des codes statut HTTP
import org.springframework.http.ResponseEntity; // Objet d'enveloppe de réponse HTTP Spring
import org.springframework.security.access.prepost.PreAuthorize; // Annotation de contrôle des permissions fines RBAC
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*; // Ensemble des annotations REST Spring Web

import java.util.List; // Collection de liste
import java.util.UUID; // Type UUID

@RestController // Indique qu'il s'agit d'un composant contrôleur REST fournissant des données au format JSON
@RequestMapping("/api/v1/users") // Définition du préfixe des URLs REST pour ce module
@RequiredArgsConstructor // Génération automatique du constructeur pour l'injection du service
@Tag(name = "Utilisateurs", description = "Endpoints de gestion des utilisateurs, des rôles et des permissions") // Annotation Swagger UI
public class UserController { // Contrôleur exposant les opérations de création, recherche, mise à jour et suppression des utilisateurs

    private final UserService userService; // Service métier de gestion des utilisateurs

    @PostMapping // Endpoint HTTP POST sur /api/v1/users pour créer un utilisateur
    @PreAuthorize("hasAuthority('CREATE_USER') or hasRole('ADMINISTRATEUR')") // Seuls les utilisateurs autorisés peuvent créer des comptes
    @Operation(summary = "Créer un nouvel utilisateur", description = "Permet de créer un nouvel utilisateur du système avec attribution de ses rôles") // OpenAPI
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody UserCreateRequest createRequest) { // Méthode de création
        UserResponse createdUser = userService.createUser(createRequest); // Appelle la méthode de création du service métier
        return ResponseEntity.status(HttpStatus.CREATED) // Retourne un code HTTP 201 Created
                .body(ApiResponse.success(createdUser, "Utilisateur créé avec succès")); // Corps de réponse enveloppé
    } // Fin createUser

    @GetMapping // Endpoint HTTP GET sur /api/v1/users pour la liste paginée de tous les utilisateurs
    @PreAuthorize("hasAuthority('READ_USER') or hasRole('ADMINISTRATEUR')") // Contrôle d'accès RBAC
    @Operation(summary = "Lister les utilisateurs", description = "Retourne la liste paginée des utilisateurs du système avec options de tri et filtrage") // OpenAPI
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers( // Méthode d'obtention de la liste des utilisateurs
                                                                        @RequestParam(defaultValue = "0") int page, // Numéro de la page demandée (par défaut 0)
                                                                        @RequestParam(defaultValue = "20") int size, // Nombre d'éléments par page (par défaut 20)
                                                                        @RequestParam(defaultValue = "dateCreation") String sortBy, // Champ d'application du tri
                                                                        @RequestParam(defaultValue = "desc") String sortDir, // Direction du tri (asc ou desc)
                                                                        @RequestParam(required = false) UserStatus statut // Filtre optionnel sur le statut
    ) { // Début du corps de la méthode
        Sort sort = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending(); // Construction du tri Spring Data
        Pageable pageable = PageRequest.of(page, size, sort); // Instanciation de l'objet Pageable

        Page<UserResponse> users; // Variable pour la page d'utilisateurs
        if (statut != null) { // Si un filtre de statut est présent dans la requête
            users = userService.getUsersByStatut(statut, pageable); // Recherche filtrée par statut
        } else { // Si aucun statut n'est précisé
            users = userService.getAllUsers(pageable); // Recherche globale
        } // Fin de condition de filtre

        return ResponseEntity.ok(ApiResponse.success(users, "Liste des utilisateurs récupérée avec succès")); // Retourne la liste paginée
    } // Fin getAllUsers

    @GetMapping("/{id}") // Endpoint HTTP GET sur /api/v1/users/{id} pour lire un utilisateur par son identifiant
    @PreAuthorize("hasAuthority('READ_USER') or hasRole('ADMINISTRATEUR')") // Contrôle d'accès RBAC
    @Operation(summary = "Obtenir un utilisateur par ID", description = "Retourne le détail complet d'un utilisateur à partir de son identifiant UUID") // OpenAPI
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable UUID id) { // Extrait l'UUID de l'URL
        UserResponse user = userService.getUserById(id); // Récupère l'utilisateur
        return ResponseEntity.ok(ApiResponse.success(user, "Utilisateur trouvé avec succès")); // Retourne la réponse 200 OK
    } // Fin getUserById

    @PutMapping("/{id}") // Endpoint HTTP PUT sur /api/v1/users/{id} pour modifier un utilisateur
    @PreAuthorize("hasAuthority('UPDATE_USER') or hasRole('ADMINISTRATEUR')") // Contrôle d'accès RBAC
    @Operation(summary = "Mettre à jour un utilisateur", description = "Permet de modifier les informations personnelles, le statut ou les rôles d'un utilisateur") // OpenAPI
    public ResponseEntity<ApiResponse<UserResponse>> updateUser( // Méthode de mise à jour
                                                                 @PathVariable UUID id, // UUID de l'utilisateur extrait de l'URL
                                                                 @Valid @RequestBody UserUpdateRequest updateRequest // DTO validé contenant les modifications à apporter
    ) { // Début de la méthode de mise à jour
        UserResponse updatedUser = userService.updateUser(id, updateRequest); // Exécution de la mise à jour par le service
        return ResponseEntity.ok(ApiResponse.success(updatedUser, "Utilisateur mis à jour avec succès")); // Retour de la réponse
    } // Fin updateUser

    @PatchMapping("/{id}/status") // Endpoint HTTP PATCH sur /api/v1/users/{id}/status pour changer le statut
    @PreAuthorize("hasAuthority('UPDATE_USER') or hasRole('ADMINISTRATEUR')") // Contrôle d'accès RBAC
    @Operation(summary = "Modifier le statut d'un utilisateur", description = "Permet d'activer, bloquer ou suspendre un compte utilisateur") // OpenAPI
    public ResponseEntity<ApiResponse<Void>> changeStatus( // Méthode de changement de statut
                                                           @PathVariable UUID id, // UUID de l'utilisateur
                                                           @RequestParam UserStatus status // Nouveau statut à appliquer
    ) { // Début de la méthode de mise à jour de statut
        userService.changeUserStatus(id, status); // Applique le nouveau statut
        return ResponseEntity.ok(ApiResponse.success(null, "Statut de l'utilisateur modifié avec succès")); // Confirmation de la mise à jour
    } // Fin changeStatus

    @DeleteMapping("/{id}") // Endpoint HTTP DELETE sur /api/v1/users/{id} pour désactiver un utilisateur
    @PreAuthorize("hasAuthority('DELETE_USER') or hasRole('ADMINISTRATEUR')") // Contrôle d'accès RBAC
    @Operation(summary = "Désactiver un utilisateur", description = "Passe le compte d'un utilisateur au statut INACTIF sans supprimer physiquement ses données") // OpenAPI
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable UUID id) { // Suppression/désactivation logique de l'utilisateur
        userService.deleteUser(id); // Désactivation logique de l'utilisateur
        return ResponseEntity.ok(ApiResponse.success(null, "Compte utilisateur désactivé avec succès")); // Confirmation de désactivation
    } // Fin deleteUser

    @GetMapping("/roles") // Endpoint HTTP GET sur /api/v1/users/roles pour lister les rôles configurés
    @PreAuthorize("hasAuthority('READ_ROLE') or hasRole('ADMINISTRATEUR')") // Contrôle d'accès RBAC
    @Operation(summary = "Lister tous les rôles", description = "Retourne la liste complète des rôles et de leurs permissions associées") // OpenAPI
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getAllRoles() { // Récupération de tous les rôles
        List<RoleResponse> roles = userService.getAllRoles(); // Récupère les rôles configurés en base
        return ResponseEntity.ok(ApiResponse.success(roles, "Liste des rôles récupérée avec succès")); // Retourne la liste des rôles
    } // Fin getAllRoles

    @PatchMapping("/change-password") // Endpoint HTTP PATCH pour modifier son propre mot de passe
    @Operation(summary = "Changer mon mot de passe", description = "Permet à l'utilisateur actuellement connecté de modifier son mot de passe")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal CustomUserDetails currentUser, // Injection de l'utilisateur connecté depuis le contexte de sécurité
            @Valid @RequestBody ChangePasswordRequest request) { // DTO validé contenant ancien et nouveau mot de passe

        userService.changePassword(currentUser.getId(), request); // Appel du service avec l'ID extrait du token JWT
        return ResponseEntity.ok(ApiResponse.success(null, "Mot de passe modifié avec succès")); // Réponse standardisée 200 OK
    } // Fin changePassword

    @PatchMapping("/{id}/reset-password") // Endpoint HTTP PATCH réservé aux administrateurs
    @PreAuthorize("hasAuthority('ADMINISTRATEUR') or hasRole('ADMINISTRATEUR') or hasAuthority('RESET_PASSWORD')") // Restriction aux utilisateurs ayant le rôle ADMINISTRATEUR
    @Operation(summary = "Réinitialiser le mot de passe d'un utilisateur", description = "Permet à un administrateur de réinitialiser le mot de passe d'un utilisateur cible")
    public ResponseEntity<ApiResponse<Void>> resetPasswordByAdmin(
            @PathVariable UUID id, // UUID de l'utilisateur cible
            @Valid @RequestBody AdminResetPasswordRequest request) { // Nouveau mot de passe fourni par l'admin

        userService.resetPasswordByAdmin(id, request.getNewPassword()); // Réinitialisation forcée
        return ResponseEntity.ok(ApiResponse.success(null, "Mot de passe réinitialisé avec succès par l'administrateur")); // Réponse success
    } // Fin resetPasswordByAdmin
} // Fin du contrôleur UserController
