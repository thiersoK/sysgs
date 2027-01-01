package cd.elshaddai.sysgs.reporting.services.impl;

import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
import cd.elshaddai.sysgs.reporting.services.ReportingPdfService;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportingPdfServiceImpl implements ReportingPdfService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DecimalFormat CURRENCY_FORMATTER = new DecimalFormat("#,##0.00");

    private final DossierSouscriptionRepository dossierRepository;
    private final PaiementRepository paiementRepository;

    @Override
    public byte[] genererRapportVentesPdf() {
        log.info("Génération du rapport PDF des ventes avec logo en haut à gauche et données dynamiques");

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            // 1. Récupération des données dynamiques
            long totalDossiers = dossierRepository.count();
            BigDecimal montantTotalContrats = dossierRepository.findAll().stream()
                    .map(d -> d.getPrixTotal() != null ? d.getPrixTotal() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            List<cd.elshaddai.sysgs.finance.entities.Paiement> paiementsValidesList = paiementRepository.findAll().stream()
                    .filter(p -> p.getStatus() != null && "VALIDE".equalsIgnoreCase(p.getStatus().toString()))
                    .toList();

            long nombrePaiementsValides = paiementsValidesList.size();
            BigDecimal totalEncaissements = paiementsValidesList.stream()
                    .map(p -> p.getMontant() != null ? p.getMontant() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal totalImpayesEstime = montantTotalContrats.subtract(totalEncaissements);
            if (totalImpayesEstime.compareTo(BigDecimal.ZERO) < 0) {
                totalImpayesEstime = BigDecimal.ZERO;
            }

            long nombreDossiersEnSouffrance = dossierRepository.findAll().stream()
                    .filter(d -> d.getStatus() == null || !"SOLDE".equalsIgnoreCase(d.getStatus().toString()))
                    .count();

            // Polices normalisées OpenPDF
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(15, 76, 129));
            Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.BLACK);
            Font headerTableFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);

            // --- 2. Logo tout en haut, décalé à gauche ---
            try {
                URL logoUrl = getClass().getResource("/static/images/logo.jpg");
                if (logoUrl != null) {
                    Image logo = Image.getInstance(logoUrl);
                    logo.scaleToFit(60, 60); // Taille du logo
                    logo.setAlignment(Element.ALIGN_LEFT); // Décalé à gauche
                    logo.setSpacingAfter(10);
                    document.add(logo);
                } else {
                    log.warn("Fichier logo.jpg introuvable dans les ressources /static/images/.");
                }
            } catch (Exception e) {
                log.error("Erreur lors du chargement du logo PDF", e);
            }

            // --- 3. En-tête institutionnel ---
            Paragraph header = new Paragraph("FONDATION EL-SHADDAÏ / MBA\nSystème de Gestion des Souscripteurs (SYS-GS)\nDirection Financière et Comptable", boldFont);
            header.setAlignment(Element.ALIGN_CENTER);
            header.setSpacingAfter(10);
            document.add(header);

            // --- 4. Titre du Rapport ---
            Paragraph title = new Paragraph("RAPPORT DE SYNTHÈSE DES VENTES ET ENCAISSEMENTS", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(15);
            document.add(title);

            // --- 5. Métadonnées du rapport ---
            Paragraph metadata = new Paragraph(
                    "Date d'édition : " + LocalDate.now().format(DATE_FORMATTER) + "\n" +
                            "Périmètre : Portefeuille global des souscriptions foncières\n" +
                            "Statut du document : Officiel - Confidentiel", regularFont);
            metadata.setSpacingAfter(15);
            document.add(metadata);

            // --- 6. Introduction descriptive ---
            Paragraph intro = new Paragraph(
                    "Ce document présente la situation consolidée des engagements contractuels, " +
                            "des flux d'encaissements validés ainsi que la balance des créances au sein de la plateforme.", regularFont);
            intro.setSpacingAfter(15);
            document.add(intro);

            // --- 7. Tableau récapitulatif des indicateurs clés ---
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3f, 2f, 2f});
            table.setSpacingAfter(20);

            // En-têtes du tableau
            addCellHeader(table, "Indicateur Financier / Foncier", headerTableFont);
            addCellHeader(table, "Volume / Nombre", headerTableFont);
            addCellHeader(table, "Montant / Valeur ($)", headerTableFont);

            // Ligne 1 : Contrats de souscription
            addCellBody(table, "Contrats de souscription enregistrés", regularFont);
            addCellBody(table, totalDossiers + " dossier(s)", regularFont);
            addCellBody(table, CURRENCY_FORMATTER.format(montantTotalContrats) + " $", regularFont);

            // Ligne 2 : Encaissements validés
            addCellBody(table, "Total des encaissements validés", regularFont);
            addCellBody(table, nombrePaiementsValides + " transaction(s)", regularFont);
            addCellBody(table, CURRENCY_FORMATTER.format(totalEncaissements) + " $", regularFont);

            // Ligne 3 : Créances en souffrance / Arriérés
            addCellBody(table, "Créances en souffrance / Solde restant dû", regularFont);
            addCellBody(table, nombreDossiersEnSouffrance + " dossier(s)", regularFont);
            addCellBody(table, CURRENCY_FORMATTER.format(totalImpayesEstime) + " $", regularFont);

            document.add(table);

            // --- 8. Notes et Observations ---
            Paragraph notes = new Paragraph(
                    "Observations & Recommandations :\n" +
                            "1. Les dossiers en situation d'impayés supérieur à 60 jours font l'objet d'une procédure de mise en demeure automatisée.\n" +
                            "2. Toute réclamation concernant les imputations de paiements doit être transmise au service de la comptabilité.", regularFont);
            notes.setSpacingAfter(30);
            document.add(notes);

            // --- 9. Signatures ---
            PdfPTable signTable = new PdfPTable(2);
            signTable.setWidthPercentage(100);

            PdfPCell cellLeft = new PdfPCell(new Paragraph("Le Chef du Service Recouvrement\n\n\n___________________________", boldFont));
            cellLeft.setBorder(Rectangle.NO_BORDER);
            signTable.addCell(cellLeft);

            PdfPCell cellRight = new PdfPCell(new Paragraph("Le Directeur Financier\n\n\n___________________________", boldFont));
            cellRight.setBorder(Rectangle.NO_BORDER);
            cellRight.setHorizontalAlignment(Element.ALIGN_RIGHT);
            signTable.addCell(cellRight);

            document.add(signTable);

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Erreur lors de la génération du rapport PDF des ventes", e);
            throw new BusinessException("Échec de la génération du PDF des ventes : " + e.getMessage());
        }
    }

    private void addCellHeader(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(15, 76, 129));
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private void addCellBody(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(6);
        table.addCell(cell);
    }
}