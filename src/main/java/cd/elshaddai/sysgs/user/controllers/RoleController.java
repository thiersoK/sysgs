package cd.elshaddai.sysgs.user.controllers;

import cd.elshaddai.sysgs.user.dtos.requests.RoleCreateRequest;
import cd.elshaddai.sysgs.user.dtos.requests.RoleUpdateRequest;
import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse;
import cd.elshaddai.sysgs.user.services.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@Tag(name = "role-controller", description = "Gestion des rôles et de leurs permissions associées")
public class RoleController {

    private final RoleService roleService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CREATE_ROLE', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Créer un rôle", description = "Crée un nouveau rôle et lui associe des permissions")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Rôle créé avec succès"),
            @ApiResponse(responseCode = "200", description = "OK")
    })
    public ResponseEntity<RoleResponse> createRole(@Valid @RequestBody RoleCreateRequest request) {
        RoleResponse response = roleService.createRole(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('UPDATE_ROLE', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Mettre à jour un rôle", description = "Modifie le libellé, la description ou les permissions d'un rôle existant")
    public ResponseEntity<RoleResponse> updateRole(
            @PathVariable UUID id,
            @Valid @RequestBody RoleUpdateRequest request
    ) {
        RoleResponse response = roleService.updateRole(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('READ_ROLE', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Obtenir un rôle par ID", description = "Retourne le détail d'un rôle à partir de son identifiant UUID")
    public ResponseEntity<RoleResponse> getRoleById(@PathVariable UUID id) {
        return ResponseEntity.ok(roleService.getRoleById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('READ_ROLE', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Lister tous les rôles", description = "Retourne la liste complète des rôles configurés")
    public ResponseEntity<List<RoleResponse>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('DELETE_ROLE', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Supprimer un rôle", description = "Supprime un rôle à partir de son identifiant UUID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "No Content"),
            @ApiResponse(responseCode = "200", description = "OK")
    })
    public ResponseEntity<Void> deleteRole(@PathVariable UUID id) {
        roleService.deleteRole(id);
        return ResponseEntity.noContent().build();
    }
}