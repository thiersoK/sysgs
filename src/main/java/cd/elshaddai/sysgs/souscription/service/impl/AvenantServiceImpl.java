//package cd.elshaddai.sysgs.souscription.service.impl;
//
//import cd.elshaddai.sysgs.souscription.dtos.requests.AvenantCreateRequest;
//import cd.elshaddai.sysgs.souscription.dtos.responses.AvenantResponse;
//import cd.elshaddai.sysgs.souscription.entities.Avenant;
//import cd.elshaddai.sysgs.souscription.mappers.AvenantMapper;
//import cd.elshaddai.sysgs.souscription.repositories.AvenantRepository;
//import cd.elshaddai.sysgs.souscription.service.AvenantService;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import java.util.List;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class AvenantServiceImpl implements AvenantService {
//
//    private final AvenantRepository avenantRepository;
//    private final AvenantMapper avenantMapper;
//
//    @Override
//    @Transactional
//    public AvenantResponse creerAvenant(AvenantCreateRequest request) {
//        Avenant avenant = avenantMapper.toEntity(request);
//        Avenant saved = avenantRepository.save(avenant);
//        return avenantMapper.toResponse(saved);
//    }
//
//    @Override
//    public List<AvenantResponse> listerParDossier(UUID dossierId) {
//        return avenantRepository.findByDossierId(dossierId).stream()
//                .map(avenantMapper::toResponse)
//                .collect(Collectors.toList());
//    }
//}

package cd.elshaddai.sysgs.souscription.service.impl;

import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.finance.service.PaymentScheduleService;
import cd.elshaddai.sysgs.patrimoine.entities.Parcelle;
import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import cd.elshaddai.sysgs.patrimoine.repositories.ParcelleRepository;
import cd.elshaddai.sysgs.patrimoine.service.ParcelleStateMachineService;
import cd.elshaddai.sysgs.souscription.dtos.requests.AvenantCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.AvenantResponse;
import cd.elshaddai.sysgs.souscription.entities.Avenant;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.enums.DossierStatus;
import cd.elshaddai.sysgs.souscription.mappers.AvenantMapper;
import cd.elshaddai.sysgs.souscription.repositories.AvenantRepository;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import cd.elshaddai.sysgs.souscription.service.AvenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AvenantServiceImpl implements AvenantService {

    private final AvenantRepository avenantRepository;
    private final DossierSouscriptionRepository dossierRepository;
    private final ParcelleRepository parcelleRepository;
    private final ParcelleStateMachineService parcelleStateMachineService;
    private final PaymentScheduleService paymentScheduleService;
    private final AvenantMapper avenantMapper;

    @Override
    @Transactional
    public AvenantResponse creerAvenant(AvenantCreateRequest request) {
        DossierSouscription dossier = dossierRepository.findById(request.dossierId())
                .orElseThrow(() -> new ResourceNotFoundException("Dossier introuvable : " + request.dossierId()));

        if (dossier.getStatus() == DossierStatus.SOLDE || dossier.getStatus() == DossierStatus.ANNULE) {
            throw new BusinessException("Impossible de créer un avenant sur un dossier " + dossier.getStatus() + ".");
        }

        switch (request.typeAvenant()) {
            case REVISION_DUREE -> {
                int nouvelleDuree;
                try {
                    nouvelleDuree = Integer.parseInt(request.nouvelleValeur().trim());
                } catch (Exception e) {
                    throw new BusinessException("La nouvelle durée doit être un nombre entier valide.");
                }
                if (nouvelleDuree <= 0) {
                    throw new BusinessException("La nouvelle durée doit être strictement supérieure à 0 mois.");
                }

                dossier.setDureePrevueMois(nouvelleDuree);
                dossierRepository.save(dossier);

                paymentScheduleService.genererEcheancierMensuel(
                        dossier,
                        nouvelleDuree,
                        dossier.getDateOuverture().plusMonths(1)
                );
            }

            case REVISION_MONTANT -> {
                BigDecimal nouveauMontant;
                try {
                    nouveauMontant = new BigDecimal(request.nouvelleValeur().trim());
                } catch (Exception e) {
                    throw new BusinessException("Le nouveau montant doit être une valeur décimale valide.");
                }
                if (nouveauMontant.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new BusinessException("Le nouveau montant doit être strictement supérieur à 0.");
                }

                dossier.setPrixTotal(nouveauMontant);
                dossierRepository.save(dossier);

                paymentScheduleService.genererEcheancierMensuel(
                        dossier,
                        dossier.getDureePrevueMois(),
                        dossier.getDateOuverture().plusMonths(1)
                );
            }

            case CHANGEMENT_PARCELLE -> {
                String numeroInterneParcelle = request.nouvelleValeur() != null
                        ? request.nouvelleValeur().trim()
                        : "";
                if (numeroInterneParcelle.isEmpty()) {
                    throw new BusinessException("Le numéro interne de la nouvelle parcelle est obligatoire.");
                }

                Parcelle ancienneParcelle = dossier.getParcelle();
                if (ancienneParcelle != null) {
                    parcelleStateMachineService.validateTransition(ancienneParcelle.getStatus(), ParcelleStatus.DISPONIBLE);
                    ancienneParcelle.setStatus(ParcelleStatus.DISPONIBLE);
                    parcelleRepository.save(ancienneParcelle);
                }

                Parcelle nouvelleParcelle = parcelleRepository.findByNumeroInterne(numeroInterneParcelle)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Nouvelle parcelle introuvable avec le numéro interne : " + numeroInterneParcelle
                        ));

                if (nouvelleParcelle.getStatus() != ParcelleStatus.DISPONIBLE) {
                    throw new BusinessException(
                            "La nouvelle parcelle " + nouvelleParcelle.getNumeroInterne() + " n'est pas disponible pour un changement."
                    );
                }

                ParcelleStatus statutCible = (dossier.getStatus() == DossierStatus.EN_COURS_DE_PAIEMENT)
                        ? ParcelleStatus.SOUS_COMPROMIS
                        : ParcelleStatus.RESERVEE;

                parcelleStateMachineService.validateTransition(nouvelleParcelle.getStatus(), statutCible);
                nouvelleParcelle.setStatus(statutCible);
                parcelleRepository.save(nouvelleParcelle);

                dossier.setParcelle(nouvelleParcelle);
                dossier.setPrixTotal(nouvelleParcelle.getPrixTotal());
                dossierRepository.save(dossier);

                paymentScheduleService.genererEcheancierMensuel(
                        dossier,
                        dossier.getDureePrevueMois(),
                        dossier.getDateOuverture().plusMonths(1)
                );
            }

            case CONDITIONS_SPECIALES -> {
                String notesActuelles = dossier.getNotesContractuelles() != null ? dossier.getNotesContractuelles() : "";
                String motif = request.motif() != null ? request.motif().trim() : "";
                dossier.setNotesContractuelles((notesActuelles + " | Avenant (Conditions Spéciales) : " + motif).trim());
                dossierRepository.save(dossier);
            }

            default -> throw new BusinessException("Type d'avenant non pris en charge : " + request.typeAvenant());
        }

        Avenant avenant = avenantMapper.toEntity(request);
        Avenant saved = avenantRepository.save(avenant);

        return avenantMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvenantResponse> listerParDossier(UUID dossierId) {
        return avenantRepository.findByDossierId(dossierId).stream()
                .map(avenantMapper::toResponse)
                .toList();
    }
}