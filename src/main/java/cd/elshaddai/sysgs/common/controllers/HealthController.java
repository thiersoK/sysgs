package cd.elshaddai.sysgs.common.controllers;

import cd.elshaddai.sysgs.exceptions.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@Tag(name = "Santé", description = "Endpoint léger de vérification de disponibilité")
public class HealthController {

    @GetMapping
    @Operation(summary = "Vérifier l'état de l'API", description = "Réponse rapide sans requête DB pour sondes et vérifications")
    public ResponseEntity<ApiResponse> health() {
        Map<String, Object> payload = Map.of(
                "status", "UP",
                "service", "sysgs",
                "timestamp", Instant.now().toString()
        );
        return ResponseEntity.ok(ApiResponse.success(payload, "Service opérationnel"));
    }
}