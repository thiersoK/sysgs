package cd.elshaddai.sysgs.souscription.repositories;

import cd.elshaddai.sysgs.souscription.entities.Contentieux;
import cd.elshaddai.sysgs.souscription.enums.TypeContentieux;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ContentieuxRepository extends JpaRepository<Contentieux, UUID> {
    List<Contentieux> findByDossierId(UUID dossierId);

    // 🎯 AJOUTÉ : Permet de vérifier si un contentieux de ce type existe déjà pour ce dossier après une date donnée
    boolean existsByDossierIdAndTypeContentieuxAndDateEmissionAfter(
            @Param("dossierId") UUID dossierId,
            @Param("typeContentieux") TypeContentieux typeContentieux,
            @Param("dateEmission") LocalDate dateEmission
    );

}
