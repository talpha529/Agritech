package sn.ugb.agritech_backend.profilAgriculteur;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfilAgriculteurRepository
        extends JpaRepository<ProfilAgriculteur, Long> {

    @Query("""
        SELECT p FROM ProfilAgriculteur p
        JOIN FETCH p.utilisateur u
        JOIN FETCH u.role
    """)
    List<ProfilAgriculteur> trouverTousAvecUtilisateur();

    @Query("""
        SELECT p FROM ProfilAgriculteur p
        JOIN FETCH p.utilisateur u
        JOIN FETCH u.role
        WHERE p.idProfilAgriculteur = :id
    """)
    Optional<ProfilAgriculteur> trouverParIdAvecUtilisateur(
        @Param("id") Long id
    );

    @Query("""
        SELECT p FROM ProfilAgriculteur p
        JOIN FETCH p.utilisateur u
        JOIN FETCH u.role
        WHERE u.idUtilisateur = :idUtilisateur
    """)
    Optional<ProfilAgriculteur> trouverParUtilisateur(
        @Param("idUtilisateur") Long idUtilisateur
    );

    boolean existsByUtilisateur_IdUtilisateur(Long idUtilisateur);
}
