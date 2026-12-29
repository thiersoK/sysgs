package cd.elshaddai.sysgs.user.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionCreateRequest {

    @NotBlank(message = "Le code de la permission est obligatoire.")
    @Size(max = 100, message = "Le code ne doit pas dépasser 100 caractères.")
    private String code; // Ex: READ_PARCELLE

    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères.")
    private String description;

    @NotBlank(message = "Le module est obligatoire.")
    @Size(max = 50, message = "Le nom du module ne doit pas dépasser 50 caractères.")
    private String module; // Ex: PATRIMOINE
}