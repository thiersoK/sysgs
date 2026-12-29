package cd.elshaddai.sysgs.finance.service;

import cd.elshaddai.sysgs.finance.entities.Paiement;
import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface PaymentScheduleService {

    /**
     * Génère automatiquement un échéancier mensuel régulier pour un dossier de souscription.
     * Respecte la règle d'arrondi et garantit que la somme totale est exacte.
     */
    List<PaymentInstallment> genererEcheancierMensuel(DossierSouscription dossier, int nombreMois, LocalDate datePremiereEcheance);

    /**
     * Permet la création d'un échéancier personnalisé sous réserve que la somme exacte
     * des tranches corresponde au solde restant dû.
     */
    List<PaymentInstallment> genererEcheancierPersonnalise(DossierSouscription dossier, List<PaymentInstallment> tranchesPersonnalisees);

    /**
     * Récupère l'échéancier d'un dossier.
     */
    //List<PaymentInstallment> getEcheancierByDossierId(UUID dossierId);

    //List<PaymentInstallment> getEcheancierByDossierId(String numeroDossier);

    List<PaymentInstallment> getEcheancierByNumeroDossier(String numeroDossier);

    public void appliquerPaiementSurEcheancier(DossierSouscription dossierCible, Paiement paiement);
}