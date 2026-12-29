package cd.elshaddai.sysgs.finance.service.impl;

import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.common.util.FrenchAmountToWordsConverter;
import cd.elshaddai.sysgs.common.util.QrCode;
import cd.elshaddai.sysgs.finance.entities.Paiement;
import cd.elshaddai.sysgs.finance.service.ReceiptGeneratorService;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReceiptGeneratorServiceImpl implements ReceiptGeneratorService {

    @Value("${app.base-url:https://sysgs.fondation-elshaddai.cd}")
    private String baseUrl;

    @Value("${app.currency.symbol:USD}")
    private String currencySymbol;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public byte[] generateReceiptPdf(Paiement paiement, BigDecimal totalDejaPaye, BigDecimal soldeRestantDu) {
        log.info("Génération du PDF du reçu de paiement ref: {}", paiement.getReferenceRecu());

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            // com.lowagie.text.Document est maintenant correctement ciblé
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            // Style / Fonts
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.DARK_GRAY);
            Font subHeaderFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(15, 76, 129));
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY);

            // En-tête Organisation
            Paragraph orgName = new Paragraph("FONDATION EL-SHADDAÏ / MBA", headerFont);
            orgName.setAlignment(Element.ALIGN_CENTER);
            document.add(orgName);

            Paragraph orgDetails = new Paragraph("Gestion du Patrimoine Foncier - République Démocratique du Congo\nEmail: contact@fondation-elshaddai.cd | Tél: +243 000 000 000", subHeaderFont);
            orgDetails.setAlignment(Element.ALIGN_CENTER);
            orgDetails.setSpacingAfter(15);
            document.add(orgDetails);

            // Titre Reçu
            Paragraph title = new Paragraph("REÇU DE PAIEMENT N° " + paiement.getReferenceRecu(), titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Table Informations Principales
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{50f, 50f});

            String dateStr = paiement.getDatePaiement() != null ? paiement.getDatePaiement().format(DATE_FORMATTER) : "N/A";
            String dossierNum = (paiement.getDossier() != null) ? paiement.getDossier().getNumeroDossier() : "N/A";
            String agentNom = (paiement.getAgentCaissier() != null)
                    ? paiement.getAgentCaissier().getPrenom() + " " + paiement.getAgentCaissier().getNom()
                    : "N/A";
            String compteNom = (paiement.getCompteDestinataire() != null) ? paiement.getCompteDestinataire().getNom() : "N/A";

            addTableCell(infoTable, "Date du paiement : ", dateStr, boldFont, regularFont);
            addTableCell(infoTable, "Dossier N° : ", dossierNum, boldFont, regularFont);
            addTableCell(infoTable, "Mode de règlement : ", paiement.getModePaiement().name(), boldFont, regularFont);
            addTableCell(infoTable, "Réf. Transaction : ", paiement.getReferenceTransaction() != null ? paiement.getReferenceTransaction() : "-", boldFont, regularFont);
            addTableCell(infoTable, "Caissier / Agent : ", agentNom, boldFont, regularFont);
            addTableCell(infoTable, "Compte Destinataire : ", compteNom, boldFont, regularFont);

            infoTable.setSpacingAfter(15);
            document.add(infoTable);

            // Section Financière (Encadré)
            PdfPTable finTable = new PdfPTable(2);
            finTable.setWidthPercentage(100);
            finTable.setWidths(new float[]{60f, 40f});

            String amountInWords = FrenchAmountToWordsConverter.convert(paiement.getMontant(), currencySymbol);

            PdfPCell cellLabelMontant = new PdfPCell(new Phrase("Montant Encaisse :", boldFont));
            cellLabelMontant.setBackgroundColor(new Color(240, 243, 246));
            cellLabelMontant.setPadding(8);
            finTable.addCell(cellLabelMontant);

            PdfPCell cellValMontant = new PdfPCell(new Phrase(paiement.getMontant().toString() + " " + currencySymbol, titleFont));
            cellValMontant.setBackgroundColor(new Color(240, 243, 246));
            cellValMontant.setPadding(8);
            cellValMontant.setHorizontalAlignment(Element.ALIGN_RIGHT);
            finTable.addCell(cellValMontant);

            finTable.setSpacingAfter(10);
            document.add(finTable);

            Paragraph pLetters = new Paragraph("Montant en lettres : " + amountInWords, boldFont);
            pLetters.setSpacingAfter(15);
            document.add(pLetters);

            // Table Récapitulative du Solde
            PdfPTable recapTable = new PdfPTable(3);
            recapTable.setWidthPercentage(100);

            addHeaderCell(recapTable, "Prix Total Dossier", boldFont);
            addHeaderCell(recapTable, "Total Déjà Payé", boldFont);
            addHeaderCell(recapTable, "Solde Restant Dû", boldFont);

            String prixTotalStr = (paiement.getDossier() != null && paiement.getDossier().getPrixTotal() != null)
                    ? paiement.getDossier().getPrixTotal().toString() : "0";

            recapTable.addCell(new Phrase(prixTotalStr + " " + currencySymbol, regularFont));
            recapTable.addCell(new Phrase(totalDejaPaye.toString() + " " + currencySymbol, regularFont));
            recapTable.addCell(new Phrase(soldeRestantDu.toString() + " " + currencySymbol, boldFont));

            recapTable.setSpacingAfter(25);
            document.add(recapTable);

            // Empreinte SHA-256 et QR Code (Nayuki)
            String sha256Hash = generateReceiptHash(
                    paiement.getReferenceRecu(),
                    paiement.getMontant(),
                    dateStr,
                    dossierNum
            );

            String verifyUrl = baseUrl + "/api/v1/public/receipts/verify/" + paiement.getReferenceRecu();
            byte[] qrCodeBytes = generateQrCodeImage(verifyUrl, 4, 2);

            // Table Bas de page : QR Code + Signature & Hash
            PdfPTable footerTable = new PdfPTable(2);
            footerTable.setWidthPercentage(100);
            footerTable.setWidths(new float[]{30f, 70f});

            if (qrCodeBytes != null) {
                Image qrImage = Image.getInstance(qrCodeBytes);
                qrImage.scaleToFit(120, 120);
                PdfPCell qrCell = new PdfPCell(qrImage);
                qrCell.setBorder(Rectangle.NO_BORDER);
                footerTable.addCell(qrCell);
            } else {
                footerTable.addCell(new PdfPCell(new Phrase("")));
            }

            PdfPCell signCell = new PdfPCell();
            signCell.setBorder(Rectangle.NO_BORDER);
            signCell.addElement(new Paragraph("Signature & Cachet Autorisé", boldFont));
            signCell.addElement(new Paragraph("\n\n__________________________________", regularFont));
            signCell.addElement(new Paragraph("Fondation EL-SHADDAÏ / MBA", smallFont));
            footerTable.addCell(signCell);

            footerTable.setSpacingAfter(15);
            document.add(footerTable);

            // Empreinte de Sécurité
            Paragraph hashParagraph = new Paragraph("Empreinte Cryptographique SHA-256 :\n" + sha256Hash, smallFont);
            hashParagraph.setAlignment(Element.ALIGN_CENTER);
            document.add(hashParagraph);

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Erreur lors de la génération du PDF du reçu {}", paiement.getReferenceRecu(), e);
            throw new BusinessException("Échec de la génération du reçu PDF : " + e.getMessage());
        }
    }

    @Override
    public String generateReceiptHash(String referenceRecu, BigDecimal montant, String datePaiement, String dossierRef) {
        try {
            String rawData = String.format("%s|%s|%s|%s", referenceRecu, montant.toPlainString(), datePaiement, dossierRef);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawData.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException("Erreur d'initialisation de l'algorithme de hachage SHA-256");
        }
    }

    /**
     * Génère l'image PNG du QR Code sous forme d'un tableau d'octets avec la bibliothèque Nayuki.
     *
     * @param text   Le contenu du QR code
     * @param scale  La taille en pixels de chaque module (carré) du QR Code
     * @param border La largeur des marges en nombre de modules
     * @return Octets au format PNG
     */
    private byte[] generateQrCodeImage(String text, int scale, int border) {
        try {
            QrCode qr = QrCode.encodeText(text, QrCode.Ecc.MEDIUM);
            BufferedImage image = toBufferedImage(qr, scale, border);

            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", pngOutputStream);
            return pngOutputStream.toByteArray();

        } catch (Exception e) {
            log.error("Erreur lors de la génération du QR code avec Nayuki", e);
            return null;
        }
    }

    /**
     * Convertit une instance QrCode Nayuki en BufferedImage Java AWT.
     */
    private BufferedImage toBufferedImage(QrCode qr, int scale, int border) {
        int size = qr.size;
        int imageSize = (size + border * 2) * scale;

        BufferedImage image = new BufferedImage(imageSize, imageSize, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = image.createGraphics();

        // Fond blanc (marge incluses)
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, imageSize, imageSize);

        // Dessin des modules noirs
        g.setColor(Color.BLACK);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                if (qr.getModule(x, y)) {
                    g.fillRect((x + border) * scale, (y + border) * scale, scale, scale);
                }
            }
        }

        g.dispose();
        return image;
    }

    private void addTableCell(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(4);
        Phrase phrase = new Phrase();
        phrase.add(new Chunk(label, labelFont));
        phrase.add(new Chunk(value, valueFont));
        cell.addElement(phrase);
        table.addCell(cell);
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(230, 230, 230));
        cell.setPadding(6);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }
}