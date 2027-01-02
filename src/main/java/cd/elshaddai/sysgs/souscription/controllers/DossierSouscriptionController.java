//package cd.elshaddai.sysgs.souscription.controllers;
//
//import cd.elshaddai.sysgs.common.dto.ApiResponse;
//import cd.elshaddai.sysgs.souscription.dtos.requests.DossierSouscriptionCreateRequest;
//import cd.elshaddai.sysgs.souscription.dtos.responses.DossierSouscriptionResponse;
//import cd.elshaddai.sysgs.souscription.service.DossierSouscriptionService;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springdoc.core.annotations.ParameterObject;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/api/v1/souscriptions")
//@RequiredArgsConstructor
//public class DossierSouscriptionController {
//
//    private final DossierSouscriptionService dossierService;
//
//    @PostMapping
//    @PreAuthorize("hasAuthority('CREATE_SOUSCRIPTION')")
//    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> createDossier(
//            @Valid @RequestBody DossierSouscriptionCreateRequest request,
//            @AuthenticationPrincipal UserDetails userDetails) {
//        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
//        DossierSouscriptionResponse response = dossierService.createDossier(request, username);
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .body(ApiResponse.success(response, "Dossier de souscription initié avec succès"));
//    }
//
//    /**
//     * Ajout des points d'accès REST sécurisés (RBAC) pour la lecture paginée,
//     * la récupération par identifiant, la validation, la suspension,
//     * la réactivation et l'annulation d'un dossier de souscription.
//     */
//
////    @GetMapping("/{id}")
////    @PreAuthorize("hasAuthority('READ_SOUSCRIPTION')")
////    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> getDossierById(@PathVariable UUID id) {
////        DossierSouscriptionResponse response = dossierService.getDossierById(id);
////        return ResponseEntity.ok(ApiResponse.success(response, "Dossier de souscription récupéré avec succès"));
////    }
//
//    @GetMapping("/{id}")
//    @PreAuthorize("hasAuthority('READ_SOUSCRIPTION')")
//    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> getDossierById(@PathVariable UUID id) {
//        DossierSouscriptionResponse response = dossierService.getDossierById(id);
//        return ResponseEntity.ok(ApiResponse.success(response, "Dossier de souscription récupéré avec succès"));
//    }
//
//    @GetMapping
//    @PreAuthorize("hasAuthority('READ_SOUSCRIPTION')")
//    public ResponseEntity<ApiResponse<Page<DossierSouscriptionResponse>>> getAllDossiers(
//            @ParameterObject Pageable pageable) {
//        Page<DossierSouscriptionResponse> response = dossierService.getAllDossiers(pageable);
//        return ResponseEntity.ok(ApiResponse.success(response, "Liste des dossiers de souscription récupérée"));
//    }
//
//    @PutMapping("/{id}/validate")
//    @PreAuthorize("hasAuthority('VALIDATE_SOUSCRIPTION')")
//    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> validateDossier(
//            @PathVariable UUID id,
//            @AuthenticationPrincipal UserDetails userDetails) {
//        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
//        DossierSouscriptionResponse response = dossierService.validateDossier(id, username);
//        return ResponseEntity.ok(ApiResponse.success(response, "Dossier de souscription validé avec succès"));
//    }
//
//    @PutMapping("/{id}/suspend")
//    @PreAuthorize("hasAuthority('SUSPEND_SOUSCRIPTION')")
//    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> suspendDossier(
//            @PathVariable UUID id,
//            @RequestParam(required = false) String motif,
//            @AuthenticationPrincipal UserDetails userDetails) {
//        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
//        DossierSouscriptionResponse response = dossierService.suspendDossier(id, motif, username);
//        return ResponseEntity.ok(ApiResponse.success(response, "Dossier de souscription suspendu avec succès"));
//    }
//
//    @PutMapping("/{id}/reactivate")
//    @PreAuthorize("hasAuthority('UPDATE_SOUSCRIPTION')")
//    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> reactivateDossier(
//            @PathVariable UUID id,
//            @AuthenticationPrincipal UserDetails userDetails) {
//        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
//        DossierSouscriptionResponse response = dossierService.reactivateDossier(id, username);
//        return ResponseEntity.ok(ApiResponse.success(response, "Dossier de souscription réactivé avec succès"));
//    }
//
//    @PutMapping("/{id}/cancel")
//    @PreAuthorize("hasAuthority('CANCEL_SOUSCRIPTION')")
//    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> cancelDossier(
//            @PathVariable UUID id,
//            @RequestParam(required = false) String motif,
//            @AuthenticationPrincipal UserDetails userDetails) {
//        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
//        DossierSouscriptionResponse response = dossierService.cancelDossier(id, motif, username);
//        return ResponseEntity.ok(ApiResponse.success(response, "Dossier de souscription annulé et parcelle libérée"));
//    }
//}

package cd.elshaddai.sysgs.souscription.controllers;

import cd.elshaddai.sysgs.common.dtos.PageResponse;
import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.souscription.dtos.requests.DossierSouscriptionCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.DossierSouscriptionResponse;
import cd.elshaddai.sysgs.souscription.service.DossierSouscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/souscriptions")
@RequiredArgsConstructor
@Tag(name = "Module B - Gestion des Souscriptions et Contrats", description = "Endpoints de gestion du cycle de vie des dossiers de souscription, attribution de parcelles et contrats")
public class DossierSouscriptionController {

    private final DossierSouscriptionService dossierService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('CREATE_SOUSCRIPTION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Initier un nouveau dossier de souscription", description = "Lie un souscripteur et une parcelle disponible, calcule le montant total et initialise le dossier.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Dossier de souscription initié avec succès"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Données invalides ou parcelle non disponible")
    })
    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> createDossier(
            @Valid @RequestBody DossierSouscriptionCreateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        DossierSouscriptionResponse response = dossierService.createDossier(request, username);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Dossier de souscription initié avec succès"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('READ_SOUSCRIPTION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Obtenir un dossier par son ID", description = "Retourne le détail complet d'un dossier de souscription à partir de son identifiant UUID.")
    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> getDossierById(
            @Parameter(description = "UUID du dossier de souscription") @PathVariable UUID id) {
        DossierSouscriptionResponse response = dossierService.getDossierById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Dossier de souscription récupéré avec succès"));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('READ_SOUSCRIPTION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Lister tous les dossiers de souscription", description = "Retourne une liste paginée des dossiers avec options de tri.")
    public ResponseEntity<ApiResponse<PageResponse<DossierSouscriptionResponse>>> getAllDossiers(
            @ParameterObject Pageable pageable) {
        Page<DossierSouscriptionResponse> response = dossierService.getAllDossiers(pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(response), "Liste des dossiers de souscription récupérée"));
    }

    @PutMapping("/{id}/validate")
    @PreAuthorize("hasAnyAuthority('VALIDATE_SOUSCRIPTION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Valider un dossier de souscription", description = "Confirme le dossier et verrouille l'attribution définitive de la parcelle.")
    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> validateDossier(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        DossierSouscriptionResponse response = dossierService.validateDossier(id, username);
        return ResponseEntity.ok(ApiResponse.success(response, "Dossier de souscription validé avec succès"));
    }

    @PutMapping("/{id}/suspend")
    @PreAuthorize("hasAnyAuthority('SUSPEND_SOUSCRIPTION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Suspendre un dossier de souscription", description = "Met en pause le dossier suite à un événement ou un litige avec motif optionnel.")
    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> suspendDossier(
            @PathVariable UUID id,
            @RequestParam(required = false) String motif,
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        DossierSouscriptionResponse response = dossierService.suspendDossier(id, motif, username);
        return ResponseEntity.ok(ApiResponse.success(response, "Dossier de souscription suspendu avec succès"));
    }

    @PutMapping("/{id}/reactivate")
    @PreAuthorize("hasAnyAuthority('UPDATE_SOUSCRIPTION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Réactiver un dossier suspendu", description = "Remet un dossier suspendu au statut actif/en cours.")
    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> reactivateDossier(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        DossierSouscriptionResponse response = dossierService.reactivateDossier(id, username);
        return ResponseEntity.ok(ApiResponse.success(response, "Dossier de souscription réactivé avec succès"));
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyAuthority('CANCEL_SOUSCRIPTION', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Annuler un dossier et libérer la parcelle", description = "Déclenche l'événement d'annulation, archive le dossier, remet immédiatement la parcelle au statut DISPONIBLE et gère la régulation financière (REMBOURSEMENT ou TRANSFERT) si des paiements existent.")
    public ResponseEntity<ApiResponse<DossierSouscriptionResponse>> cancelDossier(
            @PathVariable UUID id,
            @RequestParam(required = false) String motif,
            @RequestParam(required = false) String modeRegul,
            @RequestParam(required = false) UUID dossierCibleId,
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails != null ? userDetails.getUsername() : "SYSTEM";
        DossierSouscriptionResponse response = dossierService.cancelDossier(id, motif, modeRegul, dossierCibleId, username);
        return ResponseEntity.ok(ApiResponse.success(response, "Dossier de souscription annulé et régularisé avec succès"));
    }
}