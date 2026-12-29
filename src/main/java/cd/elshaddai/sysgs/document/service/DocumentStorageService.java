//package cd.elshaddai.sysgs.document.service;
//
//import cd.elshaddai.sysgs.document.entities.Document;
//
//import java.util.List;
//import java.util.UUID;
//
//public interface DocumentStorageService {
//
//    /**
//     * Stocke un document dans le système d'objets (MinIO/S3) et enregistre ses métadonnées en base de données.
//     *
//     * @param fileName    Nom du fichier original
//     * @param contentType Type MIME (ex: application/pdf)
//     * @param content     Contenu binaire du fichier
//     * @param entityType  Type de l'entité liée (ex: PAIEMENT, SOUSCRIPTEUR, CONTRAT)
//     * @param entityId    Identifiant UUID de l'entité rattachée
//     * @return L'entité Document sauvegardée en base
//     */
//    Document storeDocument(String fileName, String contentType, byte[] content, String entityType, UUID entityId);
//
//    /**
//     * Récupère le flux d'octets (contenu binaire) d'un document à partir de son identifiant UUID.
//     *
//     * @param documentId Identifiant unique du document
//     * @return Tableau d'octets du fichier
//     */
//    byte[] getDocumentContent(UUID documentId);
//
//    /**
//     * Récupère les métadonnées d'un document.
//     *
//     * @param documentId Identifiant unique du document
//     * @return L'entité Document
//     */
//    Document getDocumentMetadata(UUID documentId);
//
//    /**
//     * Récupère la liste de tous les documents rattachés à une entité métier spécifique.
//     *
//     * @param entityType Type de l'entité (ex: PAIEMENT)
//     * @param entityId   Identifiant UUID de l'entité
//     * @return Liste des métadonnées des documents trouvés
//     */
//    List<Document> getDocumentsByEntity(String entityType, UUID entityId);
//
//    /**
//     * Supprime physiquement le fichier dans le bucket de stockage ainsi que ses métadonnées associées en BD.
//     *
//     * @param documentId Identifiant unique du document
//     */
//    void deleteDocument(UUID documentId);
//}

package cd.elshaddai.sysgs.document.service;

import cd.elshaddai.sysgs.document.dtos.responses.DocumentResponse;
import cd.elshaddai.sysgs.document.entities.Document;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface DocumentStorageService {

    DocumentResponse storeDocument(MultipartFile file, String entityType, UUID entityId, String uploadedBy);

    Document storeDocument(String fileName, String contentType, byte[] content, String entityType, UUID entityId, String uploadedBy);

    byte[] getDocumentContent(UUID documentId);

    Document getDocumentEntity(UUID documentId);

    DocumentResponse getDocumentMetadata(UUID documentId);

    List<DocumentResponse> getDocumentsByEntity(String entityType, UUID entityId);

    void deleteDocument(UUID documentId);
}