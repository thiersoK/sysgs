package cd.elshaddai.sysgs.souscription.entities;

import cd.elshaddai.sysgs.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "cli_ayant_droit")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AyantDroit extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String nomComplet;

    @Column(nullable = false, length = 50)
    private String lienParente;

    @Column(length = 20)
    private String telephone;

    @Column(nullable = false)
    private Double pourcentagePart; // Pourcentage attribué de succession/droit

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "souscripteur_id", nullable = false)
    private Souscripteur souscripteur;
}

