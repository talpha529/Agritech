
package sn.ugb.agritech_backend.profilTechnicien;

public record ProfilTechnicienReponse(
    Long idProfilTechnicien,
    String specialite,
    String fonction,
    String organisme,
    Long idUtilisateur,
    String nom,
    String prenom,
    String email
) {
    public static ProfilTechnicienReponse depuis(
            ProfilTechnicien profil) {

        return new ProfilTechnicienReponse(
            profil.getIdProfilTechnicien(),
            profil.getSpecialite(),
            profil.getFonction(),
            profil.getOrganisme(),
            profil.getUtilisateur().getIdUtilisateur(),
            profil.getUtilisateur().getNom(),
            profil.getUtilisateur().getPrenom(),
            profil.getUtilisateur().getEmail()
        );
    }
}
