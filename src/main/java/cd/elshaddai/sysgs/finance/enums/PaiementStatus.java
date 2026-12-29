package cd.elshaddai.sysgs.finance.enums;

public enum PaiementStatus {
    VALIDE,     // Le paiement a été encaissé avec succès
    ANNULE,     // Paiement révoqué (erreur de saisie ou chèque sans provision)
    EN_ATTENTE  // Cas des virements en cours de confirmation
}
