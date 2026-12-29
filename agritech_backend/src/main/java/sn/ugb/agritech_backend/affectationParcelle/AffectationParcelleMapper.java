
package sn.ugb.agritech_backend.affectationParcelle;

public class AffectationParcelleMapper {

    public static AffectationParcelleDTO versDTO(
            AffectationParcelle affectation) {

        AffectationParcelleDTO dto = new AffectationParcelleDTO();

        dto.setIdAffectation(affectation.getIdAffectation());
        dto.setDateAffectation(affectation.getDateAffectation());
        dto.setObservation(affectation.getObservation());
        dto.setStatut(affectation.getStatut());

        if (affectation.getParcelle() != null) {
            dto.setIdParcelle(
                    affectation.getParcelle().getIdParcelle()
            );

            dto.setNomParcelle(
                    affectation.getParcelle().getNom()
            );
        }

        if (affectation.getAgriculteur() != null) {
            dto.setIdAgriculteur(
                    affectation.getAgriculteur().getIdUtilisateur()
            );

            dto.setNomAgriculteur(
                    affectation.getAgriculteur().getNom()
            );

            dto.setPrenomAgriculteur(
                    affectation.getAgriculteur().getPrenom()
            );
        }

        if (affectation.getCampagne() != null) {
            dto.setIdCampagne(
                    affectation.getCampagne().getIdCampagne()
            );

            dto.setNomCampagne(
                    affectation.getCampagne().getNom()
            );

            if (affectation.getCampagne().getCulture() != null) {
                dto.setNomCulture(
                        affectation.getCampagne()
                                .getCulture().getNom()
                );

                dto.setVarieteCulture(
                        affectation.getCampagne()
                                .getCulture().getVariete()
                );
            }
        }

        return dto;
    }
}
