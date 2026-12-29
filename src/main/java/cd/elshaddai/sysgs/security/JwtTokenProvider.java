package cd.elshaddai.sysgs.security; // Package contenant les services liés à la sécurité JWT

import io.jsonwebtoken.*; // Importation de toutes les interfaces et classes de la bibliothèque io.jsonwebtoken JJWT
import io.jsonwebtoken.io.Decoders; // Importation des décodeurs de chaînes de la librairie JJWT
import io.jsonwebtoken.security.Keys; // Importation des utilitaires de génération de clés cryptographiques
import lombok.extern.slf4j.Slf4j; // Annotation Lombok pour générer le logger SLF4J
import org.springframework.beans.factory.annotation.Value; // Annotation Spring pour injecter des valeurs du fichier yml
import org.springframework.security.core.Authentication; // Interface Spring Security représentant un utilisateur authentifié
import org.springframework.security.core.GrantedAuthority; // Interface pour récupérer les autorités Spring
import org.springframework.stereotype.Component; // Annotation marquant la classe comme composant Spring Injectable

import javax.crypto.SecretKey; // Classe Java pour représenter la clé secrète de chiffrement
import java.util.Date; // Classe Java standard pour la gestion des dates de validité
import java.util.stream.Collectors; // Classe d'utilitaire Stream Collector pour formater les chaînes

@Component // Classe gérée par le conteneur Spring IoC
@Slf4j // Logger d'événements
public class JwtTokenProvider { // Composant chargé de la génération, extraction et validation des jetons JWT

    @Value("${app.jwt.secret}") // Clé de signature secrète injectée ou valeur par défaut sécurisée
    private String jwtSecret; // Variable stockant le secret de chiffrement

    @Value("${app.jwt.expiration}") // Durée de validité du jeton d'accès (par défaut 24h = 86400000 ms)
    private long jwtExpirationMs; // Variable de temps d'expiration du JWT

    @Value("${app.jwt.refresh-expiration-ms:604800000}") // Durée de validité du jeton de rafraîchissement (7 jours par défaut)
    private long refreshExpirationMs; // Durée de validité du refresh token

    private SecretKey getSigningKey() { // Méthode privée pour construire la clé cryptographique de signature HMAC
        byte[] keyBytes = Decoders.BASE64.decode(this.jwtSecret); // Décodage de la clé secrète encodée en Base64
        return Keys.hmacShaKeyFor(keyBytes); // Génération et retour de la clé de signature HMAC-SHA
    } // Fin de la méthode getSigningKey

    public String generateAccessToken(Authentication authentication) { // Génération du jeton JWT principal d'accès
        CustomUserDetails userPrincipal = (CustomUserDetails) authentication.getPrincipal(); // Récupère l'utilisateur connecté

        Date now = new Date(); // Obtenir l'horodatage courant
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs); // Calculer la date exacte d'expiration du jeton

        String roles = userPrincipal.getAuthorities().stream() // Extraction des autorités de l'utilisateur sous forme de flux
                .map(GrantedAuthority::getAuthority) // Conversion de chaque autorité en sa représentation textuelle
                .collect(Collectors.joining(",")); // Concaténation des rôles et permissions sous forme de chaîne séparée par des virgules

        return Jwts.builder() // Démarrage du builder JJWT
                .subject(userPrincipal.getEmail()) // Définit l'email comme sujet principal du jeton (utilisé pour la recherche utilisateur)
                .claim("id", userPrincipal.getId().toString()) // Ajout de l'identifiant UUID dans les claims
                .claim("username", userPrincipal.getUsername()) // Stockage du nom d'utilisateur dans les claims
                .claim("email", userPrincipal.getEmail()) // Ajout de l'adresse courriel dans les claims
                .claim("nom", userPrincipal.getNom()) // Ajout du nom de famille dans les claims
                .claim("prenom", userPrincipal.getPrenom()) // Ajout du prénom dans les claims
                .claim("roles", roles) // Stockage des rôles et autorités de l'utilisateur
                .issuedAt(now) // Insertion de la date d'émission
                .expiration(expiryDate) // Insertion de la date d'expiration
                .signWith(getSigningKey()) // Signature du jeton avec la clé HMAC-SHA
                .compact(); // Génération de la chaîne de jeton compactée
    } // Fin de la méthode generateAccessToken

    public String generateRefreshToken(String email) { // Génération d'un jeton de rafraîchissement basé sur l'email
        Date now = new Date(); // Obtenir l'instant courant
        Date expiryDate = new Date(now.getTime() + refreshExpirationMs); // Date d'expiration du refresh token

        return Jwts.builder() // Démarrage du builder de jeton
                .subject(email) // Identification du titulaire du jeton par son adresse email
                .issuedAt(now) // Date de création du jeton de rafraîchissement
                .expiration(expiryDate) // Expiration du jeton de rafraîchissement
                .signWith(getSigningKey()) // Signature du refresh token
                .compact(); // Finalisation et encodage du jeton sous forme de chaîne JWT
    } // Fin generateRefreshToken

    public String getUsernameFromToken(String token) { // Extraction du sujet (email) depuis un token JWT
        Claims claims = Jwts.parser() // Initialisation du parser de jetons
                .verifyWith(getSigningKey()) // Vérification de la signature avec la clé cryptographique
                .build() // Construction du parser
                .parseSignedClaims(token) // Analyse et vérification du token signé
                .getPayload(); // Extraction de la charge utile (claims)

        return claims.getSubject(); // Obtenir et retourner la valeur du sujet (adresse email)
    } // Fin getUsernameFromToken

    public boolean validateToken(String token) { // Validation complète de la validité technique et temporelle du JWT
        try { // Bloc d'interception des exceptions lors du parse
            Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token); // Tente de décoder et valider le jeton
            return true; // Le jeton est totalement valide
        } catch (MalformedJwtException ex) { // Jeton malformé ou corrompu
            log.error("Jeton JWT invalide : {}", ex.getMessage()); // Journalisation de l'erreur
        } catch (ExpiredJwtException ex) { // Jeton dont la date de validité est dépassée
            log.error("Jeton JWT expiré : {}", ex.getMessage()); // Journalisation de l'expiration
        } catch (UnsupportedJwtException ex) { // Format de jeton non supporté
            log.error("Jeton JWT non supporté : {}", ex.getMessage()); // Journalisation du manque de support
        } catch (IllegalArgumentException ex) { // Chaîne de jeton vide ou nulle
            log.error("La chaîne de claims JWT est vide : {}", ex.getMessage()); // Journalisation de l'absence de contenu
        } // Fin du bloc d'interception
        return false; // Le jeton est déclaré invalide
    } // Fin validateToken
} // Fin de la classe JwtTokenProvider