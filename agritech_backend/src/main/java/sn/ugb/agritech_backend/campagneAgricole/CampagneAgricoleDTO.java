
package sn.ugb.agritech_backend.campagneAgricole;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public class CampagneAgricoleDTO {

    private Long idCampagne;

    @NotBlank(message = "Le nom de la campagne est obligatoire")
    @Size(max = 150, message = "Le nom ne doit pas dépasser 150 caractères")
    private String nom;

    @NotNull(message = "Le type de saison est obligatoire")
    private CampagneAgricole.TypeSaison typeSaison;

    @NotNull(message = "La date de début est obligatoire")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    private LocalDate dateFin;

    private LocalDate dateDebutSemis;
    private LocalDate dateFinSemis;
    private LocalDate dateDebutCulture;
    private LocalDate dateFinCulture;

    private String description;

    private CampagneAgricole.TypeStatut statut;

    private OffsetDateTime dateCreation;

    @NotNull(message = "Le site est obligatoire")
    private Long idSite;

    private String nomSite;

    @NotNull(message = "La culture est obligatoire")
    private Long idCulture;

    private String nomCulture;

    private String varieteCulture;

    public Long getIdCampagne() {
        return idCampagne;
    }

    public void setIdCampagne(Long idCampagne) {
        this.idCampagne = idCampagne;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public CampagneAgricole.TypeSaison getTypeSaison() {
        return typeSaison;
    }

    public void setTypeSaison(CampagneAgricole.TypeSaison typeSaison) {
        this.typeSaison = typeSaison;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public LocalDate getDateDebutSemis() {
        return dateDebutSemis;
    }

    public void setDateDebutSemis(LocalDate dateDebutSemis) {
        this.dateDebutSemis = dateDebutSemis;
    }

    public LocalDate getDateFinSemis() {
        return dateFinSemis;
    }

    public void setDateFinSemis(LocalDate dateFinSemis) {
        this.dateFinSemis = dateFinSemis;
    }

    public LocalDate getDateDebutCulture() {
        return dateDebutCulture;
    }

    public void setDateDebutCulture(LocalDate dateDebutCulture) {
        this.dateDebutCulture = dateDebutCulture;
    }

    public LocalDate getDateFinCulture() {
        return dateFinCulture;
    }

    public void setDateFinCulture(LocalDate dateFinCulture) {
        this.dateFinCulture = dateFinCulture;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public CampagneAgricole.TypeStatut getStatut() {
        return statut;
    }

    public void setStatut(CampagneAgricole.TypeStatut statut) {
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

    public Long getIdCulture() {
        return idCulture;
    }

    public void setIdCulture(Long idCulture) {
        this.idCulture = idCulture;
    }

    public String getNomCulture() {
        return nomCulture;
    }

    public void setNomCulture(String nomCulture) {
        this.nomCulture = nomCulture;
    }

    public String getVarieteCulture() {
        return varieteCulture;
    }

    public void setVarieteCulture(String varieteCulture) {
        this.varieteCulture = varieteCulture;
    }
}
