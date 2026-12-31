/**
 * Contrôleur REST d'Audit
 */

package cd.elshaddai.sysgs.audit.controllers;

import cd.elshaddai.sysgs.audit.entities.AuditTrail;
import cd.elshaddai.sysgs.audit.repositories.AuditTrailRepository;
import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/audit-trail")
@RequiredArgsConstructor
@Tag(name = "Journal d'Audit (Audit Trail)", description = "Consultation sécurisée et immuable des traces d'activité système")
public class AuditController {

    private final AuditTrailRepository auditTrailRepository;

    @GetMapping
    //@PreAuthorize("hasAuthority('READ_AUDIT') or hasRole('ADMINISTRATEUR')")
    @PreAuthorize("hasAnyAuthority('READ_AUDIT_TRAIL', 'ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR') or hasAnyRole('ADMINISTRATEUR_SYSTEME', 'ADMINISTRATEUR')")
    @Operation(summary = "Consulter le journal d'audit avec pagination et filtres")
    public ResponseEntity<ApiResponse<Page<AuditTrail>>> getAuditLogs(
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String entite,
            Pageable pageable) {

        Page<AuditTrail> page;
        if (username != null && !username.isEmpty() && entite != null && !entite.isEmpty()) {
            page = auditTrailRepository.findByUsernameContainingIgnoreCaseAndEntite(username, entite, pageable);
        } else if (username != null && !username.isEmpty()) {
            page = auditTrailRepository.findByUsernameContainingIgnoreCase(username, pageable);
        } else if (entite != null && !entite.isEmpty()) {
            page = auditTrailRepository.findByEntite(entite, pageable);
        } else {
            page = auditTrailRepository.findAll(pageable);
        }

        return ResponseEntity.ok(ApiResponse.success(page, "Journal d'audit récupéré avec succès"));
    }
}