////package cd.elshaddai.sysgs.souscription.controllers;
////
////import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
////import cd.elshaddai.sysgs.souscription.dtos.requests.SouscripteurCreateRequest;
////import cd.elshaddai.sysgs.souscription.dtos.responses.SouscripteurResponse;
////import cd.elshaddai.sysgs.souscription.service.SouscripteurService;
////import io.swagger.v3.oas.annotations.Operation;
////import io.swagger.v3.oas.annotations.Parameter;
////import io.swagger.v3.oas.annotations.Parameters;
////import io.swagger.v3.oas.annotations.enums.ParameterIn;
////import io.swagger.v3.oas.annotations.media.Schema;
////import io.swagger.v3.oas.annotations.tags.Tag;
////import jakarta.validation.Valid;
////import lombok.RequiredArgsConstructor;
////import org.springframework.data.domain.Page;
////import org.springframework.data.domain.Pageable;
////import org.springframework.data.web.PageableDefault;
////import org.springframework.http.HttpStatus;
////import org.springframework.http.ResponseEntity;
////import org.springframework.security.access.prepost.PreAuthorize;
////import org.springframework.web.bind.annotation.*;
////
////import java.util.UUID;
////
////@RestController
////@RequestMapping("/api/v1/souscripteurs")
////@RequiredArgsConstructor
////@Tag(name = "Souscripteurs", description = "Gestion des souscripteurs")
////public class SouscripteurController {
////
////    private final SouscripteurService souscripteurService;
////
////    @PostMapping
////    @PreAuthorize("hasAuthority('CREATE_SOUSCRIPTEUR')")
////    @Operation(summary = "Créer un souscripteur", description = "Permet de créer un souscripteur (Personne physique ou morale)")
////    public ResponseEntity<ApiResponse<SouscripteurResponse>> createSouscripteur(@Valid @RequestBody SouscripteurCreateRequest request) {
////        SouscripteurResponse response = souscripteurService.createSouscripteur(request);
////        return ResponseEntity.status(HttpStatus.CREATED)
////                .body(ApiResponse.success(response, "Souscripteur créé avec succès"));
////    }
////
////    @GetMapping
////    @PreAuthorize("hasAuthority('READ_SOUSCRIPTEUR')")
////    @Operation(
////            summary = "Lister les souscripteurs",
////            description = "Récupère une liste paginée des souscripteurs avec tri."
////    )
////    @Parameters({
////            @Parameter(
////                    name = "page",
////                    in = ParameterIn.QUERY,
////                    description = "Index de la page (commence à 0)",
////                    schema = @Schema(type = "integer", defaultValue = "0")
////            ),
////            @Parameter(
////                    name = "size",
////                    in = ParameterIn.QUERY,
////                    description = "Nombre d'éléments par page",
////                    schema = @Schema(type = "integer", defaultValue = "20")
////            ),
////            @Parameter(
////                    name = "sort",
////                    in = ParameterIn.QUERY,
////                    description = "Critère de tri au format `propriété,direction` (ex: `createdAt,desc` ou `nom,asc`)",
////                    schema = @Schema(type = "string", defaultValue = "createdAt,desc")
////            )
////    })
////    public ResponseEntity<ApiResponse<Page<SouscripteurResponse>>> getAllSouscripteurs(
////            @Parameter(hidden = true) @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
////        Page<SouscripteurResponse> response = souscripteurService.getAllSouscripteurs(pageable);
////        return ResponseEntity.ok(ApiResponse.success(response, "Liste des souscripteurs récupérée"));
////    }
////
////    @GetMapping("/{id}")
////    @PreAuthorize("hasAuthority('READ_SOUSCRIPTEUR')")
////    @Operation(summary = "Obtenir un souscripteur par ID", description = "Retourne les détails d'un souscripteur à partir de son identifiant UUID")
////    public ResponseEntity<ApiResponse<SouscripteurResponse>> getSouscripteurById(@PathVariable UUID id) {
////        SouscripteurResponse response = souscripteurService.getSouscripteurById(id);
////        return ResponseEntity.ok(ApiResponse.success(response, "Détails du souscripteur"));
////    }
////}
//
//package cd.elshaddai.sysgs.souscription.controllers;
//
//import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
//import cd.elshaddai.sysgs.souscription.dtos.requests.SouscripteurCreateRequest;
//import cd.elshaddai.sysgs.souscription.dtos.requests.SouscripteurUpdateRequest;
//import cd.elshaddai.sysgs.souscription.dtos.responses.SouscripteurResponse;
//import cd.elshaddai.sysgs.souscription.service.SouscripteurService;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.Parameter;
//import io.swagger.v3.oas.annotations.Parameters;
//import io.swagger.v3.oas.annotations.enums.ParameterIn;
//import io.swagger.v3.oas.annotations.media.Schema;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.web.PageableDefault;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/api/v1/souscripteurs")
//@RequiredArgsConstructor
//@Tag(name = "Souscripteurs", description = "Gestion des souscripteurs")
//public class SouscripteurController {
//
//    private final SouscripteurService souscripteurService;
//
//    @PostMapping
//    @PreAuthorize("hasAuthority('CREATE_SOUSCRIPTEUR')")
//    @Operation(summary = "Créer un souscripteur", description = "Permet de créer un souscripteur (Personne physique ou morale)")
//    public ResponseEntity<ApiResponse<SouscripteurResponse>> createSouscripteur(@Valid @RequestBody SouscripteurCreateRequest request) {
//        SouscripteurResponse response = souscripteurService.createSouscripteur(request);
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .body(ApiResponse.success(response, "Souscripteur créé avec succès"));
//    }
//
//    @GetMapping
//    @PreAuthorize("hasAuthority('READ_SOUSCRIPTEUR')")
//    @Operation(
//            summary = "Lister les souscripteurs",
//            description = "Récupère une liste paginée des souscripteurs avec tri."
//    )
//    @Parameters({
//            @Parameter(
//                    name = "page",
//                    in = ParameterIn.QUERY,
//                    description = "Index de la page (commence à 0)",
//                    schema = @Schema(type = "integer", defaultValue = "0")
//            ),
//            @Parameter(
//                    name = "size",
//                    in = ParameterIn.QUERY,
//                    description = "Nombre d'éléments par page",
//                    schema = @Schema(type = "integer", defaultValue = "20")
//            ),
//            @Parameter(
//                    name = "sort",
//                    in = ParameterIn.QUERY,
//                    description = "Critère de tri au format `propriété,direction` (ex: `createdAt,desc` ou `nom,asc`)",
//                    schema = @Schema(type = "string", defaultValue = "createdAt,desc")
//            )
//    })
//    public ResponseEntity<ApiResponse<Page<SouscripteurResponse>>> getAllSouscripteurs(
//            @Parameter(hidden = true) @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
//        Page<SouscripteurResponse> response = souscripteurService.getAllSouscripteurs(pageable);
//        return ResponseEntity.ok(ApiResponse.success(response, "Liste des souscripteurs récupérée"));
//    }
//
//    @GetMapping("/{id}")
//    @PreAuthorize("hasAuthority('READ_SOUSCRIPTEUR')")
//    @Operation(summary = "Obtenir un souscripteur par ID", description = "Retourne les détails d'un souscripteur à partir de son identifiant UUID")
//    public ResponseEntity<ApiResponse<SouscripteurResponse>> getSouscripteurById(@PathVariable UUID id) {
//        SouscripteurResponse response = souscripteurService.getSouscripteurById(id);
//        return ResponseEntity.ok(ApiResponse.success(response, "Détails du souscripteur"));
//    }
//
//    @PutMapping("/{id}")
//    @PreAuthorize("hasAuthority('UPDATE_SOUSCRIPTEUR')")
//    @Operation(summary = "Modifier un souscripteur", description = "Met à jour les informations et ayants droit d'un souscripteur")
//    public ResponseEntity<ApiResponse<SouscripteurResponse>> updateSouscripteur(
//            @PathVariable UUID id,
//            @Valid @RequestBody SouscripteurUpdateRequest request) {
//        SouscripteurResponse response = souscripteurService.updateSouscripteur(id, request);
//        return ResponseEntity.ok(ApiResponse.success(response, "Souscripteur mis à jour avec succès"));
//    }
//
//    @DeleteMapping("/{id}")
//    @PreAuthorize("hasAuthority('DELETE_SOUSCRIPTEUR')")
//    @Operation(summary = "Supprimer un souscripteur", description = "Supprime un souscripteur à partir de son identifiant UUID")
//    public ResponseEntity<ApiResponse<Void>> deleteSouscripteur(@PathVariable UUID id) {
//        souscripteurService.deleteSouscripteur(id);
//        return ResponseEntity.ok(ApiResponse.success(null, "Souscripteur supprimé avec succès"));
//    }
//}

package cd.elshaddai.sysgs.souscription.controllers;

import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.souscription.dtos.requests.SouscripteurCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.requests.SouscripteurUpdateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.SouscripteurResponse;
import cd.elshaddai.sysgs.souscription.service.SouscripteurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/souscripteurs")
@RequiredArgsConstructor
@Tag(name = "Souscripteurs", description = "Gestion des souscripteurs")
public class SouscripteurController {

    private final SouscripteurService souscripteurService;

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_SOUSCRIPTEUR')")
    @Operation(summary = "Créer un souscripteur", description = "Permet de créer un souscripteur (Personne physique ou morale)")
    public ResponseEntity<ApiResponse<SouscripteurResponse>> createSouscripteur(@Valid @RequestBody SouscripteurCreateRequest request) {
        SouscripteurResponse response = souscripteurService.createSouscripteur(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Souscripteur créé avec succès"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('READ_SOUSCRIPTEUR')")
    @Operation(
            summary = "Lister les souscripteurs",
            description = "Récupère une liste paginée des souscripteurs avec tri."
    )
    @Parameters({
            @Parameter(
                    name = "page",
                    in = ParameterIn.QUERY,
                    description = "Index de la page (commence à 0)",
                    schema = @Schema(type = "integer", defaultValue = "0")
            ),
            @Parameter(
                    name = "size",
                    in = ParameterIn.QUERY,
                    description = "Nombre d'éléments par page",
                    schema = @Schema(type = "integer", defaultValue = "20")
            ),
            @Parameter(
                    name = "sort",
                    in = ParameterIn.QUERY,
                    description = "Critère de tri au format `propriété,direction` (ex: `createdAt,desc` ou `nom,asc`)",
                    schema = @Schema(type = "string", defaultValue = "createdAt,desc")
            ),
            @Parameter(
                    name = "includeArchived",
                    in = ParameterIn.QUERY,
                    description = "Inclure les souscripteurs archivés",
                    schema = @Schema(type = "boolean", defaultValue = "false")
            )
    })
    public ResponseEntity<ApiResponse<Page<SouscripteurResponse>>> getAllSouscripteurs(
            @Parameter(hidden = true) @PageableDefault(size = 20, sort = "createdAt") Pageable pageable,
            @RequestParam(defaultValue = "false") boolean includeArchived) {
        Page<SouscripteurResponse> response = souscripteurService.getAllSouscripteurs(pageable, includeArchived);
        return ResponseEntity.ok(ApiResponse.success(response, "Liste des souscripteurs récupérée"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_SOUSCRIPTEUR')")
    @Operation(summary = "Obtenir un souscripteur par ID", description = "Retourne les détails d'un souscripteur à partir de son identifiant UUID")
    public ResponseEntity<ApiResponse<SouscripteurResponse>> getSouscripteurById(@PathVariable UUID id) {
        SouscripteurResponse response = souscripteurService.getSouscripteurById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Détails du souscripteur"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE_SOUSCRIPTEUR')")
    @Operation(summary = "Modifier un souscripteur", description = "Met à jour les informations et ayants droit d'un souscripteur")
    public ResponseEntity<ApiResponse<SouscripteurResponse>> updateSouscripteur(
            @PathVariable UUID id,
            @Valid @RequestBody SouscripteurUpdateRequest request) {
        SouscripteurResponse response = souscripteurService.updateSouscripteur(id, request);
        return ResponseEntity.ok(ApiResponse.success(response, "Souscripteur mis à jour avec succès"));
    }

    @PutMapping("/{id}/archive")
    @PreAuthorize("hasAuthority('DELETE_SOUSCRIPTEUR')")
    @Operation(
            summary = "Archiver logiquement un souscripteur",
            description = "Désactive/archive la fiche souscripteur sans la supprimer physiquement afin de préserver l'historique et la traçabilité."
    )
    public ResponseEntity<ApiResponse<SouscripteurResponse>> archiveSouscripteur(
            @PathVariable UUID id,
            @RequestParam(required = false) String motif) {
        SouscripteurResponse response = souscripteurService.archiveSouscripteur(id, motif);
        return ResponseEntity.ok(ApiResponse.success(response, "Souscripteur archivé avec succès"));
    }

    @PutMapping("/{id}/unarchive")
    @PreAuthorize("hasAuthority('DELETE_SOUSCRIPTEUR')")
    @Operation(
            summary = "Réactiver un souscripteur archivé",
            description = "Restaure une fiche souscripteur archivée."
    )
    public ResponseEntity<ApiResponse<SouscripteurResponse>> unarchiveSouscripteur(@PathVariable UUID id) {
        SouscripteurResponse response = souscripteurService.unarchiveSouscripteur(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Souscripteur réactivé avec succès"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DELETE_SOUSCRIPTEUR')")
    @Operation(summary = "Supprimer un souscripteur", description = "Supprime un souscripteur à partir de son identifiant UUID")
    public ResponseEntity<ApiResponse<Void>> deleteSouscripteur(@PathVariable UUID id) {
        souscripteurService.deleteSouscripteur(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Souscripteur supprimé avec succès"));
    }
}