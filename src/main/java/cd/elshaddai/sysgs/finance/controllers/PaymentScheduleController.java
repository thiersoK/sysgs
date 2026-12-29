package cd.elshaddai.sysgs.finance.controllers;

import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
import cd.elshaddai.sysgs.finance.service.PaymentScheduleService;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/contrats")
@RequiredArgsConstructor
@Tag(name = "Gestion des Échéanciers", description = "Endpoints de planification et de suivi des échéances de paiement")
public class PaymentScheduleController {

    private final PaymentScheduleService scheduleService;
    private final DossierSouscriptionRepository dossierRepository;

//    @PostMapping("/{dossierId}/echeancier/mensuel")
//    @PreAuthorize("hasAuthority('CREATE_CONTRAT') or hasRole('ADMINISTRATEUR')")
//    @Operation(summary = "Générer un échéancier mensuel automatique pour un dossier")
//    public ResponseEntity<ApiResponse<List<PaymentInstallment>>> genererEcheancierMensuel(
//            @PathVariable UUID dossierId,
//            @RequestParam int nombreMois,
//            @RequestParam(required = false) LocalDate datePremiereEcheance) {
//
//        DossierSouscription dossier = dossierRepository.findById(dossierId)
//                .orElseThrow(() -> new cd.elshaddai.sysgs.common.exception.ResourceNotFoundException("DossierSouscription", "id", dossierId));
//
//        List<PaymentInstallment> echeancier = scheduleService.genererEcheancierMensuel(dossier, nombreMois, datePremiereEcheance);
//        return ResponseEntity.status(HttpStatus.CREATED)
//                .body(ApiResponse.success(echeancier, "Échéancier mensuel généré avec succès"));
//    }

    @PostMapping("/{numeroDossier}/echeancier/mensuel")
    @PreAuthorize("hasAuthority('CREATE_CONTRAT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Générer un échéancier mensuel automatique pour un dossier")
    public ResponseEntity<ApiResponse<List<PaymentInstallment>>> genererEcheancierMensuel(
            @PathVariable String numeroDossier,
            @RequestParam int nombreMois,
            @RequestParam(required = false) LocalDate datePremiereEcheance) {

        DossierSouscription dossier = dossierRepository.findByNumeroDossier(numeroDossier)
                .orElseThrow(() -> new ResourceNotFoundException("DossierSouscription numero"));

        List<PaymentInstallment> echeancier = scheduleService.genererEcheancierMensuel(dossier, nombreMois, datePremiereEcheance);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(echeancier, "Échéancier mensuel généré avec succès"));
    }

//    @GetMapping("/{dossierId}/echeancier")
//    @PreAuthorize("hasAuthority('READ_FINANCE') or hasRole('ADMINISTRATEUR')")
//    @Operation(summary = "Consulter l'échéancier d'un dossier")
//    public ResponseEntity<ApiResponse<List<PaymentInstallment>>> getEcheancier(@PathVariable UUID dossierId) {
//        List<PaymentInstallment> echeancier = scheduleService.getEcheancierByDossierId(dossierId);
//        return ResponseEntity.ok(ApiResponse.success(echeancier, "Échéancier récupéré avec succès"));
//    }
    @GetMapping("/{numeroDossier}/echeancier")
    @PreAuthorize("hasAuthority('READ_FINANCE') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Consulter l'échéancier d'un dossier")
    public ResponseEntity<ApiResponse<List<PaymentInstallment>>> getEcheancier(@PathVariable String numeroDossier) {
        List<PaymentInstallment> echeancier = scheduleService.getEcheancierByNumeroDossier(numeroDossier);
        return ResponseEntity.ok(ApiResponse.success(echeancier, "Échéancier récupéré avec succès"));
    }
}