
package sn.ugb.agritech_backend.utilisateur;

import java.time.OffsetDateTime;

public record UtilisateurReponse(
    Long idUtilisateur,
    String nom,
    String prenom,
    String email,
    String telephone,
    OffsetDateTime dateCreation,
    String statut,
    String role
) {

    public static UtilisateurReponse depuis(Utilisateur utilisateur) {
        return new UtilisateurReponse(
            utilisateur.getIdUtilisateur(),
            utilisateur.getNom(),
            utilisateur.getPrenom(),
            utilisateur.getEmail(),
            utilisateur.getTelephone(),
            utilisateur.getDateCreation(),
            utilisateur.getStatut().name(),
            utilisateur.getRole().getNomRole()
        );
    }
}
