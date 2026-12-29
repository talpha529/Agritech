
package sn.ugb.agritech_backend.parcelle;

import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.locationtech.jts.io.geojson.GeoJsonWriter;

public class ParcelleMapper {

    private ParcelleMapper() {
    }

    // Convertir un GeoJSON en géométrie Polygon
    public static Polygon versGeometrie(String geoJson) {

        if (geoJson == null || geoJson.isBlank()) {
            return null;
        }

        try {
            GeoJsonReader lecteur = new GeoJsonReader();

            Geometry geometrie = lecteur.read(geoJson);

            if (!(geometrie instanceof Polygon)) {
                throw new IllegalArgumentException(
                    "La géométrie doit être de type Polygon."
                );
            }

            if (!geometrie.isValid()) {
                throw new IllegalArgumentException(
                    "Le contour de la parcelle est invalide."
                );
            }

            geometrie.setSRID(4326);

            return (Polygon) geometrie;

        } catch (ParseException e) {
            throw new IllegalArgumentException(
                "Le format GeoJSON fourni est incorrect."
            );
        }
    }

    // Convertir une géométrie Polygon en GeoJSON
    public static String versGeoJson(Polygon geometrie) {

        if (geometrie == null) {
            return null;
        }

        GeoJsonWriter redacteur = new GeoJsonWriter();

        return redacteur.write(geometrie);
    }

    // Convertir une entité Parcelle en DTO
    public static ParcelleDTO versDTO(Parcelle parcelle) {

        ParcelleDTO dto = new ParcelleDTO();

        dto.setIdParcelle(parcelle.getIdParcelle());
        dto.setNom(parcelle.getNom());
        dto.setDescription(parcelle.getDescription());
        dto.setSuperficie(parcelle.getSuperficie());

        dto.setGeometrieGeoJson(
            versGeoJson(parcelle.getGeometrie())
        );

        dto.setStatut(parcelle.getStatut().name());
        dto.setDateCreation(parcelle.getDateCreation());

        if (parcelle.getSite() != null) {

            dto.setIdSite(
                parcelle.getSite().getIdSite()
            );

            dto.setNomSite(
                parcelle.getSite().getNom()
            );
        }

        return dto;
    }
}
