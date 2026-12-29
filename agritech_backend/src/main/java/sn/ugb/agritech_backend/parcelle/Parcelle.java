
package sn.ugb.agritech_backend.parcelle;

import java.time.OffsetDateTime;

import org.locationtech.jts.geom.Polygon;

import jakarta.persistence.*;
import sn.ugb.agritech_backend.site.Site;

@Entity
@Table(name = "parcelles")
public class Parcelle {

    public enum TypeStatutParcelle {
        ACTIVE,
        INACTIVE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idParcelle;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 500)
    private String description;

    // Superficie exprimée en hectares
    @Column(nullable = false)
    private Double superficie;

    // Contour géographique en EPSG:4326
    @Column(columnDefinition = "geometry(Polygon,4326)")
    private Polygon geometrie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeStatutParcelle statut;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime dateCreation;

    // Plusieurs parcelles peuvent appartenir à un même site
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_site", nullable = false)
    private Site site;

    @PrePersist
    protected void avantEnregistrement() {

        if (dateCreation == null) {
            dateCreation = OffsetDateTime.now();
        }

        if (statut == null) {
            statut = TypeStatutParcelle.ACTIVE;
        }
    }

    // Getters et setters

    public Long getIdParcelle() {
        return idParcelle;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getSuperficie() {
        return superficie;
    }

    public void setSuperficie(Double superficie) {
        this.superficie = superficie;
    }

    public Polygon getGeometrie() {
        return geometrie;
    }

    public void setGeometrie(Polygon geometrie) {
        this.geometrie = geometrie;
    }

    public TypeStatutParcelle getStatut() {
        return statut;
    }

    public void setStatut(TypeStatutParcelle statut) {
        this.statut = statut;
    }

    public OffsetDateTime getDateCreation() {
        return dateCreation;
    }

    public Site getSite() {
        return site;
    }

    public void setSite(Site site) {
        this.site = site;
    }
}
