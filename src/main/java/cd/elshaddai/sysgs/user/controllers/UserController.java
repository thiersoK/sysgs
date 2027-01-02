// package cd.elshaddai.sysgs.user.controllers;

// import cd.elshaddai.sysgs.common.dtos.PageResponse;
// import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
// import cd.elshaddai.sysgs.security.CustomUserDetails;
// import cd.elshaddai.sysgs.user.dtos.requests.AdminResetPasswordRequest;
// import cd.elshaddai.sysgs.user.dtos.requests.ChangePasswordRequest;
// import cd.elshaddai.sysgs.user.dtos.requests.UserCreateRequest;
// import cd.elshaddai.sysgs.user.dtos.requests.UserUpdateRequest;
// import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse;
// import cd.elshaddai.sysgs.user.dtos.responses.UserResponse;
// import cd.elshaddai.sysgs.user.enums.UserStatus;
// import cd.elshaddai.sysgs.user.services.UserService;
// import io.swagger.v3.oas.annotations.Operation;
// import io.swagger.v3.oas.annotations.responses.ApiResponses;
// import io.swagger.v3.oas.annotations.tags.Tag;
// import jakarta.validation.Valid;
// import lombok.RequiredArgsConstructor;
// import org.springframework.data.domain.Page;
// import org.springframework.data.domain.PageRequest;
// import org.springframework.data.domain.Pageable;
// import org.springframework.data.domain.Sort;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
// import org.springframework.security.core.annotation.AuthenticationPrincipal;
// import org.springframework.web.bind.annotation.*;

// import java.util.List;
// import java.util.UUID;

// @RestController
// @RequestMapping("/api/v1/users")
// @RequiredArgsConstructor
// @Tag(name = "Utilisateurs", description = "Endpoints de gestion des utilisateurs, des rôles et des permissions")
// public class UserController {

//     private final UserService userService;

//     @PostMapping
//     @PreAuthorize("hasAnyAuthority('CREATE_USER', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME')")
//     @Operation(summary = "Créer un nouvel utilisateur", description = "Permet de créer un nouvel utilisateur du système avec attribution de ses rôles")
//     @ApiResponses({
//             @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Utilisateur créé avec succès"),
//             @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "OK")
//     })
//     public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody UserCreateRequest createRequest) {
//         UserResponse createdUser = userService.createUser(createRequest);
//         return ResponseEntity.status(HttpStatus.CREATED)
//                 .body(ApiResponse.success(createdUser, "Utilisateur créé avec succès"));
//     }

//     @GetMapping
//     @PreAuthorize("hasAnyAuthority('READ_USER', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME')")
//     @Operation(summary = "Lister les utilisateurs", description = "Retourne la liste paginée des utilisateurs du système avec options de tri et filtrage")
//     public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsers(
//             @RequestParam(defaultValue = "0") int page,
//             @RequestParam(defaultValue = "20") int size,
//             @RequestParam(defaultValue = "dateCreation") String sortBy,
//             @RequestParam(defaultValue = "desc") String sortDir,
//             @RequestParam(required = false) UserStatus statut
//     ) {
//         Sort.Direction direction = sortDir.equalsIgnoreCase(Sort.Direction.ASC.name())
//                 ? Sort.Direction.ASC
//                 : Sort.Direction.DESC;
//         Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

//         Page<UserResponse> users = (statut != null)
//                 ? userService.getUsersByStatut(statut, pageable)
//                 : userService.getAllUsers(pageable);

//         return ResponseEntity.ok(
//                 ApiResponse.success(PageResponse.from(users), "Liste des utilisateurs récupérée avec succès")
//         );
//     }

//     @GetMapping("/{id}")
//     @PreAuthorize("hasAnyAuthority('READ_USER', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME')")
//     @Operation(summary = "Obtenir un utilisateur par ID", description = "Retourne le détail complet d'un utilisateur à partir de son identifiant UUID")
//     public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable UUID id) {
//         UserResponse user = userService.getUserById(id);
//         return ResponseEntity.ok(ApiResponse.success(user, "Utilisateur trouvé avec succès"));
//     }

//     @PutMapping("/{id}")
//     @PreAuthorize("hasAnyAuthority('UPDATE_USER', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME')")
//     @Operation(summary = "Mettre à jour un utilisateur", description = "Permet de modifier les informations personnelles, le statut ou les rôles d'un utilisateur")
//     public ResponseEntity<ApiResponse<UserResponse>> updateUser(
//             @PathVariable UUID id,
//             @Valid @RequestBody UserUpdateRequest updateRequest
//     ) {
//         UserResponse updatedUser = userService.updateUser(id, updateRequest);
//         return ResponseEntity.ok(ApiResponse.success(updatedUser, "Utilisateur mis à jour avec succès"));
//     }

//     @PatchMapping("/{id}/status")
//     @PreAuthorize("hasAnyAuthority('UPDATE_USER', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME')")
//     @Operation(summary = "Modifier le statut d'un utilisateur", description = "Permet d'activer, bloquer ou suspendre un compte utilisateur")
//     public ResponseEntity<ApiResponse<Void>> changeStatus(
//             @PathVariable UUID id,
//             @RequestParam UserStatus status
//     ) {
//         userService.changeUserStatus(id, status);
//         return ResponseEntity.ok(ApiResponse.success(null, "Statut de l'utilisateur modifié avec succès"));
//     }

//     @DeleteMapping("/{id}")
//     @PreAuthorize("hasAnyAuthority('DELETE_USER', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME')")
//     @Operation(summary = "Désactiver un utilisateur", description = "Passe le compte d'un utilisateur au statut INACTIF sans supprimer physiquement ses données")
//     public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable UUID id) {
//         userService.deleteUser(id);
//         return ResponseEntity.ok(ApiResponse.success(null, "Compte utilisateur désactivé avec succès"));
//     }

//     @GetMapping("/roles")
//     @PreAuthorize("hasAnyAuthority('READ_ROLE', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME')")
//     @Operation(summary = "Lister tous les rôles", description = "Retourne la liste complète des rôles et de leurs permissions associées")
//     public ResponseEntity<ApiResponse<List<RoleResponse>>> getAllRoles() {
//         List<RoleResponse> roles = userService.getAllRoles();
//         return ResponseEntity.ok(ApiResponse.success(roles, "Liste des rôles récupérée avec succès"));
//     }

//     @PatchMapping("/change-password")
//     @PreAuthorize("isAuthenticated()")
//     @Operation(summary = "Changer mon mot de passe", description = "Permet à l'utilisateur actuellement connecté de modifier son mot de passe")
//     public ResponseEntity<ApiResponse<Void>> changePassword(
//             @AuthenticationPrincipal CustomUserDetails currentUser,
//             @Valid @RequestBody ChangePasswordRequest request
//     ) {
//         userService.changePassword(currentUser.getId(), request);
//         return ResponseEntity.ok(ApiResponse.success(null, "Mot de passe modifié avec succès"));
//     }

//     @PatchMapping("/{id}/reset-password")
//     @PreAuthorize("hasAnyAuthority('RESET_PASSWORD', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME')")
//     @Operation(summary = "Réinitialiser le mot de passe d'un utilisateur", description = "Permet à un administrateur de réinitialiser le mot de passe d'un utilisateur cible")
//     public ResponseEntity<ApiResponse<Void>> resetPasswordByAdmin(
//             @PathVariable UUID id,
//             @Valid @RequestBody AdminResetPasswordRequest request
//     ) {
//         userService.resetPasswordByAdmin(id, request.getNewPassword());
//         return ResponseEntity.ok(ApiResponse.success(null, "Mot de passe réinitialisé avec succès par l'administrateur"));
//     }
// }

package cd.elshaddai.sysgs.user.controllers;

import cd.elshaddai.sysgs.common.dtos.PageResponse;
import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.security.CustomUserDetails;
import cd.elshaddai.sysgs.user.dtos.requests.AdminResetPasswordRequest;
import cd.elshaddai.sysgs.user.dtos.requests.ChangePasswordRequest;
import cd.elshaddai.sysgs.user.dtos.requests.UserCreateRequest;
import cd.elshaddai.sysgs.user.dtos.requests.UserUpdateRequest;
import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse;
import cd.elshaddai.sysgs.user.dtos.responses.UserResponse;
import cd.elshaddai.sysgs.user.enums.UserStatus;
import cd.elshaddai.sysgs.user.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Validated
@Tag(name = "Utilisateurs", description = "Endpoints de gestion des utilisateurs, des rôles et des permissions")
public class UserController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "dateCreation", "username", "email", "nom", "prenom", "statut"
    );

    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CREATE_USER', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Créer un nouvel utilisateur", description = "Permet de créer un nouvel utilisateur du système avec attribution de ses rôles")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Utilisateur créé avec succès"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "OK")
    })
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody UserCreateRequest createRequest) {
        UserResponse createdUser = userService.createUser(createRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(createdUser, "Utilisateur créé avec succès"));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('READ_USER', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME')")
    @Operation(summary = "Lister les utilisateurs", description = "Retourne la liste paginée des utilisateurs du système avec options de tri et filtrage")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(200) int size,
            @RequestParam(defaultValue = "dateCreation") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) UserStatus statut
    ) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "dateCreation";
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, safeSortBy));

        Page<UserResponse> users = (statut != null)
                ? userService.getUsersByStatut(statut, pageable)
                : userService.getAllUsers(pageable);

        return ResponseEntity.ok(
                ApiResponse.success(PageResponse.from(users), "Liste des utilisateurs récupérée avec succès")
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('READ_USER', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Obtenir un utilisateur par ID", description = "Retourne le détail complet d'un utilisateur à partir de son identifiant UUID")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable UUID id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user, "Utilisateur trouvé avec succès"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('UPDATE_USER', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Mettre à jour un utilisateur", description = "Permet de modifier les informations personnelles, le statut ou les rôles d'un utilisateur")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable UUID id,
            @Valid @RequestBody UserUpdateRequest updateRequest
    ) {
        UserResponse updatedUser = userService.updateUser(id, updateRequest);
        return ResponseEntity.ok(ApiResponse.success(updatedUser, "Utilisateur mis à jour avec succès"));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyAuthority('UPDATE_USER', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME')")
    @Operation(summary = "Modifier le statut d'un utilisateur", description = "Permet d'activer, bloquer ou suspendre un compte utilisateur")
    public ResponseEntity<ApiResponse<Void>> changeStatus(
            @PathVariable UUID id,
            @RequestParam UserStatus status
    ) {
        userService.changeUserStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success(null, "Statut de l'utilisateur modifié avec succès"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('DELETE_USER', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Désactiver un utilisateur", description = "Passe le compte d'un utilisateur au statut INACTIF sans supprimer physiquement ses données")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable UUID id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Compte utilisateur désactivé avec succès"));
    }

    @GetMapping("/roles")
    @PreAuthorize("hasAnyAuthority('READ_ROLE', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Lister tous les rôles", description = "Retourne la liste complète des rôles et de leurs permissions associées")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> getAllRoles() {
        List<RoleResponse> roles = userService.getAllRoles();
        return ResponseEntity.ok(ApiResponse.success(roles, "Liste des rôles récupérée avec succès"));
    }

    @PatchMapping("/change-password")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Changer mon mot de passe", description = "Permet à l'utilisateur actuellement connecté de modifier son mot de passe")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        userService.changePassword(currentUser.getId(), request);
        return ResponseEntity.ok(ApiResponse.success(null, "Mot de passe modifié avec succès"));
    }

    @PatchMapping("/{id}/reset-password")
    @PreAuthorize("hasAnyAuthority('RESET_PASSWORD', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Réinitialiser le mot de passe d'un utilisateur", description = "Permet à un administrateur de réinitialiser le mot de passe d'un utilisateur cible")
    public ResponseEntity<ApiResponse<Void>> resetPasswordByAdmin(
            @PathVariable UUID id,
            @Valid @RequestBody AdminResetPasswordRequest request
    ) {
        userService.resetPasswordByAdmin(id, request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.success(null, "Mot de passe réinitialisé avec succès par l'administrateur"));
    }
}