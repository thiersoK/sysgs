package cd.elshaddai.sysgs.user.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class RoleUpdateRequest {

    @NotBlank(message = "Le libellé du rôle est obligatoire.")
    @Size(max = 100, message = "Le libellé ne doit pas dépasser 100 caractères.")
    private String libelle;

    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères.")
    private String description;

    private Set<UUID> permissionIds; // Mise à jour des permissions associées
}
