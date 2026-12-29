package cd.elshaddai.sysgs.patrimoine.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public class ReferentielRequests {

    public record SiteRequest(
            @NotBlank(message = "Le code du site est obligatoire")
            String code,

            @NotBlank(message = "Le nom du site est obligatoire")
            String name,

            String description
    ) {}

    public record ConcessionRequest(
            @NotBlank(message = "Le code de la concession est obligatoire")
            String code,

            @NotBlank(message = "Le nom de la concession est obligatoire")
            String name,

            @NotNull(message = "L'ID du site est obligatoire")
            UUID siteId
    ) {}

    public record BlocRequest(
            @NotBlank(message = "Le code du bloc est obligatoire")
            String code,

            @NotBlank(message = "Le nom du bloc est obligatoire")
            String name,

            @NotNull(message = "L'ID de la concession est obligatoire")
            UUID concessionId
    ) {}

    public record AvenueRequest(
            @NotBlank(message = "Le code de l'avenue est obligatoire")
            String code,

            @NotBlank(message = "Le nom de l'avenue est obligatoire")
            String name,

            @NotNull(message = "L'ID du bloc est obligatoire")
            UUID blocId
    ) {}
}