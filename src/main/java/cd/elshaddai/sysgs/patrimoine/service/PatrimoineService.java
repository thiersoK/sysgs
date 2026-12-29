//package cd.elshaddai.sysgs.patrimoine.service;
//
//import cd.elshaddai.sysgs.common.exception.DuplicateResourceException;
//import cd.elshaddai.sysgs.common.exception.ResourceNotFoundException;
//import cd.elshaddai.sysgs.patrimoine.dtos.filters.ParcelleSearchFilter;
//import cd.elshaddai.sysgs.patrimoine.dtos.requests.ParcelleCreateRequest;
//import cd.elshaddai.sysgs.patrimoine.dtos.responses.ParcelleResponse;
//import cd.elshaddai.sysgs.patrimoine.entities.Avenue;
//import cd.elshaddai.sysgs.patrimoine.entities.Parcelle;
//import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
//import cd.elshaddai.sysgs.patrimoine.mappers.ParcelleMapper;
//import cd.elshaddai.sysgs.patrimoine.repositories.AvenueRepository;
//import cd.elshaddai.sysgs.patrimoine.repositories.ParcelleRepository;
//import jakarta.persistence.criteria.Predicate;
//import lombok.RequiredArgsConstructor;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.jpa.domain.Specification;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//public class PatrimoineService {
//
//    private final AvenueRepository avenueRepository;
//    private final ParcelleRepository parcelleRepository;
//    private final MatriculeGeneratorService matriculeGeneratorService;
//    private final ParcelleStateMachineService stateMachineService;
//    private final ParcelleMapper parcelleMapper; // Injection du mapper manuel
//
//    @Transactional
//    public ParcelleResponse createParcelle(ParcelleCreateRequest request) {
//        Avenue avenue = avenueRepository.findById(request.getAvenueId())
//                .orElseThrow(() -> new ResourceNotFoundException("Avenue non trouvée : " + request.getAvenueId()));
//
//        if (parcelleRepository.existsByNumeroAndAvenueId(request.getNumero(), avenue.getId())) {
//            throw new DuplicateResourceException("Une parcelle porte déjà ce numéro sur cette avenue.");
//        }
//        if (parcelleRepository.existsByReferenceCadastrale(request.getReferenceCadastrale())) {
//            throw new DuplicateResourceException("La référence cadastrale existe déjà : " + request.getReferenceCadastrale());
//        }
//        if (parcelleRepository.existsByNumeroInterne(request.getNumeroInterne())) {
//            throw new DuplicateResourceException("Le numéro interne existe déjà : " + request.getNumeroInterne());
//        }
//
//        String matricule = matriculeGeneratorService.generateParcelleMatricule(avenue, request.getNumero());
//
//        // Conversion DTO -> Entity via le mapper
//        Parcelle parcelle = parcelleMapper.toEntity(request, avenue, matricule);
//        Parcelle saved = parcelleRepository.save(parcelle);
//
//        // Conversion Entity -> DTO via le mapper
//        return parcelleMapper.toResponse(saved);
//    }
//
//    @Transactional
//    public ParcelleResponse updateParcelleStatus(UUID id, ParcelleStatus targetStatus) {
//        Parcelle parcelle = parcelleRepository.findByIdForUpdate(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Parcelle non trouvée : " + id));
//
//        stateMachineService.validateTransition(parcelle.getStatus(), targetStatus);
//        parcelle.setStatus(targetStatus);
//
//        return parcelleMapper.toResponse(parcelleRepository.save(parcelle));
//    }
//
//    @Transactional(readOnly = true)
//    public Page<ParcelleResponse> searchParcelles(ParcelleSearchFilter filter, Pageable pageable) {
//        Specification<Parcelle> spec = (root, query, cb) -> {
//            List<Predicate> predicates = new ArrayList<>();
//
//            if (filter.getAvenueId() != null) {
//                predicates.add(cb.equal(root.get("avenue").get("id"), filter.getAvenueId()));
//            } else if (filter.getBlocId() != null) {
//                predicates.add(cb.equal(root.get("avenue").get("bloc").get("id"), filter.getBlocId()));
//            } else if (filter.getConcessionId() != null) {
//                predicates.add(cb.equal(root.get("avenue").get("bloc").get("concession").get("id"), filter.getConcessionId()));
//            } else if (filter.getSiteId() != null) {
//                predicates.add(cb.equal(root.get("avenue").get("bloc").get("concession").get("site").get("id"), filter.getSiteId()));
//            }
//
//            if (filter.getStatus() != null) {
//                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
//            }
//            if (filter.getMinPrix() != null) {
//                predicates.add(cb.greaterThanOrEqualTo(root.get("prixTotal"), filter.getMinPrix()));
//            }
//            if (filter.getMaxPrix() != null) {
//                predicates.add(cb.lessThanOrEqualTo(root.get("prixTotal"), filter.getMaxPrix()));
//            }
//            if (filter.getMinSuperficie() != null) {
//                predicates.add(cb.greaterThanOrEqualTo(root.get("superficie"), filter.getMinSuperficie()));
//            }
//            if (filter.getMaxSuperficie() != null) {
//                predicates.add(cb.lessThanOrEqualTo(root.get("superficie"), filter.getMaxSuperficie()));
//            }
//            if (filter.getSearchKeyword() != null && !filter.getSearchKeyword().isBlank()) {
//                String pattern = "%" + filter.getSearchKeyword().trim().toUpperCase() + "%";
//                Predicate matchMatricule = cb.like(cb.upper(root.get("matricule")), pattern);
//                Predicate matchRef = cb.like(cb.upper(root.get("referenceCadastrale")), pattern);
//                Predicate matchNum = cb.like(cb.upper(root.get("numeroInterne")), pattern);
//                predicates.add(cb.or(matchMatricule, matchRef, matchNum));
//            }
//
//            return cb.and(predicates.toArray(new Predicate[0]));
//        };
//
//        return parcelleRepository.findAll(spec, pageable).map(parcelleMapper::toResponse);
//    }
//
//    @Transactional(readOnly = true)
//    public ParcelleResponse getParcelleById(UUID id) {
//        Parcelle parcelle = parcelleRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Parcelle non trouvée : " + id));
//        return parcelleMapper.toResponse(parcelle);
//    }
//}

package cd.elshaddai.sysgs.patrimoine.service;

import cd.elshaddai.sysgs.audit.annotations.Auditable;
import cd.elshaddai.sysgs.exceptions.DuplicateResourceException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.patrimoine.dtos.filters.ParcelleSearchFilter;
import cd.elshaddai.sysgs.patrimoine.dtos.requests.ParcelleCreateRequest;
import cd.elshaddai.sysgs.patrimoine.dtos.responses.ParcelleResponse;
import cd.elshaddai.sysgs.patrimoine.entities.Avenue;
import cd.elshaddai.sysgs.patrimoine.entities.Parcelle;
import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import cd.elshaddai.sysgs.patrimoine.mappers.ParcelleMapper;
import cd.elshaddai.sysgs.patrimoine.repositories.AvenueRepository;
import cd.elshaddai.sysgs.patrimoine.repositories.ParcelleRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatrimoineService {

    private final AvenueRepository avenueRepository;
    private final ParcelleRepository parcelleRepository;
    private final MatriculeGeneratorService matriculeGeneratorService;
    private final ParcelleStateMachineService stateMachineService;
    private final ParcelleMapper parcelleMapper;

    @Transactional
    @Auditable(action = "CREATE", entite = "Parcelle")
    public ParcelleResponse createParcelle(ParcelleCreateRequest request) {
        Avenue avenue = avenueRepository.findById(request.getAvenueId())
                .orElseThrow(() -> new ResourceNotFoundException("Avenue non trouvée : " + request.getAvenueId()));

        if (parcelleRepository.existsByNumeroAndAvenueId(request.getNumero(), avenue.getId())) {
            throw new DuplicateResourceException("Une parcelle porte déjà ce numéro sur cette avenue.");
        }
        if (parcelleRepository.existsByReferenceCadastrale(request.getReferenceCadastrale())) {
            throw new DuplicateResourceException("La référence cadastrale existe déjà : " + request.getReferenceCadastrale());
        }
        if (parcelleRepository.existsByNumeroInterne(request.getNumeroInterne())) {
            throw new DuplicateResourceException("Le numéro interne existe déjà : " + request.getNumeroInterne());
        }

        String matricule = matriculeGeneratorService.generateParcelleMatricule(avenue, request.getNumero());

        // Conversion DTO -> Entity via le mapper
        Parcelle parcelle = parcelleMapper.toEntity(request, avenue, matricule);
        Parcelle saved = parcelleRepository.save(parcelle);

        // Conversion Entity -> DTO via le mapper
        return parcelleMapper.toResponse(saved);
    }

    @Transactional
    @Auditable(action = "UPDATE_STATUS", entite = "Parcelle")
    public ParcelleResponse updateParcelleStatus(UUID id, ParcelleStatus targetStatus) {
        Parcelle parcelle = parcelleRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parcelle non trouvée : " + id));

        stateMachineService.validateTransition(parcelle.getStatus(), targetStatus);
        parcelle.setStatus(targetStatus);

        return parcelleMapper.toResponse(parcelleRepository.save(parcelle));
    }

    @Transactional(readOnly = true)
    public Page<ParcelleResponse> searchParcelles(ParcelleSearchFilter filter, Pageable pageable) {
        Specification<Parcelle> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getAvenueId() != null) {
                predicates.add(cb.equal(root.get("avenue").get("id"), filter.getAvenueId()));
            } else if (filter.getBlocId() != null) {
                predicates.add(cb.equal(root.get("avenue").get("bloc").get("id"), filter.getBlocId()));
            } else if (filter.getConcessionId() != null) {
                predicates.add(cb.equal(root.get("avenue").get("bloc").get("concession").get("id"), filter.getConcessionId()));
            } else if (filter.getSiteId() != null) {
                predicates.add(cb.equal(root.get("avenue").get("bloc").get("concession").get("site").get("id"), filter.getSiteId()));
            }

            if (filter.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), filter.getStatus()));
            }
            if (filter.getMinPrix() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("prixTotal"), filter.getMinPrix()));
            }
            if (filter.getMaxPrix() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("prixTotal"), filter.getMaxPrix()));
            }
            if (filter.getMinSuperficie() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("superficie"), filter.getMinSuperficie()));
            }
            if (filter.getMaxSuperficie() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("superficie"), filter.getMaxSuperficie()));
            }
            if (filter.getSearchKeyword() != null && !filter.getSearchKeyword().isBlank()) {
                String pattern = "%" + filter.getSearchKeyword().trim().toUpperCase() + "%";
                Predicate matchMatricule = cb.like(cb.upper(root.get("matricule")), pattern);
                Predicate matchRef = cb.like(cb.upper(root.get("referenceCadastrale")), pattern);
                Predicate matchNum = cb.like(cb.upper(root.get("numeroInterne")), pattern);
                predicates.add(cb.or(matchMatricule, matchRef, matchNum));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return parcelleRepository.findAll(spec, pageable).map(parcelleMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ParcelleResponse getParcelleById(UUID id) {
        Parcelle parcelle = parcelleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parcelle non trouvée : " + id));
        return parcelleMapper.toResponse(parcelle);
    }
}