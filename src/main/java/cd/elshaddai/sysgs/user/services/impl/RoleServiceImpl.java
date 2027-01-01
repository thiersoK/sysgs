//package cd.elshaddai.sysgs.user.services.impl;
//
//import cd.elshaddai.sysgs.exceptions.DuplicateResourceException;
//import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
//import cd.elshaddai.sysgs.user.dtos.requests.RoleCreateRequest;
//import cd.elshaddai.sysgs.user.dtos.requests.RoleUpdateRequest;
//import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse;
//import cd.elshaddai.sysgs.user.entities.Permission;
//import cd.elshaddai.sysgs.user.entities.Role;
//import cd.elshaddai.sysgs.user.mappers.RoleMapper;
//import cd.elshaddai.sysgs.user.repositories.PermissionRepository;
//import cd.elshaddai.sysgs.user.repositories.RoleRepository;
//import cd.elshaddai.sysgs.user.services.RoleService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class RoleServiceImpl implements RoleService {
//
//    private final RoleRepository roleRepository;
//    private final PermissionRepository permissionRepository;
//    private final RoleMapper roleMapper;
//
//    @Override
//    @Transactional
//    public RoleResponse createRole(RoleCreateRequest request) {
//        log.info("Création d'un nouveau rôle avec le code : {}", request.getCode());
//
//        if (roleRepository.existsByCode(request.getCode().toUpperCase())) {
//            throw new DuplicateResourceException("Un rôle avec le code '" + request.getCode() + "' existe déjà.");
//        }
//
//        Set<Permission> permissions = new HashSet<>();
//        if (request.getPermissionIds() != null && !request.getPermissionIds().isEmpty()) {
//            for (UUID permId : request.getPermissionIds()) {
//                Permission permission = permissionRepository.findById(permId)
//                        .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable avec l'ID : " + permId));
//                permissions.add(permission);
//            }
//        }
//
//        Role role = Role.builder()
//                .code(request.getCode().toUpperCase())
//                .libelle(request.getLibelle())
//                .description(request.getDescription())
//                .permissions(permissions)
//                .build();
//
//        Role savedRole = roleRepository.save(role);
//        log.info("Rôle créé avec succès : {}", savedRole.getCode());
//
//        return roleMapper.toResponse(savedRole);
//    }
//
//    @Override
//    @Transactional
//    public RoleResponse updateRole(UUID id, RoleUpdateRequest request) {
//        log.info("Mise à jour du rôle ID : {}", id);
//
//        Role role = roleRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Rôle introuvable avec l'ID : " + id));
//
//        role.setLibelle(request.getLibelle());
//        role.setDescription(request.getDescription());
//
//        if (request.getPermissionIds() != null) {
//            Set<Permission> permissions = new HashSet<>();
//            for (UUID permId : request.getPermissionIds()) {
//                Permission permission = permissionRepository.findById(permId)
//                        .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable avec l'ID : " + permId));
//                permissions.add(permission);
//            }
//            role.setPermissions(permissions);
//        }
//
//        Role updatedRole = roleRepository.save(role);
//        log.info("Rôle mis à jour avec succès : {}", updatedRole.getCode());
//
//        return roleMapper.toResponse(updatedRole);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public RoleResponse getRoleById(UUID id) {
//        Role role = roleRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Rôle introuvable avec l'ID : " + id));
//        return roleMapper.toResponse(role);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<RoleResponse> getAllRoles() {
//        return roleMapper.toResponseList(roleRepository.findAll());
//    }
//
//    @Override
//    @Transactional
//    public void deleteRole(UUID id) {
//        log.info("Suppression du rôle ID : {}", id);
//        Role role = roleRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Rôle introuvable avec l'ID : " + id));
//
//        // Optionnel : Empêcher la suppression des rôles système critiques si nécessaire
//        roleRepository.delete(role);
//        log.info("Rôle supprimé avec succès.");
//    }
//}

package cd.elshaddai.sysgs.user.services.impl;

import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.DuplicateResourceException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.user.dtos.requests.RoleCreateRequest;
import cd.elshaddai.sysgs.user.dtos.requests.RoleUpdateRequest;
import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse;
import cd.elshaddai.sysgs.user.entities.Permission;
import cd.elshaddai.sysgs.user.entities.Role;
import cd.elshaddai.sysgs.user.entities.User;
import cd.elshaddai.sysgs.user.mappers.RoleMapper;
import cd.elshaddai.sysgs.user.repositories.PermissionRepository;
import cd.elshaddai.sysgs.user.repositories.RoleRepository;
import cd.elshaddai.sysgs.user.repositories.UserRepository;
import cd.elshaddai.sysgs.user.services.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final RoleMapper roleMapper;

    private static final String ROLE_ADMIN_SYSTEME = "ADMINISTRATEUR_SYSTEME";
    private static final Set<String> PROTECTED_ROLES = Set.of("ADMINISTRATEUR_SYSTEME", "ADMINISTRATEUR");

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AccessDeniedException("Aucun utilisateur authentifié trouvé dans le contexte de sécurité.");
        }
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur authentifié introuvable : " + username));
    }

    private boolean isUserAdminSysteme(User user) {
        return user.getRoles() != null && user.getRoles().stream()
                .anyMatch(role -> role.getCode() != null && ROLE_ADMIN_SYSTEME.equalsIgnoreCase(role.getCode()));
    }

    private Set<String> getEffectivePermissionCodes(User actor) {
        Set<String> codes = new HashSet<>();
        if (actor.getPermissions() != null) {
            actor.getPermissions().forEach(p -> {
                if (p.getCode() != null) {
                    codes.add(p.getCode().trim().toUpperCase(Locale.ROOT));
                }
            });
        }
        if (actor.getRoles() != null) {
            actor.getRoles().forEach(r -> {
                if (r.getPermissions() != null) {
                    r.getPermissions().forEach(p -> {
                        if (p.getCode() != null) {
                            codes.add(p.getCode().trim().toUpperCase(Locale.ROOT));
                        }
                    });
                }
            });
        }
        return codes;
    }

    private Set<Permission> resolveAndValidatePermissions(User actor, Set<UUID> permissionIds) {
        Set<Permission> permissions = new HashSet<>();
        if (permissionIds == null || permissionIds.isEmpty()) {
            return permissions;
        }

        boolean actorIsAdminSysteme = isUserAdminSysteme(actor);
        Set<String> actorPermissions = actorIsAdminSysteme ? Set.of() : getEffectivePermissionCodes(actor);

        for (UUID permId : permissionIds) {
            Permission permission = permissionRepository.findById(permId)
                    .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable avec l'ID : " + permId));

            String code = permission.getCode().trim().toUpperCase(Locale.ROOT);
            if (!actorIsAdminSysteme && !actorPermissions.contains(code)) {
                throw new AccessDeniedException("Impossible d'associer une permission que vous ne détenez pas : " + code);
            }

            permissions.add(permission);
        }
        return permissions;
    }

    @Override
    @Transactional
    public RoleResponse createRole(RoleCreateRequest request) {
        log.info("Création d'un nouveau rôle avec le code : {}", request.getCode());

        User actor = getAuthenticatedUser();
        String formattedCode = request.getCode().trim().toUpperCase(Locale.ROOT);

        if (ROLE_ADMIN_SYSTEME.equals(formattedCode) && !isUserAdminSysteme(actor)) {
            throw new AccessDeniedException("Seul l'Administrateur Système peut créer le rôle Administrateur Système.");
        }

        if (roleRepository.existsByCode(formattedCode)) {
            throw new DuplicateResourceException("Un rôle avec le code '" + formattedCode + "' existe déjà.");
        }

        Set<Permission> permissions = resolveAndValidatePermissions(actor, request.getPermissionIds());

        Role role = Role.builder()
                .code(formattedCode)
                .libelle(request.getLibelle())
                .description(request.getDescription())
                .permissions(permissions)
                .build();

        Role savedRole = roleRepository.save(role);
        log.info("Rôle créé avec succès : {}", savedRole.getCode());

        return roleMapper.toResponse(savedRole);
    }

    @Override
    @Transactional
    public RoleResponse updateRole(UUID id, RoleUpdateRequest request) {
        log.info("Mise à jour du rôle ID : {}", id);

        User actor = getAuthenticatedUser();
        boolean actorIsAdminSysteme = isUserAdminSysteme(actor);

        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle introuvable avec l'ID : " + id));

        String roleCode = role.getCode().trim().toUpperCase(Locale.ROOT);
        if (ROLE_ADMIN_SYSTEME.equals(roleCode) && !actorIsAdminSysteme) {
            throw new AccessDeniedException("Vous n'avez pas l'autorisation de modifier le rôle Administrateur Système.");
        }

        role.setLibelle(request.getLibelle());
        role.setDescription(request.getDescription());

        if (request.getPermissionIds() != null) {
            Set<Permission> permissions = resolveAndValidatePermissions(actor, request.getPermissionIds());
            role.setPermissions(permissions);
        }

        Role updatedRole = roleRepository.save(role);
        log.info("Rôle mis à jour avec succès : {}", updatedRole.getCode());

        return roleMapper.toResponse(updatedRole);
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponse getRoleById(UUID id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle introuvable avec l'ID : " + id));
        return roleMapper.toResponse(role);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> getAllRoles() {
        return roleMapper.toResponseList(roleRepository.findAll());
    }

    @Override
    @Transactional
    public void deleteRole(UUID id) {
        log.info("Suppression du rôle ID : {}", id);

        User actor = getAuthenticatedUser();
        boolean actorIsAdminSysteme = isUserAdminSysteme(actor);

        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle introuvable avec l'ID : " + id));

        String roleCode = role.getCode().trim().toUpperCase(Locale.ROOT);
        if (PROTECTED_ROLES.contains(roleCode)) {
            throw new BusinessException("La suppression du rôle système critique '" + roleCode + "' est interdite.");
        }

        if (!actorIsAdminSysteme) {
            throw new AccessDeniedException("Seul l'Administrateur Système peut supprimer un rôle.");
        }

        try {
            roleRepository.delete(role);
            roleRepository.flush();
            log.info("Rôle supprimé avec succès : {}", roleCode);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException(
                    "Impossible de supprimer le rôle '" + roleCode + "' car il est encore attribué à des utilisateurs."
            );
        }
    }
}