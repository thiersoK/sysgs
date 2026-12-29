package cd.elshaddai.sysgs.auth.controller; // Package du contrôleur REST d'authentification

import cd.elshaddai.sysgs.auth.dto.JwtResponse; // DTO de réponse d'authentification
import cd.elshaddai.sysgs.auth.dto.LoginRequest; // DTO de requête de connexion
import cd.elshaddai.sysgs.auth.dto.RefreshTokenRequest; // DTO de rafraîchissement de token
import cd.elshaddai.sysgs.auth.service.AuthService; // Interface du service d'authentification
import cd.elshaddai.sysgs.exceptions.responses.ApiResponse; // Structure de réponse API standardisée
import io.swagger.v3.oas.annotations.Operation; // Annotation OpenAPI pour la description des opérations
import io.swagger.v3.oas.annotations.tags.Tag; // Annotation OpenAPI pour regrouper la documentation
import jakarta.validation.Valid; // Annotation de déclenchement de la validation des DTO
import lombok.RequiredArgsConstructor; // Génération du constructeur d'injection des dépendances
import org.springframework.http.ResponseEntity; // Wrapper de réponse HTTP Spring
import org.springframework.web.bind.annotation.*; // Annotations d'exposition REST HTTP

@RestController // Indique à Spring qu'il s'agit d'un contrôleur REST retournant directement du JSON
@RequestMapping("/api/v1/auth") // Définition du chemin de base de l'ensemble des endpoints d'authentification
@RequiredArgsConstructor // Constructeur avec arguments pour l'injection automatique du service
@Tag(name = "Authentification", description = "Endpoints d'authentification et gestion des jetons JWT") // Tag Swagger
public class AuthController { // Contrôleur gérant les fonctionnalités d'authentification

    private final AuthService authService; // Injection du service métier d'authentification

    @PostMapping("/login") // Endpoint HTTP POST pour se connecter à l'application
    @Operation(summary = "Se connecter au système", description = "Authentifie un utilisateur et retourne un jeton d'accès JWT ainsi qu'un jeton de rafraîchissement") // Documentation OpenAPI
    public ResponseEntity<ApiResponse<JwtResponse>> login(@Valid @RequestBody LoginRequest loginRequest) { // Reçoit le DTO de connexion validé
        JwtResponse jwtResponse = authService.login(loginRequest); // Exécute l'authentification auprès du service métier
        return ResponseEntity.ok(ApiResponse.success(jwtResponse, "Authentification réussie")); // Retourne une réponse HTTP 200 OK avec le DTO enveloppé
    } // Fin de la méthode login

    @PostMapping("/refresh") // Endpoint HTTP POST pour renouveler un token d'accès expiré
    @Operation(summary = "Rafraîchir le jeton JWT", description = "Génère un nouveau jeton d'accès à partir d'un jeton de rafraîchissement valide") // Documentation OpenAPI
    public ResponseEntity<ApiResponse<JwtResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) { // Reçoit le DTO de rafraîchissement validé
        JwtResponse jwtResponse = authService.refreshToken(request); // Demande le renouvellement du jeton au service
        return ResponseEntity.ok(ApiResponse.success(jwtResponse, "Jeton rafraîchi avec succès")); // Retourne le nouveau jeton enveloppé
    } // Fin de la méthode refreshToken
} // Fin du contrôleur AuthController
