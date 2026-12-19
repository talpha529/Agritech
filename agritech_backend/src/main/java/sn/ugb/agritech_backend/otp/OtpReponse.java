
package sn.ugb.agritech_backend.otp;

import java.time.OffsetDateTime;

public class OtpReponse {

    private Long id;
    private Long idUtilisateur;
    private OffsetDateTime dateExpiration;
    private Boolean utilise;
    private OffsetDateTime dateCreation;

    public OtpReponse() {
    }

    public OtpReponse(Otp otp) {
        this.id = otp.getId();
        this.idUtilisateur = otp.getUtilisateur().getIdUtilisateur();
        this.dateExpiration = otp.getDateExpiration();
        this.utilise = otp.getUtilise();
        this.dateCreation = otp.getDateCreation();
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

    public Boolean getUtilise() {
        return utilise;
    }

    public OffsetDateTime getDateCreation() {
        return dateCreation;
    }
}

