
package sn.ugb.agritech_backend.historiqueConnexion;

import java.time.OffsetDateTime;

import jakarta.persistence.*;
import sn.ugb.agritech_backend.utilisateur.Utilisateur;

@Entity
@Table(name = "historiques_connexion")
public class HistoriqueConnexion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_connexion", nullable = false)
    private OffsetDateTime dateConnexion;

    @Column(name = "adresse_ip")
    private String adresseIp;

    @Column(nullable = false)
    private Boolean succes;

    @Column(name = "motif_echec")
    private String motifEchec;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    public HistoriqueConnexion() {
    }

    public HistoriqueConnexion(
        Utilisateur utilisateur,
        String adresseIp,
        Boolean succes,
        String motifEchec
    ) {
        this.utilisateur = utilisateur;
        this.adresseIp = adresseIp;
        this.succes = succes;
        this.motifEchec = motifEchec;
    }

    @PrePersist
    protected void avantEnregistrement() {
        if (dateConnexion == null) {
            dateConnexion = OffsetDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public OffsetDateTime getDateConnexion() {
        return dateConnexion;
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

    public String getMotifEchec() {
        return motifEchec;
    }

    public void setMotifEchec(String motifEchec) {
        this.motifEchec = motifEchec;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
}
