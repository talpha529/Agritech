
package sn.ugb.agritech_backend.culture;

public class CultureMapper {

    private CultureMapper() {
    }

    public static CultureDTO versDTO(Culture culture) {

        CultureDTO dto = new CultureDTO();

        dto.setIdCulture(culture.getIdCulture());
        dto.setNom(culture.getNom());
        dto.setVariete(culture.getVariete());
        dto.setDescription(culture.getDescription());
        dto.setDureeCycle(culture.getDureeCycle());
        dto.setStatut(culture.getStatut().name());
        dto.setDateCreation(culture.getDateCreation());

        return dto;
    }
}
