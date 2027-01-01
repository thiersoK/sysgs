package cd.elshaddai.sysgs.user.dtos.requests;

import cd.elshaddai.sysgs.user.enums.UserStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCreateRequest {

    @NotBlank(message = "Le nom d'utilisateur est obligatoire.")
    @Size(min = 3, max = 50, message = "Le nom d'utilisateur doit contenir entre 3 et 50 caractères.")
    @Pattern(
            regexp = "^[a-zA-Z0-9._-]+$",
            message = "Le nom d'utilisateur ne peut contenir que des lettres, chiffres, points, tirets et underscores."
    )
    private String username;

    @NotBlank(message = "Le mot de passe est obligatoire.")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères.")
    private String password;

    @NotBlank(message = "Le nom est obligatoire.")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères.")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire.")
    @Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères.")
    private String prenom;

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "Format d'adresse e-mail invalide.")
    @Size(max = 150, message = "L'adresse e-mail ne doit pas dépasser 150 caractères.")
    private String email;

    @Pattern(
            regexp = "^\\+?[0-9\\s-]{8,20}$",
            message = "Format de numéro de téléphone invalide."
    )
    private String telephone;

    private UserStatus statut;

    @NotEmpty(message = "Au moins un rôle doit être attribué à l'utilisateur.")
    private Set<UUID> roleIds;

    private Set<UUID> permissionIds;
}