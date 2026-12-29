package cd.elshaddai.sysgs.finance.controllers;

import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.finance.dtos.requests.PaiementRequest;
import cd.elshaddai.sysgs.finance.dtos.responses.PaiementResponse;
import cd.elshaddai.sysgs.finance.service.PaiementService;
import cd.elshaddai.sysgs.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/paiements")
@RequiredArgsConstructor
@Tag(name = "Gestion des Encaissements", description = "Endpoints d'enregistrement et d'annulation des encaissements financiers")
public class PaiementController {

    private final PaiementService paiementService;

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_PAIEMENT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Enregistrer un nouvel encaissement")
    public ResponseEntity<ApiResponse<PaiementResponse>> enregistrerPaiement(
            @Valid @RequestBody PaiementRequest request,
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails userDetails ) {

        PaiementResponse response = paiementService.enregistrerPaiement(request, userDetails.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Paiement enregistré avec succès"));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('CANCEL_PAIEMENT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Annuler/Contrepasser un paiement existant")
    public ResponseEntity<ApiResponse<PaiementResponse>> annulerPaiement(
            @PathVariable UUID id,
            @RequestParam String motif,
            @Parameter(hidden = true) @AuthenticationPrincipal CustomUserDetails userDetails) {

        PaiementResponse response = paiementService.annulerPaiement(id, motif, userDetails.getId());
        return ResponseEntity.ok(ApiResponse.success(response, "Paiement annulé avec succès"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_PAIEMENT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Obtenir les détails d'un paiement par son ID")
    public ResponseEntity<ApiResponse<PaiementResponse>> getPaiementById(@PathVariable UUID id) {
        PaiementResponse response = paiementService.getPaiementById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Détails du paiement récupérés avec succès"));
    }


//    @GetMapping("/dossier/{dossierId}")
//    @PreAuthorize("hasAuthority('READ_PAIEMENT') or hasRole('ADMINISTRATEUR')")
//    @Operation(summary = "Lister tous les paiements enregistrés pour un dossier spécifique")
//    public ResponseEntity<ApiResponse<List<PaiementResponse>>> getPaiementsByDossier(@PathVariable UUID dossierId) {
//        List<PaiementResponse> response = paiementService.getPaiementsByDossierId(dossierId);
//        return ResponseEntity.ok(ApiResponse.success(response, "Paiements du dossier récupérés avec succès"));
//    }

    @GetMapping("/dossier/{numeroDossier}")
    @PreAuthorize("hasAuthority('READ_PAIEMENT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Lister tous les paiements enregistrés pour un dossier spécifique")
    public ResponseEntity<ApiResponse<List<PaiementResponse>>> getPaiementsByDossier(@PathVariable String numeroDossier) {
        List<PaiementResponse> response = paiementService.getPaiementsByDossierId(numeroDossier);
        return ResponseEntity.ok(ApiResponse.success(response, "Paiements du dossier récupérés avec succès"));
    }

    @GetMapping("/{id}/recu-pdf")
    @PreAuthorize("hasAuthority('READ_PAIEMENT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Télécharger directement le reçu PDF d'un paiement pour impression")
    public ResponseEntity<byte[]> telechargerRecuPdfDirect(@PathVariable UUID id) {
        byte[] pdfBytes = paiementService.genererRecuPdfDirect(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=RECU_" + id + ".pdf")
                .body(pdfBytes);
    }

    @GetMapping("/{id}/recu-s3")
    @PreAuthorize("hasAuthority('READ_PAIEMENT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Récupérer et afficher le reçu de paiement stocké à distance sur Supabase S3")
    public ResponseEntity<org.springframework.core.io.InputStreamResource> recupererRecuSupabaseS3(@PathVariable UUID id) {
        return paiementService.recupererRecuSupabaseS3(id);
    }
}