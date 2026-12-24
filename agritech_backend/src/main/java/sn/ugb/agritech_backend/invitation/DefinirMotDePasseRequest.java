
package sn.ugb.agritech_backend.invitation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DefinirMotDePasseRequest {

    @NotBlank(message = "Le jeton d'invitation est obligatoire.")
    private String token;

    @NotBlank(message = "Le mot de passe est obligatoire.")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractères.")
    private String nouveauMotDePasse;

    public DefinirMotDePasseRequest() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getNouveauMotDePasse() {
        return nouveauMotDePasse;
    }

    public void setNouveauMotDePasse(String nouveauMotDePasse) {
        this.nouveauMotDePasse = nouveauMotDePasse;
    }
}
