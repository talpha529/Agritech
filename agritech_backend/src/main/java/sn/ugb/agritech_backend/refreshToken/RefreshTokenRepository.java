
package sn.ugb.agritech_backend.refreshToken;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    @Query("""
        SELECT r FROM RefreshToken r
        WHERE r.utilisateur.idUtilisateur = :idUtilisateur
        ORDER BY r.dateCreation DESC
    """)
    List<RefreshToken> findByUtilisateur(
        @Param("idUtilisateur") Long idUtilisateur
    );

    @Query("""
        SELECT r FROM RefreshToken r
        WHERE r.utilisateur.idUtilisateur = :idUtilisateur
        AND r.revoque = false
        ORDER BY r.dateCreation DESC
    """)
    List<RefreshToken> findTokensActifs(
        @Param("idUtilisateur") Long idUtilisateur
    );
}
