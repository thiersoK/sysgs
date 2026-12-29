package cd.elshaddai.sysgs.security; // Package contenant les composants de sécurité Spring Security

import cd.elshaddai.sysgs.user.entities.User; // Importation de l'entite User
import cd.elshaddai.sysgs.user.enums.UserStatus; // Importation de l'enum de statut utilisateur
import lombok.AllArgsConstructor; // Importation de Lombok pour la generation de constructeur
import lombok.Getter; // Importation de Lombok pour la generation de getters
import org.springframework.security.core.GrantedAuthority; // Interface pour les permissions/autorites Spring
import org.springframework.security.core.authority.SimpleGrantedAuthority; // Implementation standard d'une autorite
import org.springframework.security.core.userdetails.UserDetails; // Interface standard Spring Security pour le principal

import java.util.Collection; // Collection de Java
import java.util.HashSet; // Classe HashSet
import java.util.Set; // Interface Set
import java.util.UUID; // Type UUID

@AllArgsConstructor // Generateur de constructeur avec tous les arguments
@Getter // Generateur des getters pour la classe
public class CustomUserDetails implements UserDetails { // Implementation personnalisee de UserDetails

    private final UUID id; // Identifiant unique de l'utilisateur
    private final String username; // Identifiant de connexion de l'utilisateur
    private final String password; // Mot de passe chiffre de l'utilisateur
    private final String nom; // Nom de l'utilisateur
    private final String prenom; // Prenom de l'utilisateur
    private final String email; // Email de l'utilisateur
    private final UserStatus statut; // Statut du compte utilisateur
    private final Collection<? extends GrantedAuthority> authorities; // Liste des autorites et permissions

    public static CustomUserDetails build(User user) { // Methode de fabrique statique pour convertir un User JPA
        Set<GrantedAuthority> authorities = new HashSet<>(); // Initialisation du tableau des autorites

        user.getRoles().forEach(role -> { // Parcours de la liste des rôles relies a l'utilisateur
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getCode())); // Ajout du rôle avec le prefixe ROLE_
            role.getPermissions().forEach(permission -> { // Parcours des permissions de chaque rôle
                authorities.add(new SimpleGrantedAuthority(permission.getCode())); // Ajout de chaque code de permission
            }); // Fin parcours des permissions
        }); // Fin parcours des roles

        return new CustomUserDetails( // Instanciation et retour du CustomUserDetails avec toutes ses informations
                user.getId(), // Transfere l'identifiant UUID
                user.getUsername(), // Transfere le nom d'utilisateur
                user.getPassword(), // Transfere le mot de passe hashé
                user.getNom(), // Transfere le nom
                user.getPrenom(), // Transfere le prenom
                user.getEmail(), // Transfere l'adresse e-mail
                user.getStatut(), // Transfere l'etat du statut
                authorities // Transfere la collection complete des autorites
        ); // Fin de retour d'instance
    } // Fin de la methode statique build

    @Override // Redefinition de la methode getAuthorities de l'interface UserDetails
    public Collection<? extends GrantedAuthority> getAuthorities() { // Obtenir la liste des permissions
        return authorities; // Retourne le tableau des autorites et rôles
    } // Fin getAuthorities

    @Override // Redefinition de la methode getPassword
    public String getPassword() { // Obtenir le mot de passe
        return password; // Retourne le hash du mot de passe
    } // Fin getPassword

    @Override // Redefinition de la methode getUsername
    public String getUsername() { // Obtenir l'identifiant
        return username; // Retourne le login d'utilisateur
    } // Fin getUsername

    @Override // Verification si le compte n'est pas expire
    public boolean isAccountNonExpired() { // Le compte est-il valide dans le temps
        return true; // Les comptes n'expirent pas automatiquement par date dans notre politique
    } // Fin isAccountNonExpired

    @Override // Verification si le compte n me se trouve pas bloque
    public boolean isAccountNonLocked() { // Le compte est-il non bloque
        return this.statut != UserStatus.BLOQUE; // Retourne faux si le statut est BLOQUE
    } // Fin isAccountNonLocked

    @Override // Verification si les identifiants ne sont pas expires
    public boolean isCredentialsNonExpired() { // Le mot de passe est-il valide
        return true; // Pas d'expiration stricte automatique des identifiants integree a ce niveau
    } // Fin isCredentialsNonExpired

    @Override // Verification si le compte est active
    public boolean isEnabled() { // Le compte est-il actif
        return this.statut == UserStatus.ACTIF; // Le compte est chiffre uniquement s'il possède le statut ACTIF
    } // Fin isEnabled
} // Fin de la classe CustomUserDetails