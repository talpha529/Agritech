
package sn.ugb.agritech_backend.refreshToken;

import java.time.OffsetDateTime;

public class RefreshTokenReponse {

    private Long id;
    private Long idUtilisateur;
    private OffsetDateTime dateExpiration;
    private Boolean revoque;
    private OffsetDateTime dateCreation;

    public RefreshTokenReponse(RefreshToken token) {
        this.id = token.getId();
        this.idUtilisateur =
            token.getUtilisateur().getIdUtilisateur();
        this.dateExpiration = token.getDateExpiration();
        this.revoque = token.getRevoque();
        this.dateCreation = token.getDateCreation();
    }

    public Long getId() {
        return id;
    }

    public Long getIdUtilisateur() {
        return idUtilisateur;
    }

    public OffsetDateTime getDateExpiration() {
        return dateExpiration;
    }

    public Boolean getRevoque() {
        return revoque;
    }

    public OffsetDateTime getDateCreation() {
        return dateCreation;
    }
}
