package cd.elshaddai.sysgs.reporting.services;

import java.time.LocalDate;
import java.util.UUID;

public interface ReportingExcelService {

    /**
     * Rapport des ventes filtré par période (Journalier, Mensuel, Annuel, etc.)
     */
    byte[] genererRapportVentesFiltreExcel(LocalDate startDate, LocalDate endDate);

    /**
     * Rapport de la Balance Âgée et du Recouvrement
     */
    byte[] genererRapportRecouvrementExcel(UUID siteId);

    /**
     * Inventaire physique et financier des parcelles par site
     */
    byte[] genererRapportPatrimoineParSiteExcel(UUID siteId);
}