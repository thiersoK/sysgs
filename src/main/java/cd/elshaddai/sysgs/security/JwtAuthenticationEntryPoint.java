package cd.elshaddai.sysgs.security; // Package du module de securite

import com.fasterxml.jackson.databind.ObjectMapper; // Mapper JSON de la bibliotheque Jackson
import jakarta.servlet.ServletException; // Exception de servlet
import jakarta.servlet.http.HttpServletRequest; // Objet requete HTTP
import jakarta.servlet.http.HttpServletResponse; // Objet reponse HTTP
import lombok.extern.slf4j.Slf4j; // Generation du logger
import org.springframework.http.MediaType; // Constantes des types MIME Spring
import org.springframework.security.core.AuthenticationException; // Exception d'authentification Spring Security
import org.springframework.security.web.AuthenticationEntryPoint; // Interface de gestion des erreurs 401 d'accès non authentifié
import org.springframework.stereotype.Component; // Composant Spring

import java.io.IOException; // Exception d'entree/sortie
import java.time.LocalDateTime; // Type de date et heure local
import java.util.HashMap; // Map clé-valeur standard
import java.util.Map; // Interface Map

@Component // Composant gere par Spring IoC
@Slf4j // Generateur de logger
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint { // Gestionnaire d'interception d'acces non autorise (HTTP 401)

    @Override // Redefinition de la methode d'interception des exceptions d'authentification
    public void commence( // Declenchee lorsqu'un utilisateur tente d'acceder a une ressource protegee sans jeton valide
                          HttpServletRequest request, // Requete HTTP
                          HttpServletResponse response, // Reponse HTTP
                          AuthenticationException authException // Exception levee par Spring Security
    ) throws IOException, ServletException { // Exceptions d'I/O et Servlet
        log.error("Erreur d'accès non autorisé : {}", authException.getMessage()); // Inscription de l'incident dans les logs système

        response.setContentType(MediaType.APPLICATION_JSON_VALUE); // Configuration du header de reponse au format JSON
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // Attribution du statut HTTP 401 Unauthorized

        Map<String, Object> body = new HashMap<>(); // Creation du corps de reponse d'erreur sous forme de Map
        body.put("status", HttpServletResponse.SC_UNAUTHORIZED); // Statut numérique 401
        body.put("code", "UNAUTHORIZED"); // Code d'erreur metier
        body.put("message", "Accès non autorisé : Vous devez être authentifié pour accéder à cette ressource."); // Message d'erreur
        body.put("path", request.getServletPath()); // Chemin d'URL demande
        body.put("timestamp", LocalDateTime.now().toString()); // Horodatage précis de l'incident

        ObjectMapper mapper = new ObjectMapper(); // Instanciation du convertisseur JSON Jackson
        mapper.writeValue(response.getOutputStream(), body); // Ecriture du corps d'erreur JSON dans le flux de sortie HTTP
    } // Fin commence
} // Fin JwtAuthenticationEntryPoint
