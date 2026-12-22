package sn.ugb.agritech_backend.utilisateur;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UtilisateurCreationRequest(

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 50)
    String nom,

    @NotBlank(message = "Le prénom est obligatoire")
    @Size(max = 50)
    String prenom,

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Adresse email invalide")
    @Size(max = 150)
    String email,

    @NotBlank(message = "Le téléphone est obligatoire")
    @Size(max = 25)
    String telephone,

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 8, max = 100)
    String motDePasse,

    @NotBlank(message = "Le rôle est obligatoire")
    String nomRole

) {}