package cd.elshaddai.sysgs.document.service.impl;

import cd.elshaddai.sysgs.document.service.SubscriptionFormPdfService;
import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionFormPdfServiceImpl implements SubscriptionFormPdfService {

    private final DossierSouscriptionRepository dossierRepository;
    private final ResourceLoader resourceLoader;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    @Transactional(readOnly = true)
    public byte[] genererFicheSouscriptionPdf(String numeroDossier) {
        log.info("Génération de la fiche de souscription PDF pour le dossier N° : {}", numeroDossier);

        DossierSouscription dossier = dossierRepository.findByNumeroDossier(numeroDossier)
                .orElseThrow(() -> new ResourceNotFoundException("Dossier de souscription introuvable : " + numeroDossier));

        String nomSouscripteur = (dossier.getSouscripteur() != null && dossier.getSouscripteur().getDesignation() != null)
                ? dossier.getSouscripteur().getDesignation()
                : "N/A";

        BigDecimal prixTotal = dossier.getPrixTotal() != null ? dossier.getPrixTotal() : BigDecimal.ZERO;
        String dateSouscription = dossier.getDateOuverture() != null
                ? dossier.getDateOuverture().format(DATE_FORMATTER)
                : LocalDate.now().format(DATE_FORMATTER);
        String statut = dossier.getStatus() != null ? dossier.getStatus().name() : "N/A";

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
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

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, new Color(15, 76, 129));
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

            Paragraph header = new Paragraph("FONDATION EL-SHADDAÏ / MBA\nDirection de l'Aménagement Foncier", boldFont);
            header.setAlignment(Element.ALIGN_CENTER);
            header.setSpacingAfter(20);
            document.add(header);

            Paragraph title = new Paragraph("FICHE OFFICIELLE DE SOUSCRIPTION", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(30);
            document.add(title);

            Paragraph content = new Paragraph(
                    "Souscripteur : " + nomSouscripteur + "\n" +
                            "Numéro de Dossier : " + dossier.getNumeroDossier() + "\n" +
                            "Date de souscription : " + dateSouscription + "\n" +
                            "Montant Total Global : " + prixTotal + " USD\n" +
                            "Statut du Dossier : " + statut + "\n\n" +
                            "Par cette fiche, le souscripteur confirme son engagement d'acquisition de la parcelle " +
                            "sélectionnée et l'adhésion aux termes et conditions fixés par la Fondation EL-SHADDAÏ / MBA.\n\n" +
                            "Signature du souscripteur précédée de la mention << Lu et approuvé >>.\n\n",
                    regularFont
            );
            content.setSpacingAfter(40);
            document.add(content);

            Paragraph sign = new Paragraph(
                    "Signature du Souscripteur                                  Le Validateur / Fondation\n\n" +
                            "_________________________                   _________________________",
                    boldFont
            );
            sign.setAlignment(Element.ALIGN_CENTER);
            document.add(sign);

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Erreur lors de la génération de la fiche de souscription PDF pour {}", numeroDossier, e);
            throw new BusinessException("Échec de la génération de la fiche de souscription");
        }
    }
}