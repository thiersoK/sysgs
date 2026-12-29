package cd.elshaddai.sysgs.patrimoine.entities;

import cd.elshaddai.sysgs.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "pat_bloc",
        uniqueConstraints = @UniqueConstraint(columnNames = {"name", "concession_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bloc extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 10)
    private String code; // Ex: "B1"

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "concession_id", nullable = false)
    private Concession concession;

    @OneToMany(mappedBy = "bloc", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Avenue> avenues = new ArrayList<>();
}
