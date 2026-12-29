package cd.elshaddai.sysgs.document.mappers;

import cd.elshaddai.sysgs.document.dtos.responses.DocumentResponse;
import cd.elshaddai.sysgs.document.entities.Document;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class DocumentMapper {

    public DocumentResponse toResponse(Document entity) {
        if (entity == null) {
            return null;
        }
        return DocumentResponse.builder()
                .id(entity.getId())
                .fileName(entity.getFileName())
                .contentType(entity.getContentType())
                .fileSize(entity.getFileSize())
                .storageKey(entity.getStorageKey())
                .entityType(entity.getEntityType())
                .entityId(entity.getEntityId())
                .uploadedBy(entity.getUploadedBy())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public List<DocumentResponse> toResponseList(List<Document> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }
}
