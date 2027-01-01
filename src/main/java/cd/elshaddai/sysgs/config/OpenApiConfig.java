// package cd.elshaddai.sysgs.config;

// import io.swagger.v3.oas.models.Components;
// import io.swagger.v3.oas.models.OpenAPI;
// import io.swagger.v3.oas.models.info.Contact;
// import io.swagger.v3.oas.models.info.Info;
// import io.swagger.v3.oas.models.info.License;
// import io.swagger.v3.oas.models.security.SecurityRequirement;
// import io.swagger.v3.oas.models.security.SecurityScheme;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;

// @Configuration
// public class OpenApiConfig {

//     @Bean
//     public OpenAPI customOpenAPI() {
//         final String securitySchemeName = "bearerAuth";

//         return new OpenAPI()
//                 .info(new Info()
//                         .title("SYS-GS - Système de Gestion des Souscripteurs API")
//                         .version("1.0.0")
//                         .description("API REST pour la gestion du patrimoine foncier et du suivi financier de la Fondation EL-SHADDAÏ/MBA")
//                         .contact(new Contact()
//                                 .name("Support Technique SYS-GS")
//                                 .email("tech@elshaddai.cd"))
//                         .license(new License().name("Propriétaire").url("https://elshaddai.cd")))
//                 .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
//                 .components(new Components()
//                         .addSecuritySchemes(securitySchemeName,
//                                 new SecurityScheme()
//                                         .name(securitySchemeName)
//                                         .type(SecurityScheme.Type.HTTP)
//                                         .scheme("bearer")
//                                         .bearerFormat("JWT")
//                                         .description("Entrez le jeton JWT sous la forme : Bearer <votre_token>")));
//     }
// }

package cd.elshaddai.sysgs.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "SYS-GS - Système de Gestion des Souscripteurs API",
                version = "1.0.0",
                description = "API REST pour la gestion du patrimoine foncier et du suivi financier de la Fondation EL-SHADDAÏ/MBA",
                contact = @Contact(name = "Support Technique SYS-GS", email = "tech@elshaddai.cd"),
                license = @License(name = "Propriétaire", url = "https://elshaddai.cd")
        ),
        servers = {
                @Server(url = "https://sysgs-ui-gusv.vercel.app", description = "Production"),
                @Server(url = "http://localhost:8080", description = "Local")
        },
        security = @SecurityRequirement(name = "bearerAuth")
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Entrez le jeton JWT sous la forme : Bearer <votre_token>"
)
public class OpenApiConfig {
}