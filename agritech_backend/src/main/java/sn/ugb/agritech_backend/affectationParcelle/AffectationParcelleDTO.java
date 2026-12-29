
package sn.ugb.agritech_backend.affectationParcelle;

import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;

public class AffectationParcelleDTO {

    private Long idAffectation;

    private OffsetDateTime dateAffectation;

    private String observation;

    private AffectationParcelle.TypeStatut statut;

    @NotNull(message = "La parcelle est obligatoire")
    private Long idParcelle;

    private String nomParcelle;

    @NotNull(message = "L'agriculteur est obligatoire")
    private Long idAgriculteur;

    private String nomAgriculteur;

    private String prenomAgriculteur;

    @NotNull(message = "La campagne agricole est obligatoire")
    private Long idCampagne;

    private String nomCampagne;

    private String nomCulture;

    private String varieteCulture;

    public Long getIdAffectation() {
        return idAffectation;
    }

    public void setIdAffectation(Long idAffectation) {
        this.idAffectation = idAffectation;
    }

    public OffsetDateTime getDateAffectation() {
        return dateAffectation;
    }

    public void setDateAffectation(OffsetDateTime dateAffectation) {
        this.dateAffectation = dateAffectation;
    }

    public String getObservation() {
        return observation;
    }

    public void setObservation(String observation) {
        this.observation = observation;
    }

    public AffectationParcelle.TypeStatut getStatut() {
        return statut;
    }

    public void setStatut(AffectationParcelle.TypeStatut statut) {
        this.statut = statut;
    }

    public Long getIdParcelle() {
        return idParcelle;
    }

    public void setIdParcelle(Long idParcelle) {
        this.idParcelle = idParcelle;
    }

    public String getNomParcelle() {
        return nomParcelle;
    }

    public void setNomParcelle(String nomParcelle) {
        this.nomParcelle = nomParcelle;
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

    public Long getIdCampagne() {
        return idCampagne;
    }

    public void setIdCampagne(Long idCampagne) {
        this.idCampagne = idCampagne;
    }

    public String getNomCampagne() {
        return nomCampagne;
    }

    public void setNomCampagne(String nomCampagne) {
        this.nomCampagne = nomCampagne;
    }

    public String getNomCulture() {
        return nomCulture;
    }

    public void setNomCulture(String nomCulture) {
        this.nomCulture = nomCulture;
    }

    public String getVarieteCulture() {
        return varieteCulture;
    }

    public void setVarieteCulture(String varieteCulture) {
        this.varieteCulture = varieteCulture;
    }
}
