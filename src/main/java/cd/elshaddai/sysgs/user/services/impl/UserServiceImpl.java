//package cd.elshaddai.sysgs.user.services.impl;
//
//import cd.elshaddai.sysgs.exceptions.BusinessException;
//import cd.elshaddai.sysgs.exceptions.DuplicateResourceException;
//import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
//import cd.elshaddai.sysgs.user.dtos.requests.ChangePasswordRequest;
//import cd.elshaddai.sysgs.user.entities.Permission;
//import cd.elshaddai.sysgs.user.entities.Role;
//import cd.elshaddai.sysgs.user.entities.User;
//import cd.elshaddai.sysgs.user.enums.UserStatus;
//import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse;
//import cd.elshaddai.sysgs.user.dtos.requests.UserCreateRequest;
//import cd.elshaddai.sysgs.user.dtos.responses.UserResponse;
//import cd.elshaddai.sysgs.user.dtos.requests.UserUpdateRequest;
//import cd.elshaddai.sysgs.user.mappers.RoleMapper;
//import cd.elshaddai.sysgs.user.mappers.UserMapper;
//import cd.elshaddai.sysgs.user.repositories.PermissionRepository;
//import cd.elshaddai.sysgs.user.repositories.RoleRepository;
//import cd.elshaddai.sysgs.user.repositories.UserRepository;
//import cd.elshaddai.sysgs.user.services.UserService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class UserServiceImpl implements UserService {
//
//    private final UserRepository userRepository;
//    private final RoleRepository roleRepository;
//    private final PermissionRepository permissionRepository;
//    private final UserMapper userMapper;
//    private final RoleMapper roleMapper;
//    private final PasswordEncoder passwordEncoder;
//
//    // Constantes des codes de rôles métier
//    private static final String ROLE_ADMIN_SYSTEME = "ADMINISTRATEUR_SYSTEME";
//    private static final String ROLE_ADMIN = "ADMINISTRATEUR";
//
//    /**
//     * Récupère l'utilisateur actuellement authentifié dans le contexte de sécurité Spring.
//     */
//    private User getAuthenticatedUser() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication == null || !authentication.isAuthenticated()) {
//            throw new BusinessException("Aucun utilisateur authentifié trouvé dans le contexte de sécurité.");
//        }
//        String username = authentication.getName();
//        return userRepository.findByUsername(username)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur authentifié introuvable : " + username));
//    }
//
//    /**
//     * Vérifie si l'utilisateur connecté possède le rôle Administrateur Système.
//     */
//    private boolean isUserAdminSysteme(User user) {
//        return user.getRoles().stream()
//                .anyMatch(role -> ROLE_ADMIN_SYSTEME.equalsIgnoreCase(role.getCode()));
//    }
//
//    @Override
//    @Transactional
//    public UserResponse createUser(UserCreateRequest createRequest) {
//        log.info("Création d'un nouvel utilisateur avec le nom d'utilisateur : {}", createRequest.getUsername());
//
//        User currentUser = getAuthenticatedUser();
//        boolean isAdminSysteme = isUserAdminSysteme(currentUser);
//
//        if (userRepository.existsByUsername(createRequest.getUsername())) {
//            throw new DuplicateResourceException("Un utilisateur avec le nom d'utilisateur '" + createRequest.getUsername() + "' existe déjà.");
//        }
//
//        if (userRepository.existsByEmail(createRequest.getEmail())) {
//            throw new DuplicateResourceException("Un utilisateur avec l'adresse e-mail '" + createRequest.getEmail() + "' existe déjà.");
//        }
//
//        // 1. Traitement, validation et sécurisation des rôles selon la hiérarchie
//        Set<Role> roles = new HashSet<>();
//        if (createRequest.getRoleIds() != null && !createRequest.getRoleIds().isEmpty()) {
//            for (UUID roleId : createRequest.getRoleIds()) {
//                Role role = roleRepository.findById(roleId)
//                        .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé avec l'identifiant : " + roleId));
//
//                String roleCode = role.getCode().toUpperCase();
//
//                // RÈGLE : Seul l'administrateur système peut attribuer le rôle ADMIN_SYSTEME (interdit pour tous les autres)
//                if (ROLE_ADMIN_SYSTEME.equals(roleCode)) {
//                    throw new BusinessException("Le rôle Administrateur Système est strictement réservé et ne peut pas être attribué.");
//                }
//
//                // RÈGLE : Si l'utilisateur connecté est un ADMIN classique (pas ADMIN_SYSTEME), il ne peut pas attribuer le rôle ADMIN
//                if (!isAdminSysteme && ROLE_ADMIN.equals(roleCode)) {
//                    throw new BusinessException("Un administrateur classique n'a pas l'autorisation d'attribuer le rôle Administrateur.");
//                }
//
//                roles.add(role);
//            }
//        } else {
//            throw new BusinessException("Au moins un rôle doit être attribué à l'utilisateur lors de sa création.");
//        }
//
//        // 2. Traitement et sélection optionnelle des permissions directes
//        Set<Permission> permissions = new HashSet<>();
//        if (createRequest.getPermissionIds() != null && !createRequest.getPermissionIds().isEmpty()) {
//            for (UUID permId : createRequest.getPermissionIds()) {
//                Permission permission = permissionRepository.findById(permId)
//                        .orElseThrow(() -> new ResourceNotFoundException("Permission non trouvée avec l'identifiant : " + permId));
//                permissions.add(permission);
//            }
//        }
//
//        User user = User.builder()
//                .username(createRequest.getUsername())
//                .password(passwordEncoder.encode(createRequest.getPassword()))
//                .nom(createRequest.getNom())
//                .prenom(createRequest.getPrenom())
//                .email(createRequest.getEmail())
//                .telephone(createRequest.getTelephone())
//                .statut(createRequest.getStatut() != null ? createRequest.getStatut() : UserStatus.ACTIF)
//                .roles(roles)
//                .permissions(permissions)
//                .build();
//
//        User savedUser = userRepository.save(user);
//        log.info("Utilisateur créé avec succès avec l'ID : {}", savedUser.getId());
//
//        return userMapper.toResponse(savedUser);
//    }
//
//    @Override
//    @Transactional
//    public UserResponse updateUser(UUID id, UserUpdateRequest updateRequest) {
//        log.info("Mise à jour de l'utilisateur avec l'ID : {}", id);
//
//        User currentUser = getAuthenticatedUser();
//        boolean isAdminSysteme = isUserAdminSysteme(currentUser);
//
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + id));
//
//        if (!user.getEmail().equalsIgnoreCase(updateRequest.getEmail()) && userRepository.existsByEmail(updateRequest.getEmail())) {
//            throw new DuplicateResourceException("L'adresse e-mail '" + updateRequest.getEmail() + "' est déjà utilisée par un autre utilisateur.");
//        }
//
//        user.setNom(updateRequest.getNom());
//        user.setPrenom(updateRequest.getPrenom());
//        user.setEmail(updateRequest.getEmail());
//        user.setTelephone(updateRequest.getTelephone());
//
//        if (updateRequest.getStatut() != null) {
//            user.setStatut(updateRequest.getStatut());
//        }
//
//        if (updateRequest.getPassword() != null && !updateRequest.getPassword().isBlank()) {
//            user.setPassword(passwordEncoder.encode(updateRequest.getPassword()));
//        }
//
//        // Mise à jour sécurisée des rôles
//        if (updateRequest.getRoleIds() != null && !updateRequest.getRoleIds().isEmpty()) {
//            Set<Role> newRoles = new HashSet<>();
//            for (UUID roleId : updateRequest.getRoleIds()) {
//                Role role = roleRepository.findById(roleId)
//                        .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé avec l'ID : " + roleId));
//
//                String roleCode = role.getCode().toUpperCase();
//
//                if (ROLE_ADMIN_SYSTEME.equals(roleCode)) {
//                    throw new BusinessException("L'attribution du rôle Administrateur Système est interdite.");
//                }
//
//                if (!isAdminSysteme && ROLE_ADMIN.equals(roleCode)) {
//                    throw new BusinessException("Un administrateur classique ne peut pas attribuer ou élever un compte au rôle Administrateur.");
//                }
//
//                newRoles.add(role);
//            }
//            user.setRoles(newRoles);
//        }
//
//        // Mise à jour des permissions directes
//        if (updateRequest.getPermissionIds() != null) {
//            Set<Permission> newPermissions = new HashSet<>();
//            for (UUID permId : updateRequest.getPermissionIds()) {
//                Permission permission = permissionRepository.findById(permId)
//                        .orElseThrow(() -> new ResourceNotFoundException("Permission non trouvée avec l'ID : " + permId));
//                newPermissions.add(permission);
//            }
//            user.setPermissions(newPermissions);
//        }
//
//        User updatedUser = userRepository.save(user);
//        log.info("Utilisateur mis à jour avec succès : {}", updatedUser.getUsername());
//
//        return userMapper.toResponse(updatedUser);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public UserResponse getUserById(UUID id) {
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + id));
//        return userMapper.toResponse(user);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public UserResponse getUserByUsername(String username) {
//        User user = userRepository.findByUsername(username)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec le nom d'utilisateur : " + username));
//        return userMapper.toResponse(user);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public Page<UserResponse> getAllUsers(Pageable pageable) {
//        return userRepository.findAll(pageable)
//                .map(userMapper::toResponse);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public Page<UserResponse> getUsersByStatut(UserStatus statut, Pageable pageable) {
//        return userRepository.findByStatut(statut, pageable)
//                .map(userMapper::toResponse);
//    }
//
//    @Override
//    @Transactional
//    public void changeUserStatus(UUID id, UserStatus newStatus) {
//        log.info("Changement de statut pour l'utilisateur ID : {} vers {}", id, newStatus);
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + id));
//        user.setStatut(newStatus);
//        userRepository.save(user);
//    }
//
//    @Override
//    @Transactional
//    public void deleteUser(UUID id) {
//        log.info("Demande de suppression de l'utilisateur avec l'ID : {}", id);
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + id));
//        user.setStatut(UserStatus.INACTIF);
//        userRepository.save(user);
//        log.info("Compte utilisateur désactivé avec succès pour l'ID : {}", id);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<RoleResponse> getAllRoles() {
//        return roleRepository.findAll().stream()
//                .map(roleMapper::toResponse)
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    @Transactional
//    public void changePassword(UUID userId, ChangePasswordRequest request) {
//        log.info("Demande de changement de mot de passe pour l'utilisateur ID : {}", userId);
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + userId));
//
//        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
//            throw new BusinessException("L'ancien mot de passe saisi est incorrect.");
//        }
//
//        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
//            throw new BusinessException("Le nouveau mot de passe doit être différent de l'ancien mot de passe.");
//        }
//
//        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
//        userRepository.save(user);
//        log.info("Mot de passe modifié avec succès pour l'utilisateur ID : {}", userId);
//    }
//
//    @Override
//    @Transactional
//    public void resetPasswordByAdmin(UUID userId, String newPassword) {
//        log.info("Réinitialisation administrative du mot de passe pour l'utilisateur ID : {}", userId);
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + userId));
//
//        user.setPassword(passwordEncoder.encode(newPassword));
//        userRepository.save(user);
//        log.info("Mot de passe réinitialisé avec succès par l'administrateur pour l'utilisateur ID : {}", userId);
//    }
//}

//package cd.elshaddai.sysgs.user.services.impl;
//
//import cd.elshaddai.sysgs.exceptions.BusinessException;
//import cd.elshaddai.sysgs.exceptions.DuplicateResourceException;
//import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
//import cd.elshaddai.sysgs.user.dtos.requests.ChangePasswordRequest;
//import cd.elshaddai.sysgs.user.dtos.requests.UserCreateRequest;
//import cd.elshaddai.sysgs.user.dtos.requests.UserUpdateRequest;
//import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse;
//import cd.elshaddai.sysgs.user.dtos.responses.UserResponse;
//import cd.elshaddai.sysgs.user.entities.Permission;
//import cd.elshaddai.sysgs.user.entities.Role;
//import cd.elshaddai.sysgs.user.entities.User;
//import cd.elshaddai.sysgs.user.enums.UserStatus;
//import cd.elshaddai.sysgs.user.mappers.RoleMapper;
//import cd.elshaddai.sysgs.user.mappers.UserMapper;
//import cd.elshaddai.sysgs.user.repositories.PermissionRepository;
//import cd.elshaddai.sysgs.user.repositories.RoleRepository;
//import cd.elshaddai.sysgs.user.repositories.UserRepository;
//import cd.elshaddai.sysgs.user.services.UserService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.security.authentication.AnonymousAuthenticationToken;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class UserServiceImpl implements UserService {
//
//    private final UserRepository userRepository;
//    private final RoleRepository roleRepository;
//    private final PermissionRepository permissionRepository;
//    private final UserMapper userMapper;
//    private final RoleMapper roleMapper;
//    private final PasswordEncoder passwordEncoder;
//
//    private static final String ROLE_ADMIN_SYSTEME = "ADMINISTRATEUR_SYSTEME";
//    private static final String ROLE_ADMIN = "ADMINISTRATEUR";
//
//    private User getAuthenticatedUser() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        if (authentication == null
//                || !authentication.isAuthenticated()
//                || authentication instanceof AnonymousAuthenticationToken) {
//            throw new BusinessException("Aucun utilisateur authentifié trouvé dans le contexte de sécurité.");
//        }
//        String username = authentication.getName();
//        return userRepository.findByUsername(username)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur authentifié introuvable : " + username));
//    }
//
//    private boolean isUserAdminSysteme(User user) {
//        return user.getRoles() != null && user.getRoles().stream()
//                .anyMatch(role -> ROLE_ADMIN_SYSTEME.equalsIgnoreCase(role.getCode()));
//    }
//
//    private Set<String> getEffectivePermissionCodes(User actor) {
//        Set<String> codes = new HashSet<>();
//        if (actor.getPermissions() != null) {
//            actor.getPermissions().forEach(p -> codes.add(p.getCode().toUpperCase()));
//        }
//        if (actor.getRoles() != null) {
//            actor.getRoles().forEach(r -> {
//                if (r.getPermissions() != null) {
//                    r.getPermissions().forEach(p -> codes.add(p.getCode().toUpperCase()));
//                }
//            });
//        }
//        return codes;
//    }
//
//    private Set<Role> resolveAndValidateRoles(User actor, Set<UUID> roleIds) {
//        if (roleIds == null || roleIds.isEmpty()) {
//            throw new BusinessException("Au moins un rôle doit être attribué à l'utilisateur.");
//        }
//
//        boolean actorIsAdminSysteme = isUserAdminSysteme(actor);
//        Set<Role> resolvedRoles = new HashSet<>();
//
//        for (UUID roleId : roleIds) {
//            Role role = roleRepository.findById(roleId)
//                    .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé avec l'identifiant : " + roleId));
//
//            String roleCode = role.getCode().toUpperCase();
//
//            if (ROLE_ADMIN_SYSTEME.equals(roleCode) && !actorIsAdminSysteme) {
//                throw new BusinessException("Le rôle Administrateur Système est strictement réservé à l'administrateur système.");
//            }
//
//            if (ROLE_ADMIN.equals(roleCode) && !actorIsAdminSysteme) {
//                throw new BusinessException("Un administrateur classique n'a pas l'autorisation d'attribuer le rôle Administrateur.");
//            }
//
//            resolvedRoles.add(role);
//        }
//
//        return resolvedRoles;
//    }
//
//    private Set<Permission> resolveAndValidatePermissions(User actor, Set<UUID> permissionIds) {
//        if (permissionIds == null || permissionIds.isEmpty()) {
//            return new HashSet<>();
//        }
//
//        boolean actorIsAdminSysteme = isUserAdminSysteme(actor);
//        Set<String> actorPermissions = actorIsAdminSysteme ? Set.of() : getEffectivePermissionCodes(actor);
//        Set<Permission> resolvedPermissions = new HashSet<>();
//
//        for (UUID permId : permissionIds) {
//            Permission permission = permissionRepository.findById(permId)
//                    .orElseThrow(() -> new ResourceNotFoundException("Permission non trouvée avec l'identifiant : " + permId));
//
//            String permCode = permission.getCode().toUpperCase();
//            if (!actorIsAdminSysteme && !actorPermissions.contains(permCode)) {
//                throw new BusinessException("Impossible d'attribuer une permission que vous ne détenez pas : " + permCode);
//            }
//
//            resolvedPermissions.add(permission);
//        }
//
//        return resolvedPermissions;
//    }
//
//    @Override
//    @Transactional
//    public UserResponse createUser(UserCreateRequest createRequest) {
//        log.info("Création d'un nouvel utilisateur avec le nom d'utilisateur : {}", createRequest.getUsername());
//
//        User currentUser = getAuthenticatedUser();
//
//        if (userRepository.existsByUsername(createRequest.getUsername())) {
//            throw new DuplicateResourceException("Un utilisateur avec le nom d'utilisateur '" + createRequest.getUsername() + "' existe déjà.");
//        }
//
//        if (userRepository.existsByEmail(createRequest.getEmail())) {
//            throw new DuplicateResourceException("Un utilisateur avec l'adresse e-mail '" + createRequest.getEmail() + "' existe déjà.");
//        }
//
//        Set<Role> roles = resolveAndValidateRoles(currentUser, createRequest.getRoleIds());
//        Set<Permission> permissions = resolveAndValidatePermissions(currentUser, createRequest.getPermissionIds());
//
//        User user = User.builder()
//                .username(createRequest.getUsername())
//                .password(passwordEncoder.encode(createRequest.getPassword()))
//                .nom(createRequest.getNom())
//                .prenom(createRequest.getPrenom())
//                .email(createRequest.getEmail())
//                .telephone(createRequest.getTelephone())
//                .statut(createRequest.getStatut() != null ? createRequest.getStatut() : UserStatus.ACTIF)
//                .roles(roles)
//                .permissions(permissions)
//                .build();
//
//        User savedUser = userRepository.save(user);
//        log.info("Utilisateur créé avec succès avec l'ID : {}", savedUser.getId());
//
//        return userMapper.toResponse(savedUser);
//    }
//
//    @Override
//    @Transactional
//    public UserResponse updateUser(UUID id, UserUpdateRequest updateRequest) {
//        log.info("Mise à jour de l'utilisateur avec l'ID : {}", id);
//
//        User currentUser = getAuthenticatedUser();
//        boolean actorIsAdminSysteme = isUserAdminSysteme(currentUser);
//
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + id));
//
//        if (isUserAdminSysteme(user) && !actorIsAdminSysteme) {
//            throw new BusinessException("Vous n'avez pas l'autorisation de modifier un compte Administrateur Système.");
//        }
//
//        if (!user.getEmail().equalsIgnoreCase(updateRequest.getEmail())
//                && userRepository.existsByEmail(updateRequest.getEmail())) {
//            throw new DuplicateResourceException("L'adresse e-mail '" + updateRequest.getEmail() + "' est déjà utilisée par un autre utilisateur.");
//        }
//
//        user.setNom(updateRequest.getNom());
//        user.setPrenom(updateRequest.getPrenom());
//        user.setEmail(updateRequest.getEmail());
//        user.setTelephone(updateRequest.getTelephone());
//
//        if (updateRequest.getStatut() != null) {
//            if (currentUser.getId().equals(user.getId()) && updateRequest.getStatut() != UserStatus.ACTIF) {
//                throw new BusinessException("Vous ne pouvez pas désactiver, bloquer ou suspendre votre propre compte.");
//            }
//            user.setStatut(updateRequest.getStatut());
//        }
//
//        if (updateRequest.getPassword() != null && !updateRequest.getPassword().isBlank()) {
//            user.setPassword(passwordEncoder.encode(updateRequest.getPassword()));
//        }
//
//        if (updateRequest.getRoleIds() != null && !updateRequest.getRoleIds().isEmpty()) {
//            if (currentUser.getId().equals(user.getId()) && !actorIsAdminSysteme) {
//                throw new BusinessException("Vous ne pouvez pas modifier vos propres rôles.");
//            }
//            Set<Role> newRoles = resolveAndValidateRoles(currentUser, updateRequest.getRoleIds());
//            user.setRoles(newRoles);
//        }
//
//        if (updateRequest.getPermissionIds() != null) {
//            if (currentUser.getId().equals(user.getId()) && !actorIsAdminSysteme) {
//                throw new BusinessException("Vous ne pouvez pas modifier vos propres permissions directes.");
//            }
//            Set<Permission> newPermissions = resolveAndValidatePermissions(currentUser, updateRequest.getPermissionIds());
//            user.setPermissions(newPermissions);
//        }
//
//        User updatedUser = userRepository.save(user);
//        log.info("Utilisateur mis à jour avec succès : {}", updatedUser.getUsername());
//
//        return userMapper.toResponse(updatedUser);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public UserResponse getUserById(UUID id) {
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + id));
//        return userMapper.toResponse(user);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public UserResponse getUserByUsername(String username) {
//        User user = userRepository.findByUsername(username)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec le nom d'utilisateur : " + username));
//        return userMapper.toResponse(user);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public Page<UserResponse> getAllUsers(Pageable pageable) {
//        return userRepository.findAll(pageable)
//                .map(userMapper::toResponse);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public Page<UserResponse> getUsersByStatut(UserStatus statut, Pageable pageable) {
//        return userRepository.findByStatut(statut, pageable)
//                .map(userMapper::toResponse);
//    }
//
//    @Override
//    @Transactional
//    public void changeUserStatus(UUID id, UserStatus newStatus) {
//        log.info("Changement de statut pour l'utilisateur ID : {} vers {}", id, newStatus);
//
//        User currentUser = getAuthenticatedUser();
//        boolean actorIsAdminSysteme = isUserAdminSysteme(currentUser);
//
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + id));
//
//        if (currentUser.getId().equals(user.getId()) && newStatus != UserStatus.ACTIF) {
//            throw new BusinessException("Vous ne pouvez pas désactiver, bloquer ou suspendre votre propre compte.");
//        }
//
//        if (isUserAdminSysteme(user) && !actorIsAdminSysteme) {
//            throw new BusinessException("Vous n'avez pas l'autorisation de modifier le statut d'un Administrateur Système.");
//        }
//
//        user.setStatut(newStatus);
//        userRepository.save(user);
//    }
//
//    @Override
//    @Transactional
//    public void deleteUser(UUID id) {
//        log.info("Demande de désactivation de l'utilisateur avec l'ID : {}", id);
//
//        User currentUser = getAuthenticatedUser();
//        boolean actorIsAdminSysteme = isUserAdminSysteme(currentUser);
//
//        User user = userRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + id));
//
//        if (currentUser.getId().equals(user.getId())) {
//            throw new BusinessException("Vous ne pouvez pas désactiver votre propre compte.");
//        }
//
//        if (isUserAdminSysteme(user) && !actorIsAdminSysteme) {
//            throw new BusinessException("Vous n'avez pas l'autorisation de désactiver un Administrateur Système.");
//        }
//
//        user.setStatut(UserStatus.INACTIF);
//        userRepository.save(user);
//        log.info("Compte utilisateur désactivé avec succès pour l'ID : {}", id);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<RoleResponse> getAllRoles() {
//        return roleRepository.findAll().stream()
//                .map(roleMapper::toResponse)
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    @Transactional
//    public void changePassword(UUID userId, ChangePasswordRequest request) {
//        log.info("Demande de changement de mot de passe pour l'utilisateur ID : {}", userId);
//
//        User currentUser = getAuthenticatedUser();
//        if (!currentUser.getId().equals(userId) && !isUserAdminSysteme(currentUser)) {
//            throw new BusinessException("Vous ne pouvez modifier que votre propre mot de passe.");
//        }
//
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + userId));
//
//        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
//            throw new BusinessException("L'ancien mot de passe saisi est incorrect.");
//        }
//
//        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
//            throw new BusinessException("Le nouveau mot de passe doit être différent de l'ancien mot de passe.");
//        }
//
//        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
//        userRepository.save(user);
//        log.info("Mot de passe modifié avec succès pour l'utilisateur ID : {}", userId);
//    }
//
//    @Override
//    @Transactional
//    public void resetPasswordByAdmin(UUID userId, String newPassword) {
//        log.info("Réinitialisation administrative du mot de passe pour l'utilisateur ID : {}", userId);
//
//        User currentUser = getAuthenticatedUser();
//        boolean actorIsAdminSysteme = isUserAdminSysteme(currentUser);
//
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + userId));
//
//        if (isUserAdminSysteme(user) && !actorIsAdminSysteme) {
//            throw new BusinessException("Vous n'avez pas l'autorisation de réinitialiser le mot de passe d'un Administrateur Système.");
//        }
//
//        user.setPassword(passwordEncoder.encode(newPassword));
//        userRepository.save(user);
//        log.info("Mot de passe réinitialisé avec succès par l'administrateur pour l'utilisateur ID : {}", userId);
//    }
//}

package cd.elshaddai.sysgs.user.services.impl;

import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.DuplicateResourceException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.user.dtos.requests.ChangePasswordRequest;
import cd.elshaddai.sysgs.user.dtos.requests.UserCreateRequest;
import cd.elshaddai.sysgs.user.dtos.requests.UserUpdateRequest;
import cd.elshaddai.sysgs.user.dtos.responses.RoleResponse;
import cd.elshaddai.sysgs.user.dtos.responses.UserResponse;
import cd.elshaddai.sysgs.user.entities.Permission;
import cd.elshaddai.sysgs.user.entities.Role;
import cd.elshaddai.sysgs.user.entities.User;
import cd.elshaddai.sysgs.user.enums.UserStatus;
import cd.elshaddai.sysgs.user.mappers.RoleMapper;
import cd.elshaddai.sysgs.user.mappers.UserMapper;
import cd.elshaddai.sysgs.user.repositories.PermissionRepository;
import cd.elshaddai.sysgs.user.repositories.RoleRepository;
import cd.elshaddai.sysgs.user.repositories.UserRepository;
import cd.elshaddai.sysgs.user.services.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    private static final String ROLE_ADMIN_SYSTEME = "ADMINISTRATEUR_SYSTEME";
    private static final String ROLE_ADMIN = "ADMINISTRATEUR";

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new BusinessException("Aucun utilisateur authentifié trouvé dans le contexte de sécurité.");
        }
        String username = authentication.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur authentifié introuvable : " + username));
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + id));
    }

    private boolean isUserAdminSysteme(User user) {
        return user.getRoles() != null && user.getRoles().stream()
                .filter(Objects::nonNull)
                .map(Role::getCode)
                .filter(Objects::nonNull)
                .anyMatch(code -> ROLE_ADMIN_SYSTEME.equalsIgnoreCase(code));
    }

    private void assertCanManageTargetUser(User actor, User target, String actionLabel) {
        if (isUserAdminSysteme(target) && !isUserAdminSysteme(actor)) {
            throw new BusinessException(
                    "Vous n'avez pas l'autorisation de " + actionLabel + " un compte Administrateur Système."
            );
        }
    }

    private void assertNotSelfAction(User actor, User target, String message) {
        if (actor.getId() != null && actor.getId().equals(target.getId())) {
            throw new BusinessException(message);
        }
    }

    private Set<String> getEffectivePermissionCodes(User actor) {
        Set<String> codes = new HashSet<>();
        if (actor.getPermissions() != null) {
            actor.getPermissions().stream()
                    .filter(Objects::nonNull)
                    .map(Permission::getCode)
                    .filter(Objects::nonNull)
                    .map(code -> code.toUpperCase(Locale.ROOT))
                    .forEach(codes::add);
        }
        if (actor.getRoles() != null) {
            actor.getRoles().stream()
                    .filter(Objects::nonNull)
                    .map(Role::getPermissions)
                    .filter(Objects::nonNull)
                    .flatMap(Set::stream)
                    .filter(Objects::nonNull)
                    .map(Permission::getCode)
                    .filter(Objects::nonNull)
                    .map(code -> code.toUpperCase(Locale.ROOT))
                    .forEach(codes::add);
        }
        return codes;
    }

    private Set<Role> resolveAndValidateRoles(User actor, Set<UUID> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            throw new BusinessException("Au moins un rôle doit être attribué à l'utilisateur.");
        }

        boolean actorIsAdminSysteme = isUserAdminSysteme(actor);
        Set<Role> resolvedRoles = new HashSet<>();

        for (UUID roleId : roleIds) {
            Role role = roleRepository.findById(roleId)
                    .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé avec l'identifiant : " + roleId));

            String roleCode = role.getCode() != null ? role.getCode().toUpperCase(Locale.ROOT) : "";

            if (ROLE_ADMIN_SYSTEME.equals(roleCode) && !actorIsAdminSysteme) {
                throw new BusinessException("Le rôle Administrateur Système est strictement réservé à l'administrateur système.");
            }

            if (ROLE_ADMIN.equals(roleCode) && !actorIsAdminSysteme) {
                throw new BusinessException("Seul l'administrateur système peut attribuer le rôle Administrateur.");
            }

            resolvedRoles.add(role);
        }

        return resolvedRoles;
    }

    private Set<Permission> resolveAndValidatePermissions(User actor, Set<UUID> permissionIds) {
        if (permissionIds == null || permissionIds.isEmpty()) {
            return new HashSet<>();
        }

        boolean actorIsAdminSysteme = isUserAdminSysteme(actor);
        Set<String> actorPermissions = actorIsAdminSysteme ? Set.of() : getEffectivePermissionCodes(actor);
        Set<Permission> resolvedPermissions = new HashSet<>();

        for (UUID permId : permissionIds) {
            Permission permission = permissionRepository.findById(permId)
                    .orElseThrow(() -> new ResourceNotFoundException("Permission non trouvée avec l'identifiant : " + permId));

            String permCode = permission.getCode() != null ? permission.getCode().toUpperCase(Locale.ROOT) : "";
            if (!actorIsAdminSysteme && (permCode.isBlank() || !actorPermissions.contains(permCode))) {
                throw new BusinessException("Impossible d'attribuer une permission que vous ne détenez pas : " + permCode);
            }

            resolvedPermissions.add(permission);
        }

        return resolvedPermissions;
    }

    @Override
    @Transactional
    public UserResponse createUser(UserCreateRequest createRequest) {
        log.info("Création d'un nouvel utilisateur avec le nom d'utilisateur : {}", createRequest.getUsername());

        User currentUser = getAuthenticatedUser();

        if (userRepository.existsByUsername(createRequest.getUsername())) {
            throw new DuplicateResourceException("Un utilisateur avec le nom d'utilisateur '" + createRequest.getUsername() + "' existe déjà.");
        }

        if (userRepository.existsByEmail(createRequest.getEmail())) {
            throw new DuplicateResourceException("Un utilisateur avec l'adresse e-mail '" + createRequest.getEmail() + "' existe déjà.");
        }

        Set<Role> roles = resolveAndValidateRoles(currentUser, createRequest.getRoleIds());
        Set<Permission> permissions = resolveAndValidatePermissions(currentUser, createRequest.getPermissionIds());

        User user = User.builder()
                .username(createRequest.getUsername())
                .password(passwordEncoder.encode(createRequest.getPassword()))
                .nom(createRequest.getNom())
                .prenom(createRequest.getPrenom())
                .email(createRequest.getEmail())
                .telephone(createRequest.getTelephone())
                .statut(createRequest.getStatut() != null ? createRequest.getStatut() : UserStatus.ACTIF)
                .roles(roles)
                .permissions(permissions)
                .build();

        User savedUser = userRepository.save(user);
        log.info("Utilisateur créé avec succès avec l'ID : {}", savedUser.getId());

        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional
    public UserResponse updateUser(UUID id, UserUpdateRequest updateRequest) {
        log.info("Mise à jour de l'utilisateur avec l'ID : {}", id);

        User currentUser = getAuthenticatedUser();
        boolean actorIsAdminSysteme = isUserAdminSysteme(currentUser);
        User user = findUserOrThrow(id);

        assertCanManageTargetUser(currentUser, user, "modifier");

        if (!user.getEmail().equalsIgnoreCase(updateRequest.getEmail())
                && userRepository.existsByEmail(updateRequest.getEmail())) {
            throw new DuplicateResourceException("L'adresse e-mail '" + updateRequest.getEmail() + "' est déjà utilisée par un autre utilisateur.");
        }

        user.setNom(updateRequest.getNom());
        user.setPrenom(updateRequest.getPrenom());
        user.setEmail(updateRequest.getEmail());
        user.setTelephone(updateRequest.getTelephone());

        if (updateRequest.getStatut() != null) {
            if (currentUser.getId().equals(user.getId()) && updateRequest.getStatut() != UserStatus.ACTIF) {
                throw new BusinessException("Vous ne pouvez pas désactiver, bloquer ou suspendre votre propre compte.");
            }
            user.setStatut(updateRequest.getStatut());
        }

        if (updateRequest.getPassword() != null && !updateRequest.getPassword().isBlank()) {
            boolean isSelf = currentUser.getId().equals(user.getId());
            if (!isSelf && !actorIsAdminSysteme) {
                throw new BusinessException("Seul l'administrateur système peut modifier le mot de passe d'un autre compte via la mise à jour.");
            }
            user.setPassword(passwordEncoder.encode(updateRequest.getPassword()));
        }

        if (updateRequest.getRoleIds() != null && !updateRequest.getRoleIds().isEmpty()) {
            if (currentUser.getId().equals(user.getId()) && !actorIsAdminSysteme) {
                throw new BusinessException("Vous ne pouvez pas modifier vos propres rôles.");
            }
            Set<Role> newRoles = resolveAndValidateRoles(currentUser, updateRequest.getRoleIds());
            user.setRoles(newRoles);
        }

        if (updateRequest.getPermissionIds() != null) {
            if (currentUser.getId().equals(user.getId()) && !actorIsAdminSysteme) {
                throw new BusinessException("Vous ne pouvez pas modifier vos propres permissions directes.");
            }
            Set<Permission> newPermissions = resolveAndValidatePermissions(currentUser, updateRequest.getPermissionIds());
            user.setPermissions(newPermissions);
        }

        User updatedUser = userRepository.save(user);
        log.info("Utilisateur mis à jour avec succès : {}", updatedUser.getUsername());

        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID id) {
        return userMapper.toResponse(findUserOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec le nom d'utilisateur : " + username));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(userMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getUsersByStatut(UserStatus statut, Pageable pageable) {
        return userRepository.findByStatut(statut, pageable)
                .map(userMapper::toResponse);
    }

    @Override
    @Transactional
    public void changeUserStatus(UUID id, UserStatus newStatus) {
        log.info("Changement de statut pour l'utilisateur ID : {} vers {}", id, newStatus);

        User currentUser = getAuthenticatedUser();
        User user = findUserOrThrow(id);

        if (currentUser.getId().equals(user.getId()) && newStatus != UserStatus.ACTIF) {
            throw new BusinessException("Vous ne pouvez pas désactiver, bloquer ou suspendre votre propre compte.");
        }

        assertCanManageTargetUser(currentUser, user, "modifier le statut de");

        user.setStatut(newStatus);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(UUID id) {
        log.info("Demande de désactivation (soft-disable -> INACTIF) de l'utilisateur avec l'ID : {}", id);

        User currentUser = getAuthenticatedUser();
        User user = findUserOrThrow(id);

        assertNotSelfAction(currentUser, user, "Vous ne pouvez pas désactiver votre propre compte.");
        assertCanManageTargetUser(currentUser, user, "désactiver");

        user.setStatut(UserStatus.INACTIF);
        userRepository.save(user);
        log.info("Compte utilisateur désactivé (INACTIF) avec succès pour l'ID : {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponse> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(roleMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request) {
        log.info("Demande de changement de mot de passe pour l'utilisateur ID : {}", userId);

        User currentUser = getAuthenticatedUser();
        if (!currentUser.getId().equals(userId)) {
            throw new BusinessException("Vous ne pouvez modifier que votre propre mot de passe via cette opération.");
        }

        User user = findUserOrThrow(userId);

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("L'ancien mot de passe saisi est incorrect.");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPassword())) {
            throw new BusinessException("Le nouveau mot de passe doit être différent de l'ancien mot de passe.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        log.info("Mot de passe modifié avec succès pour l'utilisateur ID : {}", userId);
    }

    @Override
    @Transactional
    public void resetPasswordByAdmin(UUID userId, String newPassword) {
        log.info("Réinitialisation administrative du mot de passe pour l'utilisateur ID : {}", userId);

        User currentUser = getAuthenticatedUser();
        User user = findUserOrThrow(userId);

        assertCanManageTargetUser(currentUser, user, "réinitialiser le mot de passe de");

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        log.info("Mot de passe réinitialisé avec succès par l'administrateur pour l'utilisateur ID : {}", userId);
    }
}