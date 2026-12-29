package cd.elshaddai.sysgs.patrimoine.enums;

//public enum ParcelleStatus {
//    DISPONIBLE,     // Libre pour la vente
//    RESERVE,        // Un souscripteur a mis une option (acompte en cours)
//    VENDU,          // Totalement payée
//    EN_LITIGE,      // Problème foncier ou conflit
//    INACTIF         // Retirée de la vente (ex: utilité publique, route)
//}

public enum ParcelleStatus {
    DISPONIBLE,      // Libre pour réservation/souscription
    RESERVEE,        // Option posée avec acompte temporaire
    SOUS_COMPROMIS,  // Dossier validé, contrat en cours d'échéancier
    VENDUE,          // Intégralement soldée
    LITIGIEUSE,      // Conflit foncier ou arrêt administratif
    INACTIF          // Désactivée du catalogue (voie publique, réserve institutionnelle)
}
