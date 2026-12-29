package cd.elshaddai.sysgs.patrimoine.mappers;

import cd.elshaddai.sysgs.patrimoine.dtos.requests.ParcelleCreateRequest;
import cd.elshaddai.sysgs.patrimoine.dtos.responses.ParcelleResponse;
import cd.elshaddai.sysgs.patrimoine.entities.*;
import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import org.springframework.stereotype.Component;

/**
 * Mapper manuel pour la conversion des entités et DTOs liés au domaine des Parcelles.
 */
@Component
public class ParcelleMapper {

    /**
     * Convertit une requête de création en entité Parcelle.
     *
     * @param request   DTO de création
     * @param avenue    Entité Avenue associée
     * @param matricule Matricule généré pour la parcelle
     * @return Entité Parcelle construite
     */
    public Parcelle toEntity(ParcelleCreateRequest request, Avenue avenue, String matricule) {
        if (request == null) {
            return null;
        }

        Parcelle parcelle = Parcelle.builder()
                .numero(request.getNumero())
                .numeroInterne(matricule)
                .referenceCadastrale(request.getReferenceCadastrale())
                .matricule(matricule)
                .largeur(request.getLargeur())
                .longueur(request.getLongueur())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .prixUnitaireM2(request.getPrixUnitaireM2())
                .status(ParcelleStatus.DISPONIBLE)
                .observations(request.getObservations())
                .avenue(avenue)
                .build();

        // Déclenche le calcul automatique de la superficie et du prix total
        parcelle.calculateFinancialsAndSurface();

        return parcelle;
    }

    /**
     * Convertit une entité Parcelle en DTO ParcelleResponse avec navigation sécurisée.
     *
     * @param parcelle Entité Parcelle
     * @return DTO ParcelleResponse
     */
    public ParcelleResponse toResponse(Parcelle parcelle) {
        if (parcelle == null) {
            return null;
        }

        // Extraction sécurisée de la hiérarchie pour éviter des NullPointerException
        Avenue avenue = parcelle.getAvenue();
        Bloc bloc = (avenue != null) ? avenue.getBloc() : null;
        Concession concession = (bloc != null) ? bloc.getConcession() : null;
        Site site = (concession != null) ? concession.getSite() : null;

        return ParcelleResponse.builder()
                .id(parcelle.getId())
                //.matricule(parcelle.getMatricule())
                .numero(parcelle.getNumero())
                //.numeroInterne(parcelle.getNumeroInterne())
                .numeroInterne(parcelle.getMatricule())
                .referenceCadastrale(parcelle.getReferenceCadastrale())
                .largeur(parcelle.getLargeur())
                .longueur(parcelle.getLongueur())
                .superficie(parcelle.getSuperficie())
                .prixUnitaireM2(parcelle.getPrixUnitaireM2())
                .prixTotal(parcelle.getPrixTotal())
                .status(parcelle.getStatus())
                .observations(parcelle.getObservations())
                .avenueId(avenue != null ? avenue.getId() : null)
                .avenueName(avenue != null ? avenue.getName() : null)
                .blocName(bloc != null ? bloc.getName() : null)
                .concessionName(concession != null ? concession.getName() : null)
                .siteName(site != null ? site.getName() : null)
                .createdAt(parcelle.getCreatedAt())
                .updatedAt(parcelle.getUpdatedAt())
                .build();
    }
}
