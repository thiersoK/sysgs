package cd.elshaddai.sysgs.souscription.service.impl;

import cd.elshaddai.sysgs.exceptions.BusinessException;
import cd.elshaddai.sysgs.exceptions.ResourceNotFoundException;
import cd.elshaddai.sysgs.souscription.dtos.requests.ContentieuxCreateRequest;
import cd.elshaddai.sysgs.souscription.dtos.responses.ContentieuxResponse;
import cd.elshaddai.sysgs.souscription.entities.Contentieux;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.souscription.enums.DossierStatus;
import cd.elshaddai.sysgs.souscription.enums.StatutContentieux;
import cd.elshaddai.sysgs.souscription.mappers.ContentieuxMapper;
import cd.elshaddai.sysgs.souscription.repositories.ContentieuxRepository;
import cd.elshaddai.sysgs.souscription.repositories.DossierSouscriptionRepository;
import cd.elshaddai.sysgs.souscription.service.ContentieuxService;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContentieuxServiceImpl implements ContentieuxService {

    private final ContentieuxRepository contentieuxRepository;
    private final DossierSouscriptionRepository dossierRepository;
    private final ContentieuxMapper contentieuxMapper;

    @Override
    @Transactional
    public ContentieuxResponse creerContentieux(ContentieuxCreateRequest request) {
        log.info("Émission d'un contentieux / mise en demeure pour le dossier ID : {}", request.dossierId());

        // 1. Vérification de l'existence du dossier de souscription
        DossierSouscription dossier = dossierRepository.findById(request.dossierId())
                .orElseThrow(() -> new ResourceNotFoundException("Dossier introuvable : " + request.dossierId()));

        // 2. Vérification métier : pas de contentieux sur un dossier soldé ou déjà annulé
        if (dossier.getStatus() == DossierStatus.SOLDE || dossier.getStatus() == DossierStatus.ANNULE) {
            throw new BusinessException("Impossible d'émettre un contentieux sur un dossier " + dossier.getStatus() + ".");
        }

        // 3. Optionnel : Basculer automatiquement le dossier en statut SUSPENDU si la mise en demeure est critique
        if (dossier.getStatus() == DossierStatus.EN_COURS_DE_PAIEMENT) {
            dossier.setStatus(DossierStatus.SUSPENDU);
            String noteActuelle = dossier.getNotesContractuelles() != null ? dossier.getNotesContractuelles() : "";
            dossier.setNotesContractuelles((noteActuelle + " | Contentieux émis le " + request.dateEmission() + " (" + request.typeContentieux() + ")").trim());
            dossierRepository.save(dossier);
            log.info("Le dossier {} est passé au statut SUSPENDU suite à l'émission d'un contentieux.", dossier.getNumeroDossier());
        }

        // 4. Mappage et enregistrement de l'entité Contentieux
        Contentieux contentieux = contentieuxMapper.toEntity(request);

        // S'assurer que le statut initial est défini (par exemple EN_COURS ou EMIS) si non géré par le mapper
        if (contentieux.getStatut() == null) {
            contentieux.setStatut(StatutContentieux.EN_COURS);
        }

        Contentieux saved = contentieuxRepository.save(contentieux);
        return contentieuxMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContentieuxResponse> listerParDossier(UUID dossierId) {
        log.info("Récupération de la liste des contentieux pour le dossier ID : {}", dossierId);
        return contentieuxRepository.findByDossierId(dossierId).stream()
                .map(contentieuxMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] genererNoticePdf(UUID contentieuxId) {
        log.info("Génération du document PDF pour le contentieux ID : {}", contentieuxId);

        Contentieux contentieux = contentieuxRepository.findById(contentieuxId)
                .orElseThrow(() -> new ResourceNotFoundException("Contentieux introuvable : " + contentieuxId));

        DossierSouscription dossier = dossierRepository.findById(contentieux.getDossierId())
                .orElseThrow(() -> new ResourceNotFoundException("Dossier de souscription associé introuvable."));

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, baos);
            document.open();

            // Polices
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font alertFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Font.BOLD);

            // En-tête
            document.add(new Paragraph("FONDATION EL-SHADDAÏ / MBA", subTitleFont));
            document.add(new Paragraph("Système de Gestion des Souscripteurs (SYS-GS)", bodyFont));
            document.add(new Paragraph("\n"));

            // Titre du document selon le type
            String titreDocument = switch (contentieux.getTypeContentieux()) {
                case RAPPEL_RETARD -> "AVIS DE RAPPEL - RETARD DE PAIEMENT";
                case MISE_EN_DEMEURE -> "MISE EN DEMEURE OFFICIELLE";
                case CONTENTIEUX_RESILIATION -> "AVIS DE CONTENTIEUX ET RISQUE DE RÉSILIATION";
            };

            Paragraph titre = new Paragraph(titreDocument, titleFont);
            titre.setSpacingAfter(15);
            document.add(titre);

            // Extraction sécurisée des informations de la parcelle
            String numeroInterneParcelle = (dossier.getParcelle() != null && dossier.getParcelle().getNumeroInterne() != null)
                    ? dossier.getParcelle().getNumeroInterne()
                    : "N/A";

            // Détails du dossier et de la relance
            document.add(new Paragraph("Date d'émission : " + contentieux.getDateEmission(), bodyFont));
            document.add(new Paragraph("N° de Dossier : " + dossier.getNumeroDossier(), bodyFont));
            document.add(new Paragraph("Souscripteur : " + (dossier.getSouscripteur() != null ? dossier.getSouscripteur() : "N/A"), bodyFont));
            document.add(new Paragraph("Parcelle concernée : " + numeroInterneParcelle, bodyFont));
            document.add(new Paragraph("Solde restant dû : " + dossier.getPrixTotal() + " USD (Estimatif)", bodyFont));
            document.add(new Paragraph("\n"));

            // Corps du message
            document.add(new Paragraph("Madame, Monsieur,", bodyFont));
            document.add(new Paragraph("Nous constatons à ce jour des arriérés et un non-respect de l'échéancier convenu pour votre acquisition foncière au sein de notre institution.", bodyFont));
            document.add(new Paragraph("Détails de la relance : " + (contentieux.getDetailsRelance() != null ? contentieux.getDetailsRelance() : "Aucune observation particulière."), bodyFont));
            document.add(new Paragraph("\n"));

            if (contentieux.getEcheancePaiement() != null) {
                Paragraph echeance = new Paragraph("Par conséquent, nous vous sommons de bien vouloir régulariser votre situation financière au plus tard le : " + contentieux.getEcheancePaiement(), alertFont);
                echeance.setSpacingAfter(15);
                document.add(echeance);
            }

            document.add(new Paragraph("Passé ce délai, la Fondation se réserve le droit d'appliquer les mesures conservatoires et juridiques prévues dans votre contrat d'attribution (y compris la suspension définitive ou la résiliation).", bodyFont));
            document.add(new Paragraph("\n\nCordialement,", bodyFont));
            document.add(new Paragraph("Le Service du Recouvrement et Contentieux", subTitleFont));

            document.close();
            return baos.toByteArray();

        } catch (DocumentException | IOException e) {
            log.error("Erreur lors de la génération du document PDF de contentieux : {}", e.getMessage(), e);
            throw new BusinessException("Impossible de générer le document PDF de la mise en demeure : " + e.getMessage());
        }
    }

    @Transactional
    public void resoudreContentieux(UUID contentieuxId) {
        Contentieux contentieux = contentieuxRepository.findById(contentieuxId)
                .orElseThrow(() -> new ResourceNotFoundException("Contentieux introuvable"));

        // 1. Marquer le contentieux comme résolu
        contentieux.setStatut(StatutContentieux.RESOLU);
        contentieuxRepository.save(contentieux);

        // 2. Récupérer le dossier associé
        DossierSouscription dossier = dossierRepository.findById(contentieux.getDossierId())
                .orElseThrow(() -> new ResourceNotFoundException("Dossier introuvable"));

        // 3. Rétablir le statut du dossier si et seulement s'il était suspendu
        if (dossier.getStatus() == DossierStatus.SUSPENDU) {
            dossier.setStatus(DossierStatus.EN_COURS_DE_PAIEMENT);

            // Ajouter une note de traçabilité juridique
            String noteActuelle = dossier.getNotesContractuelles() != null ? dossier.getNotesContractuelles() : "";
            dossier.setNotesContractuelles((noteActuelle + " | Suspension levée suite à la résolution du contentieux le " + LocalDate.now()).trim());

            dossierRepository.save(dossier);
            log.info("Le dossier {} est rétabli au statut EN_COURS_DE_PAIEMENT.", dossier.getNumeroDossier());
        }
    }
}