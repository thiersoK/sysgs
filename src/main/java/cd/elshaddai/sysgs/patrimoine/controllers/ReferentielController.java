//package cd.elshaddai.sysgs.patrimoine.controllers;
//
//import cd.elshaddai.sysgs.common.dto.ApiResponse;
//import cd.elshaddai.sysgs.patrimoine.dtos.requests.ReferentielRequests.*;
//import cd.elshaddai.sysgs.patrimoine.entities.*;
//import cd.elshaddai.sysgs.patrimoine.service.ReferentielPatrimoineService;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/api/v1/patrimoine/referentiels")
//@RequiredArgsConstructor
//public class ReferentielController {
//
//    private final ReferentielPatrimoineService service;
//
//    // --- SITES ---
//    @PostMapping("/sites")
//    @PreAuthorize("hasAuthority('CREATE_SITE')")
//    public ResponseEntity<ApiResponse<Site>> createSite(@Valid @RequestBody SiteRequest request) {
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .body(ApiResponse.success(service.createSite(request), "Site créé"));
//    }
//
//    @GetMapping("/sites")
//    @PreAuthorize("hasAuthority('READ_SITE')")
//    public ResponseEntity<ApiResponse<List<Site>>> getAllSites() {
//        return ResponseEntity.ok(ApiResponse.success(service.getAllSites(), "Liste des sites"));
//    }
//
//    // --- CONCESSIONS ---
//    @PostMapping("/concessions")
//    @PreAuthorize("hasAuthority('CREATE_CONCESSION')")
//    public ResponseEntity<ApiResponse<Concession>> createConcession(@Valid @RequestBody ConcessionRequest request) {
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .body(ApiResponse.success(service.createConcession(request), "Concession créée"));
//    }
//
//    @GetMapping("/sites/{siteId}/concessions")
//    @PreAuthorize("hasAuthority('READ_CONCESSION')")
//    public ResponseEntity<ApiResponse<List<Concession>>> getConcessionsBySite(@PathVariable UUID siteId) {
//        return ResponseEntity.ok(ApiResponse.success(service.getConcessionsBySite(siteId), "Liste des concessions"));
//    }
//
//    // --- BLOCS ---
//    @PostMapping("/blocs")
//    @PreAuthorize("hasAuthority('CREATE_BLOC')")
//    public ResponseEntity<ApiResponse<Bloc>> createBloc(@Valid @RequestBody BlocRequest request) {
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .body(ApiResponse.success(service.createBloc(request), "Bloc créé"));
//    }
//
//    @GetMapping("/concessions/{concessionId}/blocs")
//    @PreAuthorize("hasAuthority('READ_BLOC')")
//    public ResponseEntity<ApiResponse<List<Bloc>>> getBlocsByConcession(@PathVariable UUID concessionId) {
//        return ResponseEntity.ok(ApiResponse.success(service.getBlocsByConcession(concessionId), "Liste des blocs"));
//    }
//
//    // --- AVENUES ---
//    @PostMapping("/avenues")
//    @PreAuthorize("hasAuthority('CREATE_AVENUE')")
//    public ResponseEntity<ApiResponse<Avenue>> createAvenue(@Valid @RequestBody AvenueRequest request) {
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .body(ApiResponse.success(service.createAvenue(request), "Avenue créée"));
//    }
//
//    @GetMapping("/blocs/{blocId}/avenues")
//    @PreAuthorize("hasAuthority('READ_AVENUE')")
//    public ResponseEntity<ApiResponse<List<Avenue>>> getAvenuesByBloc(@PathVariable UUID blocId) {
//        return ResponseEntity.ok(ApiResponse.success(service.getAvenuesByBloc(blocId), "Liste des avenues"));
//    }
//}

package cd.elshaddai.sysgs.patrimoine.controllers;

import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.patrimoine.dtos.requests.ReferentielRequests.*;
import cd.elshaddai.sysgs.patrimoine.dtos.responses.ReferentielResponses.*;
import cd.elshaddai.sysgs.patrimoine.service.ReferentielPatrimoineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/patrimoine/referentiels")
@RequiredArgsConstructor
public class ReferentielController {

    private final ReferentielPatrimoineService service;

    // --- SITES ---
    @PostMapping("/sites")
    @PreAuthorize("hasAuthority('CREATE_SITE')")
    public ResponseEntity<ApiResponse<SiteResponse>> createSite(@Valid @RequestBody SiteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(service.createSite(request), "Site créé"));
    }

    @GetMapping("/sites")
    @PreAuthorize("hasAuthority('READ_SITE')")
    public ResponseEntity<ApiResponse<List<SiteResponse>>> getAllSites() {
        return ResponseEntity.ok(ApiResponse.success(service.getAllSites(), "Liste des sites"));
    }

    @DeleteMapping("/sites/{siteId}")
    @PreAuthorize("hasAuthority('DELETE_SITE') or hasRole('ADMINISTRATEUR')") // Ajustez l'autorité selon votre sécurité
    public ResponseEntity<ApiResponse<Void>> deleteSite(@PathVariable UUID siteId) {
        service.deleteSiteComplet(siteId);
        return ResponseEntity.ok(ApiResponse.success(null, "Site et toute sa hiérarchie supprimés avec succès"));
    }

    // --- CONCESSIONS ---
    @PostMapping("/concessions")
    @PreAuthorize("hasAuthority('CREATE_CONCESSION')")
    public ResponseEntity<ApiResponse<ConcessionResponse>> createConcession(@Valid @RequestBody ConcessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(service.createConcession(request), "Concession créée"));
    }

    @GetMapping("/sites/{siteId}/concessions")
    @PreAuthorize("hasAuthority('READ_CONCESSION')")
    public ResponseEntity<ApiResponse<List<ConcessionResponse>>> getConcessionsBySite(@PathVariable UUID siteId) {
        return ResponseEntity.ok(ApiResponse.success(service.getConcessionsBySite(siteId), "Liste des concessions"));
    }

    // --- BLOCS ---
    @PostMapping("/blocs")
    @PreAuthorize("hasAuthority('CREATE_BLOC')")
    public ResponseEntity<ApiResponse<BlocResponse>> createBloc(@Valid @RequestBody BlocRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(service.createBloc(request), "Bloc créé"));
    }

    @GetMapping("/concessions/{concessionId}/blocs")
    @PreAuthorize("hasAuthority('READ_BLOC')")
    public ResponseEntity<ApiResponse<List<BlocResponse>>> getBlocsByConcession(@PathVariable UUID concessionId) {
        return ResponseEntity.ok(ApiResponse.success(service.getBlocsByConcession(concessionId), "Liste des blocs"));
    }

    // --- AVENUES ---
    @PostMapping("/avenues")
    @PreAuthorize("hasAuthority('CREATE_AVENUE')")
    public ResponseEntity<ApiResponse<AvenueResponse>> createAvenue(@Valid @RequestBody AvenueRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(service.createAvenue(request), "Avenue créée"));
    }

    @GetMapping("/blocs/{blocId}/avenues")
    @PreAuthorize("hasAuthority('READ_AVENUE')")
    public ResponseEntity<ApiResponse<List<AvenueResponse>>> getAvenuesByBloc(@PathVariable UUID blocId) {
        return ResponseEntity.ok(ApiResponse.success(service.getAvenuesByBloc(blocId), "Liste des avenues"));
    }
}