package cd.elshaddai.sysgs.security;

import cd.elshaddai.sysgs.user.entities.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Implémentation personnalisée de UserDetails pour Spring Security.
 * Représente le contexte de l'utilisateur authentifié dans le système SYS-GS.
 */
@Getter
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UserPrincipal implements UserDetails {

    @EqualsAndHashCode.Include
    private final UUID id;

    private final String username;

    private final String email;

    private final String nomComplet;

    @JsonIgnore
    private final String password;

    private final boolean enabled;

    private final Collection<? extends GrantedAuthority> authorities;

    /**
     * Méthode de fabrique pour construire un UserPrincipal à partir de l'entité User.
     * Mappe à la fois les rôles et les permissions sous forme de GrantedAuthority pour le contrôle RBAC.
     *
     * @param user L'entité utilisateur
     * @return L'instance UserPrincipal configurée
     */
    public static UserPrincipal create(User user) {
        Set<GrantedAuthority> authorities = new HashSet<>();

        if (user.getRoles() != null) {
            user.getRoles().forEach(role -> {
                // Utilisation de getCode() au lieu de getName()
                if (role.getCode() != null) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getCode()));
                    authorities.add(new SimpleGrantedAuthority(role.getCode()));
                }

                // Extraction et ajout des permissions granulaires associées au rôle
                if (role.getPermissions() != null) {
                    role.getPermissions().forEach(permission -> {
                        // Utilisation de permission.getCode() (ou permission.getNom() selon votre classe Permission)
                        if (permission != null && permission.getCode() != null) {
                            authorities.add(new SimpleGrantedAuthority(permission.getCode()));
                        }
                    });
                }
            });
        }

        String nomCompletFormate = (user.getPrenom() != null ? user.getPrenom() + " " : "")
                + (user.getNom() != null ? user.getNom() : "");

        return UserPrincipal.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nomComplet(nomCompletFormate.trim())
                .password(user.getPassword())
                .enabled(user.isEnabled())
                .authorities(authorities)
                .build();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}