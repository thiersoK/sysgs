package cd.elshaddai.sysgs.document.service.impl;

import cd.elshaddai.sysgs.document.service.AccountStatementPdfService;
import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
import cd.elshaddai.sysgs.finance.repositories.PaymentInstallmentRepository;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountStatementPdfServiceImpl implements AccountStatementPdfService {

    private final DossierSouscriptionRepository dossierRepository;
    private final PaymentInstallmentRepository installmentRepository;
    private final PaiementRepository paiementRepository;
    private final ResourceLoader resourceLoader;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    @Transactional(readOnly = true)
    public byte[] genererReleveComptePdf(String numeroDossier) {
        log.info("Génération du relevé individuel de compte pour le dossier N° : {}", numeroDossier);

        DossierSouscription dossier = dossierRepository.findByNumeroDossier(numeroDossier)
                .orElseThrow(() -> new ResourceNotFoundException("Dossier de souscription introuvable : " + numeroDossier));

        List<PaymentInstallment> echeances = installmentRepository.findByNumeroDossierOrderByDateEcheanceAsc(numeroDossier);

        BigDecimal totalPaye = paiementRepository.sumMontantValideByDossierId(dossier.getId());
        if (totalPaye == null) totalPaye = BigDecimal.ZERO;

        BigDecimal prixTotal = dossier.getPrixTotal() != null ? dossier.getPrixTotal() : BigDecimal.ZERO;
        BigDecimal soldeRestantDu = prixTotal.subtract(totalPaye).setScale(2, RoundingMode.HALF_UP);

        String nomSouscripteur = (dossier.getSouscripteur() != null && dossier.getSouscripteur().getDesignation() != null)
                ? dossier.getSouscripteur().getDesignation()
                : "N/A";

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            try {
                Resource logoResource = resourceLoader.getResource("classpath:static/images/logo.jpg");
                if (logoResource.exists()) {
                    try (InputStream is = logoResource.getInputStream()) {
                        byte[] logoBytes = is.readAllBytes();
                        Image logo = Image.getInstance(logoBytes);
                        logo.scaleToFit(70, 70);
                        logo.setAlignment(Image.ALIGN_LEFT);
                        logo.setSpacingAfter(15);
                        document.add(logo);
                    }
                } else {
                    log.warn("Logo introuvable : classpath:static/images/logo.jpg");
                }
            } catch (Exception ex) {
                log.warn("Impossible de charger le logo PDF, poursuite sans logo", ex);
            }

            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY);
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(15, 76, 129));
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.BLACK);
            Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);

            Paragraph orgName = new Paragraph("FONDATION EL-SHADDAÏ / MBA", headerFont);
            orgName.setAlignment(Element.ALIGN_CENTER);
            document.add(orgName);

            Paragraph title = new Paragraph("RELEVÉ INDIVIDUEL DE COMPTE", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            Paragraph info = new Paragraph(
                    "Souscripteur : " + nomSouscripteur + "\n" +
                            "Dossier N° : " + dossier.getNumeroDossier() + "\n" +
                            "Date d'édition : " + LocalDate.now().format(DATE_FORMATTER) + "\n" +
                            "Prix Total Acquis : " + prixTotal + " USD\n" +
                            "Total Versé : " + totalPaye + " USD\n" +
                            "Solde Restant Dû : " + soldeRestantDu + " USD\n",
                    regularFont
            );
            info.setSpacingAfter(15);
            document.add(info);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{15f, 25f, 20f, 20f, 20f});

            addHeaderCell(table, "N°", boldFont);
            addHeaderCell(table, "Date Échéance", boldFont);
            addHeaderCell(table, "Montant Prévu", boldFont);
            addHeaderCell(table, "Montant Payé", boldFont);
            addHeaderCell(table, "Statut", boldFont);

            for (PaymentInstallment e : echeances) {
                String dateStr = e.getDateEcheance() != null ? e.getDateEcheance().format(DATE_FORMATTER) : "-";
                String prevuStr = (e.getMontantPrevu() != null ? e.getMontantPrevu() : BigDecimal.ZERO) + " USD";
                String payeStr = (e.getMontantPaye() != null ? e.getMontantPaye() : BigDecimal.ZERO) + " USD";
                String statutStr = e.getStatus() != null ? e.getStatus().name() : "-";

                table.addCell(new Phrase(String.valueOf(e.getNumeroEcheance()), regularFont));
                table.addCell(new Phrase(dateStr, regularFont));
                table.addCell(new Phrase(prevuStr, regularFont));
                table.addCell(new Phrase(payeStr, regularFont));
                table.addCell(new Phrase(statutStr, regularFont));
            }

            table.setSpacingAfter(30);
            document.add(table);

            Paragraph sign = new Paragraph("Service Comptabilité & Recouvrement\n\n___________________________", boldFont);
            document.add(sign);

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Erreur lors de la génération du relevé de compte PDF pour {}", numeroDossier, e);
            throw new BusinessException("Échec de la génération du relevé de compte");
        }
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(230, 230, 230));
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }
}