package cd.elshaddai.sysgs.souscription.mappers;


import cd.elshaddai.sysgs.souscription.dtos.requests.AvenantCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.AvenantResponse;
import cd.elshaddai.sysgs.souscription.entities.Avenant;
import org.springframework.stereotype.Component;

@Component
public class AvenantMapper {

    public Avenant toEntity(AvenantCreateRequest request) {
        if (request == null) {
            return null;
        }
        Avenant avenant = new Avenant();
        avenant.setDossierId(request.dossierId());
        avenant.setTypeAvenant(request.typeAvenant());
        avenant.setAncienneValeur(request.ancienneValeur());
        avenant.setNouvelleValeur(request.nouvelleValeur());
        avenant.setMotif(request.motif());
        avenant.setDateEffet(request.dateEffet());
        return avenant;
    }

    public AvenantResponse toResponse(Avenant entity) {
        if (entity == null) {
            return null;
        }
        return new AvenantResponse(
                entity.getId(),
                entity.getDossierId(),
                entity.getTypeAvenant(),
                entity.getAncienneValeur(),
                entity.getNouvelleValeur(),
                entity.getMotif(),
                entity.getDateEffet(),
                entity.getCreatedAt()
        );
    }
}
