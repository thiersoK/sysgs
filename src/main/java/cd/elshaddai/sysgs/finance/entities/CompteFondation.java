package cd.elshaddai.sysgs.finance.entities;

import cd.elshaddai.sysgs.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
        name = "fin_compte",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"nom"}),
                @UniqueConstraint(columnNames = {"numero_compte"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompteFondation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String nom; // Ex: "Caisse Principale", "Equity BCDC CDF"

    @Column(name = "numero_compte", length = 50)
    private String numeroCompte;

    @Column(length = 50)
    private String devise; // Ex: "USD", "CDF"

    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal soldeActuel = BigDecimal.ZERO;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(length = 255)
    private String description;
}

