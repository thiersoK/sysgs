package cd.elshaddai.sysgs.patrimoine.dtos.responses;


import java.time.LocalDateTime;
import java.util.UUID;

public class ReferentielResponses {

    public record SiteResponse(
            UUID id,
            String code,
            String name,
            String description,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    public record ConcessionResponse(
            UUID id,
            String code,
            String name,
            UUID siteId,
            String siteName,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    public record BlocResponse(
            UUID id,
            String code,
            String name,
            UUID concessionId,
            String concessionName,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}

    public record AvenueResponse(
            UUID id,
            String code,
            String name,
            UUID blocId,
            String blocName,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {}
}
