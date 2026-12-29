package cd.elshaddai.sysgs.document.dtos.responses;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Objet de réponse contenant les métadonnées d'un document stocké")
public class DocumentResponse {

    @Schema(description = "Identifiant unique du document", example = "9f1c7d2e-4b3a-4a11-8e99-123456789abc")
    private UUID id;

    @Schema(description = "Nom original du fichier", example = "carte_identite_souscripteur.pdf")
    private String fileName;

    @Schema(description = "Type MIME du document", example = "application/pdf")
    private String contentType;

    @Schema(description = "Taille du fichier en octets", example = "1048576")
    private Long fileSize;

    @Schema(description = "Clé de stockage interne MinIO / S3", example = "souscripteur/9f1c7d2e.../doc.pdf")
    private String storageKey;

    @Schema(description = "Type d'entité associée (ex: SOUSCRIPTEUR, CONTRAT, PAIEMENT)", example = "SOUSCRIPTEUR")
    private String entityType;

    @Schema(description = "Identifiant unique de l'entité liée", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID entityId;

    @Schema(description = "Identifiant ou nom de l'utilisateur ayant téléversé le document", example = "admin.user")
    private String uploadedBy;

    @Schema(description = "Horodatage de création/téléversement")
    private LocalDateTime createdAt;
}