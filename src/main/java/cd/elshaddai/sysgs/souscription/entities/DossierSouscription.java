package cd.elshaddai.sysgs.souscription.entities;

import cd.elshaddai.sysgs.common.entity.BaseEntity;
import cd.elshaddai.sysgs.patrimoine.entities.Parcelle;
import cd.elshaddai.sysgs.souscription.enums.DossierStatus;
import cd.elshaddai.sysgs.user.entities.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "cli_dossier",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"numero_dossier"})
        },
        indexes = {
                @Index(name = "idx_dossier_numero", columnList = "numero_dossier"),
                @Index(name = "idx_dossier_status", columnList = "status")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DossierSouscription extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "numero_dossier", nullable = false, updatable = false, unique = true, length = 50)
    private String numeroDossier; // Ex: DOS-MIK1-001

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "souscripteur_id", nullable = false)
    private Souscripteur souscripteur;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parcelle_id", nullable = false)
    private Parcelle parcelle;

    @Column(name = "prix_total", nullable = false)
    private BigDecimal prixTotal; // Montant total de la vente convenu

    @Column(name = "duree_prevue_mois", nullable = false)
    private Integer dureePrevueMois; // Durée de l'échelonnement (ex: 12, 24 mois)

    @Column(name = "date_ouverture", nullable = false)
    private LocalDate dateOuverture;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private DossierStatus status = DossierStatus.EN_ATTENTE_VALIDATION;

    @Column(name = "notes_contractuelles", columnDefinition = "TEXT")
    private String notesContractuelles;

    // Traçabilité : l'agent (user) qui a initié ce dossier
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private User agentInitiateur;
}

