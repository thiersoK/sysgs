//package cd.elshaddai.sysgs.finance.service.impl;
//
//import cd.elshaddai.sysgs.audit.annotations.Auditable;
//import cd.elshaddai.sysgs.common.exception.BusinessException;
//import cd.elshaddai.sysgs.common.exception.ResourceNotFoundException;
//import cd.elshaddai.sysgs.common.service.ReferenceGeneratorService;
//import cd.elshaddai.sysgs.document.repositories.DocumentRepository;
//import cd.elshaddai.sysgs.finance.dtos.requests.PaiementRequest;
//import cd.elshaddai.sysgs.finance.dtos.responses.PaiementResponse;
//import cd.elshaddai.sysgs.finance.entities.CompteFondation;
//import cd.elshaddai.sysgs.finance.entities.Paiement;
//import cd.elshaddai.sysgs.finance.enums.PaiementStatus;
//import cd.elshaddai.sysgs.finance.events.PaiementAnnuleEvent;
//import cd.elshaddai.sysgs.finance.events.PaiementEnregistreEvent;
//import cd.elshaddai.sysgs.finance.mappers.PaiementMapper;
//import cd.elshaddai.sysgs.finance.repositories.CompteFondationRepository;
//import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
//import cd.elshaddai.sysgs.finance.service.PaiementService;
//import cd.elshaddai.sysgs.finance.service.ReceiptGeneratorService;
//import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
//import cd.elshaddai.sysgs.souscription.enums.DossierStatus;
//import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
//import cd.elshaddai.sysgs.user.entities.User;
//import cd.elshaddai.sysgs.user.repositories.UserRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.context.ApplicationEventPublisher;
//import org.springframework.core.io.InputStreamResource;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import software.amazon.awssdk.core.ResponseInputStream;
//import software.amazon.awssdk.services.s3.model.GetObjectResponse;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.security.SecureRandom;
//import java.util.List;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class PaiementServiceImpl implements PaiementService {
//
//    private static final int CURRENCY_SCALE = 2;
//    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
//
//    private final PaiementRepository paiementRepository;
//    private final DossierSouscriptionRepository dossierRepository;
//    private final CompteFondationRepository compteRepository;
//    private final UserRepository userRepository;
//    private final ReferenceGeneratorService referenceGeneratorService;
//    private final ApplicationEventPublisher eventPublisher;
//    private final PaiementMapper paiementMapper;
//    private final ReceiptGeneratorService receiptGeneratorService;
//    private final DocumentRepository documentRepository;
//    private final SupabaseStorageService supabaseStorageService;
//
//    @Override
//    @Transactional
//    @Auditable(action = "CREATE", entite = "Paiement") // 👈 Géré automatiquement par l'AOP
//    public PaiementResponse enregistrerPaiement(PaiementRequest requestDto, UUID agentId) {
//        log.info("Traitement d'un nouveau paiement pour le dossier {}", requestDto.getNumeroDossier());
//
//        BigDecimal montantPaiement = normalizeAmount(requestDto.getMontant());
//
//        if (montantPaiement.compareTo(BigDecimal.ZERO) <= 0) {
//            throw new BusinessException("Le montant du paiement doit être strictement supérieur à zéro.");
//        }
//
//        User agent = userRepository.findById(agentId)
//                .orElseThrow(() -> new ResourceNotFoundException("Agent", "id", agentId));
//
//        DossierSouscription dossier = dossierRepository.findByNumeroDossier(requestDto.getNumeroDossier())
//                .orElseThrow(() -> new ResourceNotFoundException("DossierSouscription", "id", requestDto.getNumeroDossier()));
//
//        if (dossier.getStatus() == DossierStatus.EN_ATTENTE_VALIDATION) {
//            throw new BusinessException("Impossible d'encaisser un paiement : le dossier " + dossier.getNumeroDossier() + " est encore en attente de validation.");
//        }
//
//        if (dossier.getStatus() == DossierStatus.ANNULE || dossier.getStatus() == DossierStatus.SUSPENDU) {
//            throw new BusinessException("Impossible d'encaisser un paiement sur un dossier annulé ou suspendu");
//        }
//
//        CompteFondation compte = compteRepository.findById(requestDto.getCompteDestinataireId())
//                .orElseThrow(() -> new ResourceNotFoundException("CompteFondation", "id", requestDto.getCompteDestinataireId()));
//
//        if (!Boolean.TRUE.equals(compte.getIsActive())) {
//            throw new BusinessException("Le compte de destination est inactif");
//        }
//
//        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(dossier.getId()));
//        BigDecimal prixTotalDossier = normalizeAmount(dossier.getPrixTotal());
//        BigDecimal soldeRestantDuAvant = prixTotalDossier.subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);
//
//        if (montantPaiement.compareTo(soldeRestantDuAvant) > 0) {
//            throw new BusinessException("Le montant du paiement (" + montantPaiement +
//                    ") dépasse le solde restant dû (" + soldeRestantDuAvant + ")");
//        }
//
//        String refRecu = referenceGeneratorService.generateReference("REC");
//        String referenceTransaction = generateRandomReference(15);
//
//        Paiement paiement = paiementMapper.toEntity(requestDto, dossier, compte, agent, refRecu, montantPaiement);
//        paiement.setReferenceTransaction(referenceTransaction);
//
//        Paiement savedPaiement = paiementRepository.save(paiement);
//
//        compte.setSoldeActuel(normalizeAmount(compte.getSoldeActuel()).add(montantPaiement));
//        compteRepository.save(compte);
//
//        BigDecimal soldeRestantDuApres = soldeRestantDuAvant.subtract(montantPaiement).setScale(CURRENCY_SCALE, ROUNDING_MODE);
//        if (soldeRestantDuApres.compareTo(BigDecimal.ZERO) == 0) {
//            dossier.setStatus(DossierStatus.SOLDE);
//            dossierRepository.save(dossier);
//            log.info("Dossier {} intégralement soldé.", dossier.getNumeroDossier());
//        }
//
//        eventPublisher.publishEvent(new PaiementEnregistreEvent(this, savedPaiement, agentId));
//
//        return paiementMapper.toResponse(savedPaiement, soldeRestantDuApres);
//    }
//
//    @Override
//    @Transactional
//    @Auditable(action = "CANCEL", entite = "Paiement") // 👈 Géré automatiquement par l'AOP
//    public PaiementResponse annulerPaiement(UUID paiementId, String motifAnnulation, UUID adminId) {
//        log.info("Annulation du paiement {} par l'admin {}", paiementId, adminId);
//
//        Paiement paiement = paiementRepository.findById(paiementId)
//                .orElseThrow(() -> new ResourceNotFoundException("Paiement", "id", paiementId));
//
//        if (paiement.getStatus() == PaiementStatus.ANNULE) {
//            throw new BusinessException("Ce paiement est déjà annulé.");
//        }
//
//        BigDecimal montantPaiement = normalizeAmount(paiement.getMontant());
//
//        paiement.setStatus(PaiementStatus.ANNULE);
//        paiement.setMotif(paiement.getMotif() + " | ANNULATION : " + motifAnnulation);
//
//        CompteFondation compte = paiement.getCompteDestinataire();
//        BigDecimal nouveauSoldeCompte = normalizeAmount(compte.getSoldeActuel()).subtract(montantPaiement);
//        compte.setSoldeActuel(nouveauSoldeCompte);
//        compteRepository.save(compte);
//
//        DossierSouscription dossier = paiement.getDossier();
//        if (dossier.getStatus() == DossierStatus.SOLDE) {
//            dossier.setStatus(DossierStatus.EN_COURS_DE_PAIEMENT);
//            dossierRepository.save(dossier);
//        }
//
//        paiementRepository.save(paiement);
//
//        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(dossier.getId()));
//        BigDecimal soldeRestantDuApres = normalizeAmount(dossier.getPrixTotal()).subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);
//
//        eventPublisher.publishEvent(new PaiementAnnuleEvent(this, paiement, motifAnnulation, adminId));
//
//        return paiementMapper.toResponse(paiement, soldeRestantDuApres);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public PaiementResponse getPaiementById(UUID id) {
//        Paiement paiement = paiementRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Paiement", "id", id));
//
//        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(paiement.getDossier().getId()));
//        BigDecimal soldeRestantDu = normalizeAmount(paiement.getDossier().getPrixTotal()).subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);
//
//        return paiementMapper.toResponse(paiement, soldeRestantDu);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<PaiementResponse> getPaiementsByDossierId(String numeroDossier) {
//        log.info("Récupération de la liste des paiements pour le dossier {}", numeroDossier);
//
//        DossierSouscription dossier = dossierRepository.findByNumeroDossier(numeroDossier)
//                .orElseThrow(() -> new ResourceNotFoundException("DossierSouscription", "id", numeroDossier));
//
//        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(dossier.getId()));
//        BigDecimal prixTotalDossier = normalizeAmount(dossier.getPrixTotal());
//        BigDecimal soldeRestantDu = prixTotalDossier.subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);
//
//        List<Paiement> paiements = paiementRepository.findByDossierIdOrderByDatePaiementDesc(dossier.getId());
//
//        return paiements.stream()
//                .map(paiement -> paiementMapper.toResponse(paiement, soldeRestantDu))
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public byte[] genererRecuPdfDirect(UUID paiementId) {
//        Paiement paiement = paiementRepository.findById(paiementId)
//                .orElseThrow(() -> new ResourceNotFoundException("Paiement", "id", paiementId));
//
//        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(paiement.getDossier().getId()));
//        BigDecimal prixTotalDossier = normalizeAmount(paiement.getDossier().getPrixTotal());
//        BigDecimal soldeRestantDu = prixTotalDossier.subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);
//
//        return receiptGeneratorService.generateReceiptPdf(paiement, totalDejaPaye, soldeRestantDu);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public ResponseEntity<InputStreamResource> recupererRecuSupabaseS3(UUID paiementId) {
//        log.info("Récupération du reçu stocké sur Supabase S3 pour le paiement ID : {}", paiementId);
//
//        Paiement paiement = paiementRepository.findById(paiementId)
//                .orElseThrow(() -> new ResourceNotFoundException("Paiement", "id", paiementId));
//
//        var document = documentRepository.findByEntityTypeAndEntityId("PAIEMENT", paiementId)
//                .stream()
//                .findFirst()
//                .orElseThrow(() -> new ResourceNotFoundException("Document", "entityId", paiementId));
//
//        ResponseInputStream<GetObjectResponse> s3InputStream = supabaseStorageService.downloadFile(document.getFileName());
//
//        return ResponseEntity.ok()
//                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + document.getFileName() + "\"")
//                .contentType(MediaType.APPLICATION_PDF)
//                .body(new InputStreamResource(s3InputStream));
//    }
//
//    private String generateRandomReference(int length) {
//        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
//        SecureRandom random = new SecureRandom();
//        StringBuilder sb = new StringBuilder(length);
//
//        for (int i = 0; i < length; i++) {
//            int index = random.nextInt(characters.length());
//            sb.append(characters.charAt(index));
//        }
//
//        return sb.toString();
//    }
//
//    private BigDecimal normalizeAmount(BigDecimal amount) {
//        return (amount != null)
//                ? amount.setScale(CURRENCY_SCALE, ROUNDING_MODE)
//                : BigDecimal.ZERO.setScale(CURRENCY_SCALE, ROUNDING_MODE);
//    }
//}

//package cd.elshaddai.sysgs.finance.service.impl;
//
//import cd.elshaddai.sysgs.audit.annotations.Auditable;
//import cd.elshaddai.sysgs.exceptions.BusinessException;
//import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
//import cd.elshaddai.sysgs.common.service.ReferenceGeneratorService;
//import cd.elshaddai.sysgs.dashboard.services.DashboardService;
//import cd.elshaddai.sysgs.document.repositories.DocumentRepository;
//import cd.elshaddai.sysgs.finance.dtos.requests.PaiementRequest;
//import cd.elshaddai.sysgs.finance.dtos.responses.PaiementResponse;
//import cd.elshaddai.sysgs.finance.entities.CompteFondation;
//import cd.elshaddai.sysgs.finance.entities.Paiement;
//import cd.elshaddai.sysgs.finance.enums.PaiementStatus;
//import cd.elshaddai.sysgs.finance.events.PaiementAnnuleEvent;
//import cd.elshaddai.sysgs.finance.events.PaiementEnregistreEvent;
//import cd.elshaddai.sysgs.finance.mappers.PaiementMapper;
//import cd.elshaddai.sysgs.finance.repositories.CompteFondationRepository;
//import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
//import cd.elshaddai.sysgs.finance.service.PaiementService;
//import cd.elshaddai.sysgs.finance.service.ReceiptGeneratorService;
//import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
//import cd.elshaddai.sysgs.souscription.enums.DossierStatus;
//import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
//import cd.elshaddai.sysgs.user.entities.User;
//import cd.elshaddai.sysgs.user.repositories.UserRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.context.ApplicationEventPublisher;
//import org.springframework.core.io.InputStreamResource;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import software.amazon.awssdk.core.ResponseInputStream;
//import software.amazon.awssdk.services.s3.model.GetObjectResponse;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import java.security.SecureRandom;
//import java.util.List;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class PaiementServiceImpl implements PaiementService {
//
//    private static final int CURRENCY_SCALE = 2;
//    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;
//
//    private final PaiementRepository paiementRepository;
//    private final DossierSouscriptionRepository dossierRepository;
//    private final CompteFondationRepository compteRepository;
//    private final UserRepository userRepository;
//    private final ReferenceGeneratorService referenceGeneratorService;
//    private final ApplicationEventPublisher eventPublisher;
//    private final PaiementMapper paiementMapper;
//    private final ReceiptGeneratorService receiptGeneratorService;
//    private final DocumentRepository documentRepository;
//    private final SupabaseStorageService supabaseStorageService;
//
//    private final DashboardService   dashboardService;
//
//    @Override
//    @Transactional
//    @Auditable(action = "CREATE", entite = "Paiement")
//    public PaiementResponse enregistrerPaiement(PaiementRequest requestDto, UUID agentId) {
//        log.info("Traitement d'un nouveau paiement pour le dossier {}", requestDto.getNumeroDossier());
//
//        BigDecimal montantPaiement = normalizeAmount(requestDto.getMontant());
//
//        if (montantPaiement.compareTo(BigDecimal.ZERO) <= 0) {
//            throw new BusinessException("Le montant du paiement doit être strictement supérieur à zéro.");
//        }
//
//        User agent = userRepository.findById(agentId)
//                .orElseThrow(() -> new ResourceNotFoundException("Agent id"));
//
//        // 🔒 Verrouillage pessimiste du dossier pour éviter les conflits et race conditions sur le solde
//        DossierSouscription dossier = dossierRepository.findByNumeroDossierWithLock(requestDto.getNumeroDossier())
//                .orElseThrow(() -> new ResourceNotFoundException("DossierSouscription numeroDossier"));
//
//        if (dossier.getStatus() == DossierStatus.EN_ATTENTE_VALIDATION) {
//            throw new BusinessException("Impossible d'encaisser un paiement : le dossier " + dossier.getNumeroDossier() + " est encore en attente de validation.");
//        }
//
//        if (dossier.getStatus() == DossierStatus.ANNULE || dossier.getStatus() == DossierStatus.SUSPENDU) {
//            throw new BusinessException("Impossible d'encaisser un paiement sur un dossier annulé ou suspendu");
//        }
//
//        CompteFondation compte = compteRepository.findById(requestDto.getCompteDestinataireId())
//                .orElseThrow(() -> new ResourceNotFoundException("CompteFondation id"));
//
//        if (!Boolean.TRUE.equals(compte.getIsActive())) {
//            throw new BusinessException("Le compte de destination est inactif");
//        }
//
//        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(dossier.getId()));
//        BigDecimal prixTotalDossier = normalizeAmount(dossier.getPrixTotal());
//        BigDecimal soldeRestantDuAvant = prixTotalDossier.subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);
//
//        if (montantPaiement.compareTo(soldeRestantDuAvant) > 0) {
//            throw new BusinessException("Le montant du paiement (" + montantPaiement +
//                    ") dépasse le solde restant dû (" + soldeRestantDuAvant + ")");
//        }
//
//        String refRecu = referenceGeneratorService.generateReference("REC");
//        String referenceTransaction = generateRandomReference(15);
//
//        Paiement paiement = paiementMapper.toEntity(requestDto, dossier, compte, agent, refRecu, montantPaiement);
//        paiement.setReferenceTransaction(referenceTransaction);
//
//        Paiement savedPaiement = paiementRepository.save(paiement);
//
//        compte.setSoldeActuel(normalizeAmount(compte.getSoldeActuel()).add(montantPaiement));
//        compteRepository.save(compte);
//
//        BigDecimal soldeRestantDuApres = soldeRestantDuAvant.subtract(montantPaiement).setScale(CURRENCY_SCALE, ROUNDING_MODE);
//        if (soldeRestantDuApres.compareTo(BigDecimal.ZERO) == 0) {
//            dossier.setStatus(DossierStatus.SOLDE);
//            dossierRepository.save(dossier);
//            log.info("Dossier {} intégralement soldé.", dossier.getNumeroDossier());
//        }
//
//        eventPublisher.publishEvent(new PaiementEnregistreEvent(this, savedPaiement, agentId));
//
//        // 🔄 Rafraîchissement automatique des vues matérialisées BI du Dashboard
//        try {
//            dashboardService.refreshMaterializedView();
//        } catch (Exception e) {
//            log.warn("Impossible de rafraîchir les vues matérialisées du dashboard en arrière-plan", e);
//        }
//
//        return paiementMapper.toResponse(savedPaiement, soldeRestantDuApres);
//    }
//
//    @Override
//    @Transactional
//    @Auditable(action = "CANCEL", entite = "Paiement")
//    public PaiementResponse annulerPaiement(UUID paiementId, String motifAnnulation, UUID adminId) {
//        log.info("Annulation du paiement {} par l'admin {}", paiementId, adminId);
//
//        Paiement paiement = paiementRepository.findById(paiementId)
//                .orElseThrow(() -> new ResourceNotFoundException("Paiement id"));
//
//        if (paiement.getStatus() == PaiementStatus.ANNULE) {
//            throw new BusinessException("Ce paiement est déjà annulé.");
//        }
//
//        BigDecimal montantPaiement = normalizeAmount(paiement.getMontant());
//
//        paiement.setStatus(PaiementStatus.ANNULE);
//        paiement.setMotif(paiement.getMotif() + " | ANNULATION : " + motifAnnulation);
//
//        CompteFondation compte = paiement.getCompteDestinataire();
//        BigDecimal nouveauSoldeCompte = normalizeAmount(compte.getSoldeActuel()).subtract(montantPaiement);
//        compte.setSoldeActuel(nouveauSoldeCompte);
//        compteRepository.save(compte);
//
//        DossierSouscription dossier = paiement.getDossier();
//        if (dossier.getStatus() == DossierStatus.SOLDE) {
//            dossier.setStatus(DossierStatus.EN_COURS_DE_PAIEMENT);
//            dossierRepository.save(dossier);
//        }
//
//        paiementRepository.save(paiement);
//
//        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(dossier.getId()));
//        BigDecimal soldeRestantDuApres = normalizeAmount(dossier.getPrixTotal()).subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);
//
//        eventPublisher.publishEvent(new PaiementAnnuleEvent(this, paiement, motifAnnulation, adminId));
//
//        return paiementMapper.toResponse(paiement, soldeRestantDuApres);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public PaiementResponse getPaiementById(UUID id) {
//        Paiement paiement = paiementRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Paiement id"));
//
//        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(paiement.getDossier().getId()));
//        BigDecimal soldeRestantDu = normalizeAmount(paiement.getDossier().getPrixTotal()).subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);
//
//        return paiementMapper.toResponse(paiement, soldeRestantDu);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public List<PaiementResponse> getPaiementsByDossierId(String numeroDossier) {
//        log.info("Récupération de la liste des paiements pour le dossier {}", numeroDossier);
//
//        DossierSouscription dossier = dossierRepository.findByNumeroDossier(numeroDossier)
//                .orElseThrow(() -> new ResourceNotFoundException("DossierSouscription id"));
//
//        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(dossier.getId()));
//        BigDecimal prixTotalDossier = normalizeAmount(dossier.getPrixTotal());
//        BigDecimal soldeRestantDu = prixTotalDossier.subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);
//
//        List<Paiement> paiements = paiementRepository.findByDossierIdOrderByDatePaiementDesc(dossier.getId());
//
//        return paiements.stream()
//                .map(paiement -> paiementMapper.toResponse(paiement, soldeRestantDu))
//                .collect(Collectors.toList());
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public byte[] genererRecuPdfDirect(UUID paiementId) {
//        Paiement paiement = paiementRepository.findById(paiementId)
//                .orElseThrow(() -> new ResourceNotFoundException("Paiement id"));
//
//        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(paiement.getDossier().getId()));
//        BigDecimal prixTotalDossier = normalizeAmount(paiement.getDossier().getPrixTotal());
//        BigDecimal soldeRestantDu = prixTotalDossier.subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);
//
//        return receiptGeneratorService.generateReceiptPdf(paiement, totalDejaPaye, soldeRestantDu);
//    }
//
//    @Override
//    @Transactional(readOnly = true)
//    public ResponseEntity<InputStreamResource> recupererRecuSupabaseS3(UUID paiementId) {
//        log.info("Récupération du reçu stocké sur Supabase S3 pour le paiement ID : {}", paiementId);
//
//        Paiement paiement = paiementRepository.findById(paiementId)
//                .orElseThrow(() -> new ResourceNotFoundException("Paiement id"));
//
//        var document = documentRepository.findByEntityTypeAndEntityId("PAIEMENT", paiementId)
//                .stream()
//                .findFirst()
//                .orElseThrow(() -> new ResourceNotFoundException("Document entityId"));
//
//        ResponseInputStream<GetObjectResponse> s3InputStream = supabaseStorageService.downloadFile(document.getFileName());
//
//        return ResponseEntity.ok()
//                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + document.getFileName() + "\"")
//                .contentType(MediaType.APPLICATION_PDF)
//                .body(new InputStreamResource(s3InputStream));
//    }
//
//    private String generateRandomReference(int length) {
//        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
//        SecureRandom random = new SecureRandom();
//        StringBuilder sb = new StringBuilder(length);
//
//        for (int i = 0; i < length; i++) {
//            int index = random.nextInt(characters.length());
//            sb.append(characters.charAt(index));
//        }
//
//        return sb.toString();
//    }
//
//    private BigDecimal normalizeAmount(BigDecimal amount) {
//        return (amount != null)
//                ? amount.setScale(CURRENCY_SCALE, ROUNDING_MODE)
//                : BigDecimal.ZERO.setScale(CURRENCY_SCALE, ROUNDING_MODE);
//    }
//}

package cd.elshaddai.sysgs.finance.service.impl;

import cd.elshaddai.sysgs.audit.annotations.Auditable;
import cd.elshaddai.sysgs.common.service.ReferenceGeneratorService;
import cd.elshaddai.sysgs.dashboard.services.DashboardService;
import cd.elshaddai.sysgs.document.repositories.DocumentRepository;
import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.finance.dtos.requests.PaiementRequest;
import cd.elshaddai.sysgs.finance.dtos.responses.PaiementResponse;
import cd.elshaddai.sysgs.finance.entities.CompteFondation;
import cd.elshaddai.sysgs.finance.entities.Paiement;
import cd.elshaddai.sysgs.finance.enums.PaiementStatus;
import cd.elshaddai.sysgs.finance.events.PaiementAnnuleEvent;
import cd.elshaddai.sysgs.finance.events.PaiementEnregistreEvent;
import cd.elshaddai.sysgs.finance.mappers.PaiementMapper;
import cd.elshaddai.sysgs.finance.repositories.CompteFondationRepository;
import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
import cd.elshaddai.sysgs.finance.service.PaiementService;
import cd.elshaddai.sysgs.finance.service.ReceiptGeneratorService;
import cd.elshaddai.sysgs.patrimoine.entities.Parcelle;
import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import cd.elshaddai.sysgs.patrimoine.repositories.ParcelleRepository;
import cd.elshaddai.sysgs.patrimoine.service.ParcelleStateMachineService;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.enums.DossierStatus;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import cd.elshaddai.sysgs.user.entities.User;
import cd.elshaddai.sysgs.user.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaiementServiceImpl implements PaiementService {

    private static final int CURRENCY_SCALE = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    private final PaiementRepository paiementRepository;
    private final DossierSouscriptionRepository dossierRepository;
    private final ParcelleRepository parcelleRepository;
    private final ParcelleStateMachineService parcelleStateMachineService;
    private final CompteFondationRepository compteRepository;
    private final UserRepository userRepository;
    private final ReferenceGeneratorService referenceGeneratorService;
    private final ApplicationEventPublisher eventPublisher;
    private final PaiementMapper paiementMapper;
    private final ReceiptGeneratorService receiptGeneratorService;
    private final DocumentRepository documentRepository;
    private final SupabaseStorageService supabaseStorageService;
    private final DashboardService dashboardService;

    @Override
    @Transactional
    @Auditable(action = "CREATE", entite = "Paiement")
    public PaiementResponse enregistrerPaiement(PaiementRequest requestDto, UUID agentId) {
        log.info("Traitement d'un nouveau paiement pour le dossier {}", requestDto.getNumeroDossier());

        BigDecimal montantPaiement = normalizeAmount(requestDto.getMontant());

        if (montantPaiement.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Le montant du paiement doit être strictement supérieur à zéro.");
        }

        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent id"));

        // Verrouillage pessimiste du dossier pour éviter les conflits et race conditions sur le solde
        DossierSouscription dossier = dossierRepository.findByNumeroDossierWithLock(requestDto.getNumeroDossier())
                .orElseThrow(() -> new ResourceNotFoundException("DossierSouscription numeroDossier"));

        if (dossier.getStatus() == DossierStatus.EN_ATTENTE_VALIDATION) {
            throw new BusinessException("Impossible d'encaisser un paiement : le dossier " + dossier.getNumeroDossier() + " est encore en attente de validation.");
        }

        if (dossier.getStatus() == DossierStatus.ANNULE || dossier.getStatus() == DossierStatus.SUSPENDU) {
            throw new BusinessException("Impossible d'encaisser un paiement sur un dossier annulé ou suspendu");
        }

        CompteFondation compte = compteRepository.findById(requestDto.getCompteDestinataireId())
                .orElseThrow(() -> new ResourceNotFoundException("CompteFondation id"));

        if (!Boolean.TRUE.equals(compte.getIsActive())) {
            throw new BusinessException("Le compte de destination est inactif");
        }

        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(dossier.getId()));
        BigDecimal prixTotalDossier = normalizeAmount(dossier.getPrixTotal());
        BigDecimal soldeRestantDuAvant = prixTotalDossier.subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);

        if (montantPaiement.compareTo(soldeRestantDuAvant) > 0) {
            throw new BusinessException("Le montant du paiement (" + montantPaiement +
                    ") dépasse le solde restant dû (" + soldeRestantDuAvant + ")");
        }

        String refRecu = referenceGeneratorService.generateReference("REC");
        String referenceTransaction = generateRandomReference(15);

        Paiement paiement = paiementMapper.toEntity(requestDto, dossier, compte, agent, refRecu, montantPaiement);
        paiement.setReferenceTransaction(referenceTransaction);

        Paiement savedPaiement = paiementRepository.save(paiement);

        compte.setSoldeActuel(normalizeAmount(compte.getSoldeActuel()).add(montantPaiement));
        compteRepository.save(compte);

        BigDecimal soldeRestantDuApres = soldeRestantDuAvant.subtract(montantPaiement).setScale(CURRENCY_SCALE, ROUNDING_MODE);
        if (soldeRestantDuApres.compareTo(BigDecimal.ZERO) == 0) {
            dossier.setStatus(DossierStatus.SOLDE);
            dossierRepository.save(dossier);
            log.info("Dossier {} intégralement soldé.", dossier.getNumeroDossier());

            marquerParcelleVendueSiDossierSolde(dossier);
        }

        eventPublisher.publishEvent(new PaiementEnregistreEvent(this, savedPaiement, agentId));

        // Rafraîchissement automatique des vues matérialisées BI du Dashboard
        try {
            dashboardService.refreshMaterializedView();
        } catch (Exception e) {
            log.warn("Impossible de rafraîchir les vues matérialisées du dashboard en arrière-plan", e);
        }

        return paiementMapper.toResponse(savedPaiement, soldeRestantDuApres);
    }

    private void marquerParcelleVendueSiDossierSolde(DossierSouscription dossier) {
        if (dossier.getStatus() != DossierStatus.SOLDE) {
            return;
        }

        Parcelle parcelle = dossier.getParcelle();
        if (parcelle == null) {
            log.warn("Dossier {} soldé mais aucune parcelle associée.", dossier.getNumeroDossier());
            return;
        }

        ParcelleStatus statutActuel = parcelle.getStatus();
        if (statutActuel == ParcelleStatus.VENDUE) {
            return;
        }

        parcelleStateMachineService.validateTransition(statutActuel, ParcelleStatus.VENDUE);
        parcelle.setStatus(ParcelleStatus.VENDUE);
        parcelleRepository.save(parcelle);
        log.info("Parcelle {} passée au statut VENDUE suite au solde du dossier {}.",
                parcelle.getMatricule(), dossier.getNumeroDossier());
    }

    @Override
    @Transactional
    @Auditable(action = "CANCEL", entite = "Paiement")
    public PaiementResponse annulerPaiement(UUID paiementId, String motifAnnulation, UUID adminId) {
        log.info("Annulation du paiement {} par l'admin {}", paiementId, adminId);

        Paiement paiement = paiementRepository.findById(paiementId)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement id"));

        if (paiement.getStatus() == PaiementStatus.ANNULE) {
            throw new BusinessException("Ce paiement est déjà annulé.");
        }

        BigDecimal montantPaiement = normalizeAmount(paiement.getMontant());

        paiement.setStatus(PaiementStatus.ANNULE);
        String motifExistant = paiement.getMotif() != null ? paiement.getMotif() : "";
        paiement.setMotif(motifExistant + " | ANNULATION : " + motifAnnulation);

        CompteFondation compte = paiement.getCompteDestinataire();
        BigDecimal nouveauSoldeCompte = normalizeAmount(compte.getSoldeActuel()).subtract(montantPaiement);
        compte.setSoldeActuel(nouveauSoldeCompte);
        compteRepository.save(compte);

        DossierSouscription dossier = paiement.getDossier();
        if (dossier.getStatus() == DossierStatus.SOLDE) {
            dossier.setStatus(DossierStatus.EN_COURS_DE_PAIEMENT);
            dossierRepository.save(dossier);
        }

        paiementRepository.save(paiement);

        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(dossier.getId()));
        BigDecimal soldeRestantDuApres = normalizeAmount(dossier.getPrixTotal()).subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);

        eventPublisher.publishEvent(new PaiementAnnuleEvent(this, paiement, motifAnnulation, adminId));

        return paiementMapper.toResponse(paiement, soldeRestantDuApres);
    }

    @Override
    @Transactional(readOnly = true)
    public PaiementResponse getPaiementById(UUID id) {
        Paiement paiement = paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement id"));

        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(paiement.getDossier().getId()));
        BigDecimal soldeRestantDu = normalizeAmount(paiement.getDossier().getPrixTotal()).subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);

        return paiementMapper.toResponse(paiement, soldeRestantDu);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaiementResponse> getPaiementsByDossierId(String numeroDossier) {
        log.info("Récupération de la liste des paiements pour le dossier {}", numeroDossier);

        DossierSouscription dossier = dossierRepository.findByNumeroDossier(numeroDossier)
                .orElseThrow(() -> new ResourceNotFoundException("DossierSouscription id"));

        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(dossier.getId()));
        BigDecimal prixTotalDossier = normalizeAmount(dossier.getPrixTotal());
        BigDecimal soldeRestantDu = prixTotalDossier.subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);

        List<Paiement> paiements = paiementRepository.findByDossierIdOrderByDatePaiementDesc(dossier.getId());

        return paiements.stream()
                .map(paiement -> paiementMapper.toResponse(paiement, soldeRestantDu))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] genererRecuPdfDirect(UUID paiementId) {
        Paiement paiement = paiementRepository.findById(paiementId)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement id"));

        BigDecimal totalDejaPaye = normalizeAmount(paiementRepository.sumMontantValideByDossierId(paiement.getDossier().getId()));
        BigDecimal prixTotalDossier = normalizeAmount(paiement.getDossier().getPrixTotal());
        BigDecimal soldeRestantDu = prixTotalDossier.subtract(totalDejaPaye).setScale(CURRENCY_SCALE, ROUNDING_MODE);

        return receiptGeneratorService.generateReceiptPdf(paiement, totalDejaPaye, soldeRestantDu);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<InputStreamResource> recupererRecuSupabaseS3(UUID paiementId) {
        log.info("Récupération du reçu stocké sur Supabase S3 pour le paiement ID : {}", paiementId);

        Paiement paiement = paiementRepository.findById(paiementId)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement id"));

        var document = documentRepository.findByEntityTypeAndEntityId("PAIEMENT", paiementId)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Document entityId"));

        ResponseInputStream<GetObjectResponse> s3InputStream = supabaseStorageService.downloadFile(document.getFileName());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + document.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(s3InputStream));
    }

    private String generateRandomReference(int length) {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            int index = random.nextInt(characters.length());
            sb.append(characters.charAt(index));
        }

        return sb.toString();
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        return (amount != null)
                ? amount.setScale(CURRENCY_SCALE, ROUNDING_MODE)
                : BigDecimal.ZERO.setScale(CURRENCY_SCALE, ROUNDING_MODE);
    }
}