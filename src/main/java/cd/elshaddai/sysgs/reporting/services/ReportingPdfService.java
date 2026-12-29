package cd.elshaddai.sysgs.reporting.services;

public interface ReportingPdfService {

    /**
     * Génère un rapport PDF synthétique des ventes et encaissements.
     */
    byte[] genererRapportVentesPdf();
}