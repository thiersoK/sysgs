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
import java.util.stream.Collectors;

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

        // Traitement métier selon le type d'avenant (Enum TypeAvenant)
        switch (request.typeAvenant()) {
            case REVISION_DUREE:
                int nouvelleDuree;
                try {
                    nouvelleDuree = Integer.parseInt(request.nouvelleValeur());
                } catch (NumberFormatException e) {
                    throw new BusinessException("La nouvelle durée doit être un nombre entier valide.");
                }

                dossier.setDureePrevueMois(nouvelleDuree);
                dossierRepository.save(dossier);

                // Régénération de l'échéancier avec la nouvelle durée
                paymentScheduleService.genererEcheancierMensuel(dossier, nouvelleDuree, dossier.getDateOuverture().plusMonths(1));
                break;

            case REVISION_MONTANT:
                BigDecimal nouveauMontant;
                try {
                    nouveauMontant = new BigDecimal(request.nouvelleValeur());
                } catch (NumberFormatException e) {
                    throw new BusinessException("Le nouveau montant doit être une valeur décimale valide.");
                }

                dossier.setPrixTotal(nouveauMontant);
                dossierRepository.save(dossier);

                // Régénération de l'échéancier sur la base du nouveau montant total
                paymentScheduleService.genererEcheancierMensuel(dossier, dossier.getDureePrevueMois(), dossier.getDateOuverture().plusMonths(1));
                break;

            case CHANGEMENT_PARCELLE:
                // Le champ nouvelleValeur correspond désormais au numéro interne de la parcelle (ex: "P-045")
                String numeroInterneParcelle = request.nouvelleValeur();
                if (numeroInterneParcelle == null || numeroInterneParcelle.isBlank()) {
                    throw new BusinessException("Le numéro interne de la nouvelle parcelle est obligatoire.");
                }

                // 1. Libérer l'ancienne parcelle rattachée au dossier
                Parcelle ancienneParcelle = dossier.getParcelle();
                if (ancienneParcelle != null) {
                    parcelleStateMachineService.validateTransition(ancienneParcelle.getStatus(), ParcelleStatus.DISPONIBLE);
                    ancienneParcelle.setStatus(ParcelleStatus.DISPONIBLE);
                    parcelleRepository.save(ancienneParcelle);
                }

                // 2. Rechercher la nouvelle parcelle par son numéro interne
                Parcelle nouvelleParcelle = parcelleRepository.findByNumeroInterne(numeroInterneParcelle)
                        .orElseThrow(() -> new ResourceNotFoundException("Nouvelle parcelle introuvable avec le numéro interne : " + numeroInterneParcelle));

                if (nouvelleParcelle.getStatus() != ParcelleStatus.DISPONIBLE) {
                    throw new BusinessException("La nouvelle parcelle " + nouvelleParcelle.getNumeroInterne() + " n'est pas disponible pour un changement.");
                }

                // 3. Déterminer le statut cible de la nouvelle parcelle selon l'état actuel du dossier
                ParcelleStatus statutCible = (dossier.getStatus() == DossierStatus.EN_COURS_DE_PAIEMENT)
                        ? ParcelleStatus.SOUS_COMPROMIS
                        : ParcelleStatus.RESERVEE;

                parcelleStateMachineService.validateTransition(nouvelleParcelle.getStatus(), statutCible);
                nouvelleParcelle.setStatus(statutCible);
                parcelleRepository.save(nouvelleParcelle);

                // 4. Mettre à jour le dossier avec la nouvelle parcelle et son prix total
                dossier.setParcelle(nouvelleParcelle);
                dossier.setPrixTotal(nouvelleParcelle.getPrixTotal());
                dossierRepository.save(dossier);

                // 5. Régénérer l'échéancier financier en fonction du nouveau prix total de la parcelle
                paymentScheduleService.genererEcheancierMensuel(dossier, dossier.getDureePrevueMois(), dossier.getDateOuverture().plusMonths(1));
                break;

            case CONDITIONS_SPECIALES:
                // Pour les conditions spéciales, on met simplement à jour les notes contractuelles du dossier si nécessaire
                String notesActuelles = dossier.getNotesContractuelles() != null ? dossier.getNotesContractuelles() : "";
                dossier.setNotesContractuelles((notesActuelles + " | Avenant (Conditions Spéciales) : " + request.motif()).trim());
                dossierRepository.save(dossier);
                break;

            default:
                throw new BusinessException("Type d'avenant non pris en charge : " + request.typeAvenant());
        }

        // 6. Enregistrement immuable de l'avenant pour la traçabilité juridique
        Avenant avenant = avenantMapper.toEntity(request);
        Avenant saved = avenantRepository.save(avenant);

        return avenantMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvenantResponse> listerParDossier(UUID dossierId) {
        return avenantRepository.findByDossierId(dossierId).stream()
                .map(avenantMapper::toResponse)
                .collect(Collectors.toList());
    }
}