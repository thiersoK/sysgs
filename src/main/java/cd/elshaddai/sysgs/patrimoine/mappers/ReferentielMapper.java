package cd.elshaddai.sysgs.patrimoine.mappers;


import cd.elshaddai.sysgs.patrimoine.dtos.responses.ReferentielResponses.*;
import cd.elshaddai.sysgs.patrimoine.entities.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ReferentielMapper {

    // --- SITES ---
    public SiteResponse toSiteResponse(Site entity) {
        if (entity == null) {
            return null;
        }
        return new SiteResponse(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public List<SiteResponse> toSiteResponseList(List<Site> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toSiteResponse)
                .toList();
    }

    // --- CONCESSIONS ---
    public ConcessionResponse toConcessionResponse(Concession entity) {
        if (entity == null) {
            return null;
        }
        return new ConcessionResponse(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getSite() != null ? entity.getSite().getId() : null,
                entity.getSite() != null ? entity.getSite().getName() : null,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public List<ConcessionResponse> toConcessionResponseList(List<Concession> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toConcessionResponse)
                .toList();
    }

    // --- BLOCS ---
    public BlocResponse toBlocResponse(Bloc entity) {
        if (entity == null) {
            return null;
        }
        return new BlocResponse(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getConcession() != null ? entity.getConcession().getId() : null,
                entity.getConcession() != null ? entity.getConcession().getName() : null,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public List<BlocResponse> toBlocResponseList(List<Bloc> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toBlocResponse)
                .toList();
    }

    // --- AVENUES ---
    public AvenueResponse toAvenueResponse(Avenue entity) {
        if (entity == null) {
            return null;
        }
        return new AvenueResponse(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getBloc() != null ? entity.getBloc().getId() : null,
                entity.getBloc() != null ? entity.getBloc().getName() : null,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public List<AvenueResponse> toAvenueResponseList(List<Avenue> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream()
                .map(this::toAvenueResponse)
                .toList();
    }
}
