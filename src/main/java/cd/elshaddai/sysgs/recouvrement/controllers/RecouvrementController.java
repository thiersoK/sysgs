package cd.elshaddai.sysgs.recouvrement.controllers;

import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.recouvrement.enums.TrancheAnciennete;
import cd.elshaddai.sysgs.recouvrement.services.RecouvrementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recouvrement")
@RequiredArgsConstructor
@Tag(name = "Gestion du Recouvrement", description = "Endpoints de suivi des impayés et de la balance âgée des créances")
public class RecouvrementController {

    private final RecouvrementService recouvrementService;

    @GetMapping("/balance-agee")
    @PreAuthorize("hasAuthority('READ_FINANCE') or hasRole('ADMINISTRATEUR') or hasRole('AGENT_RECOUVREMENT')")
    @Operation(summary = "Obtenir la balance âgée des créances ventilée par ancienneté")
    public ResponseEntity<ApiResponse<Map<TrancheAnciennete, BigDecimal>>> getBalanceAgee(
            @RequestParam(required = false) UUID siteId) {
        Map<TrancheAnciennete, BigDecimal> balanceAgee = recouvrementService.calculerBalanceAgee(siteId);
        return ResponseEntity.ok(ApiResponse.success(balanceAgee, "Balance âgée récupérée avec succès"));
    }
}