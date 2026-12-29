package cd.elshaddai.sysgs.souscription.controllers;


import cd.elshaddai.sysgs.souscription.dtos.requests.ContentieuxCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.ContentieuxResponse;
import cd.elshaddai.sysgs.souscription.service.ContentieuxService;
import cd.elshaddai.sysgs.souscription.service.impl.ContentieuxServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contentieux")
@RequiredArgsConstructor
public class ContentieuxController {

    private final ContentieuxServiceImpl contentieuxService;

    @PostMapping
    public ResponseEntity<ContentieuxResponse> creer(@RequestBody @Valid ContentieuxCreateRequest request) {
        return new ResponseEntity<>(contentieuxService.creerContentieux(request), HttpStatus.CREATED);
    }

    @GetMapping("/dossier/{dossierId}")
    public ResponseEntity<List<ContentieuxResponse>> listerParDossier(@PathVariable UUID dossierId) {
        return ResponseEntity.ok(contentieuxService.listerParDossier(dossierId));
    }

    /**
     * Endpoint pour télécharger la notice PDF du contentieux / mise en demeure
     */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<InputStreamResource> telechargerNoticePdf(@PathVariable("id") UUID id) {
        byte[] pdfBytes = contentieuxService.genererNoticePdf(id);

        ByteArrayInputStream bis = new ByteArrayInputStream(pdfBytes);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=Notice_Mise_En_Demeure_" + id + ".pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
    }

    /**
     * Endpoint pour résoudre un contentieux et lever la suspension du dossier associé
     */
    @PatchMapping("/{id}/resoudre")
    public ResponseEntity<Void> resoudreContentieux(@PathVariable("id") UUID id) {
        contentieuxService.resoudreContentieux(id);
        return ResponseEntity.ok().build();
    }

}
