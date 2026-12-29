
package sn.ugb.agritech_backend.affectationParcelle;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sn.ugb.agritech_backend.parcelle.Parcelle;
import sn.ugb.agritech_backend.suiviAgriculteur.SuiviAgriculteur;

import java.util.List;

public interface AffectationParcelleRepository
        extends JpaRepository<AffectationParcelle, Long> {

    List<AffectationParcelle> findByParcelle_IdParcelle(
            Long idParcelle
    );

    List<AffectationParcelle> findByAgriculteur_IdUtilisateur(
            Long idAgriculteur
    );

    List<AffectationParcelle> findByCampagne_IdCampagne(
            Long idCampagne
    );

    boolean existsByParcelle_IdParcelleAndCampagne_IdCampagneAndStatutNot(
            Long idParcelle,
            Long idCampagne,
            AffectationParcelle.TypeStatut statut
    );

    boolean existsByParcelle_IdParcelleAndCampagne_IdCampagneAndStatutNotAndIdAffectationNot(
            Long idParcelle,
            Long idCampagne,
            AffectationParcelle.TypeStatut statut,
            Long idAffectation
    );

    // Parcelles accessibles à un agriculteur
    @Query("""
        SELECT DISTINCT ap.parcelle
        FROM AffectationParcelle ap
        WHERE ap.agriculteur.idUtilisateur = :idAgriculteur
        AND ap.statut <> :statutAnnulee
    """)
    List<Parcelle> trouverParcellesAgriculteur(
            @Param("idAgriculteur") Long idAgriculteur,
            @Param("statutAnnulee") AffectationParcelle.TypeStatut statutAnnulee
    );

    // Parcelles accessibles à un agriculteur dans un site
    @Query("""
        SELECT DISTINCT ap.parcelle
        FROM AffectationParcelle ap
        WHERE ap.agriculteur.idUtilisateur = :idAgriculteur
        AND ap.parcelle.site.idSite = :idSite
        AND ap.statut <> :statutAnnulee
    """)
    List<Parcelle> trouverParcellesAgriculteurParSite(
            @Param("idAgriculteur") Long idAgriculteur,
            @Param("idSite") Long idSite,
            @Param("statutAnnulee") AffectationParcelle.TypeStatut statutAnnulee
    );

    // Parcelles accessibles à un technicien
    @Query("""
        SELECT DISTINCT ap.parcelle
        FROM AffectationParcelle ap, SuiviAgriculteur s
        WHERE s.agriculteur.idUtilisateur =
              ap.agriculteur.idUtilisateur
        AND s.technicien.idUtilisateur = :idTechnicien
        AND s.statut = :statutSuivi
        AND ap.statut <> :statutAnnulee
    """)
    List<Parcelle> trouverParcellesTechnicien(
            @Param("idTechnicien") Long idTechnicien,
            @Param("statutSuivi") SuiviAgriculteur.TypeStatut statutSuivi,
            @Param("statutAnnulee") AffectationParcelle.TypeStatut statutAnnulee
    );

    // Parcelles accessibles à un technicien dans un site
    @Query("""
        SELECT DISTINCT ap.parcelle
        FROM AffectationParcelle ap, SuiviAgriculteur s
        WHERE s.agriculteur.idUtilisateur =
              ap.agriculteur.idUtilisateur
        AND s.technicien.idUtilisateur = :idTechnicien
        AND s.statut = :statutSuivi
        AND ap.parcelle.site.idSite = :idSite
        AND ap.statut <> :statutAnnulee
    """)
    List<Parcelle> trouverParcellesTechnicienParSite(
            @Param("idTechnicien") Long idTechnicien,
            @Param("idSite") Long idSite,
            @Param("statutSuivi") SuiviAgriculteur.TypeStatut statutSuivi,
            @Param("statutAnnulee") AffectationParcelle.TypeStatut statutAnnulee
    );
}
