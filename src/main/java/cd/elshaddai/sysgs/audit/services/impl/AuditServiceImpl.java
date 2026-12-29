package cd.elshaddai.sysgs.audit.services.impl;

import cd.elshaddai.sysgs.audit.entities.AuditTrail;
import cd.elshaddai.sysgs.audit.repositories.AuditTrailRepository;
import cd.elshaddai.sysgs.audit.services.AuditService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditServiceImpl implements AuditService {

    private final AuditTrailRepository auditTrailRepository;
    private final ObjectMapper objectMapper;
    private final HttpServletRequest request; // 👈 Optionnel : pour récupérer l'IP si elle n'est pas passée en paramètre

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void enregistrerAudit(String username, String ip, String action, String entite, UUID entityId, Object etatAvant, Object etatApres, String resultat) {
        log.info("Enregistrement de l'audit - Action: [{}] sur Entité: [{}] par [{}]", action, entite, username);

        try {
            String jsonAvant = etatAvant != null ? objectMapper.writeValueAsString(etatAvant) : null;
            String jsonApres = etatApres != null ? objectMapper.writeValueAsString(etatApres) : null;

            // Résolution automatique de l'IP si non fournie
            String clientIp = ip;
            if ((clientIp == null || clientIp.isEmpty() || "UNKNOWN".equalsIgnoreCase(clientIp)) && request != null) {
                clientIp = request.getHeader("X-Forwarded-For");
                if (clientIp == null || clientIp.isEmpty() || "unknown".equalsIgnoreCase(clientIp)) {
                    clientIp = request.getRemoteAddr();
                }
            }

            AuditTrail audit = AuditTrail.builder()
                    .dateAction(LocalDateTime.now())
                    .username(username != null ? username : "SYSTEM")
                    .adresseIp(clientIp != null ? clientIp : "UNKNOWN")
                    .action(action)
                    .entite(entite)
                    .entityId(entityId)
                    .etatAvant(jsonAvant)
                    .etatApres(jsonApres)
                    .resultat(resultat)
                    .build();

            auditTrailRepository.save(audit);
            log.info("Trace d'audit enregistrée avec succès pour l'entité [{}]", entite);
        } catch (Exception e) {
            log.error("Erreur critique lors de la sérialisation ou de l'enregistrement de l'audit trail", e);
        }
    }
}