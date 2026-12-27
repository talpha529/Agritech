package sn.ugb.agritech_backend.authentification;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReinitialisationMotDePasseRepository
        extends JpaRepository<ReinitialisationMotDePasse, Long> {

    Optional<ReinitialisationMotDePasse> findByTokenHash(String tokenHash);

    long countByUtilisateur_IdUtilisateurAndDateCreationAfter(
        Long idUtilisateur,
        OffsetDateTime depuis
    );

    @Query("""
        SELECT r
        FROM ReinitialisationMotDePasse r
        WHERE r.utilisateur.idUtilisateur = :idUtilisateur
          AND r.dateUtilisation IS NULL
    """)
    List<ReinitialisationMotDePasse> trouverNonUtiliseesParUtilisateur(
        @Param("idUtilisateur") Long idUtilisateur
    );

    @Modifying
    @Query("""
        UPDATE ReinitialisationMotDePasse r
        SET r.dateUtilisation = :maintenant
        WHERE r.utilisateur.idUtilisateur = :idUtilisateur
          AND r.dateUtilisation IS NULL
    """)
    int invaliderAnciennesDemandes(
        @Param("idUtilisateur") Long idUtilisateur,
        @Param("maintenant") OffsetDateTime maintenant
    );
}
