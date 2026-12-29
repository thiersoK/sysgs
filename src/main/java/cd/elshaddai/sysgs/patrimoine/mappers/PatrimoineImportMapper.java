package cd.elshaddai.sysgs.patrimoine.mappers;

import cd.elshaddai.sysgs.patrimoine.dtos.responses.ImportReportResponse;
import cd.elshaddai.sysgs.patrimoine.entities.*;
import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PatrimoineImportMapper {

    public Site toSiteEntity(String code, String name) {
        if (code == null || name == null) return null;
        return Site.builder()
                .code(code.trim().toUpperCase())
                .name(name.trim())
                .description("Importé automatiquement via fichier Excel")
                .build();
    }

    public Concession toConcessionEntity(String code, String name, Site site) {
        if (code == null || name == null || site == null) return null;
        return Concession.builder()
                .code(code.trim().toUpperCase())
                .name(name.trim())
                .site(site)
                .build();
    }

    public Bloc toBlocEntity(String code, String name, Concession concession) {
        if (code == null || name == null || concession == null) return null;
        return Bloc.builder()
                .code(code.trim().toUpperCase())
                .name(name.trim())
                .concession(concession)
                .build();
    }

    public Avenue toAvenueEntity(String code, String name, Bloc bloc) {
        if (code == null || name == null || bloc == null) return null;
        return Avenue.builder()
                .code(code.trim().toUpperCase())
                .name(name.trim())
                .bloc(bloc)
                .build();
    }

    public Parcelle toParcelleEntity(
            String numero,
            String refCadastrale,
            String matricule,
            BigDecimal largeur,
            BigDecimal longueur,
            BigDecimal prixUnitaireM2,
            ParcelleStatus status,
            Double latitude,
            Double longitude,
            String observations,
            Avenue avenue
    ) {
        BigDecimal superficie = (largeur != null && longueur != null)
                ? largeur.multiply(longueur).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal prixTotal = (superficie != null && prixUnitaireM2 != null)
                ? superficie.multiply(prixUnitaireM2).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return Parcelle.builder()
                .numero(numero)
                .numeroInterne(matricule)
                .referenceCadastrale(refCadastrale)
                .matricule(matricule)
                .largeur(largeur)
                .longueur(longueur)
                .superficie(superficie)
                .prixUnitaireM2(prixUnitaireM2)
                .prixTotal(prixTotal)
                .status(status != null ? status : ParcelleStatus.DISPONIBLE)
                .latitude(latitude)
                .longitude(longitude)
                .observations(observations)
                .avenue(avenue)
                .build();
    }
}