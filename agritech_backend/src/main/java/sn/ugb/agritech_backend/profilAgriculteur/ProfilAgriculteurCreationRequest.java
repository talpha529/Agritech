package sn.ugb.agritech_backend.profilAgriculteur;


import jakarta.validation.constraints.NotNull;

public record ProfilAgriculteurCreationRequest(

    @NotNull
    Long idUtilisateur,

    String nomExploitation,
    String adresse,
    String localisation

) {}
