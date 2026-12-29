package cd.elshaddai.sysgs.souscription.entities;


import cd.elshaddai.sysgs.common.entity.BaseEntity;
import cd.elshaddai.sysgs.souscription.enums.TypeAvenant;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "avenants")
public class Avenant extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "dossier_id", nullable = false)
    private UUID dossierId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_avenant", nullable = false, length = 50)
    private TypeAvenant typeAvenant;

    @Column(name = "ancienne_valeur", columnDefinition = "TEXT")
    private String ancienneValeur;

    @Column(name = "nouvelle_valeur", columnDefinition = "TEXT", nullable = false)
    private String nouvelleValeur;

    @Column(name = "motif", columnDefinition = "TEXT", nullable = false)
    private String motif;

    @Column(name = "date_effet", nullable = false)
    private LocalDate dateEffet;
}
