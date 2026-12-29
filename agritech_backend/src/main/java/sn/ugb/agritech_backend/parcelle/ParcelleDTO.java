
package sn.ugb.agritech_backend.parcelle;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ParcelleDTO {

    private Long idParcelle;

    @NotBlank(message = "Le nom de la parcelle est obligatoire")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
    private String nom;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères")
    private String description;

    
   
    private Double superficie;

    private String geometrieGeoJson;

    private String statut;

    private OffsetDateTime dateCreation;

    @NotNull(message = "Le site est obligatoire")
    private Long idSite;

    private String nomSite;

    // Getters et setters

    public Long getIdParcelle() {
        return idParcelle;
    }

    public void setIdParcelle(Long idParcelle) {
        this.idParcelle = idParcelle;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getSuperficie() {
        return superficie;
    }

    public void setSuperficie(Double superficie) {
        this.superficie = superficie;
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

    public Long getIdSite() {
        return idSite;
    }

    public void setIdSite(Long idSite) {
        this.idSite = idSite;
    }

    public String getNomSite() {
        return nomSite;
    }

    public void setNomSite(String nomSite) {
        this.nomSite = nomSite;
    }
}
