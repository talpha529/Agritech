
package sn.ugb.agritech_backend.profilTechnicien;

import jakarta.validation.constraints.NotNull;

public record ProfilTechnicienCreationRequest(

    @NotNull
    Long idUtilisateur,

    String specialite,
    String fonction,
    String organisme

) {}
