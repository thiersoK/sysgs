//package cd.elshaddai.sysgs.user.dtos.requests; // Package pour les DTO utilisateur
//
//import cd.elshaddai.sysgs.user.enums.UserStatus; // Statut utilisateur
//import jakarta.validation.constraints.Email; // Validation de format email
//import jakarta.validation.constraints.NotBlank; // Champ non vide
//import jakarta.validation.constraints.Pattern; // Masque de saisie regex
//import jakarta.validation.constraints.Size; // Contrôle des longueurs
//import lombok.AllArgsConstructor; // Constructeur complet
//import lombok.Builder; // Design pattern Builder
//import lombok.Data; // Accesseurs Lombok
//import lombok.NoArgsConstructor; // Constructeur sans paramètre
//
//import java.util.Set; // Collection de Set
//import java.util.UUID; // Type UUID
//
//@Data // Accesseurs et helpers automatiques
//@Builder // Pattern Builder
//@NoArgsConstructor // Constructeur par défaut
//@AllArgsConstructor // Constructeur complet
//public class UserUpdateRequest { // DTO utilisé pour modifier les informations d'un utilisateur existant
//
//    @NotBlank(message = "Le nom est obligatoire.") // Nom obligatoire
//    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères.") // Taille maximale
//    private String nom; // Nom de famille
//
//    @NotBlank(message = "Le prénom est obligatoire.") // Prénom obligatoire
//    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères.") // Taille maximale
//    private String prenom; // Prénom
//
//    @NotBlank(message = "L'adresse e-mail est obligatoire.") // Email obligatoire
//    @Email(message = "Format d'adresse e-mail invalide.") // Validation de format
//    @Size(max = 150, message = "L'adresse e-mail ne doit pas dépasser 150 caractères.") // Longueur max
//    private String email; // Adresse courriel
//
//    @Pattern(regexp = "^\\+?[0-9\\s-]{8,20}$", message = "Format de numéro de téléphone invalide.") // Format téléphone
//    private String telephone; // Numéro de téléphone
//
//    private UserStatus statut; // Modification éventuelle du statut (ex: passer à BLOQUE ou INACTIF)
//
//    @Size(min = 8, message = "S'il est fourni, le nouveau mot de passe doit contenir au moins 8 caractères.") // Mot de passe optionnel lors d'une mise à jour
//    private String password; // Champ de réinitialisation facultative du mot de passe
//
//    private Set<UUID> roleIds; // Mise à jour de la liste des identifiants des rôles attribués
//
//} // Fin UserUpdateRequest

package cd.elshaddai.sysgs.user.dtos.requests;

import cd.elshaddai.sysgs.user.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequest {

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères.")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire.")
    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères.")
    private String prenom;

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "Format d'adresse e-mail invalide.")
    @Size(max = 150, message = "L'adresse e-mail ne doit pas dépasser 150 caractères.")
    private String email;

    @Pattern(regexp = "^\\+?[0-9\\s-]{8,20}$", message = "Format de numéro de téléphone invalide.")
    private String telephone;

    private UserStatus statut;

    @Size(min = 8, message = "S'il est fourni, le nouveau mot de passe doit contenir au moins 8 caractères.")
    private String password;

    private Set<UUID> roleIds;

    private Set<UUID> permissionIds; // 🎯 NOUVEAU : Permet de mettre à jour la sélection de permissions directes
}