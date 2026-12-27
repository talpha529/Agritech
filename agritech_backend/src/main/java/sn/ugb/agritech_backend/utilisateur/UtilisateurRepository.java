
package sn.ugb.agritech_backend.utilisateur;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    Optional<Utilisateur> findByEmailIgnoreCase(String email);

    boolean existsByEmail(String email);

    Optional<Utilisateur> findByTelephone(String telephone);

    boolean existsByTelephone(String telephone);

    @Query("""
        SELECT u
        FROM Utilisateur u
        JOIN FETCH u.role
    """)
    List<Utilisateur> trouverTousAvecRole();

    @Query("""
        SELECT u
        FROM Utilisateur u
        JOIN FETCH u.role
        WHERE u.idUtilisateur = :id
    """)
    Optional<Utilisateur> trouverParIdAvecRole(@Param("id") Long id);

    @Query("""
    SELECT u
    FROM Utilisateur u
    JOIN FETCH u.role
    WHERE u.email = :email
""")
Optional<Utilisateur> trouverParEmailAvecRole(
    @Param("email") String email
);

@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("""
    SELECT u
    FROM Utilisateur u
    JOIN FETCH u.role
    WHERE u.idUtilisateur = :id
""")
Optional<Utilisateur> trouverParIdAvecRoleEtVerrou(
    @Param("id") Long id
);
}

