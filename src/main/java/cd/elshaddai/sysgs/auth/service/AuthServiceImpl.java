package cd.elshaddai.sysgs.auth.service; // Package d'implémentation du service d'authentification

import cd.elshaddai.sysgs.auth.dto.JwtResponse; // DTO de reponse JWT
import cd.elshaddai.sysgs.auth.dto.LoginRequest; // DTO de demande de connexion
import cd.elshaddai.sysgs.auth.dto.RefreshTokenRequest; // DTO de renouvellement de jeton
import cd.elshaddai.sysgs.exceptions.BusinessException; // Exception métier personnalisée
import cd.elshaddai.sysgs.exceptions.UnauthorizedOperationException; // Exception d'opération non autorisée
import cd.elshaddai.sysgs.security.CustomUserDetails; // classe CustomUserDetails
import cd.elshaddai.sysgs.security.JwtTokenProvider; // Provider JWT
import cd.elshaddai.sysgs.user.entities.User; // Entité User
import cd.elshaddai.sysgs.user.repositories.UserRepository; // Repository utilisateur
import lombok.RequiredArgsConstructor; // Constructeur d'injection automatique
import lombok.extern.slf4j.Slf4j; // Logger SLF4J
import org.springframework.security.authentication.AuthenticationManager; // Gestionnaire d'authentification Spring
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Token d'authentification Spring
import org.springframework.security.core.Authentication; // Interface d'authentification
import org.springframework.security.core.GrantedAuthority; // Interface des autorites
import org.springframework.security.core.context.SecurityContextHolder; // Contexte de sécurité Spring
import org.springframework.stereotype.Service; // Annotation Service
import org.springframework.transaction.annotation.Transactional; // Annotation de gestion de transaction

import java.time.Instant;
//import java.time.LocalDateTime; // Horodatage
import java.util.List; // Collection de liste
import java.util.stream.Collectors; // Utilitaires de conversion des flux

@Service // Composant service géré par Spring
@RequiredArgsConstructor // Injection automatique des dépendances finales
@Slf4j // Génération automatique du logger
public class AuthServiceImpl implements AuthService { // Implémentation du service d'authentification

    private final AuthenticationManager authenticationManager; // Gestionnaire principal d'authentification de Spring Security
    private final JwtTokenProvider tokenProvider; // Composant pour créer et lire les jetons JWT
    private final UserRepository userRepository; // Dépôt d'accès aux utilisateurs pour la mise à jour des statistiques de connexion

    @Override // Implémentation de la fonction de connexion
    @Transactional // Transaction SQL pour enregistrer l'horodatage de dernière connexion
    public JwtResponse login(LoginRequest loginRequest) { // Traitement de l'authentification
        log.info("Tentative de connexion pour l'identifiant : {}", loginRequest.getUsernameOrEmail()); // Journalisation du début de connexion

        Authentication authentication = authenticationManager.authenticate( // Effectue la vérification des identifiants (login + mot de passe)
                new UsernamePasswordAuthenticationToken( // Création du jeton non authentifié
                        loginRequest.getUsernameOrEmail(), // Identifiant ou e-mail saisi
                        loginRequest.getPassword() // Mot de passe en clair saisi
                ) // Fin de création du token
        ); // Exécution du processus de vérification

        SecurityContextHolder.getContext().setAuthentication(authentication); // Injection de l'authentification validée dans le contexte
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal(); // Récupération des informations de l'utilisateur principal

        String accessToken = tokenProvider.generateAccessToken(authentication); // Génération du jeton JWT principal
        String refreshToken = tokenProvider.generateRefreshToken(userDetails.getUsername()); // Génération du jeton de rafraîchissement

        User user = userRepository.findById(userDetails.getId()) // Récupération de l'utilisateur depuis la base pour mise à jour
                .orElseThrow(() -> new BusinessException("Utilisateur non trouvé")); // Exception si introuvable

        user.setDerniereConnexion(Instant.now()); // Mise à jour de la date et de l'heure de dernière connexion réussie
        userRepository.save(user); // Sauvegarde de la date de connexion modifiée en base de données

        List<String> roles = userDetails.getAuthorities().stream() // Extraction de la liste des rôles
                .map(GrantedAuthority::getAuthority) // Conversion des autorités en chaînes de caractères
                .filter(auth -> auth.startsWith("ROLE_")) // Filtrage pour ne conserver que les rôles qui possèdent le préfixe ROLE_
                .map(auth -> auth.replace("ROLE_", "")) // Nettoyage du préfixe pour le frontend
                .collect(Collectors.toList()); // Collecte sous forme de liste

        List<String> permissions = userDetails.getAuthorities().stream() // Extraction de la liste des permissions métiers
                .map(GrantedAuthority::getAuthority) // Conversion en chaîne de caractères
                .filter(auth -> !auth.startsWith("ROLE_")) // Exclut les rôles pour garder uniquement les permissions granulaires
                .collect(Collectors.toList()); // Collecte sous forme de liste de chaînes

        log.info("Connexion réussie pour l'utilisateur : {}", userDetails.getUsername()); // Log du succès

        return JwtResponse.builder() // Construction du DTO de réponse JWT
                .token(accessToken) // Attribution du jeton d'accès
                .refreshToken(refreshToken) // Attribution du jeton de rafraîchissement
                .id(userDetails.getId()) // Attribution du UUID
                .username(userDetails.getUsername()) // Attribution du nom d'utilisateur
                .email(userDetails.getEmail()) // Attribution de l'e-mail
                .nom(userDetails.getNom()) // Attribution du nom
                .prenom(userDetails.getPrenom()) // Attribution du prénom
                .roles(roles) // Attribution des rôles
                .permissions(permissions) // Attribution des permissions
                .build(); // Construction finale du DTO
    } // Fin de la méthode login

    @Override // Implémentation du rafraîchissement du jeton d'accès
    @Transactional(readOnly = true) // Opération en lecture seule
    public JwtResponse refreshToken(RefreshTokenRequest refreshTokenRequest) { // Traitement du renouvellement du JWT
        String requestRefreshToken = refreshTokenRequest.getRefreshToken(); // Extrait le refresh token de la requête

        if (!tokenProvider.validateToken(requestRefreshToken)) { // Vérifie la validité technique et temporelle du refresh token
            throw new UnauthorizedOperationException("Le jeton de rafraîchissement est expiré ou invalide."); // Exception si jeton corrompu
        } // Fin vérification

        String username = tokenProvider.getUsernameFromToken(requestRefreshToken); // Extraction du nom d'utilisateur contenu dans le jeton
        User user = userRepository.findByUsername(username) // Recherche de l'utilisateur actif correspondant
                .orElseThrow(() -> new BusinessException("Utilisateur non trouvé pour le jeton fourni.")); // Exception si inexistant

        CustomUserDetails userDetails = CustomUserDetails.build(user); // Reconstruction du CustomUserDetails
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken( // Recréation du token d'authentification
                userDetails, null, userDetails.getAuthorities() // Charge les autorisations de l'utilisateur
        ); // Fin de la création du token d'authentification

        String newAccessToken = tokenProvider.generateAccessToken(authentication); // Génération du nouveau jeton d'accès
        String newRefreshToken = tokenProvider.generateRefreshToken(username); // Génération d'un nouveau jeton de rafraîchissement

        List<String> roles = userDetails.getAuthorities().stream() // Récupération des rôles de l'utilisateur
                .map(GrantedAuthority::getAuthority) // Mappage en texte
                .filter(auth -> auth.startsWith("ROLE_")) // Filtrage des rôles
                .map(auth -> auth.replace("ROLE_", "")) // Suppression du préfixe ROLE_
                .collect(Collectors.toList()); // Conversion en liste

        List<String> permissions = userDetails.getAuthorities().stream() // Récupération des permissions
                .map(GrantedAuthority::getAuthority) // Mappage en texte
                .filter(auth -> !auth.startsWith("ROLE_")) // Conservation des permissions
                .collect(Collectors.toList()); // Conversion en liste

        return JwtResponse.builder() // Construction du DTO de réponse rafraîchi
                .token(newAccessToken) // Nouveau token d'accès
                .refreshToken(newRefreshToken) // Nouveau token de rafraîchissement
                .id(user.getId()) // Identifiant UUID
                .username(user.getUsername()) // Nom d'utilisateur
                .email(user.getEmail()) // Adresse email
                .nom(user.getNom()) // Nom de famille
                .prenom(user.getPrenom()) // Prénom
                .roles(roles) // Liste des rôles
                .permissions(permissions) // Liste des permissions
                .build(); // Retour du DTO construit
    } // Fin de la méthode refreshToken
} // Fin de la classe AuthServiceImpl
