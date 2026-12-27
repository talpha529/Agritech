package sn.ugb.agritech_backend.authentification;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;

@Entity
@Table(name = "reinitialisations_mot_de_passe")
public class ReinitialisationMotDePasse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reinitialisation")
    private Long idReinitialisation;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "date_creation", nullable = false)
    private OffsetDateTime dateCreation;

    @Column(name = "date_expiration", nullable = false)
    private OffsetDateTime dateExpiration;

    @Column(name = "date_utilisation")
    private OffsetDateTime dateUtilisation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private Utilisateur utilisateur;

    public ReinitialisationMotDePasse() {
    }

    public Long getIdReinitialisation() {
        return idReinitialisation;
    }

    public void setIdReinitialisation(Long idReinitialisation) {
        this.idReinitialisation = idReinitialisation;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public OffsetDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(OffsetDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public OffsetDateTime getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(OffsetDateTime dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    public OffsetDateTime getDateUtilisation() {
        return dateUtilisation;
    }

    public void setDateUtilisation(OffsetDateTime dateUtilisation) {
        this.dateUtilisation = dateUtilisation;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
}
