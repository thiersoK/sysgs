///**
// * Contrôleur REST du Dashboard
// */
//
//package cd.elshaddai.sysgs.dashboard.controllers;
//
//import cd.elshaddai.sysgs.common.dto.ApiResponse;
//import cd.elshaddai.sysgs.dashboard.services.DashboardService;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/v1/dashboard")
//@RequiredArgsConstructor
//@Tag(name = "Tableau de Bord Décisionnel (BI)", description = "Endpoints de restitution des indicateurs clés de performance et de pilotage stratégique")
//public class DashboardController {
//
//    private final DashboardService dashboardService;
//
//    @GetMapping
//    @PreAuthorize("hasAuthority('READ_REPORT') or hasRole('ADMINISTRATEUR')")
//    @Operation(summary = "Récupérer les KPIs globaux du projet SYS-GS (CA Engagé, CA Encaissé, Taux de Recouvrement)")
//    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardData() {
//        Map<String, Object> kpis = dashboardService.getDashboardKpis();
//        return ResponseEntity.ok(ApiResponse.success(kpis, "Indicateurs du tableau de bord récupérés avec succès"));
//    }
//
//    @PostMapping("/refresh-view")
//    @PreAuthorize("hasRole('ADMINISTRATEUR')")
//    @Operation(summary = "Rafraîchir manuellement la vue matérialisée BI")
//    public ResponseEntity<ApiResponse<Void>> refreshDashboardView() {
//        dashboardService.refreshMaterializedView();
//        return ResponseEntity.ok(ApiResponse.success(null, "Vue matérialisée du dashboard rafraîchie avec succès"));
//    }
//}

package cd.elshaddai.sysgs.dashboard.controllers;

import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.dashboard.dtos.responses.DashboardKpiResponse;
import cd.elshaddai.sysgs.dashboard.services.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Tableau de Bord Décisionnel (BI)", description = "Endpoints de restitution des indicateurs clés de performance et de pilotage stratégique")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    //@PreAuthorize("hasAuthority('READ_REPORT') or hasRole('ADMINISTRATEUR') hasRole('AGENT_CAISSIER')")
    @Operation(summary = "Récupérer les KPIs globaux du projet SYS-GS (CA Engagé, CA Encaissé, Taux de Recouvrement)")
    public ResponseEntity<ApiResponse<DashboardKpiResponse>> getDashboardData() {
        DashboardKpiResponse kpis = dashboardService.getDashboardKpis();
        return ResponseEntity.ok(ApiResponse.success(kpis, "Indicateurs du tableau de bord récupérés avec succès"));
    }

    @PostMapping("/refresh-view")
    //@PreAuthorize("hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Rafraîchir manuellement la vue matérialisée BI")
    public ResponseEntity<ApiResponse<Void>> refreshDashboardView() {
        dashboardService.refreshMaterializedView();
        return ResponseEntity.ok(ApiResponse.success(null, "Vue matérialisée du dashboard rafraîchie avec succès"));
    }
}