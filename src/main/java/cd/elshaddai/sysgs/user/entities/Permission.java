package cd.elshaddai.sysgs.user.entities; // Declaration du package du domaine utilisateur

import jakarta.persistence.*; // Importation de toutes les annotations JPA nécessaires pour la persistance
import lombok.*;               // Importation des annotations Lombok pour generer automatiquement le code boilerplate

import java.util.UUID;        // Importation de la classe UUID pour identifiant unique

@Entity                        // Indique que cette classe est une entite JPA mappee a une table en base de donnees
@Table(name = "sys_permission")   // Spécifie le nom de la table correspondant en base de donnees
@Getter                        // Generateur Lombok pour tous les getters de la classe
@Setter                        // Generateur Lombok pour tous les setters de la classe
@NoArgsConstructor             // Generateur Lombok pour un constructeur sans arguments requis par JPA
@AllArgsConstructor            // Generateur Lombok pour un constructeur avec tous les arguments
@Builder                       // Generateur Lombok pour implémenter le pattern Builder
public class Permission {      // Declaration de la classe d'entite Permission

    @Id                        // Indique que ce champ est la cle primaire de l'entite
    @GeneratedValue(strategy = GenerationType.UUID) // Strategie de generation automatique de la cle primaire en format UUID
    @Column(name = "id", updatable = false, nullable = false) // Mappage de la colonne id non modifiable et non nulle
    private UUID id;           // Identifiant unique de la permission

    @Column(name = "code", nullable = false, unique = true, length = 100) // Colonne pour le code unique de la permission
    private String code;       // Code métier unique de la permission (ex: READ_PARCELLE, CREATE_USER)

    @Column(name = "description", length = 255) // Colonne pour la description explicative
    private String description; // Description detaillee du rôle de la permission

    @Column(name = "module", nullable = false, length = 50) // Colonne indiquant le module fonctionnel auquel appartient la permission
    private String module;      // Nom du module associe (ex: AUTHENTIFICATION, PATRIMOINE, FINANCE)
}                              // Fin de la classe d'entite Permission
