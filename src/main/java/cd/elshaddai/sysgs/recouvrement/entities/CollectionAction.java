/**
 * Cette entité permet de persister l'historique de toutes les actions de relance (rappels,
 * avis de retard, mises en demeure) générées par le système ou l'agent.
 */

package cd.elshaddai.sysgs.recouvrement.entities;

import cd.elshaddai.sysgs.common.entity.BaseEntity;
import cd.elshaddai.sysgs.finance.entities.PaymentInstallment;
import cd.elshaddai.sysgs.souscription.entities.DossierSouscription;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "fin_collection_action",
        indexes = {
                @Index(name = "idx_collection_dossier", columnList = "dossier_id"),
                @Index(name = "idx_collection_installment", columnList = "installment_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CollectionAction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dossier_id", nullable = false)
    private DossierSouscription dossier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "installment_id")
    private PaymentInstallment installment;

    @Column(name = "type_action", nullable = false, length = 50)
    private String typeAction; // EX: "RAPPEL_30_JOURS", "AVIS_60_JOURS", "MISE_EN_DEMEURE_90_JOURS"

    @Column(name = "date_action", nullable = false)
    private LocalDate dateAction;

    @Column(columnDefinition = "TEXT")
    private String message;

    @Column(name = "seuil_jours", nullable = false)
    private int seuilJours; // Ex: 30, 60, 90
}
