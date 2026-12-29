//package cd.elshaddai.sysgs.patrimoine.service;
//
//import cd.elshaddai.sysgs.common.exception.DuplicateResourceException;
//import cd.elshaddai.sysgs.common.exception.ResourceNotFoundException;
//import cd.elshaddai.sysgs.common.exception.ValidationException;
//import cd.elshaddai.sysgs.patrimoine.dtos.requests.ReferentielRequests.*;
//import cd.elshaddai.sysgs.patrimoine.entities.*;
//import cd.elshaddai.sysgs.patrimoine.repositories.*;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//import java.util.UUID;
//
//@Service
//@RequiredArgsConstructor
//public class ReferentielPatrimoineService {
//
//    private final SiteRepository siteRepository;
//    private final ConcessionRepository concessionRepository;
//    private final BlocRepository blocRepository;
//    private final AvenueRepository avenueRepository;
//
//    // --- SITES ---
//    @Transactional
//    public Site createSite(SiteRequest request) {
//        if (siteRepository.existsByCodeIgnoreCase(request.code())) {
//            throw new DuplicateResourceException("Un site avec le code '" + request.code() + "' existe déjà.");
//        }
//        if (siteRepository.existsByNameIgnoreCase(request.name())) {
//            throw new DuplicateResourceException("Un site avec le nom '" + request.name() + "' existe déjà.");
//        }
//
//        Site site = Site.builder()
//                .code(request.code())
//                .name(request.name())
//                .description(request.description())
//                .build();
//
//        return siteRepository.save(site);
//    }
//
//    public List<Site> getAllSites() {
//        return siteRepository.findAll();
//    }
//
//    // --- CONCESSIONS ---
//    @Transactional
//    public Concession createConcession(ConcessionRequest request) {
//        if (concessionRepository.existsByNameAndSiteId(request.name(), request.siteId())) {
//            throw new ValidationException("Cette concession existe déjà pour ce site.");
//        }
//        Site site = siteRepository.findById(request.siteId())
//                .orElseThrow(() -> new ResourceNotFoundException("Site non trouvé"));
//
//        return concessionRepository.save(Concession.builder()
//                .code(request.code()) // Fix: Affectation du code
//                .name(request.name())
//                .site(site)
//                .build());
//    }
//
//    public List<Concession> getConcessionsBySite(UUID siteId) {
//        return concessionRepository.findBySiteId(siteId);
//    }
//
//    // --- BLOCS ---
//    @Transactional
//    public Bloc createBloc(BlocRequest request) {
//        if (blocRepository.existsByNameAndConcessionId(request.name(), request.concessionId())) {
//            throw new ValidationException("Ce bloc existe déjà pour cette concession.");
//        }
//        Concession concession = concessionRepository.findById(request.concessionId())
//                .orElseThrow(() -> new ResourceNotFoundException("Concession non trouvée"));
//
//        return blocRepository.save(Bloc.builder()
//                .code(request.code()) // Fix: Affectation du code
//                .name(request.name())
//                .concession(concession)
//                .build());
//    }
//
//    public List<Bloc> getBlocsByConcession(UUID concessionId) {
//        return blocRepository.findByConcessionId(concessionId);
//    }
//
//    // --- AVENUES ---
//    @Transactional
//    public Avenue createAvenue(AvenueRequest request) {
//        if (avenueRepository.existsByNameAndBlocId(request.name(), request.blocId())) {
//            throw new ValidationException("Cette avenue existe déjà pour ce bloc.");
//        }
//        Bloc bloc = blocRepository.findById(request.blocId())
//                .orElseThrow(() -> new ResourceNotFoundException("Bloc non trouvé"));
//
//        return avenueRepository.save(Avenue.builder()
//                .code(request.code()) // Fix: Affectation du code
//                .name(request.name())
//                .bloc(bloc)
//                .build());
//    }
//
//    public List<Avenue> getAvenuesByBloc(UUID blocId) {
//        return avenueRepository.findByBlocId(blocId);
//    }
//}

package cd.elshaddai.sysgs.patrimoine.service;

import cd.elshaddai.sysgs.exceptions.DuplicateResourceException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.exceptions.ValidationException;
import cd.elshaddai.sysgs.patrimoine.dtos.requests.ReferentielRequests.*;
import cd.elshaddai.sysgs.patrimoine.dtos.responses.ReferentielResponses.*;
import cd.elshaddai.sysgs.patrimoine.entities.*;
import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import cd.elshaddai.sysgs.patrimoine.mappers.ReferentielMapper;
import cd.elshaddai.sysgs.patrimoine.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReferentielPatrimoineService {

    private final SiteRepository siteRepository;
    private final ConcessionRepository concessionRepository;
    private final BlocRepository blocRepository;
    private final AvenueRepository avenueRepository;
    private final ReferentielMapper mapper;
    private final ParcelleRepository parcelleRepository;

    // --- SITES ---
    @Transactional
    public SiteResponse createSite(SiteRequest request) {
        if (siteRepository.existsByCodeIgnoreCase(request.code())) {
            throw new DuplicateResourceException("Un site avec le code '" + request.code() + "' existe déjà.");
        }
        if (siteRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException("Un site avec le nom '" + request.name() + "' existe déjà.");
        }

        Site site = Site.builder()
                .code(request.code())
                .name(request.name())
                .description(request.description())
                .build();

        Site savedSite = siteRepository.save(site);
        return mapper.toSiteResponse(savedSite);
    }

    @Transactional
    public void deleteSiteComplet(UUID siteId) {
        // 1. Vérifier si le site existe
        Site site = siteRepository.findById(siteId)
                .orElseThrow(() -> new ResourceNotFoundException("Site non trouvé avec l'ID : " + siteId));

        // 2. Vérifier s'il existe des parcelles liées à ce site qui ne sont ni DISPONIBLES ni INACTIVES
        // (c'est-à-dire RESERVEE, SOUS_COMPROMIS, VENDUE ou LITIGIEUSE)
        boolean hasParcellesEngagees = parcelleRepository.existsByAvenue_Bloc_Concession_SiteIdAndStatusNotIn(
                siteId, List.of(ParcelleStatus.DISPONIBLE, ParcelleStatus.INACTIF)
        );

        if (hasParcellesEngagees) {
            throw new ValidationException("Impossible de supprimer ce site : des parcelles sont déjà réservées, sous compromis, vendues ou en litige.");
        }

        // 3. Suppression en cascade de toute la hiérarchie du site (Concessions, Blocs, Avenues, Parcelles)
        siteRepository.delete(site);
    }

    @Transactional(readOnly = true)
    public List<SiteResponse> getAllSites() {
        return mapper.toSiteResponseList(siteRepository.findAll());
    }

    // --- CONCESSIONS ---
    @Transactional
    public ConcessionResponse createConcession(ConcessionRequest request) {
        if (concessionRepository.existsByNameAndSiteId(request.name(), request.siteId())) {
            throw new ValidationException("Cette concession existe déjà pour ce site.");
        }
        Site site = siteRepository.findById(request.siteId())
                .orElseThrow(() -> new ResourceNotFoundException("Site non trouvé"));

        Concession concession = concessionRepository.save(Concession.builder()
                .code(request.code())
                .name(request.name())
                .site(site)
                .build());

        return mapper.toConcessionResponse(concession);
    }

    @Transactional(readOnly = true)
    public List<ConcessionResponse> getConcessionsBySite(UUID siteId) {
        return mapper.toConcessionResponseList(concessionRepository.findBySiteId(siteId));
    }

    // --- BLOCS ---
    @Transactional
    public BlocResponse createBloc(BlocRequest request) {
        if (blocRepository.existsByNameAndConcessionId(request.name(), request.concessionId())) {
            throw new ValidationException("Ce bloc existe déjà pour cette concession.");
        }
        Concession concession = concessionRepository.findById(request.concessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Concession non trouvée"));

        Bloc bloc = blocRepository.save(Bloc.builder()
                .code(request.code())
                .name(request.name())
                .concession(concession)
                .build());

        return mapper.toBlocResponse(bloc);
    }

    @Transactional(readOnly = true)
    public List<BlocResponse> getBlocsByConcession(UUID concessionId) {
        return mapper.toBlocResponseList(blocRepository.findByConcessionId(concessionId));
    }

    // --- AVENUES ---
    @Transactional
    public AvenueResponse createAvenue(AvenueRequest request) {
        if (avenueRepository.existsByNameAndBlocId(request.name(), request.blocId())) {
            throw new ValidationException("Cette avenue existe déjà pour ce bloc.");
        }
        Bloc bloc = blocRepository.findById(request.blocId())
                .orElseThrow(() -> new ResourceNotFoundException("Bloc non trouvé"));

        Avenue avenue = avenueRepository.save(Avenue.builder()
                .code(request.code())
                .name(request.name())
                .bloc(bloc)
                .build());

        return mapper.toAvenueResponse(avenue);
    }

    @Transactional(readOnly = true)
    public List<AvenueResponse> getAvenuesByBloc(UUID blocId) {
        return mapper.toAvenueResponseList(avenueRepository.findByBlocId(blocId));
    }
}