
package sn.ugb.agritech_backend.historiqueConnexion;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class HistoriqueConnexionCreationRequest {

    @NotNull(message = "L'identifiant utilisateur est obligatoire")
    @Positive(message = "L'identifiant doit être positif")
    private Long idUtilisateur;

    @Size(max = 255, message = "L'adresse IP ne doit pas dépasser 255 caractères")
    private String adresseIp;

    @NotNull(message = "Le résultat de la connexion est obligatoire")
    private Boolean succes;

    @Size(max = 255, message = "Le motif ne doit pas dépasser 255 caractères")
    private String motifEchec;

    public HistoriqueConnexionCreationRequest() {
    }

    public Long getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(Long idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getAdresseIp() {
        return adresseIp;
    }

    public void setAdresseIp(String adresseIp) {
        this.adresseIp = adresseIp;
    }

    public Boolean getSucces() {
        return succes;
    }

    public void setSucces(Boolean succes) {
        this.succes = succes;
    }

    public String getMotifEchec() {
        return motifEchec;
    }

    public void setMotifEchec(String motifEchec) {
        this.motifEchec = motifEchec;
    }
}
