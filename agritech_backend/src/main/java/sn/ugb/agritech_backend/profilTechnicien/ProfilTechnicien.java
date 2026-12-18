
package sn.ugb.agritech_backend.profilTechnicien;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;

import jakarta.persistence.*;

@Entity
@Table(name = "profil_technicien")
public class ProfilTechnicien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_profil_technicien")
    private Long idProfilTechnicien;

    private String specialite;

    private String fonction;

    private String organisme;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "id_utilisateur",
        nullable = false,
        unique = true
    )
    private Utilisateur utilisateur;

    public ProfilTechnicien() {
    }

    // Getters et Setters
    public Long getIdProfilTechnicien() {
        return idProfilTechnicien;
    }

    public void setIdProfilTechnicien(Long idProfilTechnicien) {
        this.idProfilTechnicien = idProfilTechnicien;
    }

    public String getSpecialite() {
        return specialite;
    }

    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }

    public String getFonction() {
        return fonction;
    }

    public void setFonction(String fonction) {
        this.fonction = fonction;
    }

    public String getOrganisme() {
        return organisme;
    }

    public void setOrganisme(String organisme) {
        this.organisme = organisme;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
}
