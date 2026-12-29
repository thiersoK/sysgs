/**
 *Elle intègre l'extraction intelligente de l'ID via la signature des méthodes
 * (MethodSignature) pour éviter de confondre l'ID de l'entité (paiementId)
 * avec d'autres paramètres de type UUID (comme adminId), ce qui résout définitivement
 * le problème de capture lors des actions d'annulation (CANCEL) ou de modification.
 */

//package cd.elshaddai.sysgs.audit.aspect;
//
//import cd.elshaddai.sysgs.audit.annotations.Auditable;
//import cd.elshaddai.sysgs.audit.services.AuditService;
//import cd.elshaddai.sysgs.finance.entities.CompteFondation;
//import cd.elshaddai.sysgs.finance.entities.Paiement;
//import cd.elshaddai.sysgs.patrimoine.entities.Parcelle;
//import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
//import cd.elshaddai.sysgs.souscription.entities.Souscripteur;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import jakarta.persistence.EntityManager;
//import jakarta.servlet.http.HttpServletRequest;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.aspectj.lang.ProceedingJoinPoint;
//import org.aspectj.lang.annotation.Around;
//import org.aspectj.lang.annotation.Aspect;
//import org.aspectj.lang.reflect.MethodSignature;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Component;
//import org.springframework.web.context.request.RequestContextHolder;
//import org.springframework.web.context.request.ServletRequestAttributes;
//
//import java.lang.reflect.Method;
//import java.util.HashMap;
//import java.util.Map;
//import java.util.UUID;
//
//@Aspect
//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class AuditAspect {
//
//    private final AuditService auditService;
//    private final ObjectMapper objectMapper;
//    private final EntityManager entityManager;
//
//    @Around("@annotation(cd.elshaddai.sysgs.audit.annotations.Auditable)")
//    public Object auditMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {
//        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
//        Method method = signature.getMethod();
//        Auditable auditable = method.getAnnotation(Auditable.class);
//
//        String action = auditable.action();
//        String entite = auditable.entite();
//
//        // 1. Récupération sécurisée de l'utilisateur connecté
//        String username = "ANONYMOUS";
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
//            username = auth.getName();
//        }
//
//        // 2. Récupération sécurisée de l'IP client
//        String clientIp = "UNKNOWN";
//        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
//        if (attributes != null) {
//            HttpServletRequest request = attributes.getRequest();
//            clientIp = request.getHeader("X-Forwarded-For");
//            if (clientIp == null || clientIp.isEmpty()) {
//                clientIp = request.getRemoteAddr();
//            }
//        }
//
//        // 3. Extraction intelligente de l'ID de l'entité
//        UUID entityId = extractEntityId(signature, joinPoint.getArgs());
//
//        // 4. Capture sécurisée de l'état AVANT modification
//        Object etatAvant = null;
//        if (entityId != null && !"CREATE".equalsIgnoreCase(action) && !"IMPORT".equalsIgnoreCase(action)) {
//            etatAvant = fetchOldStateAsMap(entite, entityId);
//        }
//
//        Object etatApres = null;
//        String status = "SUCCESS";
//        Object result = null;
//
//        try {
//            // Exécution de la méthode métier
//            result = joinPoint.proceed();
//            etatApres = result != null ? convertToSafeMap(result) : extractEntityMapFromArgs(joinPoint.getArgs());
//            return result;
//        } catch (Throwable ex) {
//            status = "FAILURE";
//            etatApres = "Erreur d'exécution : " + ex.getMessage();
//            throw ex;
//        } finally {
//            try {
//                if (entityId == null) {
//                    entityId = extractIdFromResult(result);
//                }
//
//                // 5. Sérialisation propre et sécurisée des snapshots en JSON
//                String etatAvantJson = serializeSafely(etatAvant);
//                String etatApresJson = etatApres instanceof String ? (String) etatApres : serializeSafely(etatApres);
//
//                // 6. Enregistrement de l'audit immuable
//                auditService.enregistrerAudit(username, clientIp, action, entite, entityId, etatAvantJson, etatApresJson, status);
//            } catch (Exception e) {
//                log.error("Échec critique de la journalisation AOP pour l'entité [{}] : {}", entite, e.getMessage());
//            }
//        }
//    }
//
//    private UUID extractEntityId(MethodSignature signature, Object[] args) {
//        String[] parameterNames = signature.getParameterNames();
//
//        if (parameterNames != null && parameterNames.length == args.length) {
//            for (int i = 0; i < parameterNames.length; i++) {
//                String paramName = parameterNames[i].toLowerCase();
//                if (args[i] instanceof UUID && (paramName.equals("id") || (paramName.endsWith("id") && !paramName.contains("admin") && !paramName.contains("agent")))) {
//                    return (UUID) args[i];
//                }
//            }
//            for (int i = 0; i < parameterNames.length; i++) {
//                if (args[i] instanceof UUID) {
//                    return (UUID) args[i];
//                }
//            }
//        }
//
//        for (Object arg : args) {
//            if (arg instanceof UUID) {
//                return (UUID) arg;
//            }
//        }
//        return null;
//    }
//
//    /**
//     * Récupère l'entité JPA en base et la convertit en Map plate pour éviter les boucles et les LazyExceptions.
//     */
//    private Map<String, Object> fetchOldStateAsMap(String entityName, UUID id) {
//        try {
//            String className = resolveEntityClassName(entityName);
//            if (className != null) {
//                Class<?> entityClass = Class.forName(className);
//                Object entity = entityManager.find(entityClass, id);
//                if (entity != null) {
//                    if (entityManager.contains(entity)) {
//                        entityManager.refresh(entity);
//                    }
//                    entityManager.detach(entity);
//                    return convertToSafeMap(entity);
//                }
//            }
//        } catch (Exception e) {
//            log.warn("Impossible de récupérer l'état précédent pour l'entité {} avec l'ID {} : {}", entityName, id, e.getMessage());
//        }
//        return null;
//    }
//
//    /**
//     * Mappe chaque entité ou DTO connu vers une Map plate sécurisée.
//     */
//    private Map<String, Object> convertToSafeMap(Object entity) {
//        if (entity == null) return null;
//        Map<String, Object> map = new HashMap<>();
//
//        if (entity instanceof Paiement p) {
//            map.put("id", p.getId());
//            map.put("referenceRecu", p.getReferenceRecu());
//            map.put("dossierId", p.getDossier() != null ? p.getDossier().getId() : null);
//            map.put("referenceDossier", p.getDossier() != null ? p.getDossier().getNumeroDossier() : null);
//            map.put("compteDestinataireId", p.getCompteDestinataire() != null ? p.getCompteDestinataire().getId() : null);
//            map.put("montant", p.getMontant());
//            map.put("datePaiement", p.getDatePaiement());
//            map.put("modePaiement", p.getModePaiement());
//            map.put("referenceTransaction", p.getReferenceTransaction());
//            map.put("status", p.getStatus());
//            map.put("motif", p.getMotif());
//            map.put("agentCaissierId", p.getAgentCaissier() != null ? p.getAgentCaissier().getId() : null);
//        } else if (entity instanceof cd.elshaddai.sysgs.finance.dtos.responses.PaiementResponse resp) {
//            map.put("id", resp.getId());
//            map.put("referenceRecu", resp.getReferenceRecu());
//            map.put("dossierId", resp.getDossierId());
//            map.put("referenceDossier", resp.getReferenceDossier());
//            map.put("nomCompteDestinataire", resp.getNomCompteDestinataire());
//            map.put("montant", resp.getMontant());
//            map.put("datePaiement", resp.getDatePaiement());
//            map.put("modePaiement", resp.getModePaiement());
//            map.put("referenceTransaction", resp.getReferenceTransaction());
//            map.put("status", resp.getStatus());
//            map.put("motif", resp.getMotif());
//            map.put("nomAgentCaissier", resp.getNomAgentCaissier());
//            map.put("soldeRestantDu", resp.getSoldeRestantDu());
//        } else if (entity instanceof CompteFondation c) {
//            map.put("id", c.getId());
//            map.put("nom", c.getNom());
//            map.put("numeroCompte", c.getNumeroCompte());
//            map.put("devise", c.getDevise());
//            map.put("soldeActuel", c.getSoldeActuel());
//            map.put("isActive", c.getIsActive());
//            map.put("description", c.getDescription());
//        } else if (entity instanceof Parcelle parc) {
//            map.put("id", parc.getId());
//            map.put("numero", parc.getNumero());
//            map.put("numeroInterne", parc.getNumeroInterne());
//            map.put("referenceCadastrale", parc.getReferenceCadastrale());
//            map.put("matricule", parc.getMatricule());
//            map.put("superficie", parc.getSuperficie());
//            map.put("prixTotal", parc.getPrixTotal());
//            map.put("status", parc.getStatus());
//            map.put("avenueId", parc.getAvenue() != null ? parc.getAvenue().getId() : null);
//        } else if (entity instanceof DossierSouscription d) {
//            map.put("id", d.getId());
//            map.put("numeroDossier", d.getNumeroDossier());
//            map.put("souscripteurId", d.getSouscripteur() != null ? d.getSouscripteur().getId() : null);
//            map.put("parcelleId", d.getParcelle() != null ? d.getParcelle().getId() : null);
//            map.put("prixTotal", d.getPrixTotal());
//            map.put("dureePrevueMois", d.getDureePrevueMois());
//            map.put("dateOuverture", d.getDateOuverture());
//            map.put("status", d.getStatus());
//        } else if (entity instanceof Souscripteur s) {
//            map.put("id", s.getId());
//            map.put("matriculeClient", s.getMatriculeClient());
//            map.put("typeSouscripteur", s.getTypeSouscripteur());
//            map.put("nom", s.getNom());
//            map.put("postnom", s.getPostnom());
//            map.put("prenom", s.getPrenom());
//            map.put("telephone", s.getTelephone());
//            map.put("email", s.getEmail());
//            map.put("raisonSociale", s.getRaisonSociale());
//        } else if (entity instanceof Map<?, ?> rawMap) {
//            for (Map.Entry<?, ?> entry : rawMap.entrySet()) {
//                if (entry.getKey() != null) {
//                    map.put(entry.getKey().toString(), entry.getValue());
//                }
//            }
//        } else {
//            // Fallback via ObjectMapper pour convertir proprement en Map
//            try {
//                String json = objectMapper.writeValueAsString(entity);
//                return objectMapper.readValue(json, Map.class);
//            } catch (Exception e) {
//                log.warn("Impossible de convertir l'objet en map : {}", e.getMessage());
//                map.put("toString", entity.toString());
//            }
//        }
//
//        return map;
//    }
//
//    private String serializeSafely(Object data) {
//        if (data == null) return null;
//        try {
//            return objectMapper.writeValueAsString(data);
//        } catch (Exception e) {
//            log.warn("Erreur de sérialisation JSON pour l'audit : {}", e.getMessage());
//            return "{\"error\": \"Impossible de sérialiser l'objet\"}";
//        }
//    }
//
//    private String resolveEntityClassName(String entityName) {
//        return switch (entityName) {
//            case "Paiement" -> "cd.elshaddai.sysgs.finance.entities.Paiement";
//            case "CompteFondation" -> "cd.elshaddai.sysgs.finance.entities.CompteFondation";
//            case "Parcelle" -> "cd.elshaddai.sysgs.patrimoine.entities.Parcelle";
//            case "DossierSouscription" -> "cd.elshaddai.sysgs.souscription.entities.DossierSouscription";
//            case "Souscripteur" -> "cd.elshaddai.sysgs.souscription.entities.Souscripteur";
//            default -> null;
//        };
//    }
//
//    private UUID extractIdFromResult(Object result) {
//        if (result == null) return null;
//        try {
//            Method getIdMethod = result.getClass().getMethod("getId");
//            Object idObj = getIdMethod.invoke(result);
//            if (idObj instanceof UUID) {
//                return (UUID) idObj;
//            }
//        } catch (Exception ignored) {}
//        return null;
//    }
//
//    private Map<String, Object> extractEntityMapFromArgs(Object[] args) {
//        for (Object arg : args) {
//            if (arg != null && !arg.getClass().getName().startsWith("java.lang") && !arg.getClass().getName().startsWith("org.springframework")) {
//                return convertToSafeMap(arg);
//            }
//        }
//        return null;
//    }
//}

package cd.elshaddai.sysgs.audit.aspect;

import cd.elshaddai.sysgs.audit.annotations.Auditable;
import cd.elshaddai.sysgs.audit.services.AuditService;
import cd.elshaddai.sysgs.finance.entities.CompteFondation;
import cd.elshaddai.sysgs.finance.entities.Paiement;
import cd.elshaddai.sysgs.patrimoine.entities.Parcelle;
import cd.elshaddai.sysgs.souscription.entities.Avenant;
import cd.elshaddai.sysgs.souscription.entities.AyantDroit;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.entities.Souscripteur;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class AuditAspect {

    private final AuditService auditService;
    private final ObjectMapper objectMapper;
    private final EntityManager entityManager;

    @Around("@annotation(cd.elshaddai.sysgs.audit.annotations.Auditable)")
    public Object auditMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Auditable auditable = method.getAnnotation(Auditable.class);

        String action = auditable.action();
        String entite = auditable.entite();

        // 1. Récupération sécurisée de l'utilisateur connecté
        String username = "ANONYMOUS";
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            username = auth.getName();
        }

        // 2. Récupération sécurisée de l'IP client
        String clientIp = "UNKNOWN";
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            clientIp = request.getHeader("X-Forwarded-For");
            if (clientIp == null || clientIp.isEmpty()) {
                clientIp = request.getRemoteAddr();
            }
        }

        // 3. Extraction intelligente de l'ID de l'entité
        UUID entityId = extractEntityId(signature, joinPoint.getArgs());

        // 4. Capture sécurisée de l'état AVANT modification
        Object etatAvant = null;
        if (entityId != null && !"CREATE".equalsIgnoreCase(action) && !"IMPORT".equalsIgnoreCase(action)) {
            etatAvant = fetchOldStateAsMap(entite, entityId);
        }

        Object etatApres = null;
        String status = "SUCCESS";
        Object result = null;

        try {
            // Exécution de la méthode métier
            result = joinPoint.proceed();
            etatApres = result != null ? convertToSafeMap(result) : extractEntityMapFromArgs(joinPoint.getArgs());
            return result;
        } catch (Throwable ex) {
            status = "FAILURE";
            etatApres = "Erreur d'exécution : " + ex.getMessage();
            throw ex;
        } finally {
            try {
                if (entityId == null) {
                    entityId = extractIdFromResult(result);
                }

                // 5. Sérialisation propre et sécurisée des snapshots en JSON
                String etatAvantJson = serializeSafely(etatAvant);
                String etatApresJson = etatApres instanceof String ? (String) etatApres : serializeSafely(etatApres);

                // 6. Enregistrement de l'audit immuable
                auditService.enregistrerAudit(username, clientIp, action, entite, entityId, etatAvantJson, etatApresJson, status);
            } catch (Exception e) {
                log.error("Échec critique de la journalisation AOP pour l'entité [{}] : {}", entite, e.getMessage());
            }
        }
    }

    private UUID extractEntityId(MethodSignature signature, Object[] args) {
        String[] parameterNames = signature.getParameterNames();

        if (parameterNames != null && parameterNames.length == args.length) {
            for (int i = 0; i < parameterNames.length; i++) {
                String paramName = parameterNames[i].toLowerCase();
                if (args[i] instanceof UUID && (paramName.equals("id") || (paramName.endsWith("id") && !paramName.contains("admin") && !paramName.contains("agent")))) {
                    return (UUID) args[i];
                }
            }
            for (int i = 0; i < parameterNames.length; i++) {
                if (args[i] instanceof UUID) {
                    return (UUID) args[i];
                }
            }
        }

        for (Object arg : args) {
            if (arg instanceof UUID) {
                return (UUID) arg;
            }
        }
        return null;
    }

    /**
     * Récupère l'entité JPA en base et la convertit en Map plate pour éviter les boucles et les LazyExceptions.
     */
    private Map<String, Object> fetchOldStateAsMap(String entityName, UUID id) {
        try {
            String className = resolveEntityClassName(entityName);
            if (className != null) {
                Class<?> entityClass = Class.forName(className);
                Object entity = entityManager.find(entityClass, id);
                if (entity != null) {
                    if (entityManager.contains(entity)) {
                        entityManager.refresh(entity);
                    }
                    entityManager.detach(entity);
                    return convertToSafeMap(entity);
                }
            }
        } catch (Exception e) {
            log.warn("Impossible de récupérer l'état précédent pour l'entité {} avec l'ID {} : {}", entityName, id, e.getMessage());
        }
        return null;
    }

    /**
     * Mappe chaque entité ou DTO connu vers une Map plate sécurisée.
     */
    private Map<String, Object> convertToSafeMap(Object entity) {
        if (entity == null) return null;
        Map<String, Object> map = new HashMap<>();

        if (entity instanceof Paiement p) {
            map.put("id", p.getId());
            map.put("referenceRecu", p.getReferenceRecu());
            map.put("dossierId", p.getDossier() != null ? p.getDossier().getId() : null);
            map.put("referenceDossier", p.getDossier() != null ? p.getDossier().getNumeroDossier() : null);
            map.put("compteDestinataireId", p.getCompteDestinataire() != null ? p.getCompteDestinataire().getId() : null);
            map.put("montant", p.getMontant());
            map.put("datePaiement", p.getDatePaiement());
            map.put("modePaiement", p.getModePaiement());
            map.put("referenceTransaction", p.getReferenceTransaction());
            map.put("status", p.getStatus());
            map.put("motif", p.getMotif());
            map.put("agentCaissierId", p.getAgentCaissier() != null ? p.getAgentCaissier().getId() : null);
        } else if (entity instanceof cd.elshaddai.sysgs.finance.dtos.responses.PaiementResponse resp) {
            map.put("id", resp.getId());
            map.put("referenceRecu", resp.getReferenceRecu());
            map.put("dossierId", resp.getDossierId());
            map.put("referenceDossier", resp.getReferenceDossier());
            map.put("nomCompteDestinataire", resp.getNomCompteDestinataire());
            map.put("montant", resp.getMontant());
            map.put("datePaiement", resp.getDatePaiement());
            map.put("modePaiement", resp.getModePaiement());
            map.put("referenceTransaction", resp.getReferenceTransaction());
            map.put("status", resp.getStatus());
            map.put("motif", resp.getMotif());
            map.put("nomAgentCaissier", resp.getNomAgentCaissier());
            map.put("soldeRestantDu", resp.getSoldeRestantDu());
        } else if (entity instanceof CompteFondation c) {
            map.put("id", c.getId());
            map.put("nom", c.getNom());
            map.put("numeroCompte", c.getNumeroCompte());
            map.put("devise", c.getDevise());
            map.put("soldeActuel", c.getSoldeActuel());
            map.put("isActive", c.getIsActive());
            map.put("description", c.getDescription());
        } else if (entity instanceof Parcelle parc) {
            map.put("id", parc.getId());
            map.put("numero", parc.getNumero());
            map.put("numeroInterne", parc.getNumeroInterne());
            map.put("referenceCadastrale", parc.getReferenceCadastrale());
            map.put("matricule", parc.getMatricule());
            map.put("superficie", parc.getSuperficie());
            map.put("prixTotal", parc.getPrixTotal());
            map.put("status", parc.getStatus());
            map.put("avenueId", parc.getAvenue() != null ? parc.getAvenue().getId() : null);
        } else if (entity instanceof DossierSouscription d) {
            map.put("id", d.getId());
            map.put("numeroDossier", d.getNumeroDossier());
            map.put("souscripteurId", d.getSouscripteur() != null ? d.getSouscripteur().getId() : null);
            map.put("parcelleId", d.getParcelle() != null ? d.getParcelle().getId() : null);
            map.put("prixTotal", d.getPrixTotal());
            map.put("dureePrevueMois", d.getDureePrevueMois());
            map.put("dateOuverture", d.getDateOuverture());
            map.put("status", d.getStatus());
        } else if (entity instanceof Souscripteur s) {
            map.put("id", s.getId());
            map.put("matriculeClient", s.getMatriculeClient());
            map.put("typeSouscripteur", s.getTypeSouscripteur());
            map.put("nom", s.getNom());
            map.put("postnom", s.getPostnom());
            map.put("prenom", s.getPrenom());
            map.put("telephone", s.getTelephone());
            map.put("email", s.getEmail());
            map.put("raisonSociale", s.getRaisonSociale());
        } else if (entity instanceof AyantDroit ad) {
            map.put("id", ad.getId());
            map.put("nomComplet", ad.getNomComplet());
            map.put("lienParente", ad.getLienParente());
            map.put("telephone", ad.getTelephone());
            map.put("pourcentagePart", ad.getPourcentagePart());
            map.put("souscripteurId", ad.getSouscripteur() != null ? ad.getSouscripteur().getId() : null);
        } else if (entity instanceof Avenant av) {
            map.put("id", av.getId());
            map.put("dossierId", av.getDossierId());
            map.put("typeAvenant", av.getTypeAvenant());
            map.put("ancienneValeur", av.getAncienneValeur());
            map.put("nouvelleValeur", av.getNouvelleValeur());
            map.put("motif", av.getMotif());
            map.put("dateEffet", av.getDateEffet());
        } else if (entity instanceof Map<?, ?> rawMap) {
            for (Map.Entry<?, ?> entry : rawMap.entrySet()) {
                if (entry.getKey() != null) {
                    map.put(entry.getKey().toString(), entry.getValue());
                }
            }
        } else {
            // Fallback via ObjectMapper pour convertir proprement en Map
            try {
                String json = objectMapper.writeValueAsString(entity);
                return objectMapper.readValue(json, Map.class);
            } catch (Exception e) {
                log.warn("Impossible de convertir l'objet en map : {}", e.getMessage());
                map.put("toString", entity.toString());
            }
        }

        return map;
    }

    private String serializeSafely(Object data) {
        if (data == null) return null;
        try {
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            log.warn("Erreur de sérialisation JSON pour l'audit : {}", e.getMessage());
            return "{\"error\": \"Impossible de sérialiser l'objet\"}";
        }
    }

    private String resolveEntityClassName(String entityName) {
        return switch (entityName) {
            case "Paiement" -> "cd.elshaddai.sysgs.finance.entities.Paiement";
            case "CompteFondation" -> "cd.elshaddai.sysgs.finance.entities.CompteFondation";
            case "Parcelle" -> "cd.elshaddai.sysgs.patrimoine.entities.Parcelle";
            case "DossierSouscription" -> "cd.elshaddai.sysgs.souscription.entities.DossierSouscription";
            case "Souscripteur" -> "cd.elshaddai.sysgs.souscription.entities.Souscripteur";
            case "AyantDroit" -> "cd.elshaddai.sysgs.souscription.entities.AyantDroit";
            case "Avenant" -> "cd.elshaddai.sysgs.souscription.entities.Avenant";
            default -> null;
        };
    }

    private UUID extractIdFromResult(Object result) {
        if (result == null) return null;
        try {
            Method getIdMethod = result.getClass().getMethod("getId");
            Object idObj = getIdMethod.invoke(result);
            if (idObj instanceof UUID) {
                return (UUID) idObj;
            }
        } catch (Exception ignored) {}
        return null;
    }

    private Map<String, Object> extractEntityMapFromArgs(Object[] args) {
        for (Object arg : args) {
            if (arg != null && !arg.getClass().getName().startsWith("java.lang") && !arg.getClass().getName().startsWith("org.springframework")) {
                return convertToSafeMap(arg);
            }
        }
        return null;
    }
}