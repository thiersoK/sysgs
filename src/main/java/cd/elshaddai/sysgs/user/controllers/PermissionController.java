package cd.elshaddai.sysgs.user.controllers;

import cd.elshaddai.sysgs.user.dtos.requests.PermissionCreateRequest;
import cd.elshaddai.sysgs.user.dtos.requests.PermissionUpdateRequest;
import cd.elshaddai.sysgs.user.dtos.responses.PermissionResponse;
import cd.elshaddai.sysgs.user.services.PermissionService;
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
public class PermissionController {

    private final PermissionService permissionService;

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR','ADMINISTRATEUR_SYSTEME') or hasAuthority('CREATE_PERMISSION')")
    public ResponseEntity<PermissionResponse> createPermission(@Valid @RequestBody PermissionCreateRequest request) {
        PermissionResponse response = permissionService.createPermission(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAuthority('UPDATE_PERMISSION')")
    public ResponseEntity<PermissionResponse> updatePermission(@PathVariable UUID id, @Valid @RequestBody PermissionUpdateRequest request) {
        PermissionResponse response = permissionService.updatePermission(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR') or hasAuthority('READ_PERMISSION')")
    public ResponseEntity<PermissionResponse> getPermissionById(@PathVariable UUID id) {
        return ResponseEntity.ok(permissionService.getPermissionById(id));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAuthority('READ_PERMISSION')")
    public ResponseEntity<List<PermissionResponse>> getAllPermissions() {
        return ResponseEntity.ok(permissionService.getAllPermissions());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAuthority('DELETE_PERMISSION')")
    public ResponseEntity<Void> deletePermission(@PathVariable UUID id) {
        permissionService.deletePermission(id);
        return ResponseEntity.noContent().build();
    }
}