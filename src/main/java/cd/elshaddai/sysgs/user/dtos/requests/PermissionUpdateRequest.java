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
public class PermissionUpdateRequest {

    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères.")
    private String description;

    @NotBlank(message = "Le module est obligatoire.")
    @Size(max = 50, message = "Le nom du module ne doit pas dépasser 50 caractères.")
    private String module;
}