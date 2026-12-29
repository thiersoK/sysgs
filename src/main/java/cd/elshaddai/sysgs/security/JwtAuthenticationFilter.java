package cd.elshaddai.sysgs.security; // Package de securite applicative

import jakarta.servlet.FilterChain; // Interface pour la chaine d'execution des filtres HTTP
import jakarta.servlet.ServletException; // Exception levee en cas d'erreur de filtre
import jakarta.servlet.http.HttpServletRequest; // Objet de requete HTTP
import jakarta.servlet.http.HttpServletResponse; // Objet de reponse HTTP
import lombok.RequiredArgsConstructor; // Annotation pour injection par constructeur
import lombok.extern.slf4j.Slf4j; // Logger SLF4J
import org.springframework.lang.NonNull; // Annotation de non-nullite
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Objet de token d'authentification Spring
import org.springframework.security.core.context.SecurityContextHolder; // Gestionnaire central du contexte de securite
import org.springframework.security.core.userdetails.UserDetails; // Interface d'utilisateur charge
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource; // Source de details de la requete
import org.springframework.stereotype.Component; // Composant Spring
import org.springframework.util.StringUtils; // Utilitaire d'analyse de chaines de caracteres
import org.springframework.web.filter.OncePerRequestFilter; // Classe abstraite garantissant une execution unique par requete

import java.io.IOException; // Exception d'entree/sortie Java

@Component // Composant gere par le conteneur Spring
@RequiredArgsConstructor // Constructeur avec arguments finals requis
@Slf4j // Logger
public class JwtAuthenticationFilter extends OncePerRequestFilter { // Filtre interceptant chaque requete HTTP entrante

    private final JwtTokenProvider tokenProvider; // Composant d'analyse du token JWT
    private final CustomUserDetailsService customUserDetailsService; // Service de chargement des utilisateurs

    @Override // Implémentation de la méthode d'interception des requêtes HTTP
    protected void doFilterInternal( // Methode d'execution interne du filtre
                                     @NonNull HttpServletRequest request, // Requete HTTP entrante
                                     @NonNull HttpServletResponse response, // Reponse HTTP sortante
                                     @NonNull FilterChain filterChain // Chaine de filtres suivants
    ) throws ServletException, IOException { // Exceptions possibles lors de la filtration
        try { // Bloc d'execution sécurisé
            String jwt = getJwtFromRequest(request); // Extraction du jeton JWT présent dans l'en-tête HTTP Authorization

            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) { // Verification de la présence et de la validite du token
                String username = tokenProvider.getUsernameFromToken(jwt); // Recupere le nom d'utilisateur contenu dans le jeton

                UserDetails userDetails = customUserDetailsService.loadUserByUsername(username); // Charge les autorites et l'utilisateur depuis la base de donnees
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken( // Cree l'objet d'authentification Spring
                        userDetails, // Utilisateur charge comme principal
                        null, // Le mot de passe n'est pas conserve en memoire
                        userDetails.getAuthorities() // Charge l'ensemble des rôles et permissions accordés
                ); // Fin creation du token d'authentification
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request)); // Attache les details IP et session de la requete HTTP

                SecurityContextHolder.getContext().setAuthentication(authentication); // Injecte l'authentification valide dans le contexte de securite global de l'application
            } // Fin du bloc de verification du jeton
        } catch (Exception ex) { // Capture de toute anomalie lors de l'authentification
            log.error("Impossible de définir l'authentification de l'utilisateur dans le contexte de sécurité : {}", ex.getMessage()); // Log de l'erreur
        } // Fin catch

        filterChain.doFilter(request, response); // Transmet la requete au filtre suivant dans la chaine Spring Security
    } // Fin de la methode doFilterInternal

    private String getJwtFromRequest(HttpServletRequest request) { // Extraire le token Bearer de l'en-tête "Authorization"
        String bearerToken = request.getHeader("Authorization"); // Lecture du header HTTP Authorization
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) { // Verifie si le header commence par "Bearer "
            return bearerToken.substring(7); // Extrait uniquement la cle JWT sans le mot-cle "Bearer "
        } // Fin de verification
        return null; // Retourne null si aucun jeton valide n'est présent dans le header
    } // Fin getJwtFromRequest
} // Fin de la classe JwtAuthenticationFilter