package sn.ugb.agritech_backend.parcelle;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ParcelleRepository extends JpaRepository<Parcelle, Long> {

    // Rechercher les parcelles appartenant à un site
    List<Parcelle> findBySite_IdSite(Long idSite);

    // Vérifier si un nom existe déjà dans un site
    boolean existsByNomAndSite_IdSite(String nom, Long idSite);

    // Calculer la superficie du polygone en hectares avec PostGIS
    @Query(value = """
        SELECT ST_Area(geometrie::geography) / 10000.0
        FROM parcelles
        WHERE id_parcelle = :idParcelle
        """, nativeQuery = true)
    Double calculerSuperficieEnHectares(
        @Param("idParcelle") Long idParcelle
    );
    // Calculer la superficie d'un polygone WKT en hectares avec PostGIS
    @Query(value = """
        SELECT ST_Area(
            ST_SetSRID(ST_GeomFromText(:geometrieWkt), 4326)::geography
        ) / 10000.0
        """, nativeQuery = true)
    Double calculerSuperficieDepuisGeometrie(
        @Param("geometrieWkt") String geometrieWkt
    );
}