//package cd.elshaddai.sysgs.user.entities; // Declaration du package pour la classe entite Utilisateur
//
//import cd.elshaddai.sysgs.user.enums.UserStatus;
//import jakarta.persistence.*; // Importation des annotations standards JPA pour la persistance
//import lombok.*;               // Importation de Lombok pour la generation des accesseurs
//
//import java.time.Instant;
//import java.util.HashSet;     // Importation de la classe de structure de donnees HashSet
//import java.util.Set;         // Importation de l'interface Set
//import java.util.UUID;        // Importation du type UUID pour identifiant unique
//
//@Entity                        // Annotation specifiant que la classe represente une table JPA
//@Table(name = "sys_user")         // Declaration du nom de la table en base de donnees
//@Getter                        // Generation automatique des getters Lombok
//@Setter                        // Generation automatique des setters Lombok
//@NoArgsConstructor             // Generation d'un constructeur sans parametres par Lombok
//@AllArgsConstructor            // Generation d'un constructeur avec tous les arguments par Lombok
//@Builder                       // Implementation automatique du design pattern Builder
//public class User {            // Declaration de l'entite User
//
//    @Id                        // Indique que le champ id est la clé primaire
//    @GeneratedValue(strategy = GenerationType.UUID) // Generation automatique en UUID v4
//    @Column(name = "id", updatable = false, nullable = false) // Mapping de la colonne de clé primaire
//    private UUID id;           // Identifiant unique de l'utilisateur
//
//    @Column(name = "username", nullable = false, unique = true, length = 50) // Champion unique pour le nom d'utilisateur
//    private String username;   // Identifiant de connexion unique
//
//    @Column(name = "password", nullable = false, length = 255) // Le mot de passe doit toujours être hashé (BCrypt)
//    private String password;   // Hash du mot de passe chiffre
//
//    @Column(name = "nom", nullable = false, length = 100) // Nom de famille de l'utilisateur
//    private String nom;        // Nom de famille
//
//    @Column(name = "prenom", nullable = false, length = 100) // Prenom de l'utilisateur
//    private String prenom;     // Prénom de l'agent ou administrateur
//
//    @Column(name = "email", nullable = false, unique = true, length = 150) // Champ unique pour l'adresse courriel
//    private String email;      // Adresse e-mail professionnelle de l'utilisateur
//
//    @Column(name = "telephone", length = 20) // Champ pour le numéro de telephone
//    private String telephone;  // Numero de telephone de contact
//
//    @Enumerated(EnumType.STRING) // Sauvegarde du statut sous forme de chaine dans PostgreSQL
//    @Column(name = "statut", nullable = false, length = 20) // Definition de la colonne de statut
//    @Builder.Default           // Valeur par défaut pour Lombok
//    private UserStatus statut = UserStatus.ACTIF; // Statut actuel du compte utilisateur (ACTIF par defaut)
//
//    @Column(name = "derniere_connexion") // Horodatage de la derniere connexion reussie
//    private Instant derniereConnexion; // Date et heure de la derniere session enregistree
//
//    @Column(name = "date_creation", nullable = false, updatable = false) // Horodatage de la creation
//    private Instant dateCreation; // Date et heure de creation du compte
//
//    @Column(name = "date_modification") // Horodatage de la derniere modification
//    private Instant dateModification; // Date et heure de mise a jour du profil
//
//    @ManyToMany(fetch = FetchType.EAGER) // Association EAGER pour charger les rôles directement avec l'utilisateur
//    @JoinTable(                // Table de jointure entre les utilisateurs et leurs rôles
//            name = "user_roles",   // Nom de la table d'association d'utilisateurs et de rôles
//            joinColumns = @JoinColumn(name = "user_id"), // Cle etrangere vers la table users
//            inverseJoinColumns = @JoinColumn(name = "role_id") // Cle etrangere vers la table roles
//    )                          // Fin du mapping de table de jointure
//    @Builder.Default           // Valeur par défaut pour la collection Lombok
//    private Set<Role> roles = new HashSet<>(); // Ensemble des rôles attribues a l'utilisateur
//
//    /**
//     * Méthode de commodité permettant d'évaluer si le compte est actif.
//     * Cette méthode est appelée directement par UserPrincipal.create(user) via user.isEnabled().
//     *
//     * @return true si le statut est ACTIF, false sinon.
//     */
//    public boolean isEnabled() {
//        return UserStatus.ACTIF.equals(this.statut);
//    }
//
//    @PrePersist                // Methode declenchee automatiquement avant la premiere insertion SQL
//    protected void onCreate() { // Methode de callback JPA pour l'initialisation des dates
//        this.dateCreation = Instant.now(); // Attribue la date et heure actuelles lors de la creation
//    }                          // Fin de la methode onCreate
//
//    @PreUpdate                 // Methode declenchee automatiquement avant chaque mise a jour SQL
//    protected void onUpdate() { // Methode de callback JPA pour la mise a jour de la date de modification
//        this.dateModification = Instant.now(); // Met a jour l'horodatage courant
//    }                          // Fin de la methode onUpdate
//
//}                              // Fin de la classe d'entite User

package cd.elshaddai.sysgs.user.entities; // Declaration du package pour la classe entite Utilisateur

import cd.elshaddai.sysgs.user.enums.UserStatus;
import jakarta.persistence.*; // Importation des annotations standards JPA pour la persistance
import lombok.*;               // Importation de Lombok pour la generation des accesseurs

import java.time.Instant;
import java.util.HashSet;     // Importation de la classe de structure de donnees HashSet
import java.util.Set;         // Importation de l'interface Set
import java.util.UUID;        // Importation du type UUID pour identifiant unique

@Entity                        // Annotation specifiant que la classe represente une table JPA
@Table(name = "sys_user")         // Declaration du nom de la table en base de donnees
@Getter                        // Generation automatique des getters Lombok
@Setter                        // Generation automatique des setters Lombok
@NoArgsConstructor             // Generation d'un constructeur sans parametres par Lombok
@AllArgsConstructor            // Generation d'un constructeur avec tous les arguments par Lombok
@Builder                       // Implementation automatique du design pattern Builder
public class User {            // Declaration de l'entite User

    @Id                        // Indique que le champ id est la clé primaire
    @GeneratedValue(strategy = GenerationType.UUID) // Generation automatique en UUID v4
    @Column(name = "id", updatable = false, nullable = false) // Mapping de la colonne de clé primaire
    private UUID id;           // Identifiant unique de l'utilisateur

    @Column(name = "username", nullable = false, unique = true, length = 50) // Champ unique pour le nom d'utilisateur
    private String username;   // Identifiant de connexion unique

    @Column(name = "password", nullable = false, length = 255) // Le mot de passe doit toujours être hashé (BCrypt)
    private String password;   // Hash du mot de passe chiffré

    @Column(name = "nom", nullable = false, length = 100) // Nom de famille de l'utilisateur
    private String nom;        // Nom de famille

    @Column(name = "prenom", nullable = false, length = 100) // Prénom de l'utilisateur
    private String prenom;     // Prénom de l'agent ou administrateur

    @Column(name = "email", nullable = false, unique = true, length = 150) // Champ unique pour l'adresse courriel
    private String email;      // Adresse e-mail professionnelle de l'utilisateur

    @Column(name = "telephone", length = 20) // Champ pour le numéro de téléphone
    private String telephone;  // Numéro de téléphone de contact

    @Enumerated(EnumType.STRING) // Sauvegarde du statut sous forme de chaîne dans PostgreSQL
    @Column(name = "statut", nullable = false, length = 20) // Définition de la colonne de statut
    @Builder.Default           // Valeur par défaut pour Lombok
    private UserStatus statut = UserStatus.ACTIF; // Statut actuel du compte utilisateur (ACTIF par défaut)

    @Column(name = "derniere_connexion") // Horodatage de la dernière connexion réussie
    private Instant derniereConnexion; // Date et heure de la dernière session enregistrée

    @Column(name = "date_creation", nullable = false, updatable = false) // Horodatage de la création
    private Instant dateCreation; // Date et heure de création du compte

    @Column(name = "date_modification") // Horodatage de la dernière modification
    private Instant dateModification; // Date et heure de mise à jour du profil

    @ManyToMany(fetch = FetchType.EAGER) // Association EAGER pour charger les rôles directement avec l'utilisateur
    @JoinTable(                // Table de jointure entre les utilisateurs et leurs rôles
            name = "user_roles",   // Nom de la table d'association d'utilisateurs et de rôles
            joinColumns = @JoinColumn(name = "user_id"), // Clé étrangère vers la table users
            inverseJoinColumns = @JoinColumn(name = "role_id") // Clé étrangère vers la table roles
    )                          // Fin du mapping de table de jointure
    @Builder.Default           // Valeur par défaut pour la collection Lombok
    private Set<Role> roles = new HashSet<>(); // Ensemble des rôles attribués à l'utilisateur

    // 🎯 AJOUT : Relation ManyToMany pour la sélection directe de permissions spécifiques par utilisateur
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_permissions", // Table de jointure dédiée aux permissions directes par utilisateur
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    @Builder.Default
    private Set<Permission> permissions = new HashSet<>(); // Ensemble des permissions directes accordées à l'utilisateur

    /**
     * Méthode de commodité permettant d'évaluer si le compte est actif.
     * Cette méthode est appelée directement par UserPrincipal.create(user) via user.isEnabled().
     *
     * @return true si le statut est ACTIF, false sinon.
     */
    public boolean isEnabled() {
        return UserStatus.ACTIF.equals(this.statut);
    }

    @PrePersist                // Méthode déclenchée automatiquement avant la première insertion SQL
    protected void onCreate() { // Méthode de callback JPA pour l'initialisation des dates
        this.dateCreation = Instant.now(); // Attribue la date et heure actuelles lors de la création
    }                          // Fin de la méthode onCreate

    @PreUpdate                 // Méthode déclenchée automatiquement avant chaque mise à jour SQL
    protected void onUpdate() { // Méthode de callback JPA pour la mise à jour de la date de modification
        this.dateModification = Instant.now(); // Met à jour l'horodatage courant
    }                          // Fin de la méthode onUpdate

}                              // Fin de la classe d'entite User