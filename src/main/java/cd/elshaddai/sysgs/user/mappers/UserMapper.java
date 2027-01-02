// package cd.elshaddai.sysgs.user.mappers;

// import cd.elshaddai.sysgs.user.dtos.responses.UserResponse;
// import cd.elshaddai.sysgs.user.entities.Permission;
// import cd.elshaddai.sysgs.user.entities.User;
// import lombok.RequiredArgsConstructor;
// import org.springframework.stereotype.Component;

// import java.util.Collections;
// import java.util.stream.Collectors;

// @Component
// @RequiredArgsConstructor
// public class UserMapper {

//     private final RoleMapper roleMapper;

//     public UserResponse toResponse(User user) {
//         if (user == null) {
//             return null;
//         }

//         return UserResponse.builder()
//                 .id(user.getId())
//                 .username(user.getUsername())
//                 .nom(user.getNom())
//                 .prenom(user.getPrenom())
//                 .email(user.getEmail())
//                 .telephone(user.getTelephone())
//                 .statut(user.getStatut())
//                 .derniereConnexion(user.getDerniereConnexion())
//                 .dateCreation(user.getDateCreation())
//                 .dateModification(user.getDateModification())
//                 .roles(user.getRoles() != null
//                         ? user.getRoles().stream()
//                         .map(roleMapper::toResponse)
//                         .collect(Collectors.toSet())
//                         : Collections.emptySet())
//                 .permissions(user.getPermissions() != null
//                         ? user.getPermissions().stream()
//                         .map(Permission::getCode)
//                         .collect(Collectors.toSet())
//                         : Collections.emptySet())        
//                 .build();
//     }
// }

package cd.elshaddai.sysgs.user.mappers;

import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse;
import cd.elshaddai.sysgs.user.dtos.responses.UserResponse;
import cd.elshaddai.sysgs.user.entities.Permission;
import cd.elshaddai.sysgs.user.entities.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final RoleMapper roleMapper;

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        Set<RoleResponse> roles = user.getRoles() != null
                ? user.getRoles().stream()
                .filter(Objects::nonNull)
                .map(roleMapper::toResponse)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet())
                : Collections.emptySet();

        Set<String> permissions = user.getPermissions() != null
                ? user.getPermissions().stream()
                .filter(Objects::nonNull)
                .map(Permission::getCode)
                .filter(code -> code != null && !code.isBlank())
                .collect(Collectors.toSet())
                : Collections.emptySet();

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
                .roles(roles)
                .permissions(permissions)
                .build();
    }
}