package cd.elshaddai.sysgs.patrimoine.entities;

import cd.elshaddai.sysgs.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "pat_avenue",
        uniqueConstraints = @UniqueConstraint(columnNames = {"name", "bloc_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Avenue extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 10)
    private String code; // Ex: "AV1"

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bloc_id", nullable = false)
    private Bloc bloc;

    @OneToMany(mappedBy = "avenue", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Parcelle> parcelles = new ArrayList<>();
}


