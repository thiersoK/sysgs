package cd.elshaddai.sysgs.user.entities; // Declaration du package du domaine utilisateur

import jakarta.persistence.*; // Importation des annotations Jakarta Persistence pour le mapping ORM
import lombok.*;               // Importation des annotations Lombok pour reduire le code repetitif

import java.util.HashSet;     // Importation de la classe HashSet pour les collections
import java.util.Set;         // Importation de l'interface Set pour definir les ensembles non donnes en double
import java.util.UUID;        // Importation du type UUID

@Entity                        // Annotation declarant cette classe comme entite JPA
@Table(name = "sys_role")         // Precision du nom de la table en base de donnees
@Getter                        // Annotation Lombok generant automatiquement tous les getters
@Setter                        // Annotation Lombok generant automatiquement tous les setters
@NoArgsConstructor             // Constructeur sans argument requis par la specification JPA
@AllArgsConstructor            // Constructeur complet généré par Lombok
@Builder                       // Pattern Builder pour construire simplement les instances
public class Role {            // Declaration de la classe d'entite Role

    @Id                        // Definition du champ identifiant cle primaire
    @GeneratedValue(strategy = GenerationType.UUID) // Generation automatique sous forme de UUID
    @Column(name = "id", updatable = false, nullable = false) // Proprietes de la colonne d'identifiant
    private UUID id;           // Clé primaire unique du rôle

    @Column(name = "code", nullable = false, unique = true, length = 50) // Colonne contenant le libelle unique du rôle
    private String code;       // Code metier du role (ex: ADMINISTRATEUR, AGENT_RECOUVREMENT)

    @Column(name = "libelle", nullable = false, length = 100) // Libelle lisible du rôle
    private String libelle;    // Nom d'affichage du rôle dans le systeme

    @Column(name = "description", length = 255) // Colonne descriptive du rôle
    private String description; // Explication detaillee du niveau de responsabilite

    @ManyToMany(fetch = FetchType.EAGER) // Relation plusieurs-a-plusieurs chargee de maniere immediate avec les permissions
    @JoinTable(                // Configuration de la table d'association entre roles et permissions
            name = "role_permissions", // Nom de la table d'association dans PostgreSQL
            joinColumns = @JoinColumn(name = "role_id"), // Colonne faisant référence a l'id du rôle
            inverseJoinColumns = @JoinColumn(name = "permission_id") // Colonne faisant référence a l'id de la permission
    )                          // Fin de la table d'association
    @Builder.Default           // Valeur par défaut pour le pattern Builder
    private Set<Permission> permissions = new HashSet<>(); // Ensemble des permissions attribuees a ce rôle
}                              // Fin de la classe Role