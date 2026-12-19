
package sn.ugb.agritech_backend.refreshToken;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class RefreshTokenCreationRequest {

    @NotNull(message = "L'identifiant utilisateur est obligatoire")
    @Positive(message = "L'identifiant doit être positif")
    private Long idUtilisateur;

    public RefreshTokenCreationRequest() {
    }

    public Long getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(Long idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }
}
