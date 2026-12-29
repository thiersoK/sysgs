package cd.elshaddai.sysgs.souscription.entities;

import cd.elshaddai.sysgs.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

//@Entity
//@Table(name = "cli_souscripteur_document")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
public class SouscripteurDocument //extends BaseEntity
{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String fileName;

    @Column(nullable = false, length = 100)
    private String fileType; // Ex: PIECE_IDENTITE, STATUTS_SOCIETE, PROCURATION

    @Column(nullable = false)
    private String mimeType;

    @Column(nullable = false)
    private Long fileSize;

    @Column(nullable = false, length = 255)
    private String storageKey; // S3 / MinIO Object Key (Jamais exposée directement au client)

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "souscripteur_id", nullable = false)
    private Souscripteur souscripteur;
}

