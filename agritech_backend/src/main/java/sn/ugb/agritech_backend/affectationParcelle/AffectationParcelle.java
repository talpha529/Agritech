
package sn.ugb.agritech_backend.affectationParcelle;

import jakarta.persistence.*;
import sn.ugb.agritech_backend.parcelle.Parcelle;
import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.campagneAgricole.CampagneAgricole;

import java.time.OffsetDateTime;

@Entity
@Table(name = "affectations_parcelles")
public class AffectationParcelle {

    public enum TypeStatut {
        ACTIVE,
        TERMINEE,
        ANNULEE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAffectation;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime dateAffectation;

    @Column(columnDefinition = "TEXT")
    private String observation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeStatut statut = TypeStatut.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_parcelle", nullable = false)
    private Parcelle parcelle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_agriculteur", nullable = false)
    private Utilisateur agriculteur;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_campagne", nullable = false)
    private CampagneAgricole campagne;

    @PrePersist
    protected void avantEnregistrement() {
        if (dateAffectation == null) {
            dateAffectation = OffsetDateTime.now();
        }

        if (statut == null) {
            statut = TypeStatut.ACTIVE;
        }
    }

    public Long getIdAffectation() {
        return idAffectation;
    }

    public void setIdAffectation(Long idAffectation) {
        this.idAffectation = idAffectation;
    }

    public OffsetDateTime getDateAffectation() {
        return dateAffectation;
    }

    public void setDateAffectation(OffsetDateTime dateAffectation) {
        this.dateAffectation = dateAffectation;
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

    public Parcelle getParcelle() {
        return parcelle;
    }

    public void setParcelle(Parcelle parcelle) {
        this.parcelle = parcelle;
    }

    public Utilisateur getAgriculteur() {
        return agriculteur;
    }

    public void setAgriculteur(Utilisateur agriculteur) {
        this.agriculteur = agriculteur;
    }

    public CampagneAgricole getCampagne() {
        return campagne;
    }

    public void setCampagne(CampagneAgricole campagne) {
        this.campagne = campagne;
    }
}
