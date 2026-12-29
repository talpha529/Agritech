
package sn.ugb.agritech_backend.suiviAgriculteur;

import jakarta.persistence.*;
import sn.ugb.agritech_backend.utilisateur.Utilisateur;

import java.time.OffsetDateTime;

@Entity
@Table(name = "suivis_agriculteurs")
public class SuiviAgriculteur {

    public enum TypeStatut {
        EN_COURS,
        TERMINE,
        ANNULE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSuivi;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime dateDebutSuivi;

    private OffsetDateTime dateFinSuivi;

    @Column(columnDefinition = "TEXT")
    private String observation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeStatut statut = TypeStatut.EN_COURS;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_technicien", nullable = false)
    private Utilisateur technicien;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_agriculteur", nullable = false)
    private Utilisateur agriculteur;

    @PrePersist
    protected void avantEnregistrement() {
        if (dateDebutSuivi == null) {
            dateDebutSuivi = OffsetDateTime.now();
        }

        if (statut == null) {
            statut = TypeStatut.EN_COURS;
        }
    }

    public Long getIdSuivi() {
        return idSuivi;
    }

    public void setIdSuivi(Long idSuivi) {
        this.idSuivi = idSuivi;
    }

    public OffsetDateTime getDateDebutSuivi() {
        return dateDebutSuivi;
    }

    public void setDateDebutSuivi(OffsetDateTime dateDebutSuivi) {
        this.dateDebutSuivi = dateDebutSuivi;
    }

    public OffsetDateTime getDateFinSuivi() {
        return dateFinSuivi;
    }

    public void setDateFinSuivi(OffsetDateTime dateFinSuivi) {
        this.dateFinSuivi = dateFinSuivi;
    }

    public String getObservation() {
        return observation;
    }

    public void setObservation(String observation) {
        this.observation = observation;
    }

    public TypeStatut getStatut() {
        return statut;
    }

    public void setStatut(TypeStatut statut) {
        this.statut = statut;
    }

    public Utilisateur getTechnicien() {
        return technicien;
    }

    public void setTechnicien(Utilisateur technicien) {
        this.technicien = technicien;
    }

    public Utilisateur getAgriculteur() {
        return agriculteur;
    }

    public void setAgriculteur(Utilisateur agriculteur) {
        this.agriculteur = agriculteur;
    }
}
