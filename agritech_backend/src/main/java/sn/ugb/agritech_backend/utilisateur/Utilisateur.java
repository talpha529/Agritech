
package sn.ugb.agritech_backend.utilisateur;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import jakarta.persistence.*;
import sn.ugb.agritech_backend.role.Role;

import sn.ugb.agritech_backend.profilAgriculteur.ProfilAgriculteur;
import sn.ugb.agritech_backend.profilTechnicien.ProfilTechnicien;

@Entity
@Table(name = "utilisateurs")
public class Utilisateur {

    public enum TypeStatut {
        EN_ATTENTE,
        ACTIF,
        DESACTIVE,
        BLOQUE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idUtilisateur;

    @Column(nullable = false, length = 50)
    private String nom;

    @Column(nullable = false, length = 50)
    private String prenom;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(nullable = false, unique = true, length = 25)
    private String telephone;

    @Column(name = "mot_de_passe", nullable = false, length = 255)
    private String motDePasse;

    @Column(name = "date_creation", nullable = false)
    private OffsetDateTime dateCreation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeStatut statut = TypeStatut.EN_ATTENTE;

    // Relation : plusieurs utilisateurs peuvent avoir le même rôle
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    // Relation avec le profil agriculteur
    @OneToOne(mappedBy = "utilisateur", fetch = FetchType.LAZY)
    private ProfilAgriculteur profilAgriculteur;

    // Relation avec le profil technicien
    @OneToOne(mappedBy = "utilisateur", fetch = FetchType.LAZY)
    private ProfilTechnicien profilTechnicien;

    // Constructeur sans paramètre
    public Utilisateur() {
    }

    // Constructeur avec paramètres
    public Utilisateur(String nom, String prenom, String email,
                       String telephone, String motDePasse,
                       TypeStatut statut) {

        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.motDePasse = motDePasse;
        this.statut = statut;
    }

    // Initialisation automatique de la date de création
    @PrePersist
    public void initialiserDateCreation() {
        if (this.dateCreation == null) {
            this.dateCreation = OffsetDateTime.now(ZoneOffset.UTC);
        }
    }

    // Getters et Setters

    public Long getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(Long idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public OffsetDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(OffsetDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public TypeStatut getStatut() {
        return statut;
    }

    public void setStatut(TypeStatut statut) {
        this.statut = statut;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public ProfilAgriculteur getProfilAgriculteur() {
        return profilAgriculteur;
    }
    
    public void setProfilAgriculteur(ProfilAgriculteur profilAgriculteur) {
        this.profilAgriculteur = profilAgriculteur;
    }
    
    public ProfilTechnicien getProfilTechnicien() {
        return profilTechnicien;
    }
    
    public void setProfilTechnicien(ProfilTechnicien profilTechnicien) {
        this.profilTechnicien = profilTechnicien;
    }
}
