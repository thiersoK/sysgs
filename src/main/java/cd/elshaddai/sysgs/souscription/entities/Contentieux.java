package cd.elshaddai.sysgs.souscription.entities;


import cd.elshaddai.sysgs.common.entity.BaseEntity;
import cd.elshaddai.sysgs.souscription.enums.StatutContentieux;
import cd.elshaddai.sysgs.souscription.enums.TypeContentieux;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "contentieux")
public class Contentieux extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "dossier_id", nullable = false)
    private UUID dossierId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_contentieux", nullable = false, length = 50)
    private TypeContentieux typeContentieux;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 30)
    private StatutContentieux statut = StatutContentieux.EN_COURS;

    @Column(name = "date_emission", nullable = false)
    private LocalDate dateEmission;

    @Column(name = "echeance_paiement")
    private LocalDate echeancePaiement;

    @Column(name = "details_relance", columnDefinition = "TEXT")
    private String detailsRelance;
}
