package cd.elshaddai.sysgs.finance.mappers;

import cd.elshaddai.sysgs.finance.dtos.requests.PaiementRequest;
import cd.elshaddai.sysgs.finance.dtos.responses.PaiementResponse;
import cd.elshaddai.sysgs.finance.entities.CompteFondation;
import cd.elshaddai.sysgs.finance.entities.Paiement;
import cd.elshaddai.sysgs.finance.enums.PaiementStatus;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.user.entities.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PaiementMapper {

    private static final int CURRENCY_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    /**
     * Convertit une entité Paiement vers PaiementResponse avec gestion du solde restant dû.
     */
    public PaiementResponse toResponse(Paiement paiement, BigDecimal soldeRestantDu) {
        if (paiement == null) {
            return null;
        }

        String nomAgent = null;
        if (paiement.getAgentCaissier() != null) {
            String prenom = paiement.getAgentCaissier().getPrenom() != null ? paiement.getAgentCaissier().getPrenom() : "";
            String nom = paiement.getAgentCaissier().getNom() != null ? paiement.getAgentCaissier().getNom() : "";
            nomAgent = (prenom + " " + nom).trim();
        }

        return PaiementResponse.builder()
                .id(paiement.getId())
                .referenceRecu(paiement.getReferenceRecu())
                .dossierId(paiement.getDossier() != null ? paiement.getDossier().getId() : null)
                .referenceDossier(paiement.getDossier() != null ? paiement.getDossier().getNumeroDossier() : null)
                .nomCompteDestinataire(paiement.getCompteDestinataire() != null ? paiement.getCompteDestinataire().getNom() : null)
                .montant(normalizeAmount(paiement.getMontant()))
                .datePaiement(paiement.getDatePaiement())
                .modePaiement(paiement.getModePaiement())
                .referenceTransaction(paiement.getReferenceTransaction())
                .status(paiement.getStatus())
                .motif(paiement.getMotif())
                .nomAgentCaissier(nomAgent)
                .soldeRestantDu(normalizeAmount(soldeRestantDu))
                .build();
    }

    /**
     * Construit une entité Paiement à partir de la requête DTO et des entités dépendantes.
     */
    public Paiement toEntity(PaiementRequest request,
                             DossierSouscription dossier,
                             CompteFondation compte,
                             User agent,
                             String referenceRecu,
                             BigDecimal montantNormalise) {
        if (request == null) {
            return null;
        }

        return Paiement.builder()
                .referenceRecu(referenceRecu)
                .dossier(dossier)
                .compteDestinataire(compte)
                .montant(montantNormalise)
                .datePaiement(request.getDatePaiement())
                .modePaiement(request.getModePaiement())
                //.referenceTransaction(request.getReferenceTransaction())
                .motif(request.getMotif())
                .agentCaissier(agent)
                .status(PaiementStatus.VALIDE)
                .build();
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        return (amount != null)
                ? amount.setScale(CURRENCY_SCALE, ROUNDING_MODE)
                : BigDecimal.ZERO.setScale(CURRENCY_SCALE, ROUNDING_MODE);
    }
}