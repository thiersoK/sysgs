package cd.elshaddai.sysgs.patrimoine.service;

import cd.elshaddai.sysgs.patrimoine.entities.Avenue;
import org.springframework.stereotype.Service;

@Service
public class MatriculeGeneratorService {

    /**
     * Génère un matricule unique et lisible basé sur l'arborescence foncière.
     * Format : [SITE_CODE]-[CONCESSION_CODE]-[BLOC_CODE]-[AVENUE_CODE]-[NUMERO]
     * Exemple : MIK1-C1-B1-AV1-25A
     */
    public String generateParcelleMatricule(Avenue avenue, String numero) {
        if (avenue == null || avenue.getBloc() == null ||
                avenue.getBloc().getConcession() == null ||
                avenue.getBloc().getConcession().getSite() == null) {
            throw new IllegalArgumentException("L'arborescence géographique est incomplète pour générer le matricule.");
        }

        String siteCode = avenue.getBloc().getConcession().getSite().getCode().toUpperCase();
        String concessionCode = avenue.getBloc().getConcession().getCode().toUpperCase();
        String blocCode = avenue.getBloc().getCode().toUpperCase();
        String avenueCode = avenue.getCode().toUpperCase();
        String formattedNumero = numero.trim().toUpperCase();

        return String.format("%s-%s-%s-%s-%s",
                siteCode, concessionCode, blocCode, avenueCode, formattedNumero);
    }
}
