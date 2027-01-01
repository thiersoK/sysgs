// package cd.elshaddai.sysgs.user.mappers;

// import cd.elshaddai.sysgs.user.entities.Permission; // Importation de l'entité Permission
// import cd.elshaddai.sysgs.user.entities.Role; // Importation de l'entité Role
// import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse; // Importation du DTO RoleResponse
// import org.springframework.stereotype.Component; // Annotation pour définir la classe comme un bean Spring

// import java.util.Collections; // Classe utilitaire pour les collections vides
// import java.util.List; // Interface List pour les collections ordonnées
// import java.util.Set; // Interface Set pour les collections sans doublons
// import java.util.stream.Collectors; // API Stream pour transformer les données

// @Component // Déclare ce mapper comme un composant injectable par Spring IoC
// public class RoleMapper { // Classe dédiée à la conversion des données de rôles

// //    public RoleResponse toResponse(Role role) { // Méthode transformant une entité Role en DTO RoleResponse
// //        if (role == null) { // Vérification de sécurité pour éviter une NullPointerException
// //            return null; // Retourne null si l'entité source n'existe pas
// //        } // Fin de la vérification
// //
// //        // Transformation de l'ensemble d'entités Permission en un ensemble de chaînes (codes)
// //        Set<String> permissionCodes = (role.getPermissions() != null) // Vérifie si la liste des permissions est initialisée
// //                ? role.getPermissions().stream() // Ouvre un flux sur les permissions du rôle
// //                .map(Permission::getCode) // Extrait uniquement l'attribut "code" de chaque permission
// //                .collect(Collectors.toSet()) // Rassemble les codes extraits dans un nouveau Set
// //                : Collections.emptySet(); // Si les permissions sont nulles, retourne un Set vide par sécurité
// //
// //        return RoleResponse.builder() // Utilisation du pattern Builder généré par Lombok sur RoleResponse
// //                .id(role.getId()) // Assigne l'identifiant UUID
// //                .code(role.getCode()) // Assigne le code fonctionnel du rôle
// //                .libelle(role.getLibelle()) // Assigne le nom d'affichage du rôle
// //                .description(role.getDescription()) // Assigne la description détaillée
// //                .permissions(permissionCodes) // Assigne l'ensemble des codes de permissions convertis précédemment
// //                .build(); // Finalise la construction et retourne l'objet RoleResponse
// //    } // Fin de la méthode toResponse

//     public RoleResponse toResponse(Role role) { // Conversion d'une entité Role en DTO RoleResponse
//         if (role == null) { // Vérification de la non-nullité du rôle
//             return null; // Retourne null si le rôle source est nul
//         } // Fin de vérification

//         return RoleResponse.builder() // Démarrage de la construction du DTO RoleResponse
//                 .id(role.getId()) // Copie de l'identifiant du rôle
//                 .code(role.getCode()) // Copie du code du rôle
//                 .libelle(role.getLibelle()) // Copie du libellé
//                 .description(role.getDescription()) // Copie de la description
//                 .permissions(role.getPermissions().stream() // Extraction et mappage de l'ensemble des permissions
//                         .map(Permission::getCode) // Récupération uniquement du code de chaque permission
//                         .collect(Collectors.toSet())) // Collecte sous forme d'ensemble de chaînes
//                 .build(); // Retour du DTO de rôle construit
//     } // Fin toRoleResponse

//     public List<RoleResponse> toResponseList(List<Role> roles) { // Méthode utilitaire pour convertir une liste complète de rôles
//         if (roles == null) { // Vérification de sécurité sur la liste entrante
//             return Collections.emptyList(); // Retourne une liste vide au lieu de null
//         } // Fin de la vérification

//         return roles.stream() // Ouvre un flux sur la liste des rôles
//                 .map(this::toResponse) // Applique la méthode toResponse à chaque élément de la liste
//                 .collect(Collectors.toList()); // Rassemble les résultats dans une nouvelle List de RoleResponse
//     } // Fin de la méthode toResponseList

// } // Fin de la classe RoleMapper

package cd.elshaddai.sysgs.user.mappers;

import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse;
import cd.elshaddai.sysgs.user.entities.Permission;
import cd.elshaddai.sysgs.user.entities.Role;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RoleMapper {

    public RoleResponse toResponse(Role role) {
        if (role == null) {
            return null;
        }

        Set<String> permissionCodes = (role.getPermissions() != null)
                ? role.getPermissions().stream()
                .map(Permission::getCode)
                .collect(Collectors.toSet())
                : Collections.emptySet();

        return RoleResponse.builder()
                .id(role.getId())
                .code(role.getCode())
                .libelle(role.getLibelle())
                .description(role.getDescription())
                .permissions(permissionCodes)
                .build();
    }

    public List<RoleResponse> toResponseList(List<Role> roles) {
        if (roles == null) {
            return Collections.emptyList();
        }

        return roles.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}