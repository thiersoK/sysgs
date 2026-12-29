//package cd.elshaddai.sysgs.user.dtos.requests; // Package pour les DTO du domaine utilisateur
//
//import cd.elshaddai.sysgs.user.enums.UserStatus; // Statut de l'utilisateur
//import jakarta.validation.constraints.*; // Annotations de validation des contraintes de champs
//import lombok.AllArgsConstructor; // Lombok constructeur complet
//import lombok.Builder; // Lombok pattern builder
//import lombok.Data; // Lombok accesseurs
//import lombok.NoArgsConstructor; // Lombok constructeur sans arguments
//
//import java.util.Set; // Collection d'ensembles
//import java.util.UUID; // Type d'identifiant unique UUID
//
//@Data // Génère automatiquement les méthodes d'accès et d'égalité
//@Builder // Implémente le design pattern Builder
//@NoArgsConstructor // Constructeur vide requis pour la désérialisation JSON
//@AllArgsConstructor // Constructeur avec tous les paramètres
//public class UserCreateRequest { // DTO utilisé pour la création d'un nouvel utilisateur dans le système
//
//    @NotBlank(message = "Le nom d'utilisateur est obligatoire.") // Obligatoire
//    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caractères.") // Taille minimale et maximale
//    @Pattern(regexp = "^[a-zA-Z0-0._-]+$", message = "Le nom d'utilisateur ne peut contenir que des lettres, chiffres, points, tirets et underscores.") // Format alphanumérique
//    private String username; // Nom d'utilisateur unique
//
//    @NotBlank(message = "Le mot de passe est obligatoire.") // Mot de passe obligatoire lors de la création
//    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères.") // Exigence de longueur minimale pour la sécurité
//    private String password; // Mot de passe en clair à chiffrer par le service
//
//    @NotBlank(message = "Le nom est obligatoire.") // Le nom de famille est obligatoire
//    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères.") // Limite de taille
//    private String nom; // Nom de famille de l'utilisateur
//
//    @NotBlank(message = "Le prénom est obligatoire.") // Le prénom est obligatoire
//    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères.") // Limite de taille
//    private String prenom; // Prénom de l'agent ou de l'administrateur
//
//    @NotBlank(message = "L'adresse e-mail est obligatoire.") // Adresse courriel obligatoire
//    @Email(message = "Format d'adresse e-mail invalide.") // Vérification de la conformité du format d'email
//    @Size(max = 150, message = "L'adresse e-mail ne doit pas dépasser 150 caractères.") // Taille maximale
//    private String email; // Adresse électronique professionnelle
//
//    @Pattern(regexp = "^\\+?[0-9\\s-]{8,20}$", message = "Format de numéro de téléphone invalide.") // Expression régulière de validation du numéro de téléphone
//    private String telephone; // Numéro de téléphone de contact
//
//    private UserStatus statut; // Statut initial du compte (ACTIF par défaut si non renseigné)
//
//    @NotEmpty(message = "Au moins un rôle doit être attribué à l'utilisateur.") // L'utilisateur doit posséder au moins un rôle
//    private Set<UUID> roleIds; // Liste des identifiants UUID des rôles à lui assigner
//} // Fin de la classe UserCreateRequest

package cd.elshaddai.sysgs.user.dtos.requests;

import cd.elshaddai.sysgs.user.enums.UserStatus;
import jakarta.validation.constraints.*;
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
public class UserCreateRequest {

    @NotBlank(message = "Le nom d'utilisateur est obligatoire.")
    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caractères.")
    @Pattern(regexp = "^[a-zA-Z0-0._-]+$", message = "Le nom d'utilisateur ne peut contenir que des lettres, chiffres, points, tirets et underscores.")
    private String username;

    @NotBlank(message = "Le mot de passe est obligatoire.")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères.")
    private String password;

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

    @NotEmpty(message = "Au moins un rôle doit être attribué à l'utilisateur.")
    private Set<UUID> roleIds; // Identifiants des rôles

    private Set<UUID> permissionIds; // 🎯 NOUVEAU : Permet de sélectionner des permissions spécifiques directes si l'architecture le permet
}