package cd.elshaddai.sysgs.finance.service;

import cd.elshaddai.sysgs.finance.dtos.requests.CompteFondationRequest;
import cd.elshaddai.sysgs.finance.dtos.responses.CompteFondationResponse;

import java.util.List;
import java.util.UUID;

public interface CompteFondationService {
    CompteFondationResponse creerCompte(CompteFondationRequest request);
    CompteFondationResponse modifierCompte(UUID id, CompteFondationRequest request);
    CompteFondationResponse getCompteById(UUID id);
    List<CompteFondationResponse> getAllComptes();
    List<CompteFondationResponse> getComptesActifs();
    void changerStatutCompte(UUID id, boolean isActive);
}
