// package cd.elshaddai.sysgs.patrimoine.controllers;

// import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
// import cd.elshaddai.sysgs.patrimoine.dtos.filters.ParcelleSearchFilter;
// import cd.elshaddai.sysgs.patrimoine.dtos.requests.ParcelleCreateRequest;
// import cd.elshaddai.sysgs.patrimoine.dtos.responses.ParcelleResponse;
// import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
// import cd.elshaddai.sysgs.patrimoine.service.PatrimoineService;
// import jakarta.validation.Valid;
// import lombok.RequiredArgsConstructor;
// import org.springdoc.core.annotations.ParameterObject;
// import org.springframework.data.domain.Page;
// import org.springframework.data.domain.Pageable;
// import org.springframework.data.web.PageableDefault;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
// import org.springframework.web.bind.annotation.*;

// import java.util.UUID;

// @RestController
// @RequestMapping("/api/v1/parcelles")
// @RequiredArgsConstructor
// public class ParcelleController {

//     private final PatrimoineService patrimoineService;

//     @PostMapping
//     @PreAuthorize("hasAuthority('CREATE_PARCELLE')")
//     public ResponseEntity<ApiResponse<ParcelleResponse>> createParcelle(@Valid @RequestBody ParcelleCreateRequest request) {
//         ParcelleResponse response = patrimoineService.createParcelle(request);
//         return ResponseEntity.status(HttpStatus.CREATED)
//                 .body(ApiResponse.success(response, "Parcelle créée avec succès"));
//     }

//     @GetMapping
//     @PreAuthorize("hasAuthority('READ_PARCELLE')")
//     public ResponseEntity<ApiResponse<Page<ParcelleResponse>>> searchParcelles(
//             @ParameterObject @ModelAttribute ParcelleSearchFilter filter,
//             @ParameterObject @PageableDefault(size = 20, sort = "matricule") Pageable pageable) {
//         Page<ParcelleResponse> result = patrimoineService.searchParcelles(filter, pageable);
//         return ResponseEntity.ok(ApiResponse.success(result, "Liste des parcelles récupérée"));
//     }

//     @GetMapping("/{id}")
//     @PreAuthorize("hasAuthority('READ_PARCELLE')")
//     public ResponseEntity<ApiResponse<ParcelleResponse>> getParcelleById(@PathVariable UUID id) {
//         ParcelleResponse response = patrimoineService.getParcelleById(id);
//         return ResponseEntity.ok(ApiResponse.success(response, "Détails de la parcelle"));
//     }

//     @PatchMapping("/{id}/status")
//     @PreAuthorize("hasAuthority('UPDATE_PARCELLE')")
//     public ResponseEntity<ApiResponse<ParcelleResponse>> updateStatus(
//             @PathVariable UUID id,
//             @RequestParam ParcelleStatus targetStatus) {
//         ParcelleResponse response = patrimoineService.updateParcelleStatus(id, targetStatus);
//         return ResponseEntity.ok(ApiResponse.success(response, "Statut de la parcelle mis à jour"));
//     }
// }
package cd.elshaddai.sysgs.patrimoine.controllers;

import cd.elshaddai.sysgs.common.dtos.PageResponse;
import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.patrimoine.dtos.filters.ParcelleSearchFilter;
import cd.elshaddai.sysgs.patrimoine.dtos.requests.ParcelleCreateRequest;
import cd.elshaddai.sysgs.patrimoine.dtos.responses.ParcelleResponse;
import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import cd.elshaddai.sysgs.patrimoine.service.PatrimoineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/parcelles")
@RequiredArgsConstructor
public class ParcelleController {

    private final PatrimoineService patrimoineService;

    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_PARCELLE')")
    public ResponseEntity<ApiResponse<ParcelleResponse>> createParcelle(@Valid @RequestBody ParcelleCreateRequest request) {
        ParcelleResponse response = patrimoineService.createParcelle(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Parcelle créée avec succès"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('READ_PARCELLE') or hasRole('ADMINISTRATEUR')")
    public ResponseEntity<ApiResponse<PageResponse<ParcelleResponse>>> searchParcelles(
            @ParameterObject @ModelAttribute ParcelleSearchFilter filter,
            @ParameterObject @PageableDefault(size = 20, sort = "matricule") Pageable pageable) {
        Page<ParcelleResponse> result = patrimoineService.searchParcelles(filter, pageable);
        return ResponseEntity.ok(ApiResponse.success(PageResponse.from(result), "Liste des parcelles récupérée"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_PARCELLE')")
    public ResponseEntity<ApiResponse<ParcelleResponse>> getParcelleById(@PathVariable UUID id) {
        ParcelleResponse response = patrimoineService.getParcelleById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Détails de la parcelle"));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('UPDATE_PARCELLE')")
    public ResponseEntity<ApiResponse<ParcelleResponse>> updateStatus(
            @PathVariable UUID id,
            @RequestParam ParcelleStatus targetStatus) {
        ParcelleResponse response = patrimoineService.updateParcelleStatus(id, targetStatus);
        return ResponseEntity.ok(ApiResponse.success(response, "Statut de la parcelle mis à jour"));
    }
}