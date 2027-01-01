package cd.elshaddai.sysgs.souscription.controllers;


import cd.elshaddai.sysgs.souscription.dtos.requests.AvenantCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.AvenantResponse;
import cd.elshaddai.sysgs.souscription.service.AvenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/avenants")
@RequiredArgsConstructor
public class AvenantController {

    private final AvenantService avenantService;

    @PostMapping
    public ResponseEntity<AvenantResponse> creer(@RequestBody @Valid AvenantCreateRequest request) {
        return new ResponseEntity<>(avenantService.creerAvenant(request), HttpStatus.CREATED);
    }

    @GetMapping("/dossier/{dossierId}")
    public ResponseEntity<List<AvenantResponse>> listerParDossier(@PathVariable UUID dossierId) {
        return ResponseEntity.ok(avenantService.listerParDossier(dossierId));
    }
}
