package cd.elshaddai.sysgs.souscription.enums;

public enum DossierStatus {
    EN_ATTENTE_VALIDATION, // Dossier créé mais acompte non validé
    EN_COURS_DE_PAIEMENT,  // Acompte payé, versements réguliers
    SOLDE,                 // Parcelle totalement payée
    SUSPENDU,              // En arrêt temporaire (retard de paiement sévère)
    ANNULE                 // Dossier résilié (remboursement ou perte)
}
