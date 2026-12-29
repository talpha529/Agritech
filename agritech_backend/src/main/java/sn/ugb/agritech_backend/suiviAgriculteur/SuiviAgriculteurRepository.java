
package sn.ugb.agritech_backend.suiviAgriculteur;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SuiviAgriculteurRepository
        extends JpaRepository<SuiviAgriculteur, Long> {

    List<SuiviAgriculteur> findByTechnicien_IdUtilisateur(
            Long idTechnicien
    );

    List<SuiviAgriculteur> findByAgriculteur_IdUtilisateur(
            Long idAgriculteur
    );

    List<SuiviAgriculteur> findByStatut(
            SuiviAgriculteur.TypeStatut statut
    );

    List<SuiviAgriculteur> findByTechnicien_IdUtilisateurAndStatut(
            Long idTechnicien,
            SuiviAgriculteur.TypeStatut statut
    );

    boolean existsByTechnicien_IdUtilisateurAndAgriculteur_IdUtilisateurAndStatut(
            Long idTechnicien,
            Long idAgriculteur,
            SuiviAgriculteur.TypeStatut statut
    );

    boolean existsByTechnicien_IdUtilisateurAndAgriculteur_IdUtilisateurAndStatutAndIdSuiviNot(
            Long idTechnicien,
            Long idAgriculteur,
            SuiviAgriculteur.TypeStatut statut,
            Long idSuivi
    );
}
