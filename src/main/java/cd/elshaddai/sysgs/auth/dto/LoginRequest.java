package cd.elshaddai.sysgs.auth.dto; // Package pour les DTO d'authentification

import jakarta.validation.constraints.NotBlank; // Annotation d'interdiction de valeur vide
import lombok.AllArgsConstructor; // Constructeur complet
import lombok.Data; // Generation des accesseurs et methodes usuelles
import lombok.NoArgsConstructor; // Constructeur sans arguments

@Data // Génère les getters, setters, toString, equals et hashCode
@NoArgsConstructor // Constructeur par défaut sans argument
@AllArgsConstructor // Constructeur avec tous les champs
public class LoginRequest { // DTO transporte lors d'une tentative de connexion

    @NotBlank(message = "Le nom d'utilisateur ou l'email est obligatoire.") // Validation : le champ ne doit pas etre nul ni vide
    private String usernameOrEmail; // Contient soit le login, soit l'adresse mail de l'utilisateur

    @NotBlank(message = "Le mot de passe est obligatoire.") // Validation : le champ mot de passe est obligatoire
    private String password; // Contient le mot de passe en clair fourni lors de la connexion
} // Fin de la classe LoginRequest
