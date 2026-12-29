
package sn.ugb.agritech_backend.culture;

import java.time.OffsetDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "cultures")
public class Culture {

    public enum TypeStatutCulture {
        ACTIVE,
        INACTIVE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCulture;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 100)
    private String variete;

    @Column(length = 500)
    private String description;

    @Column
    private Integer dureeCycle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeStatutCulture statut;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime dateCreation;

    @PrePersist
    protected void avantEnregistrement() {

        if (dateCreation == null) {
            dateCreation = OffsetDateTime.now();
        }

        if (statut == null) {
            statut = TypeStatutCulture.ACTIVE;
        }
    }

    public Long getIdCulture() {
        return idCulture;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getVariete() {
        return variete;
    }

    public void setVariete(String variete) {
        this.variete = variete;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getDureeCycle() {
        return dureeCycle;
    }

    public void setDureeCycle(Integer dureeCycle) {
        this.dureeCycle = dureeCycle;
    }

    public TypeStatutCulture getStatut() {
        return statut;
    }

    public void setStatut(TypeStatutCulture statut) {
        this.statut = statut;
    }

    public OffsetDateTime getDateCreation() {
        return dateCreation;
    }
}
