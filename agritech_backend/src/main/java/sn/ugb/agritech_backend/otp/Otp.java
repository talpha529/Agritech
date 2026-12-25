
package sn.ugb.agritech_backend.otp;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;

@Entity
@Table(name = "otp")
public class Otp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_hash", nullable = false, length = 255)
    private String codeHash;

    @Column(name = "date_expiration", nullable = false)
    private OffsetDateTime dateExpiration;

    @Column(nullable = false)
    private Boolean utilise = false;

    @Column(name = "date_creation", nullable = false)
    private OffsetDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @Column(name = "nombre_tentatives", nullable = false)
    private Integer nombreTentatives = 0;

    public Otp() {
    }

    public Otp(String codeHash, OffsetDateTime dateExpiration, Utilisateur utilisateur) {
        this.codeHash = codeHash;
        this.dateExpiration = dateExpiration;
        this.utilisateur = utilisateur;
        this.utilise = false;
    }

    @PrePersist
    protected void avantEnregistrement() {
        if (dateCreation == null) {
            dateCreation = OffsetDateTime.now();
        }
        if (utilise == null) {
            utilise = false;
        }
    }

    public Long getId() {
        return id;
    }

    public String getCodeHash() {
        return codeHash;
    }

    public void setCodeHash(String codeHash) {
        this.codeHash = codeHash;
    }

    public OffsetDateTime getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(OffsetDateTime dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    public Boolean getUtilise() {
        return utilise;
    }

    public void setUtilise(Boolean utilise) {
        this.utilise = utilise;
    }

    public OffsetDateTime getDateCreation() {
        return dateCreation;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public Integer getNombreTentatives() {
        return nombreTentatives;
    }

    public void setNombreTentatives(Integer nombreTentatives) {
        this.nombreTentatives = nombreTentatives;
    }
    
}

