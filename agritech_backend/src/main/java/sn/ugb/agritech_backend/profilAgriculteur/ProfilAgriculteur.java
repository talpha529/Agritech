
package sn.ugb.agritech_backend.profilAgriculteur;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;

import jakarta.persistence.*;

@Entity
@Table(name = "profil_agriculteur")
public class ProfilAgriculteur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_profil_agriculteur")
    private Long idProfilAgriculteur;

    @Column(name = "nom_exploitation")
    private String nomExploitation;

    private String adresse;

    private String localisation;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "id_utilisateur",
        nullable = false,
        unique = true
    )
    private Utilisateur utilisateur;

    public ProfilAgriculteur() {
    }

    // Getters et Setters
    public Long getIdProfilAgriculteur() {
        return idProfilAgriculteur;
    }

    public void setIdProfilAgriculteur(Long idProfilAgriculteur) {
        this.idProfilAgriculteur = idProfilAgriculteur;
    }

    public String getNomExploitation() {
        return nomExploitation;
    }

    public void setNomExploitation(String nomExploitation) {
        this.nomExploitation = nomExploitation;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getLocalisation() {
        return localisation;
    }

    public void setLocalisation(String localisation) {
        this.localisation = localisation;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
}
