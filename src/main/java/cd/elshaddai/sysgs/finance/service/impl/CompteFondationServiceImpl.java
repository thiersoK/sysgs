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

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompteFondationServiceImpl implements CompteFondationService {

    private final CompteFondationRepository compteRepository;

    @Override
    @Transactional
    @Auditable(action = "CREATE", entite = "CompteFondation")
    public CompteFondationResponse creerCompte(CompteFondationRequest request) {
        String normalizedNumero = normalizeNumeroCompte(request.getNumeroCompte());

        if (normalizedNumero != null && compteRepository.findByNumeroCompte(normalizedNumero).isPresent()) {
            throw new DuplicateResourceException("Un compte avec le numéro " + normalizedNumero + " existe déjà.");
        }

        BigDecimal soldeInitial = request.getSoldeActuel() != null
                ? request.getSoldeActuel()
                : BigDecimal.ZERO;

        CompteFondation compte = CompteFondation.builder()
                .nom(request.getNom() != null ? request.getNom().trim() : null)
                .numeroCompte(normalizedNumero)
                .devise(request.getDevise())
                .soldeActuel(soldeInitial)
                .isActive(request.getIsActive() != null ? request.getIsActive() : Boolean.TRUE)
                .description(request.getDescription())
                .build();

        return mapToResponse(compteRepository.save(compte));
    }

    @Override
    @Transactional
    @Auditable(action = "UPDATE", entite = "CompteFondation")
    public CompteFondationResponse modifierCompte(UUID id, CompteFondationRequest request) {
        CompteFondation compte = findCompteOrThrow(id);
        String normalizedNumero = normalizeNumeroCompte(request.getNumeroCompte());

        if (normalizedNumero != null) {
            compteRepository.findByNumeroCompte(normalizedNumero)
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new DuplicateResourceException("Un compte avec le numéro " + normalizedNumero + " existe déjà.");
                    });
        }

        compte.setNom(request.getNom() != null ? request.getNom().trim() : null);
        compte.setNumeroCompte(normalizedNumero);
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
        return mapToResponse(findCompteOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteFondationResponse> getAllComptes() {
        return compteRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteFondationResponse> getComptesActifs() {
        return compteRepository.findByIsActiveTrue().stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    @Auditable(action = "UPDATE_STATUS", entite = "CompteFondation")
    public void changerStatutCompte(UUID id, boolean isActive) {
        CompteFondation compte = findCompteOrThrow(id);
        compte.setIsActive(isActive);
        compteRepository.save(compte);
    }

    private CompteFondation findCompteOrThrow(UUID id) {
        return compteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte introuvable"));
    }

    private String normalizeNumeroCompte(String numeroCompte) {
        if (numeroCompte == null) {
            return null;
        }
        String trimmed = numeroCompte.trim();
        return trimmed.isEmpty() ? null : trimmed;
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