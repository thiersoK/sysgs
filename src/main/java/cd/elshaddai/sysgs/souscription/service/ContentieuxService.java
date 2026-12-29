package cd.elshaddai.sysgs.souscription.service;

import cd.elshaddai.sysgs.souscription.dtos.requests.ContentieuxCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.ContentieuxResponse;

import java.util.List;
import java.util.UUID;

public interface ContentieuxService {
    ContentieuxResponse creerContentieux(ContentieuxCreateRequest request);

    List<ContentieuxResponse> listerParDossier(UUID dossierId);

    byte[] genererNoticePdf(UUID contentieuxId);
}
