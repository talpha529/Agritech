package sn.ugb.agritech_backend.profilAgriculteur;


public record ProfilAgriculteurReponse(
    Long idProfilAgriculteur,
    String nomExploitation,
    String adresse,
    String localisation,
    Long idUtilisateur,
    String nom,
    String prenom,
    String email
) {
    public static ProfilAgriculteurReponse depuis(
            ProfilAgriculteur profil) {

        return new ProfilAgriculteurReponse(
            profil.getIdProfilAgriculteur(),
            profil.getNomExploitation(),
            profil.getAdresse(),
            profil.getLocalisation(),
            profil.getUtilisateur().getIdUtilisateur(),
            profil.getUtilisateur().getNom(),
            profil.getUtilisateur().getPrenom(),
            profil.getUtilisateur().getEmail()
        );
    }
}
