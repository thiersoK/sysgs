package cd.elshaddai.sysgs.patrimoine.entities;

import cd.elshaddai.sysgs.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "pat_concession",
        uniqueConstraints = @UniqueConstraint(columnNames = {"name", "site_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Concession extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 10)
    private String code; // Ex: "C1"

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "site_id", nullable = false)
    private Site site;

    @OneToMany(mappedBy = "concession", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Bloc> blocs = new ArrayList<>();
}
