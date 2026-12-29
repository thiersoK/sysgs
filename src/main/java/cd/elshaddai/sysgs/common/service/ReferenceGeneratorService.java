package cd.elshaddai.sysgs.common.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;

@Service
public class ReferenceGeneratorService {

    private final JdbcTemplate jdbcTemplate;

    public ReferenceGeneratorService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Génère une référence séquentielle sécurisée via une séquence PostgreSQL.
     * Transaction autonome (REQUIRES_NEW) pour éviter les "trous" en cas de rollback global
     * de la transaction parente (bien que les séquences DB gèrent déjà cela de base,
     * on isole la génération du contexte métier).
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public String generateReference(String prefix) {
        int currentYear = Year.now().getValue();

        // Assure que la séquence pour l'année en cours existe (nécessite une fonction/table utilitaire dans Flyway)
        // Pour cet exemple, on utilise une séquence unique globale par préfixe pour simplifier,
        // ex: seq_recu, seq_contrat
        String sequenceName = "seq_" + prefix.toLowerCase();

        // Récupère la prochaine valeur de la séquence PostgreSQL
        Long nextVal = jdbcTemplate.queryForObject("SELECT nextval('" + sequenceName + "')", Long.class);

        // Formatage: PRE-FES-YYYY-XXXXX (ex: REC-FES-2026-00001)
        return String.format("%s-FES-%d-%05d", prefix, currentYear, nextVal);
    }
}
