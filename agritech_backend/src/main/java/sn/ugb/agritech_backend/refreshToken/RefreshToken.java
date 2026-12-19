
package sn.ugb.agritech_backend.refreshToken;

import java.time.OffsetDateTime;

import jakarta.persistence.*;
import sn.ugb.agritech_backend.utilisateur.Utilisateur;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token_hash", nullable = false, length = 255)
    private String tokenHash;

    @Column(name = "date_expiration", nullable = false)
    private OffsetDateTime dateExpiration;

    @Column(nullable = false)
    private Boolean revoque = false;

    @Column(name = "date_creation", nullable = false)
    private OffsetDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    public RefreshToken() {
    }

    public RefreshToken(
        String tokenHash,
        OffsetDateTime dateExpiration,
        Utilisateur utilisateur
    ) {
        this.tokenHash = tokenHash;
        this.dateExpiration = dateExpiration;
        this.utilisateur = utilisateur;
        this.revoque = false;
    }

    @PrePersist
    protected void avantEnregistrement() {
        if (dateCreation == null) {
            dateCreation = OffsetDateTime.now();
        }
        if (revoque == null) {
            revoque = false;
        }
    }

    public Long getId() {
        return id;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public OffsetDateTime getDateExpiration() {
        return dateExpiration;
    }

    public void setDateExpiration(OffsetDateTime dateExpiration) {
        this.dateExpiration = dateExpiration;
    }

    public Boolean getRevoque() {
        return revoque;
    }

    public void setRevoque(Boolean revoque) {
        this.revoque = revoque;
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
}
