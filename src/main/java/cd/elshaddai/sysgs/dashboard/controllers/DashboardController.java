package cd.elshaddai.sysgs.dashboard.controllers;

import cd.elshaddai.sysgs.dashboard.dtos.responses.DashboardKpiResponse;
import cd.elshaddai.sysgs.dashboard.services.DashboardService;
import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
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
    @PreAuthorize("hasAnyAuthority('READ_REPORT', 'READ_DASHBOARD', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Récupérer les KPIs globaux du projet SYS-GS (CA Engagé, CA Encaissé, Taux de Recouvrement)")
    public ResponseEntity<ApiResponse<DashboardKpiResponse>> getDashboardData() {
        DashboardKpiResponse kpis = dashboardService.getDashboardKpis();
        return ResponseEntity.ok(ApiResponse.success(kpis, "Indicateurs du tableau de bord récupérés avec succès"));
    }

    @PostMapping("/refresh-view")
    @PreAuthorize("hasAnyAuthority('REFRESH_DASHBOARD', 'ROLE_ADMINISTRATEUR', 'ROLE_ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR', 'ADMINISTRATEUR_SYSTEME') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Rafraîchir manuellement les vues matérialisées BI")
    public ResponseEntity<ApiResponse<Void>> refreshDashboardView() {
        dashboardService.refreshMaterializedView();
        return ResponseEntity.ok(ApiResponse.success(null, "Vues matérialisées du dashboard rafraîchies avec succès"));
    }
}