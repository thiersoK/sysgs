package cd.elshaddai.sysgs.security; // Package de gestion de la sécurité applicative

import cd.elshaddai.sysgs.user.entities.User; // Importation de l'entite User
import cd.elshaddai.sysgs.user.repositories.UserRepository; // Importation du dépôt Spring Data pour User
import lombok.RequiredArgsConstructor; // Annotation Lombok pour generer le constructeur avec arguments finals
import org.springframework.security.core.userdetails.UserDetails; // Interface UserDetails de Spring
import org.springframework.security.core.userdetails.UserDetailsService; // Interface du service de chargement d'utilisateurs
import org.springframework.security.core.userdetails.UsernameNotFoundException; // Exception si utilisateur inexistant
import org.springframework.stereotype.Service; // Annotation composant Service de Spring
import org.springframework.transaction.annotation.Transactional; // Annotation de transactionnalite

@Service // Enregistre cette classe comme composant Service Spring
@RequiredArgsConstructor // Injection automatique de dependances finales via constructeur
public class CustomUserDetailsService implements UserDetailsService { // Service de recherche d'utilisateur pour Spring Security

    private final UserRepository userRepository; // Injection du repository des utilisateurs

    @Override // Redefinition de la methode standard de chargement d'utilisateur par login
    @Transactional(readOnly = true) // Execution dans une transaction SQL en lecture seule
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException { // Recherche par username ou email
        User user = userRepository.findByEmail(email) // Appel du repository avec l'identifiant ou l'email
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec l'email : " + email)); // Erreur si non trouve

        return CustomUserDetails.build(user); // Conversion de l'entite User en objet CustomUserDetails compatible Spring
    } // Fin de la methode loadUserByUsername
} // Fin de la classe CustomUserDetailsService
