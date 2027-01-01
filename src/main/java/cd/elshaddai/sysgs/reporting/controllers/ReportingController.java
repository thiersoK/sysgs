/**
 *
 *
 */
package cd.elshaddai.sysgs.reporting.controllers;

import cd.elshaddai.sysgs.reporting.services.impl.ReportingExcelServiceImpl;
import cd.elshaddai.sysgs.reporting.services.impl.ReportingPdfServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Rapports et Exports", description = "Endpoints d'exportation des rapports d'activité (Ventes, Recouvrement, Patrimoine) en PDF et Excel")
public class ReportingController {

    private final ReportingExcelServiceImpl reportingExcelService;
    private final ReportingPdfServiceImpl reportingPdfService;

    @GetMapping("/ventes/excel")
    @PreAuthorize("hasAuthority('EXPORT_REPORT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Exporter le rapport des ventes et encaissements (avec filtres de période optionnels)")
    public ResponseEntity<byte[]> exportVentesExcel(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        byte[] excelBytes = reportingExcelService.genererRapportVentesFiltreExcel(startDate, endDate);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Rapport_Ventes.xlsx")
                .body(excelBytes);
    }

    @GetMapping("/recouvrement/excel")
    @PreAuthorize("hasAuthority('EXPORT_REPORT') or hasRole('ADMINISTRATEUR') or hasRole('AGENT_RECOUVREMENT')")
    @Operation(summary = "Exporter le rapport de la balance âgée et des arriérés au format Excel")
    public ResponseEntity<byte[]> exportRecouvrementExcel(@RequestParam(required = false) UUID siteId) {
        byte[] excelBytes = reportingExcelService.genererRapportRecouvrementExcel(siteId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Rapport_Balance_Agee.xlsx")
                .body(excelBytes);
    }

    @GetMapping("/patrimoine/excel")
    @PreAuthorize("hasAuthority('EXPORT_REPORT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Exporter l'inventaire physique et financier des parcelles par site au format Excel")
    public ResponseEntity<byte[]> exportPatrimoineExcel(@RequestParam(required = false) UUID siteId) {
        byte[] excelBytes = reportingExcelService.genererRapportPatrimoineParSiteExcel(siteId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Inventaire_Parcelles.xlsx")
                .body(excelBytes);
    }

    @GetMapping("/ventes/pdf")
    @PreAuthorize("hasAuthority('READ_REPORT') or hasAuthority('EXPORT_REPORT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Télécharger le rapport de synthèse des ventes au format PDF")
    public ResponseEntity<byte[]> exportVentesPdf() {
        byte[] pdfBytes = reportingPdfService.genererRapportVentesPdf();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Rapport_Synthese_Ventes.pdf")
                .body(pdfBytes);
    }
}