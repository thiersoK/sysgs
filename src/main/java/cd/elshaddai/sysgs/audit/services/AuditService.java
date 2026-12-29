/**
 *
 */

package cd.elshaddai.sysgs.audit.services;

import java.util.UUID;

public interface AuditService {
    void enregistrerAudit(String username, String ip, String action, String entite, UUID entityId, Object etatAvant, Object etatApres, String resultat);
}

