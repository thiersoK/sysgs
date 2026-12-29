package cd.elshaddai.sysgs.souscription.service;

import cd.elshaddai.sysgs.audit.annotations.Auditable;
import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.finance.entities.Paiement;
import cd.elshaddai.sysgs.finance.enums.PaiementStatus;
import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
import cd.elshaddai.sysgs.finance.service.PaiementService;
import cd.elshaddai.sysgs.finance.service.PaymentScheduleService;
import cd.elshaddai.sysgs.patrimoine.entities.Parcelle;
import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import cd.elshaddai.sysgs.patrimoine.repositories.ParcelleRepository;
import cd.elshaddai.sysgs.patrimoine.service.ParcelleStateMachineService;
import cd.elshaddai.sysgs.souscription.dtos.requests.DossierSouscriptionCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.DossierSouscriptionResponse;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.entities.Souscripteur;
import cd.elshaddai.sysgs.souscription.enums.DossierStatus;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import cd.elshaddai.sysgs.souscription.repositories.SouscripteurRepository;
import cd.elshaddai.sysgs.user.entities.User;
import cd.elshaddai.sysgs.user.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DossierSouscriptionService {

    private final DossierSouscriptionRepository dossierRepository;
    private final SouscripteurRepository souscripteurRepository;
    private final ParcelleRepository parcelleRepository;
    private final UserRepository userRepository;
    private final ParcelleStateMachineService parcelleStateMachineService;
    private final NumeroDossierGeneratorService numeroDossierGenerator;
    private final PaymentScheduleService paymentScheduleService;

    // ➕ Dépendances financières injectées pour la régulation
    private final PaiementRepository paiementRepository;
    private final PaiementService paiementService;

    //private static final Logger log = LoggerFactory.getLogger(DossierSouscriptionService.class);

    @Transactional
    @Auditable(action = "CREATE", entite = "DossierSouscription")
    public DossierSouscriptionResponse createDossier(DossierSouscriptionCreateRequest request, String currentUsername) {
        Souscripteur souscripteur = souscripteurRepository.findById(request.getSouscripteurId())
                .orElseThrow(() -> new ResourceNotFoundException("Souscripteur non trouvé : " + request.getSouscripteurId()));

        Parcelle parcelle = parcelleRepository.findByIdForUpdate(request.getParcelleId())
                .orElseThrow(() -> new ResourceNotFoundException("Parcelle non trouvée : " + request.getParcelleId()));

        if (parcelle.getStatus() != ParcelleStatus.DISPONIBLE) {
            throw new BusinessException("La parcelle " + parcelle.getMatricule() + " n'est pas disponible pour une souscription.");
        }

        boolean activeDossierExists = dossierRepository.existsByParcelleIdAndStatusNot(parcelle.getId(), DossierStatus.ANNULE);
        if (activeDossierExists) {
            throw new BusinessException("Un dossier d'acquisition actif existe déjà pour cette parcelle.");
        }

        User agent = userRepository.findByUsername(currentUsername).orElse(null);

        parcelleStateMachineService.validateTransition(parcelle.getStatus(), ParcelleStatus.RESERVEE);
        parcelle.setStatus(ParcelleStatus.RESERVEE);
        parcelleRepository.save(parcelle);

        String numDossier = numeroDossierGenerator.genererProchainNumero();

        DossierSouscription dossier = DossierSouscription.builder()
                .numeroDossier(numDossier)
                .souscripteur(souscripteur)
                .parcelle(parcelle)
                .prixTotal(parcelle.getPrixTotal())
                .dureePrevueMois(request.getDureePrevueMois())
                .dateOuverture(LocalDate.now())
                .status(DossierStatus.EN_ATTENTE_VALIDATION)
                .notesContractuelles(request.getNotesContractuelles())
                .agentInitiateur(agent)
                .build();

        try {
            DossierSouscription saved = dossierRepository.save(dossier);

            paymentScheduleService.genererEcheancierMensuel(
                    saved,
                    saved.getDureePrevueMois(),
                    saved.getDateOuverture().plusMonths(1)
            );

            return mapToResponse(saved);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new BusinessException("Conflit : Un dossier d'acquisition existe déjà pour cette parcelle.");
        }
    }

    @Transactional(readOnly = true)
    public DossierSouscriptionResponse getDossierById(UUID id) {
        DossierSouscription dossier = dossierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Dossier de souscription introuvable : " + id));
        return mapToResponse(dossier);
    }

    @Transactional(readOnly = true)
    public Page<DossierSouscriptionResponse> getAllDossiers(Pageable pageable) {
        return dossierRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Transactional
    @Auditable(action = "VALIDATE", entite = "DossierSouscription")
    public DossierSouscriptionResponse validateDossier(UUID dossierId, String currentUsername) {
        DossierSouscription dossier = dossierRepository.findById(dossierId)
                .orElseThrow(() -> new ResourceNotFoundException("Dossier introuvable : " + dossierId));

        if (dossier.getStatus() != DossierStatus.EN_ATTENTE_VALIDATION) {
            throw new BusinessException("Impossible de valider un dossier dans l'état : " + dossier.getStatus());
        }

        Parcelle parcelle = dossier.getParcelle();
        parcelleStateMachineService.validateTransition(parcelle.getStatus(), ParcelleStatus.SOUS_COMPROMIS);
        parcelle.setStatus(ParcelleStatus.SOUS_COMPROMIS);
        parcelleRepository.save(parcelle);

        dossier.setStatus(DossierStatus.EN_COURS_DE_PAIEMENT);
        DossierSouscription updated = dossierRepository.save(dossier);

        return mapToResponse(updated);
    }

    @Transactional
    @Auditable(action = "SUSPEND", entite = "DossierSouscription")
    public DossierSouscriptionResponse suspendDossier(UUID dossierId, String motif, String currentUsername) {
        DossierSouscription dossier = dossierRepository.findById(dossierId)
                .orElseThrow(() -> new ResourceNotFoundException("Dossier introuvable : " + dossierId));

        if (dossier.getStatus() != DossierStatus.EN_COURS_DE_PAIEMENT) {
            throw new BusinessException("Seul un dossier en cours de paiement peut être suspendu.");
        }

        dossier.setStatus(DossierStatus.SUSPENDU);
        if (motif != null && !motif.isBlank()) {
            String noteActuelle = dossier.getNotesContractuelles() != null ? dossier.getNotesContractuelles() : "";
            dossier.setNotesContractuelles((noteActuelle + " | Suspension: " + motif).trim());
        }

        DossierSouscription updated = dossierRepository.save(dossier);
        return mapToResponse(updated);
    }

    @Transactional
    @Auditable(action = "REACTIVATE", entite = "DossierSouscription")
    public DossierSouscriptionResponse reactivateDossier(UUID dossierId, String currentUsername) {
        DossierSouscription dossier = dossierRepository.findById(dossierId)
                .orElseThrow(() -> new ResourceNotFoundException("Dossier introuvable : " + dossierId));

        if (dossier.getStatus() != DossierStatus.SUSPENDU) {
            throw new BusinessException("Seul un dossier suspendu peut être réactivé.");
        }

        dossier.setStatus(DossierStatus.EN_COURS_DE_PAIEMENT);
        DossierSouscription updated = dossierRepository.save(dossier);
        return mapToResponse(updated);
    }

    @Transactional
    @Auditable(action = "CANCEL", entite = "DossierSouscription")
    public DossierSouscriptionResponse cancelDossier(
            UUID dossierId,
            String motif,
            String modeRegul,
            UUID dossierCibleId, // <-- Nouveau paramètre optionnel ou obligatoire si TRANSFERT
            String currentUsername) {

        DossierSouscription dossier = dossierRepository.findById(dossierId)
                .orElseThrow(() -> new ResourceNotFoundException("Dossier introuvable : " + dossierId));

        if (dossier.getStatus() == DossierStatus.ANNULE || dossier.getStatus() == DossierStatus.SOLDE) {
            throw new BusinessException("Impossible d'annuler un dossier déjà soldé ou annulé.");
        }

        // 1. Calcul du montant total déjà encaissé sur ce dossier source
        BigDecimal totalPaye = paiementRepository.sumMontantValideByDossierId(dossier.getId());
        if (totalPaye == null) {
            totalPaye = BigDecimal.ZERO;
        }

        User admin = userRepository.findByUsername(currentUsername).orElse(null);
        UUID adminId = admin != null ? admin.getId() : null;

        // 2. Application de la règle de contrôle interne en présence d'encaissements validés
        if (totalPaye.compareTo(BigDecimal.ZERO) > 0) {
            if (modeRegul == null || modeRegul.isBlank()) {
                throw new BusinessException("Ce dossier possède un encaissement validé de " + totalPaye +
                        " $. Veuillez spécifier un mode de régulation : [REMBOURSEMENT] ou [TRANSFERT].");
            }

            if (modeRegul.equalsIgnoreCase("REMBOURSEMENT")) {
                // Option A : Remboursement (code existant inchangé)
                List<Paiement> paiementsValides = paiementRepository.findByDossierIdAndStatus(dossier.getId(), PaiementStatus.VALIDE);
                for (Paiement p : paiementsValides) {
                    if (adminId != null) {
                        paiementService.annulerPaiement(
                                p.getId(),
                                "Annulation automatique suite à l'annulation du dossier : " + (motif != null ? motif : ""),
                                adminId
                        );
                    } else {
                        throw new BusinessException("Un administrateur authentifié est requis pour effectuer le remboursement.");
                    }
                }
                log.info("Option A (Remboursement) : Paiements du dossier annulés.");

            } else if (modeRegul.equalsIgnoreCase("TRANSFERT")) {
                // ===================================================================
                // Option B : TRANSFERT DES FONDS VERS UN AUTRE DOSSIER DU SOUSCRIPTEUR
                // ===================================================================
                if (dossierCibleId == null) {
                    throw new BusinessException("Le mode [TRANSFERT] exige de spécifier un dossier cible valide.");
                }

                DossierSouscription dossierCible = dossierRepository.findById(dossierCibleId)
                        .orElseThrow(() -> new ResourceNotFoundException("Dossier cible introuvable : " + dossierCibleId));

                // 1. Contrôle d'unicité / Propriétaire
                if (!dossierCible.getSouscripteur().getId().equals(dossier.getSouscripteur().getId())) {
                    throw new BusinessException("Le transfert de fonds ne peut s'effectuer que vers un autre dossier du même souscripteur.");
                }

                if (dossierCible.getStatus() == DossierStatus.ANNULE || dossierCible.getStatus() == DossierStatus.SOLDE) {
                    throw new BusinessException("Impossible de transférer des fonds vers un dossier cible qui est déjà annulé ou soldé.");
                }

                // 2. Récupération des paiements valides du dossier source
                List<Paiement> paiementsValides = paiementRepository.findByDossierIdAndStatus(dossier.getId(), PaiementStatus.VALIDE);

                for (Paiement p : paiementsValides) {
                    // A. Rattachement du paiement au nouveau dossier cible
                    p.setDossier(dossierCible);
                    paiementRepository.save(p);

                    // B. Ré-imputation comptable de ce paiement sur l'échéancier du dossier cible
                    paymentScheduleService.appliquerPaiementSurEcheancier(dossierCible, p);
                }

                // 3. Traçabilité dans les notes contractuelles des deux dossiers
                String noteSource = dossier.getNotesContractuelles() != null ? dossier.getNotesContractuelles() : "";
                dossier.setNotesContractuelles((noteSource + " | Fonds de " + totalPaye + "$ transférés vers le dossier " + dossierCible.getNumeroDossier()).trim());

                String noteCible = dossierCible.getNotesContractuelles() != null ? dossierCible.getNotesContractuelles() : "";
                dossierCible.setNotesContractuelles((noteCible + " | Réception de fonds en transfert du dossier annulé " + dossier.getNumeroDossier()).trim());
                dossierRepository.save(dossierCible);

                log.info("Option B (Transfert) : {} $ transférés du dossier {} vers le dossier {}.", totalPaye, dossier.getNumeroDossier(), dossierCible.getNumeroDossier());
            } else {
                throw new BusinessException("Mode de régulation inconnu. Utilisez 'REMBOURSEMENT' ou 'TRANSFERT'.");
            }
        }

        // 3. Clôture du dossier source et libération de la parcelle
        dossier.setStatus(DossierStatus.ANNULE);
        if (motif != null && !motif.isBlank()) {
            String noteActuelle = dossier.getNotesContractuelles() != null ? dossier.getNotesContractuelles() : "";
            dossier.setNotesContractuelles((noteActuelle + " | Annulation: " + motif).trim());
        }

        Parcelle parcelle = dossier.getParcelle();
        parcelleStateMachineService.validateTransition(parcelle.getStatus(), ParcelleStatus.DISPONIBLE);
        parcelle.setStatus(ParcelleStatus.DISPONIBLE);
        parcelleRepository.save(parcelle);

        DossierSouscription updated = dossierRepository.save(dossier);
        return mapToResponse(updated);
    }

    private DossierSouscriptionResponse mapToResponse(DossierSouscription d) {
        return DossierSouscriptionResponse.builder()
                .id(d.getId())
                .numeroDossier(d.getNumeroDossier())
                .souscripteurId(d.getSouscripteur().getId())
                .souscripteurDesignation(d.getSouscripteur().getDesignation())
                .parcelleId(d.getParcelle().getId())
                .parcelleMatricule(d.getParcelle().getMatricule())
                .prixTotal(d.getPrixTotal())
                .dureePrevueMois(d.getDureePrevueMois())
                .dateOuverture(d.getDateOuverture())
                .status(d.getStatus())
                .notesContractuelles(d.getNotesContractuelles())
                .agentInitiateurName(d.getAgentInitiateur() != null ? d.getAgentInitiateur().getUsername() : "SYSTEM")
                .createdAt(d.getCreatedAt())
                .build();
    }
}