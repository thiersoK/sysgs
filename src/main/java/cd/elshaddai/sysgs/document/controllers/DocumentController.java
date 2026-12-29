package cd.elshaddai.sysgs.document.controllers;

import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.document.dtos.responses.DocumentResponse;
import cd.elshaddai.sysgs.document.entities.Document;
import cd.elshaddai.sysgs.document.service.AccountStatementPdfService;
import cd.elshaddai.sysgs.document.service.AttestationPaiementService;
import cd.elshaddai.sysgs.document.service.DocumentStorageService;
import cd.elshaddai.sysgs.document.service.SubscriptionFormPdfService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
@Tag(name = "Gestion Documentaire", description = "API pour le téléversement, le stockage et la consultation des pièces jointes et documents")
public class DocumentController {

    private final DocumentStorageService documentStorageService;
    private final SubscriptionFormPdfService subscriptionFormPdfService;
    private final AccountStatementPdfService accountStatementPdfService;
    private final AttestationPaiementService attestationPaiementService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyAuthority('CREATE_SOUSCRIPTEUR', 'UPDATE_SOUSCRIPTEUR', 'CREATE_CONTRAT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Téléverser un nouveau document", description = "Stocke le fichier physique dans Supabase Storage et enregistre ses métadonnées dans la BDD")
    public ResponseEntity<ApiResponse<DocumentResponse>> uploadDocument(
            @Parameter(description = "Fichier à téléverser", required = true)
            @RequestPart("file") MultipartFile file,
            @Parameter(description = "Type de l'entité liée (ex: SOUSCRIPTEUR, CONTRAT)", required = true)
            @RequestParam("entityType") String entityType,
            @Parameter(description = "UUID de l'entité liée", required = true)
            @RequestParam("entityId") UUID entityId,
            Principal principal) {

        String username = (principal != null) ? principal.getName() : "system";
        DocumentResponse response = documentStorageService.storeDocument(file, entityType, entityId, username);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Document téléversé avec succès"));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('READ_SOUSCRIPTEUR', 'READ_CONTRAT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Obtenir les métadonnées d'un document par son ID")
    public ResponseEntity<ApiResponse<DocumentResponse>> getDocumentMetadata(@PathVariable("id") UUID id) {
        DocumentResponse response = documentStorageService.getDocumentMetadata(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Métadonnées récupérées avec succès"));
    }

    @GetMapping("/{id}/download")
    @PreAuthorize("hasAnyAuthority('READ_SOUSCRIPTEUR', 'READ_CONTRAT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Télécharger le contenu binaire du document", description = "Récupère le fichier binaire depuis Supabase Storage et le renvoie sous forme de flux sécurisé")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable("id") UUID id) {
        Document document = documentStorageService.getDocumentEntity(id);
        byte[] content = documentStorageService.getDocumentContent(id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getFileName() + "\"")
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(content.length))
                .body(content);
    }

    @GetMapping("/entity/{entityType}/{entityId}")
    @PreAuthorize("hasAnyAuthority('READ_SOUSCRIPTEUR', 'READ_CONTRAT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Lister tous les documents associés à une entité")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getDocumentsByEntity(
            @PathVariable("entityType") String entityType,
            @PathVariable("entityId") UUID entityId) {

        List<DocumentResponse> response = documentStorageService.getDocumentsByEntity(entityType, entityId);
        return ResponseEntity.ok(ApiResponse.success(response, "Documents récupérés avec succès"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DELETE_DOCUMENT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Supprimer un document de la base et du stockage Supabase")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(@PathVariable("id") UUID id) {
        documentStorageService.deleteDocument(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Document supprimé avec succès"));
    }

//    @GetMapping("/souscription/{dossierId}/fiche")
//    @PreAuthorize("hasAuthority('READ_SOUSCRIPTION') or hasRole('ADMINISTRATEUR')")
//    @Operation(summary = "Télécharger la fiche de souscription PDF d'un dossier")
//    public ResponseEntity<byte[]> downloadFicheSouscription(@PathVariable UUID dossierId) {
//        byte[] pdfBytes = subscriptionFormPdfService.genererFicheSouscriptionPdf(dossierId);
//        return ResponseEntity.ok()
//                .contentType(MediaType.APPLICATION_PDF)
//                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Fiche_Souscription_" + dossierId + ".pdf")
//                .body(pdfBytes);
//    }

    @GetMapping("/souscription/{numeroDossier}/fiche")
    @PreAuthorize("hasAuthority('READ_SOUSCRIPTION') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Télécharger la fiche de souscription PDF d'un dossier")
    public ResponseEntity<byte[]> downloadFicheSouscription(@PathVariable String numeroDossier) {
        byte[] pdfBytes = subscriptionFormPdfService.genererFicheSouscriptionPdf(numeroDossier);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Fiche_Souscription_" + numeroDossier + ".pdf")
                .body(pdfBytes);
    }

//    @GetMapping("/contrats/{dossierId}/releve")
//    @PreAuthorize("hasAuthority('READ_FINANCE') or hasRole('ADMINISTRATEUR')")
//    @Operation(summary = "Télécharger le relevé individuel de compte PDF")
//    public ResponseEntity<byte[]> downloadReleveCompte(@PathVariable UUID dossierId) {
//        byte[] pdfBytes = accountStatementPdfService.genererReleveComptePdf(dossierId);
//        return ResponseEntity.ok()
//                .contentType(MediaType.APPLICATION_PDF)
//                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Releve_Compte_" + dossierId + ".pdf")
//                .body(pdfBytes);
//    }

    @GetMapping("/contrats/{numeroDossier}/releve")
    @PreAuthorize("hasAuthority('READ_FINANCE') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Télécharger le relevé individuel de compte PDF")
    public ResponseEntity<byte[]> downloadReleveCompte(@PathVariable String numeroDossier) {
        byte[] pdfBytes = accountStatementPdfService.genererReleveComptePdf(numeroDossier);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Releve_Compte_" + numeroDossier + ".pdf")
                .body(pdfBytes);
    }

//    @GetMapping("/contrats/{dossierId}/attestation-paiement")
//    @PreAuthorize("hasAuthority('READ_FINANCE') or hasRole('ADMINISTRATEUR')")
//    @Operation(summary = "Télécharger l'attestation de paiement complet (Protégé par garde-fou solde = 0)")
//    public ResponseEntity<byte[]> downloadAttestationPaiementComplet(@PathVariable UUID dossierId) {
//        byte[] pdfBytes = attestationPaiementService.genererAttestationPaiementCompletPdf(dossierId);
//        return ResponseEntity.ok()
//                .contentType(MediaType.APPLICATION_PDF)
//                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Attestation_Paiement_Complet_" + dossierId + ".pdf")
//                .body(pdfBytes);
//    }


    @GetMapping("/contrats/{numeroDossier}/attestation-paiement")
    @PreAuthorize("hasAuthority('READ_FINANCE') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Télécharger l'attestation de paiement complet (Protégé par garde-fou solde = 0)")
    public ResponseEntity<byte[]> downloadAttestationPaiementComplet(@PathVariable String numeroDossier) {
        byte[] pdfBytes = attestationPaiementService.genererAttestationPaiementCompletPdf(numeroDossier);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Attestation_Paiement_Complet_" + numeroDossier + ".pdf")
                .body(pdfBytes);
    }
}