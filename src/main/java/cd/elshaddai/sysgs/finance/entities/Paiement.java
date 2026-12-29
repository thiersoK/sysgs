package cd.elshaddai.sysgs.finance.entities;

import cd.elshaddai.sysgs.common.entity.BaseEntity;
import cd.elshaddai.sysgs.finance.enums.ModePaiement;
import cd.elshaddai.sysgs.finance.enums.PaiementStatus;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import cd.elshaddai.sysgs.user.entities.User;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "fin_paiement",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"reference_recu"})
        },
        indexes = {
                @Index(name = "idx_paiement_reference", columnList = "reference_recu"),
                @Index(name = "idx_paiement_date", columnList = "date_paiement")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paiement extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "reference_recu", nullable = false, updatable = false, length = 50)
    private String referenceRecu; // Généré automatiquement. Ex: REC-2026-08-0001

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dossier_id", nullable = false)
    private DossierSouscription dossier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compte_id", nullable = false)
    private CompteFondation compteDestinataire;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal montant;

    @Column(name = "date_paiement", nullable = false)
    //@NotNull(message = "La date de paiement est obligatoire")
    //@JsonFormat(pattern = "yyyy-MM-dd") // <-- Indique à Jackson comment parser la date simple
    private LocalDateTime datePaiement;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_paiement", nullable = false, length = 30)
    private ModePaiement modePaiement;

    @Column(name = "reference_transaction", length = 100)
    private String referenceTransaction; // Ex: ID Transaction M-Pesa, Numéro du chèque

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PaiementStatus status = PaiementStatus.VALIDE;

    @Column(columnDefinition = "TEXT")
    private String motif; // Ex: "Acompte initial", "Tranche mensuelle Août"

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agent_caissier_id", nullable = false)
    private User agentCaissier;
}


