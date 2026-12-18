
package sn.ugb.agritech_backend.profilTechnicien;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfilTechnicienRepository
        extends JpaRepository<ProfilTechnicien, Long> {

    @Query("""
        SELECT p FROM ProfilTechnicien p
        JOIN FETCH p.utilisateur u
        JOIN FETCH u.role
    """)
    List<ProfilTechnicien> trouverTousAvecUtilisateur();

    @Query("""
        SELECT p FROM ProfilTechnicien p
        JOIN FETCH p.utilisateur u
        JOIN FETCH u.role
        WHERE p.idProfilTechnicien = :id
    """)
    Optional<ProfilTechnicien> trouverParIdAvecUtilisateur(
        @Param("id") Long id
    );

    @Query("""
        SELECT p FROM ProfilTechnicien p
        JOIN FETCH p.utilisateur u
        JOIN FETCH u.role
        WHERE u.idUtilisateur = :idUtilisateur
    """)
    Optional<ProfilTechnicien> trouverParUtilisateur(
        @Param("idUtilisateur") Long idUtilisateur
    );

    boolean existsByUtilisateur_IdUtilisateur(Long idUtilisateur);
}
