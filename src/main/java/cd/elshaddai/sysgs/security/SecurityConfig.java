//package cd.elshaddai.sysgs.security;
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.authentication.AuthenticationProvider;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
//import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//import org.springframework.web.cors.CorsConfiguration;
//import org.springframework.web.cors.CorsConfigurationSource;
//import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
//
//import java.util.Arrays;
//import java.util.List;
//
//import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;
//
//@Configuration
//@EnableWebSecurity
//@EnableMethodSecurity // Permet d'utiliser @PreAuthorize sur les méthodes
//@RequiredArgsConstructor
//public class SecurityConfig {
//
//    private static final String[] PUBLIC_URLS = {
//            "/api/v1/auth/**",            // 🔑 Login, Register, etc.
//            "/api/v1/public/**",          // 🎟️ Endpoints publics
//            "/actuator/health",           // 🩺 Health check
//            "/actuator/info",
//            "/v2/api-docs",
//            "/v3/api-docs",
//            "/v3/api-docs/**",
//            "/api-docs/**",
//            "/swagger-resources",
//            "/swagger-resources/**",
//            "/configuration/ui",
//            "/configuration/security",
//            "/swagger-ui/**",
//            "/webjars/**",
//            "/swagger-ui.html"
//    };
//
//    private final JwtAuthenticationFilter jwtAuthenticationFilter;
//    private final CustomUserDetailsService userDetailsService;
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(final HttpSecurity http) throws Exception {
//        http
//                .csrf(AbstractHttpConfigurer::disable)
//                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
//                .authorizeHttpRequests(auth -> auth
//                        // Routes publiques
//                        .requestMatchers(PUBLIC_URLS).permitAll()
//                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
//
//                        // Toutes les autres requêtes nécessitent une authentification JWT
//                        .anyRequest().authenticated()
//                )
//                .sessionManagement(session -> session.sessionCreationPolicy(STATELESS))
//                .authenticationProvider(authenticationProvider())
//                .addFilterBefore(this.jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
//
//        return http.build();
//    }
//
//    @Bean
//    public AuthenticationProvider authenticationProvider() {
//        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
//        authProvider.setPasswordEncoder(passwordEncoder());
//        return authProvider;
//    }
//
//    @Bean
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
//        return config.getAuthenticationManager();
//    }
//
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder(12); // BCrypt avec facteur 12 par sécurité
//    }
//
//    @Bean
//    public CorsConfigurationSource corsConfigurationSource() {
//        final CorsConfiguration configuration = new CorsConfiguration();
//
//        // 🏁 Autorise les origines (à affiner en production si nécessaire)
//        configuration.setAllowedOriginPatterns(List.of("*"));
//
//        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
//
//        // 🎯 En-têtes autorisés (Standard et JWT)
//        configuration.setAllowedHeaders(Arrays.asList(
//                "Authorization",
//                "Content-Type",
//                "Accept",
//                "X-Requested-With",
//                "User-Agent"
//        ));
//
//        // En-têtes exposés au client
//        configuration.setExposedHeaders(List.of("Authorization"));
//
//        configuration.setAllowCredentials(true);
//        configuration.setMaxAge(3600L); // Cache OPTIONS preflight à 1h
//
//        final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", configuration);
//
//        return source;
//    }
//}

//package cd.elshaddai.sysgs.security; // Package principal de la configuration de securite Spring Security
//
//import lombok.RequiredArgsConstructor; // Annotation Lombok pour generer le constructeur avec les dependances requises
//import org.springframework.context.annotation.Bean; // Annotation pour declarer un Bean Spring
//import org.springframework.context.annotation.Configuration; // Annotation definissant une classe de configuration Spring
//import org.springframework.security.authentication.AuthenticationManager; // Interface Spring du gestionnaire d'authentification
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider; // Fournisseur d'authentification DAO
//import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration; // Configuration de l'authentification
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; // Active l'utilisation d'annotations de securite sur les methodes (@PreAuthorize)
//import org.springframework.security.config.annotation.web.builders.HttpSecurity; // Configurateur des regles de securite HTTP
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity; // Active la securite web dans l'application
//import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer; // Permet de desactiver facilement CSRF
//import org.springframework.security.config.http.SessionCreationPolicy; // Politiques de gestion des sessions
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Algorithme de hachage de mot de passe BCrypt
//import org.springframework.security.crypto.password.PasswordEncoder; // Interface d'encodage de mot de passe
//import org.springframework.security.web.SecurityFilterChain; // Chaine de filtres de securite
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; // Filtre d'authentification standard
//import org.springframework.web.cors.CorsConfiguration; // Configuration des regles CORS
//import org.springframework.web.cors.CorsConfigurationSource; // Source de la configuration CORS
//import org.springframework.web.cors.UrlBasedCorsConfigurationSource; // Source CORS basee sur les URLs
//
//import java.util.List; // Utilitaire List
//
//@Configuration // Fichier de configuration Spring
//@EnableWebSecurity // Activation des mecanismes de securite web Spring Security
//@EnableMethodSecurity(prePostEnabled = true) // Activation des verifications de permissions fines par annotations @PreAuthorize
//@RequiredArgsConstructor // Generation du constructeur d'injection automatique
//public class SecurityConfig { // Classe centrale definissant toute la politique de securite de SYS-GS
//
//    private final CustomUserDetailsService userDetailsService; // Injection du service de chargement d'utilisateurs
//    private final JwtAuthenticationEntryPoint unauthorizedHandler; // Intercepteur des erreurs 401 d'authentification
//    private final JwtAuthenticationFilter jwtAuthenticationFilter; // Filtre de traitement des jetons JWT
//
//    @Bean // Bean du hacheur de mot de passe de l'application
//    public PasswordEncoder passwordEncoder() { // Methode de creation du bean PasswordEncoder
//        return new BCryptPasswordEncoder(12); // Emploie l'algorithme BCrypt avec un facteur de travail de 12 pour garantir une securite elevee
//    } // Fin passwordEncoder
//
//    @Bean // Bean du fournisseur d'authentification DAO
//    public DaoAuthenticationProvider authenticationProvider() { // Association entre UserDetailsService et PasswordEncoder
//        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService); // Instanciation du provider
//        //authProvider.setUserDetailsService(userDetailsService); // Injection du service de chargement utilisateur
//        authProvider.setPasswordEncoder(passwordEncoder()); // Injection du hacheur BCrypt
//        return authProvider; // Retourne le provider configure
//    } // Fin authenticationProvider
//
//    @Bean // Bean exposant le gestionnaire d'authentification global de Spring
//    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception { // Configuration globale
//        return authConfig.getAuthenticationManager(); // Obtenir l'AuthenticationManager a partir de la configuration Spring
//    } // Fin authenticationManager
//
//    @Bean // Bean principal definissant l'ensemble des filtres et autorisations HTTP
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception { // Configuration du SecurityFilterChain
//        http // Configuration de l'objet HttpSecurity
//                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // Activation de la politique CORS securisee
//                .csrf(AbstractHttpConfigurer::disable) // Desactivation de la protection CSRF devenue inutile avec l'architecture stateless par JWT
//                .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler)) // Configuration du point d'entree d'erreur d'acces
//                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Force l'application a ne pas creer de session HTTP côté serveur (Stateless)
//                .authorizeHttpRequests(auth -> auth // Configuration des regles d'acces par URL
//                        .requestMatchers("/api/v1/auth/**").permitAll() // Autorise le libre acces a tous les endpoints d'authentification (login, refresh)
//                        .requestMatchers("/api/v1/public/**").permitAll() // Autorise l'acces libre aux endpoints publics (verification de recus)
//                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll() // Accès autorise a la documentation API OpenAPI / Swagger
//                        .requestMatchers("/actuator/health", "/actuator/info").permitAll() // Accès autorise aux sondes d'etat Actuator
//                        .anyRequest().authenticated() // Toute autre requete nécessite obligatoirement une authentification valide
//                ); // Fin des regles de filtrage des URLs
//
//        http.authenticationProvider(authenticationProvider()); // Enregistrement du fournisseur d'authentification DAO
//        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class); // Insertion de notre filtre JWT avant le filtre d'authentification standard
//
//        return http.build(); // Construction et retour de la chaine de filtres
//    } // Fin filterChain
//
//    @Bean // Bean definissant les regles de gestion des requetes CORS (Cross-Origin Resource Sharing)
//    public CorsConfigurationSource corsConfigurationSource() { // Configuration de la politique CORS pour Angular
//        CorsConfiguration configuration = new CorsConfiguration(); // Nouvelle instance de configuration CORS
//        configuration.setAllowedOriginPatterns(List.of("*")); // Autorise les origines configurées (a restreindre en production via variable d'environnement)
//        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")); // Methodes HTTP autorisées
//        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With", "Accept", "Origin")); // En-têtes autorisés dans les requêtes
//        configuration.setExposedHeaders(List.of("Authorization", "Content-Disposition")); // En-têtes visibles dans la réponse du client Angular
//        configuration.setAllowCredentials(true); // Autorise l'envoi des identifiants et cookies
//
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource(); // Source d'association URL/CORS
//        source.registerCorsConfiguration("/**", configuration); // Application de la regle CORS sur toutes les routes
//        return source; // Retourne la configuration CORS globale
//    } // Fin corsConfigurationSource
//} // Fin de la classe SecurityConfig


package cd.elshaddai.sysgs.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers("/api/v1/public/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/info")
                        .permitAll()
                        .requestMatchers("/error").permitAll() // 🎯 INDISPENSABLE pour laisser passer les erreurs
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        //authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setExposedHeaders(List.of("Content-Disposition"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
