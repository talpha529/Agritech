
package sn.ugb.agritech_backend.historiqueConnexion;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HistoriqueConnexionRepository
        extends JpaRepository<HistoriqueConnexion, Long> {

    @Query("""
        SELECT h FROM HistoriqueConnexion h
        JOIN FETCH h.utilisateur
        ORDER BY h.dateConnexion DESC
    """)
    List<HistoriqueConnexion> findTousLesHistoriques();

    @Query("""
        SELECT h FROM HistoriqueConnexion h
        JOIN FETCH h.utilisateur
        WHERE h.id = :id
    """)
    Optional<HistoriqueConnexion> findHistoriqueParId(
        @Param("id") Long id
    );

    @Query("""
        SELECT h FROM HistoriqueConnexion h
        JOIN FETCH h.utilisateur
        WHERE h.utilisateur.idUtilisateur = :idUtilisateur
        ORDER BY h.dateConnexion DESC
    """)
    List<HistoriqueConnexion> findByUtilisateur(
        @Param("idUtilisateur") Long idUtilisateur
    );
}
