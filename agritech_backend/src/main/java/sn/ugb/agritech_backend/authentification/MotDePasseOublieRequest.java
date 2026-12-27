package sn.ugb.agritech_backend.authentification;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class MotDePasseOublieRequest {

    @NotBlank(message = "L'adresse e-mail est obligatoire.")
    @Email(message = "Veuillez saisir une adresse e-mail valide.")
    @Size(max = 150, message = "L'adresse e-mail ne doit pas dépasser 150 caractères.")
    private String email;

    public MotDePasseOublieRequest() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
