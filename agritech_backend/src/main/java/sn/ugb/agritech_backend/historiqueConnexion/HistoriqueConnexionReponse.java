
package sn.ugb.agritech_backend.historiqueConnexion;

import java.time.OffsetDateTime;

public class HistoriqueConnexionReponse {

    private Long id;
    private Long idUtilisateur;
    private OffsetDateTime dateConnexion;
    private String adresseIp;
    private Boolean succes;
    private String motifEchec;

    public HistoriqueConnexionReponse(HistoriqueConnexion historique) {
        this.id = historique.getId();
        this.idUtilisateur =
            historique.getUtilisateur().getIdUtilisateur();
        this.dateConnexion = historique.getDateConnexion();
        this.adresseIp = historique.getAdresseIp();
        this.succes = historique.getSucces();
        this.motifEchec = historique.getMotifEchec();
    }

    public Long getId() {
        return id;
    }

    public Long getIdUtilisateur() {
        return idUtilisateur;
    }

    public OffsetDateTime getDateConnexion() {
        return dateConnexion;
    }

    public String getAdresseIp() {
        return adresseIp;
    }

    public Boolean getSucces() {
        return succes;
    }

    public String getMotifEchec() {
        return motifEchec;
    }
}
