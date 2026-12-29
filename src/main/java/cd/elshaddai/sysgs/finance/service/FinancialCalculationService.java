package cd.elshaddai.sysgs.finance.service;

import java.math.BigDecimal;
import java.util.UUID;

/**
 *
 * Ce service centralise les calculs requis par le cahier des charges (section 25) pour évaluer la situation financière d'un dossier en temps réel.
 */

public interface FinancialCalculationService {
    BigDecimal calculerTotalVerse(UUID dossierId);
    BigDecimal calculerSoldeRestantDu(UUID dossierId);
    //BigDecimal calculerMontantEchu(UUID dossierId);
    BigDecimal calculerMontantEchu(String numeroDossier);
    //BigDecimal calculerMontantEnRetard(UUID dossierId);
    BigDecimal calculerMontantEnRetard(String numeroDossier);
    //BigDecimal calculerMontantNonEchu(UUID dossierId);
    BigDecimal calculerMontantNonEchu(String numeroDossier);
    //BigDecimal calculerTropPercu(UUID dossierId);
    BigDecimal calculerTropPercu(String numeroDossier);
}