
package sn.ugb.agritech_backend.site;

import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.geom.PrecisionModel;
import org.locationtech.jts.io.ParseException;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.locationtech.jts.io.geojson.GeoJsonWriter;

public class SiteMapper {

    private static final GeometryFactory FABRIQUE =
        new GeometryFactory(new PrecisionModel(), 4326);

    private static final GeoJsonReader LECTEUR_GEOJSON =
        new GeoJsonReader(FABRIQUE);

    private static final GeoJsonWriter ECRIVAIN_GEOJSON =
        new GeoJsonWriter();

    private SiteMapper() {
    }

    // Conversion de SiteDTO vers Site
    public static Site versEntite(SiteDTO dto) {

        Site site = new Site();

        site.setNom(dto.getNom());
        site.setCode(dto.getCode());
        site.setDescription(dto.getDescription());

        if (dto.getLatitude() != null && dto.getLongitude() != null) {

            Coordinate coordonnee = new Coordinate(
                dto.getLongitude(),
                dto.getLatitude()
            );

            Point position = FABRIQUE.createPoint(coordonnee);
            site.setPositionGeographique(position);
        }

        if (dto.getGeometrieGeoJson() != null
                && !dto.getGeometrieGeoJson().isBlank()) {

            try {
                var geometrie = LECTEUR_GEOJSON.read(
                    dto.getGeometrieGeoJson()
                );

                if (!(geometrie instanceof Polygon)) {
                    throw new IllegalArgumentException(
                        "La géométrie du site doit être un polygone."
                    );
                }

                geometrie.setSRID(4326);

                if (!geometrie.isValid()) {
                    throw new IllegalArgumentException(
                        "Le polygone du site est invalide."
                    );
                }

                site.setGeometrie((Polygon) geometrie);

            } catch (ParseException e) {
                throw new IllegalArgumentException(
                    "Le GeoJSON fourni est invalide."
                );
            }
        }

        return site;
    }

    // Conversion de Site vers SiteDTO
    public static SiteDTO versDTO(Site site) {

        SiteDTO dto = new SiteDTO();

        dto.setIdSite(site.getIdSite());
        dto.setNom(site.getNom());
        dto.setCode(site.getCode());
        dto.setDescription(site.getDescription());

        if (site.getPositionGeographique() != null) {

            Point position = site.getPositionGeographique();

            dto.setLongitude(position.getX());
            dto.setLatitude(position.getY());
        }

        if (site.getGeometrie() != null) {
            dto.setGeometrieGeoJson(
                ECRIVAIN_GEOJSON.write(site.getGeometrie())
            );
        }

        if (site.getStatut() != null) {
            dto.setStatut(site.getStatut().name());
        }

        dto.setDateCreation(site.getDateCreation());

        return dto;
    }
}
