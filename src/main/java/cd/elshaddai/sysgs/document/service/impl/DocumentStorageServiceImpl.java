////package cd.elshaddai.sysgs.document.service.impl;
////
////
////import cd.elshaddai.sysgs.common.exception.BusinessException;
////import cd.elshaddai.sysgs.common.exception.ResourceNotFoundException;
////import cd.elshaddai.sysgs.document.entities.Document;
////import cd.elshaddai.sysgs.document.repositories.DocumentRepository;
////import cd.elshaddai.sysgs.document.service.DocumentStorageService;
////import io.minio.*;
////import lombok.RequiredArgsConstructor;
////import lombok.extern.slf4j.Slf4j;
////import org.springframework.beans.factory.annotation.Value;
////import org.springframework.stereotype.Service;
////import org.springframework.transaction.annotation.Transactional;
////
////import java.io.ByteArrayInputStream;
////import java.io.InputStream;
////import java.util.List;
////import java.util.UUID;
////
////@Service
////@RequiredArgsConstructor
////@Slf4j
////public class DocumentStorageServiceImpl implements DocumentStorageService {
////
////    private final MinioClient minioClient;
////    private final DocumentRepository documentRepository;
////
////    @Value("${app.minio.bucket-name:sysgs-documents}")
////    private String bucketName;
////
////    @Override
////    @Transactional
////    public Document storeDocument(String fileName, String contentType, byte[] content, String entityType, UUID entityId) {
////        log.info("Enregistrement du document '{}' pour l'entité {} [{}]", fileName, entityType, entityId);
////
////        if (content == null || content.length == 0) {
////            throw new BusinessException("Impossible de stocker un fichier vide");
////        }
////
////        ensureBucketExists();
////
////        // Génération d'une clé de stockage unique et anonymisée dans MinIO
////        String storageKey = String.format("%s/%s/%s_%s",
////                entityType.toLowerCase(),
////                entityId.toString(),
////                UUID.randomUUID().toString(),
////                sanitizeFileName(fileName)
////        );
////
////        try (InputStream inputStream = new ByteArrayInputStream(content)) {
////            // Transfert vers MinIO / S3
////            minioClient.putObject(
////                    PutObjectArgs.builder()
////                            .bucket(bucketName)
////                            .object(storageKey)
////                            .stream(inputStream,(long) content.length, -1L)
////                            .contentType(contentType)
////                            .build()
////            );
////
////            // Persistance des métadonnées en PostgreSQL
////            Document document = Document.builder()
////                    .fileName(fileName)
////                    .contentType(contentType)
////                    .fileSize((long) content.length)
////                    .storageKey(storageKey)
////                    .entityType(entityType)
////                    .entityId(entityId)
////                    .build();
////
////            Document savedDocument = documentRepository.save(document);
////            log.info("Document stocké avec succès. ID: {}, StorageKey: {}", savedDocument.getId(), storageKey);
////
////            return savedDocument;
////
////        } catch (Exception e) {
////            log.error("Erreur lors de l'upload du document dans MinIO pour la clé {}", storageKey, e);
////            throw new BusinessException("Échec de la sauvegarde du document dans le système de stockage : " + e.getMessage());
////        }
////    }
////
////    @Override
////    @Transactional(readOnly = true)
////    public byte[] getDocumentContent(UUID documentId) {
////        Document document = getDocumentMetadata(documentId);
////
////        try (InputStream stream = minioClient.getObject(
////                GetObjectArgs.builder()
////                        .bucket(bucketName)
////                        .object(document.getStorageKey())
////                        .build())) {
////
////            return stream.readAllBytes();
////
////        } catch (Exception e) {
////            log.error("Erreur lors de la lecture du fichier MinIO pour l'ID document {}", documentId, e);
////            throw new BusinessException("Impossible d'accéder au contenu du fichier demandé : " + e.getMessage());
////        }
////    }
////
////    @Override
////    @Transactional(readOnly = true)
////    public Document getDocumentMetadata(UUID documentId) {
////        return documentRepository.findById(documentId)
////                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
////    }
////
////    @Override
////    @Transactional(readOnly = true)
////    public List<Document> getDocumentsByEntity(String entityType, UUID entityId) {
////        return documentRepository.findByEntityTypeAndEntityId(entityType, entityId);
////    }
////
////    @Override
////    @Transactional
////    public void deleteDocument(UUID documentId) {
////        Document document = getDocumentMetadata(documentId);
////
////        try {
////            // Suppression dans le bucket MinIO
////            minioClient.removeObject(
////                    RemoveObjectArgs.builder()
////                            .bucket(bucketName)
////                            .object(document.getStorageKey())
////                            .build()
////            );
////
////            // Suppression en BD
////            documentRepository.delete(document);
////            log.info("Document supprimé avec succès. ID: {}", documentId);
////
////        } catch (Exception e) {
////            log.error("Erreur lors de la suppression du document MinIO {}", document.getStorageKey(), e);
////            throw new BusinessException("Erreur lors de la suppression du document : " + e.getMessage());
////        }
////    }
////
////    private void ensureBucketExists() {
////        try {
////            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
////            if (!found) {
////                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
////                log.info("Bucket MinIO '{}' créé avec succès.", bucketName);
////            }
////        } catch (Exception e) {
////            log.error("Erreur lors de la vérification/création du bucket MinIO '{}'", bucketName, e);
////            throw new BusinessException("Erreur de connexion au service de stockage MinIO/S3");
////        }
////    }
////
////    private String sanitizeFileName(String fileName) {
////        if (fileName == null) return "file.bin";
//        return fileName.replaceAll("[^a-zA-Z0-9\\.\\-_]", "_");
////    }
////}
//
////package cd.elshaddai.sysgs.document.service.impl;
////
////import cd.elshaddai.sysgs.common.exception.BusinessException;
////import cd.elshaddai.sysgs.common.exception.ResourceNotFoundException;
////import cd.elshaddai.sysgs.document.dtos.DocumentResponse;
////import cd.elshaddai.sysgs.document.entities.Document;
////import cd.elshaddai.sysgs.document.mappers.DocumentMapper;
////import cd.elshaddai.sysgs.document.repositories.DocumentRepository;
////import cd.elshaddai.sysgs.document.service.DocumentStorageService;
////import io.minio.*;
////import lombok.RequiredArgsConstructor;
////import lombok.extern.slf4j.Slf4j;
////import org.springframework.beans.factory.annotation.Value;
////import org.springframework.stereotype.Service;
////import org.springframework.transaction.annotation.Transactional;
////import org.springframework.web.multipart.MultipartFile;
////
////import java.io.ByteArrayInputStream;
////import java.io.InputStream;
////import java.util.List;
////import java.util.UUID;
////
////@Service
////@RequiredArgsConstructor
////@Slf4j
////public class DocumentStorageServiceImpl implements DocumentStorageService {
////
////    private final MinioClient minioClient;
////    private final DocumentRepository documentRepository;
////    private final DocumentMapper documentMapper;
////
////    @Value("${app.minio.bucket-name:sysgs-documents}")
////    private String bucketName;
////
////    @Override
////    @Transactional
////    public DocumentResponse storeDocument(MultipartFile file, String entityType, UUID entityId, String uploadedBy) {
////        if (file == null || file.isEmpty()) {
////            throw new BusinessException("Impossible de stocker un fichier vide ou absent");
////        }
////
////        try {
////            byte[] bytes = file.getBytes();
////            String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
////            Document savedDocument = storeDocument(file.getOriginalFilename(), contentType, bytes, entityType, entityId, uploadedBy);
////            return documentMapper.toResponse(savedDocument);
////        } catch (Exception e) {
////            log.error("Erreur de lecture lors du téléversement du fichier Multipart", e);
////            throw new BusinessException("Échec de la lecture du fichier fourni : " + e.getMessage());
////        }
////    }
////
////    @Override
////    @Transactional
////    public Document storeDocument(String fileName, String contentType, byte[] content, String entityType, UUID entityId, String uploadedBy) {
////        log.info("Enregistrement du document '{}' pour l'entité {} [{}] par {}", fileName, entityType, entityId, uploadedBy);
////
////        if (content == null || content.length == 0) {
////            throw new BusinessException("Impossible de stocker un fichier vide");
////        }
////
////        ensureBucketExists();
////
////        String storageKey = String.format("%s/%s/%s_%s",
////                entityType.toLowerCase(),
////                entityId.toString(),
////                UUID.randomUUID(),
////                sanitizeFileName(fileName)
////        );
////
////        try (InputStream inputStream = new ByteArrayInputStream(content)) {
////            minioClient.putObject(
////                    PutObjectArgs.builder()
////                            .bucket(bucketName)
////                            .object(storageKey)
////                            .stream(inputStream, (long) content.length, -1L)
////                            .contentType(contentType)
////                            .build()
////            );
////
////            Document document = Document.builder()
////                    .fileName(fileName)
////                    .contentType(contentType)
////                    .fileSize((long) content.length)
////                    .storageKey(storageKey)
////                    .entityType(entityType)
////                    .entityId(entityId)
////                    .uploadedBy(uploadedBy)
////                    .build();
////
////            Document savedDocument = documentRepository.save(document);
////            log.info("Document stocké avec succès. ID: {}, StorageKey: {}", savedDocument.getId(), storageKey);
////
////            return savedDocument;
////
////        } catch (Exception e) {
////            log.error("Erreur lors de l'upload du document dans MinIO pour la clé {}", storageKey, e);
////            throw new BusinessException("Échec de la sauvegarde du document dans le système de stockage : " + e.getMessage());
////        }
////    }
////
////    @Override
////    @Transactional(readOnly = true)
////    public byte[] getDocumentContent(UUID documentId) {
////        Document document = getDocumentEntity(documentId);
////
////        try (InputStream stream = minioClient.getObject(
////                GetObjectArgs.builder()
////                        .bucket(bucketName)
////                        .object(document.getStorageKey())
////                        .build())) {
////
////            return stream.readAllBytes();
////
////        } catch (Exception e) {
////            log.error("Erreur lors de la lecture du fichier MinIO pour l'ID document {}", documentId, e);
////            throw new BusinessException("Impossible d'accéder au contenu du fichier demandé : " + e.getMessage());
////        }
////    }
////
////    @Override
////    @Transactional(readOnly = true)
////    public Document getDocumentEntity(UUID documentId) {
////        return documentRepository.findById(documentId)
////                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
////    }
////
////    @Override
////    @Transactional(readOnly = true)
////    public DocumentResponse getDocumentMetadata(UUID documentId) {
////        return documentMapper.toResponse(getDocumentEntity(documentId));
////    }
////
////    @Override
////    @Transactional(readOnly = true)
////    public List<DocumentResponse> getDocumentsByEntity(String entityType, UUID entityId) {
////        List<Document> documents = documentRepository.findByEntityTypeAndEntityId(entityType, entityId);
////        return documentMapper.toResponseList(documents);
////    }
////
////    @Override
////    @Transactional
////    public void deleteDocument(UUID documentId) {
////        Document document = getDocumentEntity(documentId);
////
////        try {
////            minioClient.removeObject(
////                    RemoveObjectArgs.builder()
////                            .bucket(bucketName)
////                            .object(document.getStorageKey())
////                            .build()
////            );
////
////            documentRepository.delete(document);
////            log.info("Document supprimé avec succès. ID: {}", documentId);
////
////        } catch (Exception e) {
////            log.error("Erreur lors de la suppression du document MinIO {}", document.getStorageKey(), e);
////            throw new BusinessException("Erreur lors de la suppression du document : " + e.getMessage());
////        }
////    }
////
////    private void ensureBucketExists() {
////        try {
////            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
////            if (!found) {
////                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
////                log.info("Bucket MinIO '{}' créé avec succès.", bucketName);
////            }
////        } catch (Exception e) {
////            log.error("Erreur lors de la vérification/création du bucket MinIO '{}'", bucketName, e);
////            throw new BusinessException("Erreur de connexion au service de stockage MinIO/S3");
////        }
////    }
////
////    private String sanitizeFileName(String fileName) {
////        if (fileName == null) return "file.bin";
//        return fileName.replaceAll("[^a-zA-Z0-9\\.\\-_]", "_");
////    }
////}
//
//package cd.elshaddai.sysgs.document.service.impl;
//
//import cd.elshaddai.sysgs.common.exception.BusinessException;
//import cd.elshaddai.sysgs.common.exception.ResourceNotFoundException;
//import cd.elshaddai.sysgs.document.dtos.DocumentResponse;
//import cd.elshaddai.sysgs.document.entities.Document;
//import cd.elshaddai.sysgs.document.mappers.DocumentMapper;
//import cd.elshaddai.sysgs.document.repositories.DocumentRepository;
//import cd.elshaddai.sysgs.document.service.DocumentStorageService;
//import io.minio.*;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.ByteArrayInputStream;
//import java.io.IOException;
//import java.io.InputStream;
//import java.util.List;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class DocumentStorageServiceImpl implements DocumentStorageService {
//
//    private final MinioClient minioClient;
//    private final DocumentRepository documentRepository;
//    private final DocumentMapper documentMapper;
//
//    @Value("${app.minio.bucket-name:sysgs-documents}")
//    private String bucketName;
//
//    @Override
//    @Transactional
//    public DocumentResponse storeDocument(MultipartFile file, String entityType, UUID entityId, String uploadedBy) {
//        if (file == null || file.isEmpty()) {
//            throw new BusinessException("Impossible de stocker un fichier vide ou absent");
//        }
//
//        byte[] bytes;
//        try {
//            bytes = file.getBytes();
//        } catch (IOException e) {
//            log.error("Erreur de lecture I/O lors du téléversement du fichier Multipart", e);
//            throw new BusinessException("Échec de la lecture du fichier fourni : " + e.getMessage());
//        }
//
//        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
//        Document savedDocument = storeDocument(file.getOriginalFilename(), contentType, bytes, entityType, entityId, uploadedBy);
//        return documentMapper.toResponse(savedDocument);
//    }
//
//    @Override
//    @Transactional
//    public Document storeDocument(String fileName, String contentType, byte[] content, String entityType, UUID entityId, String uploadedBy) {
//        log.info("Enregistrement du document '{}' pour l'entité {} [{}] par {}", fileName, entityType, entityId, uploadedBy);
//
//        if (content == null || content.length == 0) {
//            throw new BusinessException("Impossible de stocker un fichier vide");
//        }
//
//        ensureBucketExists();
//
//        String storageKey = String.format("%s/%s/%s_%s",
//                entityType.toLowerCase(),
//                entityId.toString(),
//                UUID.randomUUID(),
//                sanitizeFileName(fileName)
//        );
//
//        try (InputStream inputStream = new ByteArrayInputStream(content)) {
//            minioClient.putObject(
//                    PutObjectArgs.builder()
//                            .bucket(bucketName)
//                            .object(storageKey)
//                            .stream(inputStream, (long) content.length, -1L)
//                            .contentType(contentType)
//                            .build()
//            );
//
//            Document document = Document.builder()
//                    .fileName(fileName)
//                    .contentType(contentType)
//                    .fileSize((long) content.length)
//                    .storageKey(storageKey)
//                    .entityType(entityType)
//                    .entityId(entityId)
//                    .uploadedBy(uploadedBy)
//                    .build();
//
//            Document savedDocument = documentRepository.save(document);
//            log.info("Document stocké avec succès. ID: {}, StorageKey: {}", savedDocument.getId(), storageKey);
//
//            return savedDocument;
//
//        } catch (Exception e) {
//            log.error("Erreur lors de l'upload du document dans MinIO pour la clé {}", storageKey, e);
//            throw new BusinessException("Échec de la sauvegarde du document dans le système de stockage : " + e.getMessage());
//        }
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public byte[] getDocumentContent(UUID documentId) {
//        Document document = getDocumentEntity(documentId);
//
//        try (InputStream stream = minioClient.getObject(
//                GetObjectArgs.builder()
//                        .bucket(bucketName)
//                        .object(document.getStorageKey())
//                        .build())) {
//
//            return stream.readAllBytes();
//
//        } catch (Exception e) {
//            log.error("Erreur lors de la lecture du fichier MinIO pour l'ID document {}", documentId, e);
//            throw new BusinessException("Impossible d'accéder au contenu du fichier demandé : " + e.getMessage());
//        }
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public Document getDocumentEntity(UUID documentId) {
//        return documentRepository.findById(documentId)
//                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public DocumentResponse getDocumentMetadata(UUID documentId) {
//        return documentMapper.toResponse(getDocumentEntity(documentId));
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<DocumentResponse> getDocumentsByEntity(String entityType, UUID entityId) {
//        List<Document> documents = documentRepository.findByEntityTypeAndEntityId(entityType, entityId);
//        return documentMapper.toResponseList(documents);
//    }
//
//    @Override
//    @Transactional
//    public void deleteDocument(UUID documentId) {
//        Document document = getDocumentEntity(documentId);
//
//        try {
//            minioClient.removeObject(
//                    RemoveObjectArgs.builder()
//                            .bucket(bucketName)
//                            .object(document.getStorageKey())
//                            .build()
//            );
//
//            documentRepository.delete(document);
//            log.info("Document supprimé avec succès. ID: {}", documentId);
//
//        } catch (Exception e) {
//            log.error("Erreur lors de la suppression du document MinIO {}", document.getStorageKey(), e);
//            throw new BusinessException("Erreur lors de la suppression du document : " + e.getMessage());
//        }
//    }
//
//    private void ensureBucketExists() {
//        try {
//            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
//            if (!found) {
//                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
//                log.info("Bucket MinIO '{}' créé avec succès.", bucketName);
//            }
//        } catch (Exception e) {
//            log.error("Erreur lors de la vérification/création du bucket MinIO '{}'", bucketName, e);
//            throw new BusinessException("Erreur de connexion au service de stockage MinIO/S3");
//        }
//    }
//
//    private String sanitizeFileName(String fileName) {
//        if (fileName == null) return "file.bin";
//        return fileName.replaceAll("[^a-zA-Z0-9\\.\\-_]", "_");
//    }
//}

//package cd.elshaddai.sysgs.document.service.impl;
//
//import cd.elshaddai.sysgs.common.exception.BusinessException;
//import cd.elshaddai.sysgs.common.exception.ResourceNotFoundException;
//import cd.elshaddai.sysgs.document.dtos.responses.DocumentResponse;
//import cd.elshaddai.sysgs.document.entities.Document;
//import cd.elshaddai.sysgs.document.mappers.DocumentMapper;
//import cd.elshaddai.sysgs.document.repositories.DocumentRepository;
//import cd.elshaddai.sysgs.document.service.DocumentStorageService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.multipart.MultipartFile;
//import software.amazon.awssdk.core.ResponseBytes;
//import software.amazon.awssdk.core.sync.RequestBody;
//import software.amazon.awssdk.services.s3.S3Client;
//import software.amazon.awssdk.services.s3.model.*;
//
//import java.io.IOException;
//import java.util.List;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class DocumentStorageServiceImpl implements DocumentStorageService {
//
//    private final S3Client s3Client;
//    private final DocumentRepository documentRepository;
//    private final DocumentMapper documentMapper;
//
//    @Value("${app.s3.bucket-name:sysgs-documents}")
//    private String bucketName;
//
//    @Override
//    @Transactional
//    public DocumentResponse storeDocument(MultipartFile file, String entityType, UUID entityId, String uploadedBy) {
//        if (file == null || file.isEmpty()) {
//            throw new BusinessException("Impossible de stocker un fichier vide ou absent");
//        }
//
//        byte[] bytes;
//        try {
//            bytes = file.getBytes();
//        } catch (IOException e) {
//            log.error("Erreur de lecture I/O lors du téléversement du fichier Multipart", e);
//            throw new BusinessException("Échec de la lecture du fichier fourni : " + e.getMessage());
//        }
//
//        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
//        Document savedDocument = storeDocument(file.getOriginalFilename(), contentType, bytes, entityType, entityId, uploadedBy);
//        return documentMapper.toResponse(savedDocument);
//    }
//
//    @Override
//    @Transactional
//    public Document storeDocument(String fileName, String contentType, byte[] content, String entityType, UUID entityId, String uploadedBy) {
//        log.info("Enregistrement du document '{}' pour l'entité {} [{}] par {}", fileName, entityType, entityId, uploadedBy);
//
//        if (content == null || content.length == 0) {
//            throw new BusinessException("Impossible de stocker un fichier vide");
//        }
//
//        ensureBucketExists();
//
//        String storageKey = String.format("%s/%s/%s_%s",
//                entityType.toLowerCase(),
//                entityId.toString(),
//                UUID.randomUUID(),
//                sanitizeFileName(fileName)
//        );
//
//        try {
//            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
//                    .bucket(bucketName)
//                    .key(storageKey)
//                    .contentType(contentType)
//                    .build();
//
//            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(content));
//
//            Document document = Document.builder()
//                    .fileName(fileName)
//                    .contentType(contentType)
//                    .fileSize((long) content.length)
//                    .storageKey(storageKey)
//                    .entityType(entityType)
//                    .entityId(entityId)
//                    .uploadedBy(uploadedBy)
//                    .build();
//
//            Document savedDocument = documentRepository.save(document);
//            log.info("Document stocké avec succès dans S3. ID: {}, StorageKey: {}", savedDocument.getId(), storageKey);
//
//            return savedDocument;
//
//        } catch (Exception e) {
//            log.error("Erreur lors de l'upload du document dans S3 pour la clé {}", storageKey, e);
//            throw new BusinessException("Échec de la sauvegarde du document dans le système de stockage : " + e.getMessage());
//        }
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public byte[] getDocumentContent(UUID documentId) {
//        Document document = getDocumentEntity(documentId);
//
//        try {
//            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
//                    .bucket(bucketName)
//                    .key(document.getStorageKey())
//                    .build();
//
//            ResponseBytes<GetObjectResponse> objectBytes = s3Client.getObjectAsBytes(getObjectRequest);
//            return objectBytes.asByteArray();
//
//        } catch (Exception e) {
//            log.error("Erreur lors de la lecture du fichier S3 pour l'ID document {}", documentId, e);
//            throw new BusinessException("Impossible d'accéder au contenu du fichier demandé : " + e.getMessage());
//        }
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public Document getDocumentEntity(UUID documentId) {
//        return documentRepository.findById(documentId)
//                .orElseThrow(() -> new ResourceNotFoundException("Document", "id", documentId));
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public DocumentResponse getDocumentMetadata(UUID documentId) {
//        return documentMapper.toResponse(getDocumentEntity(documentId));
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<DocumentResponse> getDocumentsByEntity(String entityType, UUID entityId) {
//        List<Document> documents = documentRepository.findByEntityTypeAndEntityId(entityType, entityId);
//        return documentMapper.toResponseList(documents);
//    }
//
//    @Override
//    @Transactional
//    public void deleteDocument(UUID documentId) {
//        Document document = getDocumentEntity(documentId);
//
//        try {
//            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
//                    .bucket(bucketName)
//                    .key(document.getStorageKey())
//                    .build();
//
//            s3Client.deleteObject(deleteObjectRequest);
//
//            documentRepository.delete(document);
//            log.info("Document supprimé avec succès de S3. ID: {}", documentId);
//
//        } catch (Exception e) {
//            log.error("Erreur lors de la suppression du document S3 {}", document.getStorageKey(), e);
//            throw new BusinessException("Erreur lors de la suppression du document : " + e.getMessage());
//        }
//    }
//
//    private void ensureBucketExists() {
//        try {
//            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
//        } catch (S3Exception e) {
//            // HTTP 404 (Bucket non trouvé) ou HTTP 403 (Non autorisé / inexistant sur LocalStack)
//            if (e.statusCode() == 404 || e.statusCode() == 403) {
//                log.info("Le bucket S3 '{}' n'existe pas. Création en cours...", bucketName);
//                try {
//                    s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
//                    log.info("Bucket S3 '{}' créé avec succès.", bucketName);
//                } catch (Exception createException) {
//                    log.error("Erreur lors de la création du bucket S3 '{}'", bucketName, createException);
//                    throw new BusinessException("Impossible de créer le bucket S3 : " + createException.getMessage());
//                }
//            } else {
//                log.error("Erreur S3 lors de la vérification du bucket '{}' [Status: {}]", bucketName, e.statusCode(), e);
//                throw new BusinessException("Erreur lors de la vérification du stockage S3 : " + e.getMessage());
//            }
//        } catch (Exception e) {
//            log.error("Erreur de connexion au service S3 '{}'", bucketName, e);
//            throw new BusinessException("Erreur de connexion au service de stockage S3");
//        }
//    }
//
//    private String sanitizeFileName(String fileName) {
//        if (fileName == null) return "file.bin";
//        return fileName.replaceAll("[^a-zA-Z0-9\\.\\-_]", "_");
//    }
//}

package cd.elshaddai.sysgs.document.service.impl;

import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.document.dtos.responses.DocumentResponse;
import cd.elshaddai.sysgs.document.entities.Document;
import cd.elshaddai.sysgs.document.mappers.DocumentMapper;
import cd.elshaddai.sysgs.document.repositories.DocumentRepository;
import cd.elshaddai.sysgs.document.service.DocumentStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentStorageServiceImpl implements DocumentStorageService {

    private final S3Client s3Client;
    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;

    @Value("${supabase.s3.bucket-name:sysgs-documents}")
    private String bucketName;

    @Override
    @Transactional
    public DocumentResponse storeDocument(MultipartFile file, String entityType, UUID entityId, String uploadedBy) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("Impossible de stocker un fichier vide ou absent");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            log.error("Erreur de lecture I/O lors du téléversement du fichier Multipart", e);
            throw new BusinessException("Échec de la lecture du fichier fourni : " + e.getMessage());
        }

        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
        Document savedDocument = storeDocument(file.getOriginalFilename(), contentType, bytes, entityType, entityId, uploadedBy);
        return documentMapper.toResponse(savedDocument);
    }

    @Override
    @Transactional
    public Document storeDocument(String fileName, String contentType, byte[] content, String entityType, UUID entityId, String uploadedBy) {
        log.info("Enregistrement du document '{}' pour l'entité {} [{}] par {}", fileName, entityType, entityId, uploadedBy);

        if (content == null || content.length == 0) {
            throw new BusinessException("Impossible de stocker un fichier vide");
        }

        ensureBucketExists();

        String storageKey = String.format("%s/%s/%s_%s",
                entityType.toLowerCase(),
                entityId.toString(),
                UUID.randomUUID(),
                sanitizeFileName(fileName)
        );

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(storageKey)
                    .contentType(contentType)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromBytes(content));

            Document document = Document.builder()
                    .fileName(fileName)
                    .contentType(contentType)
                    .fileSize((long) content.length)
                    .storageKey(storageKey)
                    .entityType(entityType)
                    .entityId(entityId)
                    .uploadedBy(uploadedBy)
                    .build();

            Document savedDocument = documentRepository.save(document);
            log.info("Document stocké avec succès dans Supabase Storage. ID: {}, StorageKey: {}", savedDocument.getId(), storageKey);

            return savedDocument;

        } catch (Exception e) {
            log.error("Erreur lors de l'upload du document dans Supabase pour la clé {}", storageKey, e);
            throw new BusinessException("Échec de la sauvegarde du document dans le système de stockage : " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] getDocumentContent(UUID documentId) {
        Document document = getDocumentEntity(documentId);

        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(document.getStorageKey())
                    .build();

            ResponseBytes<GetObjectResponse> objectBytes = s3Client.getObjectAsBytes(getObjectRequest);
            return objectBytes.asByteArray();

        } catch (Exception e) {
            log.error("Erreur lors de la lecture du fichier Supabase pour l'ID document {}", documentId, e);
            throw new BusinessException("Impossible d'accéder au contenu du fichier demandé : " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Document getDocumentEntity(UUID documentId) {
        return documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document id"));
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentResponse getDocumentMetadata(UUID documentId) {
        return documentMapper.toResponse(getDocumentEntity(documentId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocumentsByEntity(String entityType, UUID entityId) {
        List<Document> documents = documentRepository.findByEntityTypeAndEntityId(entityType, entityId);
        return documentMapper.toResponseList(documents);
    }

    @Override
    @Transactional
    public void deleteDocument(UUID documentId) {
        Document document = getDocumentEntity(documentId);

        try {
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(document.getStorageKey())
                    .build();

            s3Client.deleteObject(deleteObjectRequest);

            documentRepository.delete(document);
            log.info("Document supprimé avec succès de Supabase. ID: {}", documentId);

        } catch (Exception e) {
            log.error("Erreur lors de la suppression du document Supabase {}", document.getStorageKey(), e);
            throw new BusinessException("Erreur lors de la suppression du document : " + e.getMessage());
        }
    }

    private void ensureBucketExists() {
        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
        } catch (S3Exception e) {
            if (e.statusCode() == 404 || e.statusCode() == 403) {
                log.info("Le bucket Supabase '{}' n'existe pas ou n'est pas accessible. Tentative de création...", bucketName);
                try {
                    s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
                    log.info("Bucket Supabase '{}' créé avec succès.", bucketName);
                } catch (Exception createException) {
                    log.error("Erreur lors de la création du bucket Supabase '{}'", bucketName, createException);
                    throw new BusinessException("Impossible de créer le bucket Supabase : " + createException.getMessage());
                }
            } else {
                log.error("Erreur S3 lors de la vérification du bucket Supabase '{}' [Status: {}]", bucketName, e.statusCode(), e);
                throw new BusinessException("Erreur lors de la vérification du stockage Supabase : " + e.getMessage());
            }
        } catch (Exception e) {
            log.error("Erreur de connexion au service Supabase Storage '{}'", bucketName, e);
            throw new BusinessException("Erreur de connexion au service de stockage Supabase");
        }
    }

    private String sanitizeFileName(String fileName) {
        if (fileName == null) return "file.bin";
        return fileName.replaceAll("[^a-zA-Z0-9\\.\\-_]", "_");
    }
}