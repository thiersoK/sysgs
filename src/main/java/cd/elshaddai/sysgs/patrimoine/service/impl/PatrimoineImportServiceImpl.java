//package cd.elshaddai.sysgs.patrimoine.service.impl;
//
//
//import cd.elshaddai.sysgs.common.exception.ValidationException;
//import cd.elshaddai.sysgs.patrimoine.dtos.responses.ImportReportResponse;
//import cd.elshaddai.sysgs.patrimoine.entities.*;
//import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
//import cd.elshaddai.sysgs.patrimoine.mappers.PatrimoineImportMapper;
//import cd.elshaddai.sysgs.patrimoine.service.PatrimoineImportService;
//import cd.elshaddai.sysgs.patrimoine.repositories.*;
//import cd.elshaddai.sysgs.patrimoine.service.MatriculeGeneratorService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.InputStream;
//import java.math.BigDecimal;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class PatrimoineImportServiceImpl implements PatrimoineImportService {
//
//    private final SiteRepository siteRepository;
//    private final ConcessionRepository concessionRepository;
//    private final BlocRepository blocRepository;
//    private final AvenueRepository avenueRepository;
//    private final ParcelleRepository parcelleRepository;
//    private final MatriculeGeneratorService matriculeGeneratorService;
//    private final PatrimoineImportMapper importMapper;
//
//    @Override
//    @Transactional
//    public ImportReportResponse importPatrimoineExcel(MultipartFile file) {
//        if (file == null || file.isEmpty()) {
//            throw new ValidationException("Le fichier Excel téléversé est vide.");
//        }
//
//        ImportReportResponse report = new ImportReportResponse();
//
//        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
//            Sheet sheet = workbook.getSheetAt(0);
//
//            int totalRows = sheet.getLastRowNum();
//            report.setTotalRowsProcessed(totalRows);
//
//            // Lecture à partir de la ligne 1 (index 0 réservé aux entêtes)
//            for (int r = 1; r <= totalRows; r++) {
//                Row row = sheet.getRow(r);
//                if (row == null || isRowEmpty(row)) {
//                    continue;
//                }
//
//                try {
//                    processRow(row, report);
//                } catch (Exception e) {
//                    log.error("Erreur à la ligne {}: {}", r + 1, e.getMessage());
//                    report.setParcellesIgnoredOrError(report.getParcellesIgnoredOrError() + 1);
//                    report.getErrors().add("Ligne " + (r + 1) + " : " + e.getMessage());
//                }
//            }
//
//        } catch (Exception e) {
//            log.error("Erreur globale lors de la lecture du fichier Excel", e);
//            throw new ValidationException("Erreur lors de la lecture du fichier Excel : " + e.getMessage());
//        }
//
//        return report;
//    }
//
//    private void processRow(Row row, ImportReportResponse report) {
//        // --- 1. SITE ---
//        String siteCode = getCellValueAsString(row.getCell(0));
//        String siteName = getCellValueAsString(row.getCell(1));
//
//        if (siteCode.isBlank() || siteName.isBlank()) {
//            throw new IllegalArgumentException("Le code et le nom du site sont obligatoires.");
//        }
//
//        Site site = siteRepository.findByCodeIgnoreCase(siteCode)
//                .orElseGet(() -> {
//                    report.setSitesCreated(report.getSitesCreated() + 1);
//                    return siteRepository.save(importMapper.toSiteEntity(siteCode, siteName));
//                });
//
//        // --- 2. CONCESSION ---
//        String concessionCode = getCellValueAsString(row.getCell(2));
//        String concessionName = getCellValueAsString(row.getCell(3));
//
//        if (concessionCode.isBlank() || concessionName.isBlank()) {
//            throw new IllegalArgumentException("Le code et le nom de la concession sont obligatoires.");
//        }
//
//        Concession concession = concessionRepository.findByNameAndSiteId(concessionName, site.getId())
//                .orElseGet(() -> {
//                    report.setConcessionsCreated(report.getConcessionsCreated() + 1);
//                    return concessionRepository.save(importMapper.toConcessionEntity(concessionCode, concessionName, site));
//                });
//
//        // --- 3. BLOC ---
//        String blocCode = getCellValueAsString(row.getCell(4));
//        String blocName = getCellValueAsString(row.getCell(5));
//
//        if (blocCode.isBlank() || blocName.isBlank()) {
//            throw new IllegalArgumentException("Le code et le nom du bloc sont obligatoires.");
//        }
//
//        Bloc bloc = blocRepository.findByNameAndConcessionId(blocName, concession.getId())
//                .orElseGet(() -> {
//                    report.setBlocsCreated(report.getBlocsCreated() + 1);
//                    return blocRepository.save(importMapper.toBlocEntity(blocCode, blocName, concession));
//                });
//
//        // --- 4. AVENUE ---
//        String avenueCode = getCellValueAsString(row.getCell(6));
//        String avenueName = getCellValueAsString(row.getCell(7));
//
//        if (avenueCode.isBlank() || avenueName.isBlank()) {
//            throw new IllegalArgumentException("Le code et le nom de l'avenue sont obligatoires.");
//        }
//
//        Avenue avenue = avenueRepository.findByNameAndBlocId(avenueName, bloc.getId())
//                .orElseGet(() -> {
//                    report.setAvenuesCreated(report.getAvenuesCreated() + 1);
//                    return avenueRepository.save(importMapper.toAvenueEntity(avenueCode, avenueName, bloc));
//                });
//
//        // --- 5. PARCELLE ---
//        String numero = getCellValueAsString(row.getCell(8));
//        String refCadastrale = getCellValueAsString(row.getCell(9));
//        BigDecimal largeur = getCellValueAsBigDecimal(row.getCell(10));
//        BigDecimal longueur = getCellValueAsBigDecimal(row.getCell(11));
//        BigDecimal prixUnitaireM2 = getCellValueAsBigDecimal(row.getCell(12));
//        String statusStr = getCellValueAsString(row.getCell(13));
//        Double latitude = getCellValueAsDouble(row.getCell(14));
//        Double longitude = getCellValueAsDouble(row.getCell(15));
//        String observations = getCellValueAsString(row.getCell(16));
//
//        if (numero.isBlank() || refCadastrale.isBlank()) {
//            throw new IllegalArgumentException("Le numéro et la référence cadastrale de la parcelle sont obligatoires.");
//        }
//
//        // Vérification des contraintes d'unicité en base de données
//        if (parcelleRepository.existsByNumeroAndAvenueId(numero, avenue.getId())) {
//            throw new IllegalArgumentException("La parcelle N° " + numero + " existe déjà sur l'avenue " + avenue.getName());
//        }
//        if (parcelleRepository.existsByReferenceCadastrale(refCadastrale)) {
//            throw new IllegalArgumentException("La référence cadastrale '" + refCadastrale + "' existe déjà.");
//        }
//
//        ParcelleStatus status = ParcelleStatus.DISPONIBLE;
//        if (!statusStr.isBlank()) {
//            try {
//                status = ParcelleStatus.valueOf(statusStr.toUpperCase().trim());
//            } catch (Exception ignored) {}
//        }
//
//        String matricule = matriculeGeneratorService.generateParcelleMatricule(avenue, numero);
//
//        Parcelle parcelle = importMapper.toParcelleEntity(
//                numero,
//                refCadastrale,
//                matricule,
//                largeur,
//                longueur,
//                prixUnitaireM2,
//                status,
//                latitude,
//                longitude,
//                observations,
//                avenue
//        );
//
//        parcelleRepository.save(parcelle);
//        report.setParcellesCreated(report.getParcellesCreated() + 1);
//    }
//
//    // --- HELPER METHODS FOR POI CELL PARSING ---
//
//    private String getCellValueAsString(Cell cell) {
//        if (cell == null) return "";
//        DataFormatter formatter = new DataFormatter();
//        return formatter.formatCellValue(cell).trim();
//    }
//
//    private BigDecimal getCellValueAsBigDecimal(Cell cell) {
//        if (cell == null) return BigDecimal.ZERO;
//        if (cell.getCellType() == CellType.NUMERIC) {
//            return BigDecimal.valueOf(cell.getNumericCellValue());
//        }
//        String val = getCellValueAsString(cell).replace(",", ".");
//        return val.isBlank() ? BigDecimal.ZERO : new BigDecimal(val);
//    }
//
//    private Double getCellValueAsDouble(Cell cell) {
//        if (cell == null) return null;
//        if (cell.getCellType() == CellType.NUMERIC) {
//            return cell.getNumericCellValue();
//        }
//        String val = getCellValueAsString(cell).replace(",", ".");
//        return val.isBlank() ? null : Double.parseDouble(val);
//    }
//
//    private boolean isRowEmpty(Row row) {
//        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
//            Cell cell = row.getCell(c);
//            if (cell != null && cell.getCellType() != CellType.BLANK && !getCellValueAsString(cell).isBlank()) {
//                return false;
//            }
//        }
//        return true;
//    }
//}

package cd.elshaddai.sysgs.patrimoine.service.impl;

import cd.elshaddai.sysgs.audit.annotations.Auditable;
import cd.elshaddai.sysgs.exceptions.ValidationException;
import cd.elshaddai.sysgs.patrimoine.dtos.responses.ImportReportResponse;
import cd.elshaddai.sysgs.patrimoine.entities.*;
import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import cd.elshaddai.sysgs.patrimoine.mappers.PatrimoineImportMapper;
import cd.elshaddai.sysgs.patrimoine.service.PatrimoineImportService;
import cd.elshaddai.sysgs.patrimoine.repositories.*;
import cd.elshaddai.sysgs.patrimoine.service.MatriculeGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatrimoineImportServiceImpl implements PatrimoineImportService {

    private final SiteRepository siteRepository;
    private final ConcessionRepository concessionRepository;
    private final BlocRepository blocRepository;
    private final AvenueRepository avenueRepository;
    private final ParcelleRepository parcelleRepository;
    private final MatriculeGeneratorService matriculeGeneratorService;
    private final PatrimoineImportMapper importMapper;

    @Override
    @Transactional
    @Auditable(action = "IMPORT", entite = "Patrimoine")
    public ImportReportResponse importPatrimoineExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ValidationException("Le fichier Excel téléversé est vide.");
        }

        ImportReportResponse report = new ImportReportResponse();

        try (InputStream is = file.getInputStream(); Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);

            int totalRows = sheet.getLastRowNum();
            report.setTotalRowsProcessed(totalRows);

            // Lecture à partir de la ligne 1 (index 0 réservé aux entêtes)
            for (int r = 1; r <= totalRows; r++) {
                Row row = sheet.getRow(r);
                if (row == null || isRowEmpty(row)) {
                    continue;
                }

                try {
                    processRow(row, report);
                } catch (Exception e) {
                    log.error("Erreur à la ligne {}: {}", r + 1, e.getMessage());
                    report.setParcellesIgnoredOrError(report.getParcellesIgnoredOrError() + 1);
                    report.getErrors().add("Ligne " + (r + 1) + " : " + e.getMessage());
                }
            }

        } catch (Exception e) {
            log.error("Erreur globale lors de la lecture du fichier Excel", e);
            throw new ValidationException("Erreur lors de la lecture du fichier Excel : " + e.getMessage());
        }

        return report;
    }

    private void processRow(Row row, ImportReportResponse report) {
        // --- 1. SITE ---
        String siteCode = getCellValueAsString(row.getCell(0));
        String siteName = getCellValueAsString(row.getCell(1));

        if (siteCode.isBlank() || siteName.isBlank()) {
            throw new IllegalArgumentException("Le code et le nom du site sont obligatoires.");
        }

        Site site = siteRepository.findByCodeIgnoreCase(siteCode)
                .orElseGet(() -> {
                    report.setSitesCreated(report.getSitesCreated() + 1);
                    return siteRepository.save(importMapper.toSiteEntity(siteCode, siteName));
                });

        // --- 2. CONCESSION ---
        String concessionCode = getCellValueAsString(row.getCell(2));
        String concessionName = getCellValueAsString(row.getCell(3));

        if (concessionCode.isBlank() || concessionName.isBlank()) {
            throw new IllegalArgumentException("Le code et le nom de la concession sont obligatoires.");
        }

        Concession concession = concessionRepository.findByNameAndSiteId(concessionName, site.getId())
                .orElseGet(() -> {
                    report.setConcessionsCreated(report.getConcessionsCreated() + 1);
                    return concessionRepository.save(importMapper.toConcessionEntity(concessionCode, concessionName, site));
                });

        // --- 3. BLOC ---
        String blocCode = getCellValueAsString(row.getCell(4));
        String blocName = getCellValueAsString(row.getCell(5));

        if (blocCode.isBlank() || blocName.isBlank()) {
            throw new IllegalArgumentException("Le code et le nom du bloc sont obligatoires.");
        }

        Bloc bloc = blocRepository.findByNameAndConcessionId(blocName, concession.getId())
                .orElseGet(() -> {
                    report.setBlocsCreated(report.getBlocsCreated() + 1);
                    return blocRepository.save(importMapper.toBlocEntity(blocCode, blocName, concession));
                });

        // --- 4. AVENUE ---
        String avenueCode = getCellValueAsString(row.getCell(6));
        String avenueName = getCellValueAsString(row.getCell(7));

        if (avenueCode.isBlank() || avenueName.isBlank()) {
            throw new IllegalArgumentException("Le code et le nom de l'avenue sont obligatoires.");
        }

        Avenue avenue = avenueRepository.findByNameAndBlocId(avenueName, bloc.getId())
                .orElseGet(() -> {
                    report.setAvenuesCreated(report.getAvenuesCreated() + 1);
                    return avenueRepository.save(importMapper.toAvenueEntity(avenueCode, avenueName, bloc));
                });

        // --- 5. PARCELLE ---
        String numero = getCellValueAsString(row.getCell(8));
        String refCadastrale = getCellValueAsString(row.getCell(9));
        BigDecimal largeur = getCellValueAsBigDecimal(row.getCell(10));
        BigDecimal longueur = getCellValueAsBigDecimal(row.getCell(11));
        BigDecimal prixUnitaireM2 = getCellValueAsBigDecimal(row.getCell(12));
        String statusStr = getCellValueAsString(row.getCell(13));
        Double latitude = getCellValueAsDouble(row.getCell(14));
        Double longitude = getCellValueAsDouble(row.getCell(15));
        String observations = getCellValueAsString(row.getCell(16));

        if (numero.isBlank() || refCadastrale.isBlank()) {
            throw new IllegalArgumentException("Le numéro et la référence cadastrale de la parcelle sont obligatoires.");
        }

        if (parcelleRepository.existsByNumeroAndAvenueId(numero, avenue.getId())) {
            throw new IllegalArgumentException("La parcelle N° " + numero + " existe déjà sur l'avenue " + avenue.getName());
        }
        if (parcelleRepository.existsByReferenceCadastrale(refCadastrale)) {
            throw new IllegalArgumentException("La référence cadastrale '" + refCadastrale + "' existe déjà.");
        }

        ParcelleStatus status = ParcelleStatus.DISPONIBLE;
        if (!statusStr.isBlank()) {
            try {
                status = ParcelleStatus.valueOf(statusStr.toUpperCase().trim());
            } catch (Exception ignored) {}
        }

        String matricule = matriculeGeneratorService.generateParcelleMatricule(avenue, numero);

        Parcelle parcelle = importMapper.toParcelleEntity(
                numero,
                refCadastrale,
                matricule,
                largeur,
                longueur,
                prixUnitaireM2,
                status,
                latitude,
                longitude,
                observations,
                avenue
        );

        parcelleRepository.save(parcelle);
        report.setParcellesCreated(report.getParcellesCreated() + 1);
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) return "";
        DataFormatter formatter = new DataFormatter();
        return formatter.formatCellValue(cell).trim();
    }

    private BigDecimal getCellValueAsBigDecimal(Cell cell) {
        if (cell == null) return BigDecimal.ZERO;
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        String val = getCellValueAsString(cell).replace(",", ".");
        return val.isBlank() ? BigDecimal.ZERO : new BigDecimal(val);
    }

    private Double getCellValueAsDouble(Cell cell) {
        if (cell == null) return null;
        if (cell.getCellType() == CellType.NUMERIC) {
            return cell.getNumericCellValue();
        }
        String val = getCellValueAsString(cell).replace(",", ".");
        return val.isBlank() ? null : Double.parseDouble(val);
    }

    private boolean isRowEmpty(Row row) {
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK && !getCellValueAsString(cell).isBlank()) {
                return false;
            }
        }
        return true;
    }
}