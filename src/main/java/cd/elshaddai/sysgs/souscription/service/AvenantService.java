package cd.elshaddai.sysgs.souscription.service;

import cd.elshaddai.sysgs.souscription.dtos.requests.AvenantCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.AvenantResponse;

import java.util.List;
import java.util.UUID;

public interface AvenantService {
    AvenantResponse creerAvenant(AvenantCreateRequest request);
    List<AvenantResponse> listerParDossier(UUID dossierId);
}
