package cd.elshaddai.sysgs.audit.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "audit_trail")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditTrail {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "date_action", nullable = false, updatable = false)
    private LocalDateTime dateAction;

    @Column(nullable = false, updatable = false)
    private String username;

    @Column(name = "adresse_ip", length = 50, updatable = false)
    private String adresseIp;

    @Column(nullable = false, updatable = false, length = 50)
    private String action; // CREATE, UPDATE, DELETE, CANCEL, PAYMENT, etc.

    @Column(nullable = false, updatable = false, length = 100)
    private String entite;

    @Column(name = "entity_id", updatable = false)
    private UUID entityId;

    @Column(name = "etat_avant", columnDefinition = "TEXT", updatable = false)
    private String etatAvant;

    @Column(name = "etat_apres", columnDefinition = "TEXT", updatable = false)
    private String etatApres;

    @Column(nullable = false, updatable = false, length = 50)
    private String resultat; // SUCCESS, FAILURE
}