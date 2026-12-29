package cd.elshaddai.sysgs.auth.dto; // Package DTO authentification

import jakarta.validation.constraints.NotBlank; // Annotation de validation obligatoire
import lombok.Data; // Lombok Data

@Data // Generation automatique des getters et setters
public class RefreshTokenRequest { // DTO pour demander un nouveau token d'accès a partir d'un refresh token

    @NotBlank(message = "Le jeton de rafraîchissement est obligatoire.") // Le jeton de rafraichissement est obligatoire
    private String refreshToken; // Chaine contenant le refresh token
} // Fin RefreshTokenRequest