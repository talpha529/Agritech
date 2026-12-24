
package sn.ugb.agritech_backend.otp;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OtpRepository extends JpaRepository<Otp, Long> {

    @Query("""
        SELECT o FROM Otp o
        WHERE o.utilisateur.idUtilisateur = :idUtilisateur
        ORDER BY o.dateCreation DESC
    """)
    List<Otp> findByUtilisateur(@Param("idUtilisateur") Long idUtilisateur);

    @Query("""
        SELECT o FROM Otp o
        WHERE o.id = :id
        AND o.utilisateur.idUtilisateur = :idUtilisateur
    """)
    Optional<Otp> findByIdAndUtilisateur(
        @Param("id") Long id,
        @Param("idUtilisateur") Long idUtilisateur
    );

    @Query("""
        SELECT o FROM Otp o
        WHERE o.utilisateur.idUtilisateur = :idUtilisateur
        AND o.utilise = false
        ORDER BY o.dateCreation DESC
    """)
    List<Otp> findNonUtilises(
        @Param("idUtilisateur") Long idUtilisateur
    );
}

