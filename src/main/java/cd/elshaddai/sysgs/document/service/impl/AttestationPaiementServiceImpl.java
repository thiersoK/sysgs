package cd.elshaddai.sysgs.document.service.impl;

import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.common.util.QrCode;
import cd.elshaddai.sysgs.document.service.AttestationPaiementService;
import cd.elshaddai.sysgs.finance.repositories.PaiementRepository;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttestationPaiementServiceImpl implements AttestationPaiementService {

    @Value("${app.base-url:https://sysgs.fondation-elshaddai.cd}")
    private String baseUrl;

    private final DossierSouscriptionRepository dossierRepository;
    private final PaiementRepository paiementRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final ResourceLoader resourceLoader;

    @Override
    public byte[] genererAttestationPaiementCompletPdf(String numerDossier) {
        log.info("Génération de l'attestation de paiement complet pour le dossier Numero: {}", numerDossier);

        DossierSouscription dossier = dossierRepository.findByNumeroDossier(numerDossier)
                .orElseThrow(() -> new ResourceNotFoundException("DossierSouscription numero"));

        BigDecimal totalPaye = paiementRepository.sumMontantValideByDossierId(dossier.getId());
        if (totalPaye == null) {
            totalPaye = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        } else {
            totalPaye = totalPaye.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal prixTotal = dossier.getPrixTotal() != null
                ? dossier.getPrixTotal().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BigDecimal soldeRestantDu = prixTotal.subtract(totalPaye).setScale(2, RoundingMode.HALF_UP);

        // GARDE-FOU APPLICATIF STRICT EXIGÉ PAR LE CAHIER DES CHARGES :
        // Impossible de générer/imprimer l'attestation si le solde restant dû est supérieur à 0.
        if (soldeRestantDu.compareTo(BigDecimal.ZERO) > 0) {
            log.warn("Tentative bloquée de génération d'attestation pour un dossier non soldé. Solde restant dû: {} USD", soldeRestantDu);
            throw new BusinessException("Impossible de générer l'attestation de paiement complet : le solde restant dû est supérieur à 0 (" + soldeRestantDu + " USD).");
        }

        // Récupération sécurisée du nom/désignation du souscripteur lié au dossier
        String nomSouscripteur = (dossier.getSouscripteur() != null)
                ? dossier.getSouscripteur().getDesignation()
                : "N/A";

        String dateEditionStr = LocalDate.now().format(DATE_FORMATTER);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, out);
            document.open();

            // Insertion du logo au coin supérieur gauche (si présent dans les ressources)
            try {
                Resource logoResource = resourceLoader.getResource("classpath:static/images/logo.jpg");
                if (logoResource.exists()) {
                    Image logo = Image.getInstance(logoResource.getURL());
                    logo.scaleToFit(70, 70); // Ajustement de la dimension du logo
                    logo.setAlignment(Image.ALIGN_LEFT);
                    logo.setSpacingAfter(15);
                    document.add(logo);
                } else {
                    log.warn("Le fichier logo n'a pas été trouvé à l'emplacement classpath:static/images/logo.png");
                }
            } catch (Exception ex) {
                log.error("Erreur lors du chargement du logo du document PDF", ex);
            }

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, new Color(15, 76, 129));
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY);

            Paragraph header = new Paragraph("FONDATION EL-SHADDAÏ / MBA\nDirection de l'Aménagement Foncier et Financier", boldFont);
            header.setAlignment(Element.ALIGN_CENTER);
            header.setSpacingAfter(20);
            document.add(header);

            Paragraph title = new Paragraph("ATTESTATION DE PAIEMENT COMPLET", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(30);
            document.add(title);

            Paragraph content = new Paragraph(
                    "Nous soussignés, FONDATION EL-SHADDAÏ / MBA, certifions par la présente que le souscripteur " +
                            nomSouscripteur + " rattaché au dossier N° " + dossier.getNumeroDossier() + " a entièrement acquitté " +
                            "le montant total de l'acquisition de la parcelle rattachée.\n\n" +
                            "• Montant total du contrat : " + prixTotal + " USD\n" +
                            "• Total versé et validé : " + totalPaye + " USD\n" +
                            "• Solde restant dû : 0.00 USD (INTÉGRALEMENT SOLDÉ)\n\n" +
                            "En foi de quoi, la présente attestation lui est délivrée pour valoir ce que de droit.\n\n", regularFont);
            content.setSpacingAfter(25);
            document.add(content);

            Paragraph date = new Paragraph("Fait à Kinshasa, le " + dateEditionStr + "\n\n", regularFont);
            date.setAlignment(Element.ALIGN_RIGHT);
            document.add(date);

            // Génération de l'empreinte SHA-256 et du QR Code de vérification
            String sha256Hash = generateAttestationHash(
                    dossier.getNumeroDossier(),
                    prixTotal,
                    totalPaye,
                    dateEditionStr
            );

            String verifyUrl = baseUrl + "/api/v1/public/attestations/verify/" + dossier.getNumeroDossier();
            byte[] qrCodeBytes = generateQrCodeImage(verifyUrl, 4, 2);

            // Table Bas de page : QR Code à gauche + Signature à droite
            PdfPTable footerTable = new PdfPTable(2);
            footerTable.setWidthPercentage(100);
            footerTable.setWidths(new float[]{30f, 70f});

            if (qrCodeBytes != null) {
                Image qrImage = Image.getInstance(qrCodeBytes);
                qrImage.scaleToFit(100, 100);
                PdfPCell qrCell = new PdfPCell(qrImage);
                qrCell.setBorder(Rectangle.NO_BORDER);
                footerTable.addCell(qrCell);
            } else {
                footerTable.addCell(new PdfPCell(new Phrase("")));
            }

            PdfPCell signCell = new PdfPCell();
            signCell.setBorder(Rectangle.NO_BORDER);
            signCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph signPara = new Paragraph("La Direction Générale\n\n\n_____________________", boldFont);
            signPara.setAlignment(Element.ALIGN_RIGHT);
            signCell.addElement(signPara);
            footerTable.addCell(signCell);

            footerTable.setSpacingAfter(20);
            document.add(footerTable);

            // Empreinte de Sécurité SHA-256
            Paragraph hashParagraph = new Paragraph("Empreinte Cryptographique SHA-256 :\n" + sha256Hash, smallFont);
            hashParagraph.setAlignment(Element.ALIGN_CENTER);
            document.add(hashParagraph);

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Erreur lors de la génération de l'attestation de paiement complet PDF", e);
            throw new BusinessException("Échec de la génération du PDF de l'attestation de paiement complet : " + e.getMessage());
        }
    }

    private String generateAttestationHash(String dossierNum, BigDecimal prixTotal, BigDecimal totalPaye, String dateEdition) {
        try {
            String rawData = String.format("%s|%s|%s|%s", dossierNum, prixTotal.toPlainString(), totalPaye.toPlainString(), dateEdition);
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
            throw new BusinessException("Erreur d'initialisation de l'algorithme de hachage SHA-256 pour l'attestation");
        }
    }

    private byte[] generateQrCodeImage(String text, int scale, int border) {
        try {
            QrCode qr = QrCode.encodeText(text, QrCode.Ecc.MEDIUM);
            BufferedImage image = toBufferedImage(qr, scale, border);

            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", pngOutputStream);
            return pngOutputStream.toByteArray();

        } catch (Exception e) {
            log.error("Erreur lors de la génération du QR code avec Nayuki pour l'attestation", e);
            return null;
        }
    }

    private BufferedImage toBufferedImage(QrCode qr, int scale, int border) {
        int size = qr.size;
        int imageSize = (size + border * 2) * scale;

        BufferedImage image = new BufferedImage(imageSize, imageSize, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = image.createGraphics();

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, imageSize, imageSize);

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
}