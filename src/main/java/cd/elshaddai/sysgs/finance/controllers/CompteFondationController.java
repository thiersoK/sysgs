package cd.elshaddai.sysgs.finance.controllers;

import cd.elshaddai.sysgs.finance.dtos.requests.CompteFondationRequest;
import cd.elshaddai.sysgs.finance.dtos.responses.CompteFondationResponse;
import cd.elshaddai.sysgs.finance.service.CompteFondationService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/v1/comptes-fondation")
@RequiredArgsConstructor
@Tag(name = "Gestion des Comptes de la Fondation", description = "Endpoints de gestion de la trésorerie et des comptes")
public class CompteFondationController {

    private final CompteFondationService compteFondationService;

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_COMPTE') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Créer un nouveau compte de trésorerie")
    public ResponseEntity<CompteFondationResponse> creerCompte(@Valid @RequestBody CompteFondationRequest request) {
        return new ResponseEntity<>(compteFondationService.creerCompte(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE_COMPTE') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Modifier un compte de trésorerie existant")
    public ResponseEntity<CompteFondationResponse> modifierCompte(@PathVariable UUID id, @Valid @RequestBody CompteFondationRequest request) {
        return ResponseEntity.ok(compteFondationService.modifierCompte(id, request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_FINANCE') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Récupérer les détails d'un compte par son ID")
    public ResponseEntity<CompteFondationResponse> getCompteById(@PathVariable UUID id) {
        return ResponseEntity.ok(compteFondationService.getCompteById(id));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('READ_FINANCE') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Lister tous les comptes de trésorerie")
    public ResponseEntity<List<CompteFondationResponse>> getAllComptes() {
        return ResponseEntity.ok(compteFondationService.getAllComptes());
    }

    @GetMapping("/actifs")
    @PreAuthorize("hasAuthority('CREATE_PAIEMENT') or hasAuthority('READ_FINANCE') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Lister uniquement les comptes actifs")
    public ResponseEntity<List<CompteFondationResponse>> getComptesActifs() {
        return ResponseEntity.ok(compteFondationService.getComptesActifs());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Activer ou désactiver un compte")
    public ResponseEntity<Void> changerStatutCompte(@PathVariable UUID id, @RequestParam boolean active) {
        compteFondationService.changerStatutCompte(id, active);
        return ResponseEntity.noContent().build();
    }
}

