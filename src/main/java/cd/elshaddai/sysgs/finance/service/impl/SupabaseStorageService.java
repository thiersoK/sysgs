package cd.elshaddai.sysgs.finance.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupabaseStorageService {

    private final S3Client s3Client;

    @Value("${supabase.s3.bucket-name}")
    private String bucketName;

    /**
     * Récupère le flux binaire d'un fichier depuis Supabase Storage (S3).
     */
    public ResponseInputStream<GetObjectResponse> downloadFile(String fileName) {
        try {
            GetObjectRequest getRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileName)
                    .build();

            return s3Client.getObject(getRequest);
        } catch (Exception e) {
            log.error("Erreur lors de la récupération du fichier {} depuis Supabase S3", fileName, e);
            throw new RuntimeException("Fichier introuvable dans le stockage S3 : " + fileName, e);
        }
    }
}