/**
 * Pour les retards critiques (ex: seuil de 90 jours ou plus),
 * le système doit être capable d'éditer une Mise en Demeure officielle au format PDF
 */

package cd.elshaddai.sysgs.recouvrement.services;

import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class MiseEnDemeurePdfService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] genererMiseEnDemeurePdf(PaymentInstallment installment, BigDecimal montantImpaye) {
        log.info("Génération de la mise en demeure PDF pour l'échéance {} (Dossier ID: {})",
                installment.getNumeroEcheance(), installment.getDossierId());

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15, new Color(180, 0, 0));
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
            Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);

            Paragraph header = new Paragraph("FONDATION EL-SHADDAÏ / MBA\nDirection du Recouvrement et du Contentieux", boldFont);
            header.setAlignment(Element.ALIGN_CENTER);
            header.setSpacingAfter(20);
            document.add(header);

            Paragraph title = new Paragraph("MISE EN DEMEURE DE PAYEMENT", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(30);
            document.add(title);

            Paragraph content = new Paragraph(
                    "Kinshasa, le " + LocalDate.now().format(DATE_FORMATTER) + "\n\n" +
                            "Affaire : Retard persistant de paiement sur échéance.\n\n" +
                            "Madame, Monsieur,\n\n" +
                            "Sauf notre meilleur avis, nous constatons à ce jour que votre compte présente un arriéré impayé " +
                            "s'élevant à la somme de " + montantImpaye + " USD au titre de l'échéance N° " +
                            installment.getNumeroEcheance() + " échue le " + installment.getDateEcheance().format(DATE_FORMATTER) + ".\n\n" +
                            "Malgré nos précédentes relances, nous ne constatons aucun règlement de votre part. " +
                            "Par conséquent, nous vous mettons par la présente en demeure de régulariser votre situation financière " +
                            "dans un délai impératif de huit (8) jours francs à compter de la date de ce courrier.\n\n" +
                            "Passé ce délai sans régularisation, la Fondation se réserve le droit d'entamer les procédures de suspension " +
                            "ou d'annulation de votre contrat d'acquisition conformément aux clauses générales de souscription.\n\n" +
                            "Veuillez agréer, Madame, Monsieur, l'expression de nos salutations distinguées.\n\n",
                    regularFont);
            content.setSpacingAfter(40);
            document.add(content);

            Paragraph sign = new Paragraph("Le Responsable du Recouvrement\n\n___________________________", boldFont);
            sign.setAlignment(Element.ALIGN_RIGHT);
            document.add(sign);

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Erreur lors de la génération de la mise en demeure PDF", e);
            throw new BusinessException("Échec de la génération du PDF de mise en demeure");
        }
    }
}
