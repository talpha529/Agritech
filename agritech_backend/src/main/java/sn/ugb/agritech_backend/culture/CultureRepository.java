
package sn.ugb.agritech_backend.culture;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CultureRepository
        extends JpaRepository<Culture, Long> {

    List<Culture> findByNomIgnoreCase(String nom);

    List<Culture> findByStatut(Culture.TypeStatutCulture statut);

    List<Culture> findByNomIgnoreCaseAndStatut(
        String nom,
        Culture.TypeStatutCulture statut
    );
}
