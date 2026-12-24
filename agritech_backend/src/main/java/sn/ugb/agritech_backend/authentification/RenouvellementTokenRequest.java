
package sn.ugb.agritech_backend.authentification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class RenouvellementTokenRequest {

    @NotNull(message = "L'identifiant utilisateur est obligatoire")
    @Positive(message = "L'identifiant doit être positif")
    private Long idUtilisateur;

    @NotBlank(message = "Le refresh token est obligatoire")
    private String refreshToken;

    public RenouvellementTokenRequest() {
    }

    public Long getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(Long idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
