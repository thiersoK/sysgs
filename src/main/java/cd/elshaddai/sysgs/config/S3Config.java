//package cd.elshaddai.sysgs.config;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.util.StringUtils;
//import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
//import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
//import software.amazon.awssdk.regions.Region;
//import software.amazon.awssdk.services.s3.S3Client;
//import software.amazon.awssdk.services.s3.S3ClientBuilder;
//import software.amazon.awssdk.services.s3.S3Configuration;
//
//import java.net.URI;
//
//@Configuration
//public class S3Config {
//
//    private static final Logger log = LoggerFactory.getLogger(S3Config.class);
//
//    @Value("${aws.s3.endpoint-url:#{null}}")
//    private String endpointUrl;
//
//    @Value("${aws.s3.region:us-east-1}")
//    private String region;
//
//    @Value("${aws.s3.access-key:test}")
//    private String accessKey;
//
//    @Value("${aws.s3.secret-key:test}")
//    private String secretKey;
//
//    @Bean
//    public S3Client s3Client() {
//        log.info("Initialisation du S3Client - Endpoint: {}, Region: {}, AccessKey: {}, SecretKey : {}",
//                endpointUrl, region, accessKey, secretKey);
//
//        S3ClientBuilder builder = S3Client.builder()
//                .region(Region.of(region))
//                .credentialsProvider(StaticCredentialsProvider.create(
//                        AwsBasicCredentials.create(accessKey, secretKey)
//                ));
//
//        if (StringUtils.hasText(endpointUrl)) {
//            log.info("Endpoint S3 personnalisé détecté : {}", endpointUrl);
//            builder.endpointOverride(URI.create(endpointUrl))
//                    .serviceConfiguration(S3Configuration.builder()
//                            .pathStyleAccessEnabled(true)
//                            .build());
//        } else {
//            log.warn("Aucun endpoint-url défini ! La connexion se fera directement sur AWS Cloud.");
//        }
//
//        return builder.build();
//    }
//}

package cd.elshaddai.sysgs.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;

@Configuration
public class S3Config {

    private static final Logger log = LoggerFactory.getLogger(S3Config.class);

    @Value("${supabase.s3.endpoint-url}")
    private String endpointUrl;

    @Value("${supabase.s3.region:us-east-1}")
    private String region;

    @Value("${supabase.s3.access-key}")
    private String accessKey;

    @Value("${supabase.s3.secret-key}")
    private String secretKey;

    @Bean
    public S3Client s3Client() {
        log.info("Initialisation du S3Client pour Supabase Storage - Endpoint: {}, Region: {}", endpointUrl, region);

        return S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)
                ))
                .endpointOverride(URI.create(endpointUrl))
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(true) // Indispensable pour Supabase S3
                        .build())
                .build();
    }
}