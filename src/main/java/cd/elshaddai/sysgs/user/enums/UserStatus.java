package cd.elshaddai.sysgs.user.enums;

// Enumeration representant les differents etats possibles d'un compte utilisateur dans le systeme
public enum UserStatus { // Definition de l'enum UserStatus
    ACTIF,               // Le compte est actif et peut se connecter au systeme
    INACTIF,             // Le compte est desactive temporairement par un administrateur
    BLOQUE,              // Le compte est bloque suite a des tentatives de connexion echouees ou decision de securite
    SUSPENDU             // Le compte est suspendu dans le cadre d'une procedure disciplinaire ou d'audit
}
