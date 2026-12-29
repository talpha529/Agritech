
package sn.ugb.agritech_backend.campagneAgricole;

import jakarta.persistence.*;
import sn.ugb.agritech_backend.site.Site;
import sn.ugb.agritech_backend.culture.Culture;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "campagnes_agricoles")
public class CampagneAgricole {

    public enum TypeSaison {
        HIVERNAGE,
        CONTRE_SAISON_CHAUDE,
        SAISON_UNIQUE
    }

    public enum TypeStatut {
        PLANIFIEE,
        EN_COURS,
        TERMINEE,
        ANNULEE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCampagne;

    @Column(nullable = false, length = 150)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TypeSaison typeSaison;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    private LocalDate dateDebutSemis;

    private LocalDate dateFinSemis;

    private LocalDate dateDebutCulture;

    private LocalDate dateFinCulture;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeStatut statut = TypeStatut.PLANIFIEE;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_site", nullable = false)
    private Site site;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_culture", nullable = false)
    private Culture culture;

    @PrePersist
    protected void avantEnregistrement() {
        if (dateCreation == null) {
            dateCreation = OffsetDateTime.now();
        }

        if (statut == null) {
            statut = TypeStatut.PLANIFIEE;
        }
    }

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

    public TypeSaison getTypeSaison() {
        return typeSaison;
    }

    public void setTypeSaison(TypeSaison typeSaison) {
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

    public TypeStatut getStatut() {
        return statut;
    }

    public void setStatut(TypeStatut statut) {
        this.statut = statut;
    }

    public OffsetDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(OffsetDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Site getSite() {
        return site;
    }

    public void setSite(Site site) {
        this.site = site;
    }

    public Culture getCulture() {
        return culture;
    }

    public void setCulture(Culture culture) {
        this.culture = culture;
    }
}
