package cd.elshaddai.sysgs.patrimoine.controllers;


import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.patrimoine.dtos.responses.ImportReportResponse;
import cd.elshaddai.sysgs.patrimoine.service.PatrimoineImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/patrimoine")
@RequiredArgsConstructor
public class PatrimoineImportController {

    private final PatrimoineImportService patrimoineImportService;

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('CREATE_PARCELLE')")
    public ResponseEntity<ApiResponse<ImportReportResponse>> importPatrimoineExcel(
            @RequestPart("file") MultipartFile file) {

        ImportReportResponse report = patrimoineImportService.importPatrimoineExcel(file);
        return ResponseEntity.ok(ApiResponse.success(report, "Importation des données foncières terminée."));
    }
}
