/**
 * Annotation Personnalisée d'Audit (@Auditable)
 * Cette annotation permet de marquer facilement les méthodes métiers
 * critiques nécessitant une journalisation automatique par AOP (Programmation Orientée Aspect).
 */

package cd.elshaddai.sysgs.audit.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Auditable {
    String action(); // Ex: "UPDATE_PRIX_PARCELLE", "ANNULER_CONTRAT"
    String entite(); // Ex: "Parcelle", "Contrat"
}