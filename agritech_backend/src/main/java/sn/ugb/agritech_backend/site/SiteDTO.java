
package sn.ugb.agritech_backend.site;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.*;

public class SiteDTO {

    private Long idSite;

    @NotBlank(message = "Le nom du site est obligatoire")
    @Size(max = 100)
    private String nom;

    @NotBlank(message = "Le code du site est obligatoire")
    @Size(max = 30)
    private String code;

    @Size(max = 500)
    private String description;

    @NotNull(message = "La latitude est obligatoire")
    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private Double latitude;

    @NotNull(message = "La longitude est obligatoire")
    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private Double longitude;

    private String geometrieGeoJson;

    private String statut;

    private OffsetDateTime dateCreation;

    public SiteDTO() {
    }

    public Long getIdSite() {
        return idSite;
    }

    public void setIdSite(Long idSite) {
        this.idSite = idSite;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getGeometrieGeoJson() {
        return geometrieGeoJson;
    }

    public void setGeometrieGeoJson(String geometrieGeoJson) {
        this.geometrieGeoJson = geometrieGeoJson;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public OffsetDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(OffsetDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}
