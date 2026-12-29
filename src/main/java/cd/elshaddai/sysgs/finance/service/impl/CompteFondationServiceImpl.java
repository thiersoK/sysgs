package cd.elshaddai.sysgs.finance.service.impl;

import cd.elshaddai.sysgs.audit.annotations.Auditable;
import cd.elshaddai.sysgs.exceptions.DuplicateResourceException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.finance.dtos.requests.CompteFondationRequest;
import cd.elshaddai.sysgs.finance.dtos.responses.CompteFondationResponse;
import cd.elshaddai.sysgs.finance.entities.CompteFondation;
import cd.elshaddai.sysgs.finance.repositories.CompteFondationRepository;
import cd.elshaddai.sysgs.finance.service.CompteFondationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompteFondationServiceImpl implements CompteFondationService {

    private final CompteFondationRepository compteRepository;

    @Override
    @Transactional
    @Auditable(action = "CREATE", entite = "CompteFondation")
    public CompteFondationResponse creerCompte(CompteFondationRequest request) {
        if (request.getNumeroCompte() != null && compteRepository.findByNumeroCompte(request.getNumeroCompte()).isPresent()) {
            throw new DuplicateResourceException("Un compte avec le numéro " + request.getNumeroCompte() + " existe déjà.");
        }

        CompteFondation compte = CompteFondation.builder()
                .nom(request.getNom())
                .numeroCompte(request.getNumeroCompte())
                .devise(request.getDevise())
                .soldeActuel(request.getSoldeActuel())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .description(request.getDescription())
                .build();

        return mapToResponse(compteRepository.save(compte));
    }

    @Override
    @Transactional
    @Auditable(action = "UPDATE", entite = "CompteFondation")
    public CompteFondationResponse modifierCompte(UUID id, CompteFondationRequest request) {
        CompteFondation compte = compteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte introuvable"));

        compte.setNom(request.getNom());
        compte.setNumeroCompte(request.getNumeroCompte());
        compte.setDevise(request.getDevise());
        compte.setDescription(request.getDescription());
        if (request.getIsActive() != null) {
            compte.setIsActive(request.getIsActive());
        }

        return mapToResponse(compteRepository.save(compte));
    }

    @Override
    @Transactional(readOnly = true)
    public CompteFondationResponse getCompteById(UUID id) {
        CompteFondation compte = compteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte introuvable"));
        return mapToResponse(compte);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteFondationResponse> getAllComptes() {
        return compteRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteFondationResponse> getComptesActifs() {
        return compteRepository.findByIsActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @Auditable(action = "UPDATE_STATUS", entite = "CompteFondation")
    public void changerStatutCompte(UUID id, boolean isActive) {
        CompteFondation compte = compteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte introuvable"));
        compte.setIsActive(isActive);
        compteRepository.save(compte);
    }

    private CompteFondationResponse mapToResponse(CompteFondation compte) {
        return CompteFondationResponse.builder()
                .id(compte.getId())
                .nom(compte.getNom())
                .numeroCompte(compte.getNumeroCompte())
                .devise(compte.getDevise())
                .soldeActuel(compte.getSoldeActuel())
                .isActive(compte.getIsActive())
                .description(compte.getDescription())
                .dateCreation(compte.getCreatedAt())
                .dateModification(compte.getUpdatedAt())
                .build();
    }
}