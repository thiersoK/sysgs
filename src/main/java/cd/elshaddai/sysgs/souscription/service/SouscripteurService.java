//package cd.elshaddai.sysgs.souscription.service;
//
//import cd.elshaddai.sysgs.audit.annotations.Auditable;
//import cd.elshaddai.sysgs.exceptions.BusinessException;
//import cd.elshaddai.sysgs.exceptions.DuplicateResourceException;
//import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
//import cd.elshaddai.sysgs.souscription.dtos.requests.AyantDroitDTO;
//import cd.elshaddai.sysgs.souscription.dtos.requests.SouscripteurCreateRequest;
//import cd.elshaddai.sysgs.souscription.dtos.requests.SouscripteurUpdateRequest;
//import cd.elshaddai.sysgs.souscription.dtos.responses.SouscripteurResponse;
//import cd.elshaddai.sysgs.souscription.entities.AyantDroit;
//import cd.elshaddai.sysgs.souscription.entities.Souscripteur;
//import cd.elshaddai.sysgs.souscription.enums.TypeSouscripteur;
//import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
//import cd.elshaddai.sysgs.souscription.repositories.SouscripteurRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//@Service
//@RequiredArgsConstructor
//public class SouscripteurService {
//
//    private final SouscripteurRepository souscripteurRepository;
//    private final DossierSouscriptionRepository dossierSouscriptionRepository;
//    private final MatriculeClientGeneratorService matriculeGeneratorService;
//
//    @Transactional
//    @Auditable(action = "CREATE", entite = "Souscripteur")
//    public SouscripteurResponse createSouscripteur(SouscripteurCreateRequest request) {
//        String telephone = normalizeRequired(request.getTelephone());
//        if (souscripteurRepository.existsByTelephone(telephone)) {
//            throw new DuplicateResourceException("Un souscripteur existe déjà avec ce numéro de téléphone.");
//        }
//
//        TypeSouscripteur type = request.getTypeSouscripteur();
//        validateTypeSouscripteur(type, request.getNom(), request.getRaisonSociale());
//        validateAyantsDroitParts(request.getAyantsDroit());
//
//        String matricule = matriculeGeneratorService.generateNextMatricule();
//        boolean isMorale = type == TypeSouscripteur.PERSONNE_MORALE;
//
//        Souscripteur s = Souscripteur.builder()
//                .matriculeClient(matricule)
//                .typeSouscripteur(type)
//                .nom(!isMorale ? normalizeNullable(request.getNom()) : null)
//                .postnom(!isMorale ? normalizeNullable(request.getPostnom()) : null)
//                .prenom(!isMorale ? normalizeNullable(request.getPrenom()) : null)
//                .dateNaissance(!isMorale ? request.getDateNaissance() : null)
//                .lieuNaissance(!isMorale ? normalizeNullable(request.getLieuNaissance()) : null)
//                .typePieceIdentite(!isMorale ? request.getTypePieceIdentite() : null)
//                .numeroPieceIdentite(!isMorale ? normalizeNullable(request.getNumeroPieceIdentite()) : null)
//                .profession(!isMorale ? normalizeNullable(request.getProfession()) : null)
//                .raisonSociale(isMorale ? normalizeNullable(request.getRaisonSociale()) : null)
//                .formeJuridique(isMorale ? normalizeNullable(request.getFormeJuridique()) : null)
//                .rccm(isMorale ? normalizeNullable(request.getRccm()) : null)
//                .numeroImpot(isMorale ? normalizeNullable(request.getNumeroImpot()) : null)
//                .representantLegal(isMorale ? normalizeNullable(request.getRepresentantLegal()) : null)
//                .fonctionRepresentant(isMorale ? normalizeNullable(request.getFonctionRepresentant()) : null)
//                .telephone(telephone)
//                .email(normalizeNullable(request.getEmail()))
//                .adresse(normalizeRequired(request.getAdresse()))
//                .build();
//
//        if (!isMorale && request.getAyantsDroit() != null && !request.getAyantsDroit().isEmpty()) {
//            s.setAyantsDroit(buildAyantsDroit(request.getAyantsDroit(), s));
//        }
//
//        Souscripteur saved = souscripteurRepository.saveAndFlush(s);
//        return mapToResponse(saved);
//    }
//
//    @Transactional
//    @Auditable(action = "UPDATE", entite = "Souscripteur")
//    public SouscripteurResponse updateSouscripteur(UUID id, SouscripteurUpdateRequest request) {
//        Souscripteur s = findSouscripteurOrThrow(id);
//
//        String requestedPhone = normalizeNullable(request.getTelephone());
//        String currentPhone = normalizeNullable(s.getTelephone());
//        if (requestedPhone != null && !requestedPhone.equals(currentPhone)) {
//            if (souscripteurRepository.existsByTelephoneAndIdNot(requestedPhone, id)) {
//                throw new DuplicateResourceException("Un souscripteur existe déjà avec ce numéro de téléphone.");
//            }
//            s.setTelephone(requestedPhone);
//        }
//
//        TypeSouscripteur targetType = request.getTypeSouscripteur() != null
//                ? request.getTypeSouscripteur()
//                : s.getTypeSouscripteur();
//        s.setTypeSouscripteur(targetType);
//
//        if (request.getEmail() != null) {
//            s.setEmail(normalizeNullable(request.getEmail()));
//        }
//        if (request.getAdresse() != null) {
//            s.setAdresse(normalizeRequired(request.getAdresse()));
//        }
//
//        if (request.getAyantsDroit() != null) {
//            validateAyantsDroitParts(request.getAyantsDroit());
//            List<AyantDroit> currentAyantsDroit = s.getAyantsDroit();
//            if (currentAyantsDroit == null) {
//                currentAyantsDroit = new ArrayList<>();
//                s.setAyantsDroit(currentAyantsDroit);
//            }
//            currentAyantsDroit.clear();
//            if (targetType == TypeSouscripteur.PERSONNE_PHYSIQUE) {
//                currentAyantsDroit.addAll(buildAyantsDroit(request.getAyantsDroit(), s));
//            }
//        }
//
//        Souscripteur updated = souscripteurRepository.saveAndFlush(s);
//        return mapToResponse(updated);
//    }
//
//    @Transactional
//    @Auditable(action = "DELETE", entite = "Souscripteur")
//    public void deleteSouscripteur(UUID id) {
//        Souscripteur s = findSouscripteurOrThrow(id);
//
//        if (dossierSouscriptionRepository.existsBySouscripteurId(id)) {
//            throw new BusinessException(
//                    "Impossible de supprimer ce souscripteur : des dossiers de souscription lui sont rattachés."
//            );
//        }
//
//        souscripteurRepository.delete(s);
//        souscripteurRepository.flush();
//    }
//
//    @Transactional(readOnly = true)
//    public Page<SouscripteurResponse> getAllSouscripteurs(Pageable pageable) {
//        return souscripteurRepository.findAll(pageable).map(this::mapToResponse);
//    }
//
//    @Transactional(readOnly = true)
//    public SouscripteurResponse getSouscripteurById(UUID id) {
//        return mapToResponse(findSouscripteurOrThrow(id));
//    }
//
//    private Souscripteur findSouscripteurOrThrow(UUID id) {
//        return souscripteurRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Souscripteur non trouvé : " + id));
//    }
//
//    private void validateTypeSouscripteur(TypeSouscripteur type, String nom, String raisonSociale) {
//        if (type == TypeSouscripteur.PERSONNE_PHYSIQUE) {
//            if (nom == null || nom.isBlank()) {
//                throw new BusinessException("Le nom est obligatoire pour une personne physique.");
//            }
//        } else if (type == TypeSouscripteur.PERSONNE_MORALE) {
//            if (raisonSociale == null || raisonSociale.isBlank()) {
//                throw new BusinessException("La raison sociale est obligatoire pour une personne morale.");
//            }
//        }
//    }
//
//    private void validateAyantsDroitParts(List<AyantDroitDTO> ayantsDroit) {
//        if (ayantsDroit == null || ayantsDroit.isEmpty()) {
//            return;
//        }
//        BigDecimal total = BigDecimal.ZERO;
//        for (AyantDroitDTO dto : ayantsDroit) {
//            if (dto.getPourcentagePart() != null) {
//                total = total.add(BigDecimal.valueOf(dto.getPourcentagePart().doubleValue()));
//            }
//        }
//        if (total.compareTo(BigDecimal.valueOf(100)) > 0) {
//            throw new BusinessException("La somme des pourcentages des ayants droit ne peut pas dépasser 100 %.");
//        }
//    }
//
//    private List<AyantDroit> buildAyantsDroit(List<AyantDroitDTO> dtos, Souscripteur souscripteur) {
//        return dtos.stream()
//                .map(dto -> AyantDroit.builder()
//                        .nomComplet(normalizeRequired(dto.getNomComplet()))
//                        .lienParente(normalizeRequired(dto.getLienParente()))
//                        .telephone(normalizeNullable(dto.getTelephone()))
//                        .pourcentagePart(dto.getPourcentagePart())
//                        .souscripteur(souscripteur)
//                        .build())
//                .collect(Collectors.toList());
//    }
//
//    private String normalizeNullable(String value) {
//        if (value == null) {
//            return null;
//        }
//        String trimmed = value.trim();
//        return trimmed.isEmpty() ? null : trimmed;
//    }
//
//    private String normalizeRequired(String value) {
//        String normalized = normalizeNullable(value);
//        if (normalized == null) {
//            throw new BusinessException("Un champ obligatoire est manquant.");
//        }
//        return normalized;
//    }
//
//    private SouscripteurResponse mapToResponse(Souscripteur s) {
//        List<AyantDroitDTO> ayantsDroit = s.getAyantsDroit() == null
//                ? List.of()
//                : s.getAyantsDroit().stream()
//                .map(ad -> {
//                    AyantDroitDTO dto = new AyantDroitDTO();
//                    dto.setNomComplet(ad.getNomComplet());
//                    dto.setLienParente(ad.getLienParente());
//                    dto.setTelephone(ad.getTelephone());
//                    dto.setPourcentagePart(ad.getPourcentagePart());
//                    return dto;
//                })
//                .collect(Collectors.toList());
//
//        return SouscripteurResponse.builder()
//                .id(s.getId())
//                .matriculeClient(s.getMatriculeClient())
//                .typeSouscripteur(s.getTypeSouscripteur())
//                .designation(s.getDesignation())
//                .telephone(s.getTelephone())
//                .email(s.getEmail())
//                .adresse(s.getAdresse())
//                .ayantsDroit(ayantsDroit)
//                .createdAt(s.getCreatedAt())
//                .build();
//    }
//}

package cd.elshaddai.sysgs.souscription.service;

import cd.elshaddai.sysgs.audit.annotations.Auditable;
import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.DuplicateResourceException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.souscription.dtos.requests.AyantDroitDTO;
import cd.elshaddai.sysgs.souscription.dtos.requests.SouscripteurCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.requests.SouscripteurUpdateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.SouscripteurResponse;
import cd.elshaddai.sysgs.souscription.entities.AyantDroit;
import cd.elshaddai.sysgs.souscription.entities.Souscripteur;
import cd.elshaddai.sysgs.souscription.enums.DossierStatus;
import cd.elshaddai.sysgs.souscription.enums.TypeSouscripteur;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import cd.elshaddai.sysgs.souscription.repositories.SouscripteurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SouscripteurService {

    public static final String DOCUMENT_ENTITY_TYPE = "SOUSCRIPTEUR";
    private static final BigDecimal MAX_AYANTS_DROIT_PART = BigDecimal.valueOf(100);

    private final SouscripteurRepository souscripteurRepository;
    private final DossierSouscriptionRepository dossierSouscriptionRepository;
    private final MatriculeClientGeneratorService matriculeGeneratorService;

    @Transactional
    @Auditable(action = "CREATE", entite = "Souscripteur")
    public SouscripteurResponse createSouscripteur(SouscripteurCreateRequest request) {
        String telephone = normalizeRequired(request.getTelephone(), "Le numéro de téléphone est obligatoire.");
        if (souscripteurRepository.existsByTelephone(telephone)) {
            throw new DuplicateResourceException("Un souscripteur existe déjà avec ce numéro de téléphone.");
        }

        TypeSouscripteur type = request.getTypeSouscripteur();
        if (type == null) {
            throw new BusinessException("Le type de souscripteur est obligatoire.");
        }

        boolean isMorale = type == TypeSouscripteur.PERSONNE_MORALE;

        String nom = !isMorale ? normalizeNullable(request.getNom()) : null;
        String raisonSociale = isMorale ? normalizeNullable(request.getRaisonSociale()) : null;

        validateTypeSouscripteur(type, nom, raisonSociale);
        if (!isMorale) {
            validateAyantsDroitParts(request.getAyantsDroit());
        }

        String matricule = matriculeGeneratorService.generateNextMatricule();
        String adresse = normalizeRequired(request.getAdresse(), "L'adresse est obligatoire.");
        String email = normalizeNullable(request.getEmail());

        Souscripteur s = Souscripteur.builder()
                .matriculeClient(matricule)
                .typeSouscripteur(type)
                .nom(nom)
                .postnom(!isMorale ? normalizeNullable(request.getPostnom()) : null)
                .prenom(!isMorale ? normalizeNullable(request.getPrenom()) : null)
                .dateNaissance(!isMorale ? request.getDateNaissance() : null)
                .lieuNaissance(!isMorale ? normalizeNullable(request.getLieuNaissance()) : null)
                .typePieceIdentite(!isMorale ? request.getTypePieceIdentite() : null)
                .numeroPieceIdentite(!isMorale ? normalizeNullable(request.getNumeroPieceIdentite()) : null)
                .profession(!isMorale ? normalizeNullable(request.getProfession()) : null)
                .raisonSociale(raisonSociale)
                .formeJuridique(isMorale ? normalizeNullable(request.getFormeJuridique()) : null)
                .rccm(isMorale ? normalizeNullable(request.getRccm()) : null)
                .numeroImpot(isMorale ? normalizeNullable(request.getNumeroImpot()) : null)
                .representantLegal(isMorale ? normalizeNullable(request.getRepresentantLegal()) : null)
                .fonctionRepresentant(isMorale ? normalizeNullable(request.getFonctionRepresentant()) : null)
                .telephone(telephone)
                .email(email)
                .adresse(adresse)
                .archived(false)
                .build();

        if (!isMorale && request.getAyantsDroit() != null && !request.getAyantsDroit().isEmpty()) {
            s.setAyantsDroit(buildAyantsDroit(request.getAyantsDroit(), s));
        }

        Souscripteur saved = souscripteurRepository.saveAndFlush(s);
        return mapToResponse(saved);
    }

    @Transactional
    @Auditable(action = "UPDATE", entite = "Souscripteur")
    public SouscripteurResponse updateSouscripteur(UUID id, SouscripteurUpdateRequest request) {
        Souscripteur s = findSouscripteurOrThrow(id);

        if (s.isArchived()) {
            throw new BusinessException("Impossible de modifier un souscripteur archivé.");
        }

        String requestedPhone = normalizeNullable(request.getTelephone());
        String currentPhone = normalizeNullable(s.getTelephone());
        if (requestedPhone != null && !requestedPhone.equals(currentPhone)) {
            if (souscripteurRepository.existsByTelephoneAndIdNot(requestedPhone, id)) {
                throw new DuplicateResourceException("Un souscripteur existe déjà avec ce numéro de téléphone.");
            }
            s.setTelephone(requestedPhone);
        }

        TypeSouscripteur targetType = request.getTypeSouscripteur() != null
                ? request.getTypeSouscripteur()
                : s.getTypeSouscripteur();

        if (targetType != s.getTypeSouscripteur()
                && dossierSouscriptionRepository.existsBySouscripteurId(id)) {
            throw new BusinessException(
                    "Impossible de modifier le type juridique d'un souscripteur déjà rattaché à un ou plusieurs dossiers."
            );
        }

        boolean targetIsMorale = targetType == TypeSouscripteur.PERSONNE_MORALE;

        String targetNom = request.getNom() != null
                ? normalizeNullable(request.getNom())
                : normalizeNullable(s.getNom());
        String targetRaisonSociale = request.getRaisonSociale() != null
                ? normalizeNullable(request.getRaisonSociale())
                : normalizeNullable(s.getRaisonSociale());

        validateTypeSouscripteur(targetType, targetNom, targetRaisonSociale);

        if (!targetIsMorale && request.getAyantsDroit() != null) {
            validateAyantsDroitParts(request.getAyantsDroit());
        }

        s.setTypeSouscripteur(targetType);
        if (!targetIsMorale) {
            s.setNom(targetNom);
            if (request.getPostnom() != null) {
                s.setPostnom(normalizeNullable(request.getPostnom()));
            }
            if (request.getPrenom() != null) {
                s.setPrenom(normalizeNullable(request.getPrenom()));
            }
            if (request.getDateNaissance() != null) {
                s.setDateNaissance(request.getDateNaissance());
            }
            if (request.getLieuNaissance() != null) {
                s.setLieuNaissance(normalizeNullable(request.getLieuNaissance()));
            }
            if (request.getTypePieceIdentite() != null) {
                s.setTypePieceIdentite(request.getTypePieceIdentite());
            }
            if (request.getNumeroPieceIdentite() != null) {
                s.setNumeroPieceIdentite(normalizeNullable(request.getNumeroPieceIdentite()));
            }
            if (request.getProfession() != null) {
                s.setProfession(normalizeNullable(request.getProfession()));
            }

            // Purge des attributs réservés aux personnes morales
            s.setRaisonSociale(null);
            s.setFormeJuridique(null);
            s.setRccm(null);
            s.setNumeroImpot(null);
            s.setRepresentantLegal(null);
            s.setFonctionRepresentant(null);
        } else {
            s.setRaisonSociale(targetRaisonSociale);
            if (request.getFormeJuridique() != null) {
                s.setFormeJuridique(normalizeNullable(request.getFormeJuridique()));
            }
            if (request.getRccm() != null) {
                s.setRccm(normalizeNullable(request.getRccm()));
            }
            if (request.getNumeroImpot() != null) {
                s.setNumeroImpot(normalizeNullable(request.getNumeroImpot()));
            }
            if (request.getRepresentantLegal() != null) {
                s.setRepresentantLegal(normalizeNullable(request.getRepresentantLegal()));
            }
            if (request.getFonctionRepresentant() != null) {
                s.setFonctionRepresentant(normalizeNullable(request.getFonctionRepresentant()));
            }

            // Purge des attributs réservés aux personnes physiques
            s.setNom(null);
            s.setPostnom(null);
            s.setPrenom(null);
            s.setDateNaissance(null);
            s.setLieuNaissance(null);
            s.setTypePieceIdentite(null);
            s.setNumeroPieceIdentite(null);
            s.setProfession(null);
        }

        if (request.getEmail() != null) {
            s.setEmail(normalizeNullable(request.getEmail()));
        }
        if (request.getAdresse() != null) {
            s.setAdresse(normalizeRequired(request.getAdresse(), "L'adresse ne peut pas être vide."));
        }

        List<AyantDroit> currentAyantsDroit = s.getAyantsDroit();
        if (currentAyantsDroit == null) {
            currentAyantsDroit = new ArrayList<>();
            s.setAyantsDroit(currentAyantsDroit);
        }

        if (targetIsMorale) {
            currentAyantsDroit.clear();
        } else if (request.getAyantsDroit() != null) {
            currentAyantsDroit.clear();
            currentAyantsDroit.addAll(buildAyantsDroit(request.getAyantsDroit(), s));
        }

        Souscripteur updated = souscripteurRepository.saveAndFlush(s);
        return mapToResponse(updated);
    }

    @Transactional
    @Auditable(action = "ARCHIVE", entite = "Souscripteur")
    public SouscripteurResponse archiveSouscripteur(UUID id, String motif) {
        Souscripteur s = findSouscripteurOrThrow(id);

        if (s.isArchived()) {
            throw new BusinessException("Ce souscripteur est déjà archivé.");
        }

        // TODO: si DossierStatus expose un statut soldé/clôturé (ex. SOLDE/CLOTURE),
        // remplacer cette vérification par une requête excluant uniquement les dossiers ouverts/actifs.
        boolean hasNonCancelledDossier = dossierSouscriptionRepository
                .existsBySouscripteurIdAndStatusNot(id, DossierStatus.ANNULE);
        if (hasNonCancelledDossier) {
            throw new BusinessException(
                    "Impossible d'archiver ce souscripteur : des dossiers actifs ou en cours lui sont rattachés."
            );
        }

        s.setArchived(true);
        s.setArchivedAt(LocalDateTime.now());
        s.setArchiveMotif(normalizeNullable(motif));

        Souscripteur archived = souscripteurRepository.saveAndFlush(s);
        return mapToResponse(archived);
    }

    @Transactional
    @Auditable(action = "UNARCHIVE", entite = "Souscripteur")
    public SouscripteurResponse unarchiveSouscripteur(UUID id) {
        Souscripteur s = findSouscripteurOrThrow(id);

        if (!s.isArchived()) {
            throw new BusinessException("Ce souscripteur n'est pas archivé.");
        }

        s.setArchived(false);
        s.setArchivedAt(null);
        s.setArchiveMotif(null);

        Souscripteur restored = souscripteurRepository.saveAndFlush(s);
        return mapToResponse(restored);
    }

    @Transactional
    @Auditable(action = "DELETE", entite = "Souscripteur")
    public void deleteSouscripteur(UUID id) {
        Souscripteur s = findSouscripteurOrThrow(id);

        if (dossierSouscriptionRepository.existsBySouscripteurId(id)) {
            throw new BusinessException(
                    "Impossible de supprimer ce souscripteur : des dossiers de souscription lui sont rattachés. " +
                            "Utilisez l'archivage logique pour préserver la traçabilité."
            );
        }

        // Les pièces jointes éventuelles sont gérées via /api/v1/documents/entity/SOUSCRIPTEUR/{id}
        souscripteurRepository.delete(s);
        souscripteurRepository.flush();
    }

    @Transactional(readOnly = true)
    public Page<SouscripteurResponse> getAllSouscripteurs(Pageable pageable, boolean includeArchived) {
        Page<Souscripteur> page = includeArchived
                ? souscripteurRepository.findAll(pageable)
                : souscripteurRepository.findAllByArchivedFalse(pageable);
        return page.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<SouscripteurResponse> getAllSouscripteurs(Pageable pageable) {
        return getAllSouscripteurs(pageable, false);
    }

    @Transactional(readOnly = true)
    public SouscripteurResponse getSouscripteurById(UUID id) {
        return mapToResponse(findSouscripteurOrThrow(id));
    }

    private Souscripteur findSouscripteurOrThrow(UUID id) {
        return souscripteurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Souscripteur non trouvé : " + id));
    }

    private void validateTypeSouscripteur(TypeSouscripteur type, String nom, String raisonSociale) {
        if (type == TypeSouscripteur.PERSONNE_PHYSIQUE) {
            if (nom == null || nom.isBlank()) {
                throw new BusinessException("Le nom est obligatoire pour une personne physique.");
            }
        } else if (type == TypeSouscripteur.PERSONNE_MORALE) {
            if (raisonSociale == null || raisonSociale.isBlank()) {
                throw new BusinessException("La raison sociale est obligatoire pour une personne morale.");
            }
        }
    }

    private void validateAyantsDroitParts(List<AyantDroitDTO> ayantsDroit) {
        if (ayantsDroit == null || ayantsDroit.isEmpty()) {
            return;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (AyantDroitDTO dto : ayantsDroit) {
            BigDecimal part = toBigDecimal(dto.getPourcentagePart());
            if (part != null) {
                if (part.compareTo(BigDecimal.ZERO) < 0) {
                    throw new BusinessException("Le pourcentage d'un ayant droit ne peut pas être négatif.");
                }
                total = total.add(part);
            }
        }
        if (total.compareTo(MAX_AYANTS_DROIT_PART) > 0) {
            throw new BusinessException("La somme des pourcentages des ayants droit ne peut pas dépasser 100 %.");
        }
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal bd) {
            return bd;
        }
        if (value instanceof Number num) {
            return new BigDecimal(num.toString());
        }
        throw new BusinessException("Valeur de pourcentage invalide.");
    }

    private List<AyantDroit> buildAyantsDroit(List<AyantDroitDTO> dtos, Souscripteur souscripteur) {
        return dtos.stream()
                .map(dto -> AyantDroit.builder()
                        .nomComplet(normalizeRequired(dto.getNomComplet(), "Le nom complet de l'ayant droit est obligatoire."))
                        .lienParente(normalizeRequired(dto.getLienParente(), "Le lien de parenté de l'ayant droit est obligatoire."))
                        .telephone(normalizeNullable(dto.getTelephone()))
                        .pourcentagePart(dto.getPourcentagePart())
                        .souscripteur(souscripteur)
                        .build())
                .collect(Collectors.toList());
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeRequired(String value, String message) {
        String normalized = normalizeNullable(value);
        if (normalized == null) {
            throw new BusinessException(message);
        }
        return normalized;
    }

    private SouscripteurResponse mapToResponse(Souscripteur s) {
        List<AyantDroitDTO> ayantsDroit = s.getAyantsDroit() == null
                ? List.of()
                : s.getAyantsDroit().stream()
                .map(ad -> {
                    AyantDroitDTO dto = new AyantDroitDTO();
                    dto.setNomComplet(ad.getNomComplet());
                    dto.setLienParente(ad.getLienParente());
                    dto.setTelephone(ad.getTelephone());
                    dto.setPourcentagePart(ad.getPourcentagePart());
                    return dto;
                })
                .collect(Collectors.toList());

        return SouscripteurResponse.builder()
                .id(s.getId())
                .matriculeClient(s.getMatriculeClient())
                .typeSouscripteur(s.getTypeSouscripteur())
                .designation(s.getDesignation())
                .telephone(s.getTelephone())
                .email(s.getEmail())
                .adresse(s.getAdresse())
                .archived(s.isArchived())
                .archivedAt(s.getArchivedAt())
                .archiveMotif(s.getArchiveMotif())
                .ayantsDroit(ayantsDroit)
                .createdAt(s.getCreatedAt())
                .build();
    }
}