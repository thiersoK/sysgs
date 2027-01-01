// package cd.elshaddai.sysgs.user.mappers; // Package contenant le convertisseur/mapper utilisateur

// import cd.elshaddai.sysgs.user.entities.Permission; // Entité Permission
// import cd.elshaddai.sysgs.user.entities.Role; // Entité Role
// import cd.elshaddai.sysgs.user.entities.User; // Entité User
// import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse; // DTO RoleResponse
// import cd.elshaddai.sysgs.user.dtos.responses.UserResponse; // DTO UserResponse
// import lombok.RequiredArgsConstructor;
// import org.springframework.stereotype.Component; // Composant Spring

// import java.util.Collections;
// import java.util.stream.Collectors; // Utilitaires des flux de conversion Java

// @Component // Composant injectable géré par le conteneur Spring
// @RequiredArgsConstructor // Génère un constructeur avec les champs "final" pour l'injection de dépendances
// public class UserMapper { // Mapper pour transformer les entités JPA du module Utilisateur en DTOs de réponse API

//     private final RoleMapper roleMapper; // Injection du RoleMapper pour gérer la conversion des rôles

//     public UserResponse toResponse(User user) { // Conversion d'une entité User en DTO UserResponse
//         if (user == null) { // Vérification de la non-nullité de l'instance
//             return null; // Retourne null si l'entité source est nulle
//         } // Fin de vérification

//         return UserResponse.builder() // Démarrage de la construction du DTO UserResponse
//                 .id(user.getId()) // Copie de l'identifiant UUID
//                 .username(user.getUsername()) // Copie du nom d'utilisateur
//                 .nom(user.getNom()) // Copie du nom de famille
//                 .prenom(user.getPrenom()) // Copie du prénom
//                 .email(user.getEmail()) // Copie de l'adresse email
//                 .telephone(user.getTelephone()) // Copie du téléphone
//                 .statut(user.getStatut()) // Copie de l'état du statut
//                 .derniereConnexion(user.getDerniereConnexion()) // Copie de la date de dernière connexion
//                 .dateCreation(user.getDateCreation()) // Copie de la date de création
//                 .dateModification(user.getDateModification()) // Copie de la date de modification
// //                .roles(user.getRoles().stream() // Transformation de chaque rôle en RoleResponse
// //                        .map(this::toRoleResponse) // Appel de la méthode de mappage des rôles
// //                        .collect(Collectors.toSet())) // Collecte sous forme d'ensemble Set
//                 // Traitement sécurisé de la liste des rôles avec délégation au RoleMapper
//                 .roles(user.getRoles() != null // Vérifie que la liste des rôles n'est pas nulle
//                         ? user.getRoles().stream() // Ouvre un flux sur les rôles de l'utilisateur
//                         .map(roleMapper::toResponse) // Délègue la conversion de chaque Role au RoleMapper injecté
//                         .collect(Collectors.toSet()) // Collecte les résultats sous forme de Set<RoleResponse>
//                         : Collections.emptySet()) // Retourne un Set vide si la liste des rôles est nulle (évite une NullPointerException)
//                 .build(); // Construction finale de l'objet UserResponse
//     } // Fin toResponse

// //    public RoleResponse toRoleResponse(Role role) { // Conversion d'une entité Role en DTO RoleResponse
// //        if (role == null) { // Vérification de la non-nullité du rôle
// //            return null; // Retourne null si le rôle source est nul
// //        } // Fin de vérification
// //
// //        return RoleResponse.builder() // Démarrage de la construction du DTO RoleResponse
// //                .id(role.getId()) // Copie de l'identifiant du rôle
// //                .code(role.getCode()) // Copie du code du rôle
// //                .libelle(role.getLibelle()) // Copie du libellé
// //                .description(role.getDescription()) // Copie de la description
// //                .permissions(role.getPermissions().stream() // Extraction et mappage de l'ensemble des permissions
// //                        .map(Permission::getCode) // Récupération uniquement du code de chaque permission
// //                        .collect(Collectors.toSet())) // Collecte sous forme d'ensemble de chaînes
// //                .build(); // Retour du DTO de rôle construit
// //    } // Fin toRoleResponse
// } // Fin de la classe UserMapper

package cd.elshaddai.sysgs.user.mappers;

import cd.elshaddai.sysgs.user.dtos.responses.UserResponse;
import cd.elshaddai.sysgs.user.entities.Permission;
import cd.elshaddai.sysgs.user.entities.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final RoleMapper roleMapper;

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .telephone(user.getTelephone())
                .statut(user.getStatut())
                .derniereConnexion(user.getDerniereConnexion())
                .dateCreation(user.getDateCreation())
                .dateModification(user.getDateModification())
                .roles(user.getRoles() != null
                        ? user.getRoles().stream()
                        .map(roleMapper::toResponse)
                        .collect(Collectors.toSet())
                        : Collections.emptySet())
                .permissions(user.getPermissions() != null
                        ? user.getPermissions().stream()
                        .map(Permission::getCode)
                        .collect(Collectors.toSet())
                        : Collections.emptySet())        
                .build();
    }
}