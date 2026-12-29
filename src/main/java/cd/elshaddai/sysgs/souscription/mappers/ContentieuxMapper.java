package cd.elshaddai.sysgs.souscription.mappers;


import cd.elshaddai.sysgs.souscription.dtos.requests.ContentieuxCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.ContentieuxResponse;
import cd.elshaddai.sysgs.souscription.entities.Contentieux;
import cd.elshaddai.sysgs.souscription.enums.StatutContentieux;
import org.springframework.stereotype.Component;

@Component
public class ContentieuxMapper {

    public Contentieux toEntity(ContentieuxCreateRequest request) {
        if (request == null) {
            return null;
        }
        Contentieux contentieux = new Contentieux();
        contentieux.setDossierId(request.dossierId());
        contentieux.setTypeContentieux(request.typeContentieux());
        // Par défaut à la création, le statut est EN_COURS
        contentieux.setStatut(StatutContentieux.EN_COURS);
        contentieux.setDateEmission(request.dateEmission());
        contentieux.setEcheancePaiement(request.echeancePaiement());
        contentieux.setDetailsRelance(request.detailsRelance());
        return contentieux;
    }

    public ContentieuxResponse toResponse(Contentieux entity) {
        if (entity == null) {
            return null;
        }
        return new ContentieuxResponse(
                entity.getId(),
                entity.getDossierId(),
                entity.getTypeContentieux(),
                entity.getStatut(),
                entity.getDateEmission(),
                entity.getEcheancePaiement(),
                entity.getDetailsRelance(),
                entity.getCreatedAt()
        );
    }
}
