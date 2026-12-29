
package sn.ugb.agritech_backend.suiviAgriculteur;

import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public class SuiviAgriculteurDTO {

    private Long idSuivi;

    private OffsetDateTime dateDebutSuivi;

    private OffsetDateTime dateFinSuivi;

    private String observation;

    private SuiviAgriculteur.TypeStatut statut;

    @NotNull(message = "Le technicien est obligatoire")
    private Long idTechnicien;

    private String nomTechnicien;
    private String prenomTechnicien;

    @NotNull(message = "L'agriculteur est obligatoire")
    private Long idAgriculteur;

    private String nomAgriculteur;
    private String prenomAgriculteur;

    public Long getIdSuivi() {
        return idSuivi;
    }

    public void setIdSuivi(Long idSuivi) {
        this.idSuivi = idSuivi;
    }

    public OffsetDateTime getDateDebutSuivi() {
        return dateDebutSuivi;
    }

    public void setDateDebutSuivi(OffsetDateTime dateDebutSuivi) {
        this.dateDebutSuivi = dateDebutSuivi;
    }

    public OffsetDateTime getDateFinSuivi() {
        return dateFinSuivi;
    }

    public void setDateFinSuivi(OffsetDateTime dateFinSuivi) {
        this.dateFinSuivi = dateFinSuivi;
    }

    public String getObservation() {
        return observation;
    }

    public void setObservation(String observation) {
        this.observation = observation;
    }

    public SuiviAgriculteur.TypeStatut getStatut() {
        return statut;
    }

    public void setStatut(SuiviAgriculteur.TypeStatut statut) {
        this.statut = statut;
    }

    public Long getIdTechnicien() {
        return idTechnicien;
    }

    public void setIdTechnicien(Long idTechnicien) {
        this.idTechnicien = idTechnicien;
    }

    public String getNomTechnicien() {
        return nomTechnicien;
    }

    public void setNomTechnicien(String nomTechnicien) {
        this.nomTechnicien = nomTechnicien;
    }

    public String getPrenomTechnicien() {
        return prenomTechnicien;
    }

    public void setPrenomTechnicien(String prenomTechnicien) {
        this.prenomTechnicien = prenomTechnicien;
    }

    public Long getIdAgriculteur() {
        return idAgriculteur;
    }

    public void setIdAgriculteur(Long idAgriculteur) {
        this.idAgriculteur = idAgriculteur;
    }

    public String getNomAgriculteur() {
        return nomAgriculteur;
    }

    public void setNomAgriculteur(String nomAgriculteur) {
        this.nomAgriculteur = nomAgriculteur;
    }

    public String getPrenomAgriculteur() {
        return prenomAgriculteur;
    }

    public void setPrenomAgriculteur(String prenomAgriculteur) {
        this.prenomAgriculteur = prenomAgriculteur;
    }
}
