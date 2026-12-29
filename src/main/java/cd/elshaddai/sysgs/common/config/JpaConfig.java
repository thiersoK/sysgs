package cd.elshaddai.sysgs.common.config;

import cd.elshaddai.sysgs.security.CustomUserDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;
import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaConfig {

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(Authentication::isAuthenticated)
                .map(Authentication::getPrincipal)
                .flatMap(principal -> {
                    if (principal instanceof CustomUserDetails userDetails) {
                        return Optional.ofNullable(userDetails.getUsername());
                    } else if (principal instanceof String username && !"anonymousUser".equalsIgnoreCase(username)) {
                        return Optional.of(username);
                    }
                    return Optional.empty();
                })
                .or(() -> Optional.of("SYSTEM"));
    }

//    //@Bean
//    public S3Client s3Client() {
//        return S3Client.builder()
//                .endpointOverride(URI.create("http://localhost:4566")) // Ou http://localstack:4566
//                .region(Region.US_EAST_1)
//                .credentialsProvider(StaticCredentialsProvider.create(
//                        AwsBasicCredentials.create("test", "test") // Clés factices acceptées par LocalStack
//                ))
//                .serviceConfiguration(S3Configuration.builder()
//                        .pathStyleAccessEnabled(true) // OBLIGATOIRE pour LocalStack
//                        .build())
//                .build();
//    }
}