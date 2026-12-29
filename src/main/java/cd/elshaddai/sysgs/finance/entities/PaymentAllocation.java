package cd.elshaddai.sysgs.finance.entities;

import cd.elshaddai.sysgs.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "fin_payment_allocation",
        indexes = {
                @Index(name = "idx_allocation_paiement", columnList = "paiement_id"),
                @Index(name = "idx_allocation_installment", columnList = "installment_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentAllocation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paiement_id", nullable = false)
    private Paiement paiement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "installment_id", nullable = false)
    private PaymentInstallment installment;

    @Column(name = "montant_alloue", nullable = false, precision = 15 , scale = 2)
    private BigDecimal montantAlloue;

    @Column(name = "date_allocation", nullable = false)
    private LocalDateTime dateAllocation;

    public void setAllocatedAmount(BigDecimal allocatedAmount) {
        this.montantAlloue = (allocatedAmount != null)
                ? allocatedAmount.setScale(2, RoundingMode.HALF_UP)
                : null;
    }
}
