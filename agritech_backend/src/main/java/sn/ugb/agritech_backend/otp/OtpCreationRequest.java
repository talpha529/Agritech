
package sn.ugb.agritech_backend.otp;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class OtpCreationRequest {

    @NotNull(message = "L'identifiant de l'utilisateur est obligatoire")
    @Positive(message = "L'identifiant doit être positif")
    private Long idUtilisateur;

    public OtpCreationRequest() {
    }

    public Long getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(Long idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }
}
