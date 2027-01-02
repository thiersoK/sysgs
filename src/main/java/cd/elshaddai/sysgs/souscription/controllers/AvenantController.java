package cd.elshaddai.sysgs.souscription.controllers;

import cd.elshaddai.sysgs.souscription.dtos.requests.AvenantCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.AvenantResponse;
import cd.elshaddai.sysgs.souscription.service.AvenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/avenants")
@RequiredArgsConstructor
public class AvenantController {

    private final AvenantService avenantService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CREATE_AVENANT', 'UPDATE_SOUSCRIPTION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    public ResponseEntity<AvenantResponse> creer(@RequestBody @Valid AvenantCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(avenantService.creerAvenant(request));
    }

    @GetMapping("/dossier/{dossierId}")
    @PreAuthorize("hasAnyAuthority('READ_AVENANT', 'READ_SOUSCRIPTION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    public ResponseEntity<List<AvenantResponse>> listerParDossier(@PathVariable UUID dossierId) {
        return ResponseEntity.ok(avenantService.listerParDossier(dossierId));
    }
}