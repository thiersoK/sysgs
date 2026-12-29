//package cd.elshaddai.sysgs.finance.controllers;
//
//import cd.elshaddai.sysgs.finance.dtos.responses.PaymentAllocationResponse;
//import cd.elshaddai.sysgs.finance.repositories.PaymentAllocationRepository;
//import io.swagger.v3.oas.annotations.Operation;
//import io.swagger.v3.oas.annotations.tags.Tag;
//import lombok.RequiredArgsConstructor;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/api/v1/allocations")
//@RequiredArgsConstructor
//@Tag(name = "Gestion des Imputations", description = "Endpoints de consultation des imputations de paiements sur les échéances")
//public class PaymentAllocationController {
//
//    private final PaymentAllocationRepository allocationRepository;
//
//    @GetMapping("/paiement/{paiementId}")
//    @PreAuthorize("hasAuthority('READ_PAIEMENT') or hasRole('ADMINISTRATEUR')")
//    @Operation(summary = "Obtenir les imputations réalisées pour un paiement")
//    public ResponseEntity<List<PaymentAllocationResponse>> getAllocationsByPaiement(@PathVariable UUID paiementId) {
//        List<PaymentAllocationResponse> response = allocationRepository.findByPaiementId(paiementId).stream()
//                .map(alloc -> PaymentAllocationResponse.builder()
//                        .id(alloc.getId())
//                        .paiementId(alloc.getPaiement().getId())
//                        .referenceRecu(alloc.getPaiement().getReferenceRecu())
//                        .installmentId(alloc.getInstallment().getId())
//                        .numeroEcheance(alloc.getInstallment().getNumeroEcheance())
//                        .montantAlloue(alloc.getMontantAlloue())
//                        .dateAllocation(alloc.getDateAllocation())
//                        .build())
//                .toList();
//
//        return ResponseEntity.ok(response);
//    }
//}

package cd.elshaddai.sysgs.finance.controllers;

import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import cd.elshaddai.sysgs.finance.dtos.responses.PaymentAllocationResponse;
import cd.elshaddai.sysgs.finance.mappers.PaymentAllocationMapper;
import cd.elshaddai.sysgs.finance.repositories.PaymentAllocationRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/allocations")
@RequiredArgsConstructor
@Tag(name = "Gestion des Imputations", description = "Endpoints de consultation des imputations de paiements sur les échéances")
public class PaymentAllocationController {

    private final PaymentAllocationRepository allocationRepository;
    private final PaymentAllocationMapper allocationMapper; // 1. Injection du mapper

    @GetMapping("/paiement/{paiementId}")
    @PreAuthorize("hasAuthority('READ_PAIEMENT') or hasRole('ADMINISTRATEUR')")
    @Operation(summary = "Obtenir les imputations réalisées pour un paiement")
    public ResponseEntity<ApiResponse<List<PaymentAllocationResponse>>> getAllocationsByPaiement(@PathVariable UUID paiementId) {
        List<PaymentAllocationResponse> response = allocationRepository.findByPaiementId(paiementId).stream()
                .map(allocationMapper::toResponse) // 2. Utilisation propre du mapper ici
                .toList();

        return ResponseEntity.ok(ApiResponse.success(response, "Allocations récupérées avec succès"));
    }
}