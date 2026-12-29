//package cd.elshaddai.sysgs.souscription.entities;
//
//import cd.elshaddai.sysgs.common.entity.BaseEntity;
//import cd.elshaddai.sysgs.souscription.enums.TypePieceIdentite;
//import cd.elshaddai.sysgs.souscription.enums.TypeSouscripteur;
//import jakarta.persistence.*;
//import lombok.*;
//
//import java.time.LocalDate;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.UUID;
//
//@Entity
//@Table(
//        name = "cli_souscripteur",
//        uniqueConstraints = {
//                @UniqueConstraint(name = "uk_souscripteur_matricule", columnNames = {"matricule_client"}),
//                @UniqueConstraint(name = "uk_souscripteur_telephone", columnNames = {"telephone"})
//        },
//        indexes = {
//                @Index(name = "idx_souscripteur_matricule", columnList = "matricule_client"),
//                @Index(name = "idx_souscripteur_telephone", columnList = "telephone")
//        }
//)
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class Souscripteur extends BaseEntity {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private UUID id;
//
//    @Column(name = "matricule_client", nullable = false, updatable = false, length = 30)
//    private String matriculeClient; // CLI-YYYY-XXXXX
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "type_souscripteur", nullable = false, length = 30)
//    private TypeSouscripteur typeSouscripteur;
//
//    // Champs Personne Physique
//    @Column(length = 100)
//    private String nom;
//
//    @Column(length = 100)
//    private String postnom;
//
//    @Column(length = 100)
//    private String prenom;
//
//    @Column(name = "date_naissance")
//    private LocalDate dateNaissance;
//
//    @Column(name = "lieu_naissance", length = 100)
//    private String lieuNaissance;
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "type_piece_identite", length = 50)
//    private TypePieceIdentite typePieceIdentite;
//
//    @Column(name = "numero_piece_identite", length = 50)
//    private String numeroPieceIdentite;
//
//    @Column(length = 150)
//    private String profession;
//
//    // Champs Personne Morale
//    @Column(name = "raison_sociale", length = 150)
//    private String raisonSociale;
//
//    @Column(name = "forme_juridique", length = 50)
//    private String formeJuridique;
//
//    @Column(length = 50)
//    private String rccm;
//
//    @Column(name = "numero_impot", length = 50)
//    private String numeroImpot;
//
//    @Column(name = "representant_legal", length = 150)
//    private String representantLegal;
//
//    @Column(name = "fonction_representant", length = 100)
//    private String fonctionRepresentant;
//
//    // Coordonnées communes
//    @Column(nullable = false, length = 20)
//    private String telephone;
//
//    @Column(length = 100)
//    private String email;
//
//    @Column(columnDefinition = "TEXT")
//    private String adresse;
//
//    @OneToMany(mappedBy = "souscripteur", cascade = CascadeType.ALL, orphanRemoval = true)
//    @Builder.Default
//    private List<AyantDroit> ayantsDroit = new ArrayList<>();
//
//    @OneToMany(mappedBy = "souscripteur", cascade = CascadeType.ALL, orphanRemoval = true)
//    @Builder.Default
//    private List<SouscripteurDocument> documents = new ArrayList<>();
//
//    @OneToMany(mappedBy = "souscripteur", cascade = CascadeType.ALL)
//    @Builder.Default
//    private List<DossierSouscription> dossiers = new ArrayList<>();
//
//    public String getDesignation() {
//        if (typeSouscripteur == TypeSouscripteur.PERSONNE_MORALE) {
//            return raisonSociale;
//        }
//        return String.format("%s %s %s", nom, postnom != null ? postnom : "", prenom != null ? prenom : "").trim();
//    }
//}
//

package cd.elshaddai.sysgs.souscription.entities;

import cd.elshaddai.sysgs.common.entity.BaseEntity;
import cd.elshaddai.sysgs.souscription.enums.TypePieceIdentite;
import cd.elshaddai.sysgs.souscription.enums.TypeSouscripteur;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "cli_souscripteur",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_souscripteur_matricule", columnNames = {"matricule_client"}),
                @UniqueConstraint(name = "uk_souscripteur_telephone", columnNames = {"telephone"})
        },
        indexes = {
                @Index(name = "idx_souscripteur_matricule", columnList = "matricule_client"),
                @Index(name = "idx_souscripteur_telephone", columnList = "telephone"),
                @Index(name = "idx_souscripteur_archived", columnList = "archived")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Souscripteur extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "matricule_client", nullable = false, updatable = false, length = 30)
    private String matriculeClient; // CLI-YYYY-XXXXX

    @Enumerated(EnumType.STRING)
    @Column(name = "type_souscripteur", nullable = false, length = 30)
    private TypeSouscripteur typeSouscripteur;

    // Champs Personne Physique
    @Column(length = 100)
    private String nom;

    @Column(length = 100)
    private String postnom;

    @Column(length = 100)
    private String prenom;

    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    @Column(name = "lieu_naissance", length = 100)
    private String lieuNaissance;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_piece_identite", length = 50)
    private TypePieceIdentite typePieceIdentite;

    @Column(name = "numero_piece_identite", length = 50)
    private String numeroPieceIdentite;

    @Column(length = 150)
    private String profession;

    // Champs Personne Morale
    @Column(name = "raison_sociale", length = 150)
    private String raisonSociale;

    @Column(name = "forme_juridique", length = 50)
    private String formeJuridique;

    @Column(length = 50)
    private String rccm;

    @Column(name = "numero_impot", length = 50)
    private String numeroImpot;

    @Column(name = "representant_legal", length = 150)
    private String representantLegal;

    @Column(name = "fonction_representant", length = 100)
    private String fonctionRepresentant;

    // Coordonnées communes
    @Column(nullable = false, length = 20)
    private String telephone;

    @Column(length = 100)
    private String email;

    @Column(columnDefinition = "TEXT")
    private String adresse;

    // Archivage logique (traçabilité / non-destruction)
    @Column(nullable = false)
    @Builder.Default
    private boolean archived = false;

    @Column(name = "archived_at")
    private LocalDateTime archivedAt;

    @Column(name = "archive_motif", length = 255)
    private String archiveMotif;

    @OneToMany(mappedBy = "souscripteur", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private List<AyantDroit> ayantsDroit = new ArrayList<>();

    @OneToMany(mappedBy = "souscripteur", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @Builder.Default
    private List<DossierSouscription> dossiers = new ArrayList<>();

    public String getDesignation() {
        if (typeSouscripteur == TypeSouscripteur.PERSONNE_MORALE) {
            return raisonSociale;
        }
        return String.format("%s %s %s", nom, postnom != null ? postnom : "", prenom != null ? prenom : "").trim();
    }
}