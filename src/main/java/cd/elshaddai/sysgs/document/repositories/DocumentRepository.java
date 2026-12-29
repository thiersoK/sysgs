package cd.elshaddai.sysgs.document.repositories;

import cd.elshaddai.sysgs.document.entities.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {

    List<Document> findByEntityTypeAndEntityId(String entityType, UUID entityId);

    Optional<Document> findByStorageKey(String storageKey);

    boolean existsByStorageKey(String storageKey);
}