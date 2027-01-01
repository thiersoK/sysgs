package cd.elshaddai.sysgs.user.dtos.responses; // Package DTO utilisateur

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data // Génère les getters/setters/equals/hashCode
@Builder // Pattern builder Lombok
@NoArgsConstructor // Constructeur sans arguments
@AllArgsConstructor // Constructeur avec tous les arguments
public class RoleResponse { // DTO décrivant un rôle dans les réponses d'API

    private UUID id; // Identifiant unique du rôle
    private String code; // Code unique du rôle (ex: RESPONSABLE_FONCIER)
    private String libelle; // Libellé lisible du rôle (ex: Responsable Foncier)
    private String description; // Description détaillée
    private Set<String> permissions; // Ensemble des codes de permissions accordées par ce rôle
} // Fin RoleResponse
