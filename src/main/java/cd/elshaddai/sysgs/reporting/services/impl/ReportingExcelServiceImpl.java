/**
 * Ce service utilise Apache POI pour générer des classeurs Excel professionnels
 * (.xlsx) structurés avec des styles de cellules, des en-têtes colorés et
 * des calculs de totaux pour les ventes, le recouvrement et l'inventaire foncier.
 */

package cd.elshaddai.sysgs.reporting.services.impl;

import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.finance.entities.Paiement;
import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
import cd.elshaddai.sysgs.patrimoine.entities.Parcelle;
import cd.elshaddai.sysgs.patrimoine.repositories.ParcelleRepository;
import cd.elshaddai.sysgs.recouvrement.enums.TrancheAnciennete;
import cd.elshaddai.sysgs.recouvrement.services.RecouvrementService;
import cd.elshaddai.sysgs.reporting.services.ReportingExcelService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportingExcelServiceImpl implements ReportingExcelService {

    private final PaiementRepository paiementRepository;
    private final ParcelleRepository parcelleRepository;
    private final RecouvrementService recouvrementService;

    /**
     * Rapport des ventes filtré par période (Journalier, Mensuel, Annuel, etc.)
     */
    @Override
    @Transactional(readOnly = true)
    public byte[] genererRapportVentesFiltreExcel(LocalDate startDate, LocalDate endDate) {
        log.info("Génération du rapport Excel des ventes du {} au {}", startDate, endDate);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Ventes et Encaissements");

            CellStyle headerStyle = createHeaderStyle(workbook, IndexedColors.DARK_BLUE);

            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("FONDATION EL-SHADDAÏ / MBA - RAPPORT DES VENTES");

            Row headerRow = sheet.createRow(2);
            String[] columns = {"Référence Reçu", "Date", "Mode de Paiement", "Montant (USD)", "Référence Transaction"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            List<Paiement> paiements = paiementRepository.findAll();
            int rowIdx = 3;
            BigDecimal totalEncaisse = BigDecimal.ZERO;

            for (Paiement p : paiements) {
                if (startDate != null && p.getDatePaiement() != null && p.getDatePaiement().toLocalDate().isBefore(startDate)) continue;
                if (endDate != null && p.getDatePaiement() != null && p.getDatePaiement().toLocalDate().isAfter(endDate)) continue;

                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(p.getReferenceRecu() != null ? p.getReferenceRecu() : "N/A");
                row.createCell(1).setCellValue(p.getDatePaiement() != null ? p.getDatePaiement().toString() : "");
                row.createCell(2).setCellValue(p.getModePaiement() != null ? p.getModePaiement().name() : "");

                Cell montantCell = row.createCell(3);
                BigDecimal montant = p.getMontant() != null ? p.getMontant() : BigDecimal.ZERO;
                montantCell.setCellValue(montant.doubleValue());
                totalEncaisse = totalEncaisse.add(montant);

                row.createCell(4).setCellValue(p.getReferenceTransaction() != null ? p.getReferenceTransaction() : "");
            }

            Row totalRow = sheet.createRow(rowIdx + 1);
            totalRow.createCell(2).setCellValue("TOTAL ENCAISSÉ :");
            totalRow.createCell(3).setCellValue(totalEncaisse.doubleValue());

            autoSizeColumns(sheet, columns.length);
            workbook.write(out);
            return out.toByteArray();

        } catch (IOException e) {
            log.error("Erreur génération Excel ventes", e);
            throw new BusinessException("Échec de la génération du rapport Excel des ventes");
        }
    }

    /**
     * Rapport de la Balance Âgée et du Recouvrement
     */
    @Override
    @Transactional(readOnly = true)
    public byte[] genererRapportRecouvrementExcel(UUID siteId) {
        log.info("Génération du rapport Excel de la balance âgée (Site: {})", siteId);

        Map<TrancheAnciennete, BigDecimal> balanceAgee = recouvrementService.calculerBalanceAgee(siteId);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Balance Âgée");

            CellStyle headerStyle = createHeaderStyle(workbook, IndexedColors.RED);

            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("FONDATION EL-SHADDAÏ / MBA - BALANCE ÂGÉE DES CRÉANCES");

            Row headerRow = sheet.createRow(2);
            headerRow.createCell(0).setCellValue("Tranche d'Ancienneté");
            headerRow.createCell(1).setCellValue("Montant Impayé (USD)");
            headerRow.getCell(0).setCellStyle(headerStyle);
            headerRow.getCell(1).setCellStyle(headerStyle);

            int rowIdx = 3;
            BigDecimal totalImpayes = BigDecimal.ZERO;

            for (Map.Entry<TrancheAnciennete, BigDecimal> entry : balanceAgee.entrySet()) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(entry.getKey().name());
                row.createCell(1).setCellValue(entry.getValue().doubleValue());
                totalImpayes = totalImpayes.add(entry.getValue());
            }

            Row totalRow = sheet.createRow(rowIdx + 1);
            totalRow.createCell(0).setCellValue("TOTAL GÉNÉRAL IMPAYÉ :");
            totalRow.createCell(1).setCellValue(totalImpayes.doubleValue());

            autoSizeColumns(sheet, 2);
            workbook.write(out);
            return out.toByteArray();

        } catch (IOException e) {
            log.error("Erreur génération Excel recouvrement", e);
            throw new BusinessException("Échec de la génération du rapport Excel de recouvrement");
        }
    }

    /**
     * Inventaire physique et financier des parcelles par site (adapté à la hiérarchie Parcelle -> Avenue -> Bloc -> Concession -> Site)
     */
    @Override
    @Transactional(readOnly = true)
    public byte[] genererRapportPatrimoineParSiteExcel(UUID siteId) {
        log.info("Génération du rapport Excel du patrimoine foncier (Site ID: {})", siteId);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Inventaire Parcelles");

            CellStyle headerStyle = createHeaderStyle(workbook, IndexedColors.TEAL);

            Row headerRow = sheet.createRow(0);
            String[] columns = {"Matricule", "Référence Cadastrale", "Superficie (m²)", "Prix Unitaire ($)", "Prix Total ($)", "Statut"};
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            List<Parcelle> parcelles = parcelleRepository.findAll();
            int rowIdx = 1;

            /**
             * Relation hiérarchique avec le Site : Dans votre entité Parcelle, la relation
             * directe se fait via avenue (Parcelle -> Avenue -> Bloc -> Concession -> Site).
             * Pour filtrer directement les parcelles par siteId dans le rapport d'inventaire, il faut traverser la hiérarchie ou s'assurer que les requêtes/filtrages tiennent compte de
             * cette arborescence (p.getAvenue().getBloc().getConcession().getSite().getId()).
             */

            for (Parcelle p : parcelles) {
                // Vérification sécurisée de la hiérarchie pour le filtrage par site
                if (siteId != null) {
                    boolean matchSite = p.getAvenue() != null &&
                            p.getAvenue().getBloc() != null &&
                            p.getAvenue().getBloc().getConcession() != null &&
                            p.getAvenue().getBloc().getConcession().getSite() != null &&
                            p.getAvenue().getBloc().getConcession().getSite().getId().equals(siteId);
                    if (!matchSite) {
                        continue;
                    }
                }

                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(p.getMatricule() != null ? p.getMatricule() : "");
                row.createCell(1).setCellValue(p.getReferenceCadastrale() != null ? p.getReferenceCadastrale() : "");

                // Utilisation de la propriété 'superficie' de votre entité Parcelle
                row.createCell(2).setCellValue(p.getSuperficie() != null ? p.getSuperficie().doubleValue() : 0.0);
                row.createCell(3).setCellValue(p.getPrixUnitaireM2() != null ? p.getPrixUnitaireM2().doubleValue() : 0.0);
                row.createCell(4).setCellValue(p.getPrixTotal() != null ? p.getPrixTotal().doubleValue() : 0.0);

                // Utilisation de l'énumération 'status' de votre entité Parcelle
                row.createCell(5).setCellValue(p.getStatus() != null ? p.getStatus().name() : "");
            }

            autoSizeColumns(sheet, columns.length);
            workbook.write(out);
            return out.toByteArray();

        } catch (IOException e) {
            log.error("Erreur lors de la génération du rapport Excel du patrimoine", e);
            throw new BusinessException("Échec de la génération du fichier Excel du patrimoine");
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook, IndexedColors color) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(color.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font font = workbook.createFont();
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private void autoSizeColumns(Sheet sheet, int count) {
        for (int i = 0; i < count; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}