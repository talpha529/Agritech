package sn.ugb.agritech_backend.profilAgriculteur;



public record ProfilAgriculteurModificationRequest(
    String nomExploitation,
    String adresse,
    String localisation
) {}
