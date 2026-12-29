package cd.elshaddai.sysgs.patrimoine.service;


import cd.elshaddai.sysgs.patrimoine.dtos.responses.ImportReportResponse;
import org.springframework.web.multipart.MultipartFile;

public interface PatrimoineImportService {

    /**
     * Lit un fichier Excel (.xlsx/.xls) contenant les données du patrimoine
     * et alimente en cascade les Sites, Concessions, Blocs, Avenues et Parcelles.
     *
     * @param file Le fichier Excel téléversé
     * @return ImportReportResponse contenant le bilan de l'importation
     */
    ImportReportResponse importPatrimoineExcel(MultipartFile file);
}
