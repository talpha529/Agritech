
package sn.ugb.agritech_backend.campagneAgricole;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface CampagneAgricoleRepository
        extends JpaRepository<CampagneAgricole, Long> {

    List<CampagneAgricole> findBySite_IdSite(Long idSite);

    List<CampagneAgricole> findByCulture_IdCulture(Long idCulture);

    List<CampagneAgricole> findByStatut(
            CampagneAgricole.TypeStatut statut
    );

    @Query("""
        SELECT COUNT(c) > 0
        FROM CampagneAgricole c
        WHERE c.site.idSite = :idSite
        AND c.statut <> :statutAnnulee
        AND c.dateDebut <= :dateFin
        AND c.dateFin >= :dateDebut
        AND (:idCampagne IS NULL OR c.idCampagne <> :idCampagne)
    """)
    boolean existeChevauchement(
            @Param("idSite") Long idSite,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin,
            @Param("idCampagne") Long idCampagne,
            @Param("statutAnnulee") CampagneAgricole.TypeStatut statutAnnulee
    );
}
