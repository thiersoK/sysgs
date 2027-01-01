//package cd.elshaddai.sysgs.user.services.impl;
//
//import cd.elshaddai.sysgs.exceptions.DuplicateResourceException;
//import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
//import cd.elshaddai.sysgs.user.dtos.requests.PermissionCreateRequest;
//import cd.elshaddai.sysgs.user.dtos.requests.PermissionUpdateRequest;
//import cd.elshaddai.sysgs.user.dtos.responses.PermissionResponse;
//import cd.elshaddai.sysgs.user.entities.Permission;
//import cd.elshaddai.sysgs.user.mappers.PermissionMapper;
//import cd.elshaddai.sysgs.user.repositories.PermissionRepository;
//import cd.elshaddai.sysgs.user.services.PermissionService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class PermissionServiceImpl implements PermissionService {
//
//    private final PermissionRepository permissionRepository;
//    private final PermissionMapper permissionMapper;
//
//    @Override
//    @Transactional
//    public PermissionResponse createPermission(PermissionCreateRequest request) {
//        log.info("Création d'une nouvelle permission avec le code : {}", request.getCode());
//
//        String formattedCode = request.getCode().toUpperCase();
//        if (permissionRepository.existsByCode(formattedCode)) {
//            throw new DuplicateResourceException("Une permission avec le code '" + formattedCode + "' existe déjà.");
//        }
//
//        Permission permission = Permission.builder()
//                .code(formattedCode)
//                .description(request.getDescription())
//                .module(request.getModule().toUpperCase())
//                .build();
//
//        Permission savedPermission = permissionRepository.save(permission);
//        log.info("Permission créée avec succès : {}", savedPermission.getCode());
//
//        return permissionMapper.toResponse(savedPermission);
//    }
//
//    @Override
//    @Transactional
//    public PermissionResponse updatePermission(UUID id, PermissionUpdateRequest request) {
//        log.info("Mise à jour de la permission ID : {}", id);
//
//        Permission permission = permissionRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable avec l'ID : " + id));
//
//        permission.setDescription(request.getDescription());
//        permission.setModule(request.getModule().toUpperCase());
//
//        Permission updatedPermission = permissionRepository.save(permission);
//        log.info("Permission mise à jour avec succès : {}", updatedPermission.getCode());
//
//        return permissionMapper.toResponse(updatedPermission);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public PermissionResponse getPermissionById(UUID id) {
//        Permission permission = permissionRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable avec l'ID : " + id));
//        return permissionMapper.toResponse(permission);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<PermissionResponse> getAllPermissions() {
//        return permissionMapper.toResponseList(permissionRepository.findAll());
//    }
//
//    @Override
//    @Transactional
//    public void deletePermission(UUID id) {
//        log.info("Suppression de la permission ID : {}", id);
//        Permission permission = permissionRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable avec l'ID : " + id));
//
//        permissionRepository.delete(permission);
//        log.info("Permission supprimée avec succès.");
//    }
//}

package cd.elshaddai.sysgs.user.services.impl;

import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.DuplicateResourceException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.user.dtos.requests.PermissionCreateRequest;
import cd.elshaddai.sysgs.user.dtos.requests.PermissionUpdateRequest;
import cd.elshaddai.sysgs.user.dtos.responses.PermissionResponse;
import cd.elshaddai.sysgs.user.entities.Permission;
import cd.elshaddai.sysgs.user.entities.User;
import cd.elshaddai.sysgs.user.mappers.PermissionMapper;
import cd.elshaddai.sysgs.user.repositories.PermissionRepository;
import cd.elshaddai.sysgs.user.repositories.UserRepository;
import cd.elshaddai.sysgs.user.services.PermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final PermissionMapper permissionMapper;

    private static final String ROLE_ADMIN_SYSTEME = "ADMINISTRATEUR_SYSTEME";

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

    private String normalizeModule(String module) {
        if (module == null || module.isBlank()) {
            throw new BusinessException("Le module de la permission est obligatoire.");
        }
        return module.trim().toUpperCase(Locale.ROOT);
    }

    @Override
    @Transactional
    public PermissionResponse createPermission(PermissionCreateRequest request) {
        log.info("Création d'une nouvelle permission avec le code : {}", request.getCode());

        User actor = getAuthenticatedUser();
        if (!isUserAdminSysteme(actor)) {
            throw new AccessDeniedException("Seul l'Administrateur Système peut créer une permission.");
        }

        String formattedCode = request.getCode().trim().toUpperCase(Locale.ROOT);
        if (permissionRepository.existsByCode(formattedCode)) {
            throw new DuplicateResourceException("Une permission avec le code '" + formattedCode + "' existe déjà.");
        }

        Permission permission = Permission.builder()
                .code(formattedCode)
                .description(request.getDescription())
                .module(normalizeModule(request.getModule()))
                .build();

        Permission savedPermission = permissionRepository.save(permission);
        log.info("Permission créée avec succès : {}", savedPermission.getCode());

        return permissionMapper.toResponse(savedPermission);
    }

    @Override
    @Transactional
    public PermissionResponse updatePermission(UUID id, PermissionUpdateRequest request) {
        log.info("Mise à jour de la permission ID : {}", id);

        User actor = getAuthenticatedUser();
        if (!isUserAdminSysteme(actor)) {
            throw new AccessDeniedException("Seul l'Administrateur Système peut modifier une permission.");
        }

        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable avec l'ID : " + id));

        permission.setDescription(request.getDescription());
        permission.setModule(normalizeModule(request.getModule()));

        Permission updatedPermission = permissionRepository.save(permission);
        log.info("Permission mise à jour avec succès : {}", updatedPermission.getCode());

        return permissionMapper.toResponse(updatedPermission);
    }

    @Override
    @Transactional(readOnly = true)
    public PermissionResponse getPermissionById(UUID id) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable avec l'ID : " + id));
        return permissionMapper.toResponse(permission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponse> getAllPermissions() {
        return permissionMapper.toResponseList(permissionRepository.findAll());
    }

    @Override
    @Transactional
    public void deletePermission(UUID id) {
        log.info("Suppression de la permission ID : {}", id);

        User actor = getAuthenticatedUser();
        if (!isUserAdminSysteme(actor)) {
            throw new AccessDeniedException("Seul l'Administrateur Système peut supprimer une permission.");
        }

        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable avec l'ID : " + id));

        try {
            permissionRepository.delete(permission);
            permissionRepository.flush();
            log.info("Permission supprimée avec succès : {}", permission.getCode());
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException(
                    "Impossible de supprimer la permission '" + permission.getCode()
                            + "' car elle est encore associée à un ou plusieurs rôles ou utilisateurs."
            );
        }
    }
}