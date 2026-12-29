package cd.elshaddai.sysgs.souscription.service;


import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
public class NumeroDossierGeneratorService {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Génère un numéro de dossier séquentiel et verrouillé au format DOS-FES-YYYY-XXXXX
     * Utilise une séquence PostgreSQL sous-jacente pour éviter les race conditions.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public String genererProchainNumero() {
        // Récupère la prochaine valeur de la séquence de manière atomique et thread-safe
        Long nextval = ((Number) entityManager
                .createNativeQuery("SELECT nextval('seq_numero_dossier')")
                .getSingleResult()).longValue();

        int anneeCourante = LocalDate.now().getYear();

        // Formatage sur 5 chiffres avec des zéros à gauche (ex: 1 -> 00001)
        String sequenceFormatee = String.format("%05d", nextval);

        // Concaténation selon le format exigé par le cahier des charges
        return String.format("DOS-FES-%d-%s", anneeCourante, sequenceFormatee);
    }
}
