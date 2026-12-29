
package sn.ugb.agritech_backend.culture;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class CultureDTO {

    private Long idCulture;

    @NotBlank(message = "Le nom de la culture est obligatoire")
    @Size(max = 100)
    private String nom;

    @Size(max = 100)
    private String variete;

    @Size(max = 500)
    private String description;

    @Positive(message = "La durée du cycle doit être positive")
    private Integer dureeCycle;

    private String statut;

    private OffsetDateTime dateCreation;

    public Long getIdCulture() {
        return idCulture;
    }

    public void setIdCulture(Long idCulture) {
        this.idCulture = idCulture;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getVariete() {
        return variete;
    }

    public void setVariete(String variete) {
        this.variete = variete;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDureeCycle() {
        return dureeCycle;
    }

    public void setDureeCycle(Integer dureeCycle) {
        this.dureeCycle = dureeCycle;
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
