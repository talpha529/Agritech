
package sn.ugb.agritech_backend.suiviAgriculteur;

public class SuiviAgriculteurMapper {

    public static SuiviAgriculteurDTO versDTO(
            SuiviAgriculteur suivi) {

        SuiviAgriculteurDTO dto = new SuiviAgriculteurDTO();

        dto.setIdSuivi(suivi.getIdSuivi());
        dto.setDateDebutSuivi(suivi.getDateDebutSuivi());
        dto.setDateFinSuivi(suivi.getDateFinSuivi());
        dto.setObservation(suivi.getObservation());
        dto.setStatut(suivi.getStatut());

        if (suivi.getTechnicien() != null) {
            dto.setIdTechnicien(
                    suivi.getTechnicien().getIdUtilisateur()
            );

            dto.setNomTechnicien(
                    suivi.getTechnicien().getNom()
            );

            dto.setPrenomTechnicien(
                    suivi.getTechnicien().getPrenom()
            );
        }

        if (suivi.getAgriculteur() != null) {
            dto.setIdAgriculteur(
                    suivi.getAgriculteur().getIdUtilisateur()
            );

            dto.setNomAgriculteur(
                    suivi.getAgriculteur().getNom()
            );

            dto.setPrenomAgriculteur(
                    suivi.getAgriculteur().getPrenom()
            );
        }

        return dto;
    }
}
