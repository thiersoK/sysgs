package cd.elshaddai.sysgs.patrimoine.entities;


//import cd.elshaddai.sysgs.common.entity.BaseEntity;
//import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
//import jakarta.persistence.*;
//import lombok.*;
//
//import java.math.BigDecimal;
//import java.util.UUID;
//
//@Entity
//@Table(
//        name = "pat_parcelle",
//        uniqueConstraints = {
//                @UniqueConstraint(columnNames = {"numero", "avenue_id"}),
//                @UniqueConstraint(columnNames = {"matricule"})
//        },
//        indexes = {
//                @Index(name = "idx_parcelle_matricule", columnList = "matricule"),
//                @Index(name = "idx_parcelle_status", columnList = "status")
//        }
//)
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class Parcelle extends BaseEntity {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private UUID id;
//
//    @Column(nullable = false, length = 50)
//    private String numero; // Ex: "25A"
//
//    @Column(nullable = false, unique = true, length = 100, updatable = false)
//    private String matricule; // Généré automatiquement. Ex: MIK1-C1-B1-AV1-25A
//
//    @Column(nullable = false, precision = 10, scale = 2)
//    private BigDecimal largeur; // En mètres, ex: 10.00 pour une 10x25
//
//    @Column(nullable = false, precision = 10, scale = 2)
//    private BigDecimal longueur; // En mètres, ex: 25.00
//
//    @Column(nullable = false, precision = 12, scale = 2)
//    private BigDecimal superficie; // En mètres carrés, calculée automatiquement
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false, length = 20)
//    @Builder.Default
//    private ParcelleStatus status = ParcelleStatus.DISPONIBLE;
//
//    @ManyToOne(fetch = FetchType.LAZY, optional = false)
//    @JoinColumn(name = "avenue_id", nullable = false)
//    private Avenue avenue;
//
//    @PrePersist
//    @PreUpdate
//    public void calculateSuperficie() {
//        if (this.largeur != null && this.longueur != null) {
//            this.superficie = this.largeur.multiply(this.longueur);
//        }
//    }
//}


import cd.elshaddai.sysgs.common.entity.BaseEntity;
import cd.elshaddai.sysgs.patrimoine.enums.ParcelleStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Entity
@Table(
        name = "pat_parcelle",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_parcelle_matricule", columnNames = {"matricule"}),
                @UniqueConstraint(name = "uk_parcelle_numero_avenue", columnNames = {"numero", "avenue_id"}),
                @UniqueConstraint(name = "uk_parcelle_ref_cadastrale", columnNames = {"reference_cadastrale"}),
                @UniqueConstraint(name = "uk_parcelle_num_interne", columnNames = {"numero_interne"})
        },
        indexes = {
                @Index(name = "idx_parcelle_matricule", columnList = "matricule"),
                @Index(name = "idx_parcelle_status", columnList = "status"),
                @Index(name = "idx_parcelle_prix_total", columnList = "prix_total"),
                @Index(name = "idx_parcelle_superficie", columnList = "superficie")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Parcelle extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 50)
    private String numero;

    @Column(name = "numero_interne")
    private String numeroInterne;

    @Column(name = "reference_cadastrale", nullable = false, length = 100)
    private String referenceCadastrale;

    @Column(nullable = false, length = 100, updatable = false)
    private String matricule;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal largeur;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal longueur;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal superficie;

    @Column(name = "prix_unitaire_m2", nullable = false, precision = 15, scale = 2)
    private BigDecimal prixUnitaireM2;

    @Column(name = "prix_total", nullable = false, precision = 15, scale = 2)
    private BigDecimal prixTotal;

    // --- Coordonnées GPS (Cas A : Double sans precision/scale) ---
    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private ParcelleStatus status = ParcelleStatus.DISPONIBLE;

    @Column(columnDefinition = "TEXT")
    private String observations;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "avenue_id", nullable = false)
    private Avenue avenue;

    @PrePersist
    @PreUpdate
    public void calculateFinancialsAndSurface() {
        if (this.largeur != null && this.longueur != null) {
            this.superficie = this.largeur.multiply(this.longueur).setScale(2, RoundingMode.HALF_UP);
        }
        if (this.superficie != null && this.prixUnitaireM2 != null) {
            this.prixTotal = this.superficie.multiply(this.prixUnitaireM2).setScale(2, RoundingMode.HALF_UP);
        }
    }
}


