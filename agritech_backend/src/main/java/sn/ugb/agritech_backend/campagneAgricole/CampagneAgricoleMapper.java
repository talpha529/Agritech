
package sn.ugb.agritech_backend.campagneAgricole;

public class CampagneAgricoleMapper {

    public static CampagneAgricoleDTO versDTO(CampagneAgricole campagne) {

        CampagneAgricoleDTO dto = new CampagneAgricoleDTO();

        dto.setIdCampagne(campagne.getIdCampagne());
        dto.setNom(campagne.getNom());
        dto.setTypeSaison(campagne.getTypeSaison());

        dto.setDateDebut(campagne.getDateDebut());
        dto.setDateFin(campagne.getDateFin());

        dto.setDateDebutSemis(campagne.getDateDebutSemis());
        dto.setDateFinSemis(campagne.getDateFinSemis());

        dto.setDateDebutCulture(campagne.getDateDebutCulture());
        dto.setDateFinCulture(campagne.getDateFinCulture());

        dto.setDescription(campagne.getDescription());
        dto.setStatut(campagne.getStatut());
        dto.setDateCreation(campagne.getDateCreation());

        if (campagne.getSite() != null) {
            dto.setIdSite(campagne.getSite().getIdSite());
            dto.setNomSite(campagne.getSite().getNom());
        }

        if (campagne.getCulture() != null) {
            dto.setIdCulture(campagne.getCulture().getIdCulture());
            dto.setNomCulture(campagne.getCulture().getNom());
            dto.setVarieteCulture(campagne.getCulture().getVariete());
        }

        return dto;
    }
}
