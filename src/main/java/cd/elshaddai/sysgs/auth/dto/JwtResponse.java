package cd.elshaddai.sysgs.auth.dto; // Package pour les DTO d'authentification

import lombok.AllArgsConstructor; // Lombok constructeur complet
import lombok.Builder; // Lombok pattern builder
import lombok.Data; // Lombok accesseurs
import lombok.NoArgsConstructor; // Lombok constructeur par defaut

import java.util.List; // Liste standard
import java.util.UUID; // Type UUID

@Data // Genere automatiquement les accesseurs
@Builder // Genere le pattern Builder
@NoArgsConstructor // Constructeur sans arguments
@AllArgsConstructor // Constructeur avec tous les arguments
public class JwtResponse { // DTO de reponse renvoye apres une authentification reussie

    private String token; // Jeton d'accès JWT généré
    @Builder.Default // Valeur par défaut du type de jeton
    private String type = "Bearer"; // Type de jeton HTTP (Bearer par defaut)
    private String refreshToken; // Jeton de rafraichissement JWT
    private UUID id; // Identifiant unique de l'utilisateur
    private String username; // Nom d'utilisateur
    private String email; // Adresse courriel
    private String nom; // Nom de famille de l'utilisateur
    private String prenom; // Prénom de l'utilisateur
    private List<String> roles; // Liste des rôles attribues
    private List<String> permissions; // Liste complete des codes de permissions accordées
} // Fin JwtResponse
