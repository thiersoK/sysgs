package cd.elshaddai.sysgs.user.controllers;

import cd.elshaddai.sysgs.user.dtos.requests.PermissionCreateRequest;
import cd.elshaddai.sysgs.user.dtos.requests.PermissionUpdateRequest;
import cd.elshaddai.sysgs.user.dtos.responses.PermissionResponse;
import cd.elshaddai.sysgs.user.services.PermissionService;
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
@RequestMapping("/api/v1/permissions")
@RequiredArgsConstructor
@Tag(name = "permission-controller", description = "Gestion des permissions RBAC")
public class PermissionController {

    private final PermissionService permissionService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CREATE_PERMISSION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Créer une permission")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Permission créée"),
            @ApiResponse(responseCode = "200", description = "OK")
    })
    public ResponseEntity<PermissionResponse> createPermission(@Valid @RequestBody PermissionCreateRequest request) {
        PermissionResponse response = permissionService.createPermission(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('UPDATE_PERMISSION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Mettre à jour une permission")
    public ResponseEntity<PermissionResponse> updatePermission(
            @PathVariable UUID id,
            @Valid @RequestBody PermissionUpdateRequest request
    ) {
        PermissionResponse response = permissionService.updatePermission(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('READ_PERMISSION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Obtenir une permission par ID")
    public ResponseEntity<PermissionResponse> getPermissionById(@PathVariable UUID id) {
        return ResponseEntity.ok(permissionService.getPermissionById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('READ_PERMISSION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Lister toutes les permissions")
    public ResponseEntity<List<PermissionResponse>> getAllPermissions() {
        return ResponseEntity.ok(permissionService.getAllPermissions());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('DELETE_PERMISSION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Supprimer une permission")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "No Content"),
            @ApiResponse(responseCode = "200", description = "OK")
    })
    public ResponseEntity<Void> deletePermission(@PathVariable UUID id) {
        permissionService.deletePermission(id);
        return ResponseEntity.noContent().build();
    }
}