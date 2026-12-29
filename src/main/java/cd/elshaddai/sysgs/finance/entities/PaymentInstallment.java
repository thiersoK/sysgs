package cd.elshaddai.sysgs.finance.entities;

import cd.elshaddai.sysgs.common.entity.BaseEntity;
import cd.elshaddai.sysgs.finance.enums.InstallmentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "sys_payment_installments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentInstallment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "installment_number", nullable = false)
    private Integer numeroEcheance;

    @Column(name = "due_date", nullable = false)
    private LocalDate dateEcheance;

    @Column(name = "expected_amount", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal montantPrevu = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @Column(name = "paid_amount", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal montantPaye = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private InstallmentStatus status = InstallmentStatus.A_VENIR;

    @Column(name = "dossier_id", nullable = false)
    private UUID dossierId;

    @Column(name = "numero_dossier", nullable = false)
    private String numeroDossier;

    // Redéfinition des setters pour maintenir l'échelle à 2 décimales
    public void setMontantPrevu(BigDecimal montantPrevu) {
        this.montantPrevu = (montantPrevu != null)
                ? montantPrevu.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    public void setMontantPaye(BigDecimal montantPaye) {
        this.montantPaye = (montantPaye != null)
                ? montantPaye.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    // Calcul du solde restant à payer
    public BigDecimal getMontantRestant() {
        return montantPrevu.subtract(montantPaye).setScale(2, RoundingMode.HALF_UP);
    }

    // Mise à jour de l'état selon la date du jour
    public void updateStatusAccordingToDueDate(LocalDate currentDate) {
        BigDecimal remaining = getMontantRestant();
        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            this.status = InstallmentStatus.PAYEE;
        } else if (montantPaye.compareTo(BigDecimal.ZERO) > 0) {
            this.status = InstallmentStatus.PARTIELLEMENT_PAYEE;
        } else if (dateEcheance.isBefore(currentDate)) {
            this.status = InstallmentStatus.EN_RETARD;
        } else {
            this.status = InstallmentStatus.A_VENIR;
        }
    }
}