// package cd.elshaddai.sysgs.user.dtos.responses; // Package DTO utilisateur

// import cd.elshaddai.sysgs.user.enums.UserStatus; // Statut de l'utilisateur
// import lombok.AllArgsConstructor; // Lombok constructeur complet
// import lombok.Builder; // Lombok builder
// import lombok.Data; // Lombok getters et setters
// import lombok.NoArgsConstructor; // Lombok constructeur par défaut

// import java.time.Instant;
// import java.util.Set; // Collection Set
// import java.util.UUID; // Type UUID

// @Data // Accesseurs et méthodes usuelles
// @Builder // Pattern builder Lombok
// @NoArgsConstructor // Constructeur vide
// @AllArgsConstructor // Constructeur complet
// public class UserResponse { // DTO représentant un utilisateur complet renvoyé par les endpoints de l'API

//     private UUID id; // Identifiant unique UUID
//     private String username; // Nom d'utilisateur de connexion
//     private String nom; // Nom de famille
//     private String prenom; // Prénom
//     private String email; // Adresse courriel
//     private String telephone; // Numéro de téléphone
//     private UserStatus statut; // Statut actuel du compte utilisateur
//     private Instant derniereConnexion; // Date de dernière connexion enregistrée
//     private Instant dateCreation; // Date de création du compte
//     private Instant dateModification; // Date de dernière mise à jour du profil
//     private Set<RoleResponse> roles; // Liste détaillée des rôles attribués avec leurs permissions
// } // Fin UserResponse

package cd.elshaddai.sysgs.user.dtos.responses;

import cd.elshaddai.sysgs.user.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private UUID id;
    private String username;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private UserStatus statut;
    private Instant derniereConnexion;
    private Instant dateCreation;
    private Instant dateModification;
    private Set<RoleResponse> roles;
    private Set<String> permissions;
}