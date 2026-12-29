
package sn.ugb.agritech_backend.site;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;

import jakarta.persistence.*;

import sn.ugb.agritech_backend.parcelle.Parcelle;

@Entity
@Table(
    name = "sites",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_site_code",
            columnNames = "code"
        )
    }
)
public class Site {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSite;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 30)
    private String code;

    @Column(length = 500)
    private String description;

    @Column(
        name = "position_geographique",
        columnDefinition = "geometry(Point,4326)"
    )
    private Point positionGeographique;

    @Column(
        name = "geometrie",
        columnDefinition = "geometry(Polygon,4326)"
    )
    private Polygon geometrie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeStatut statut;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime dateCreation;

    @OneToMany(mappedBy = "site", fetch = FetchType.LAZY)
    private Set<Parcelle> parcelles = new HashSet<>();

    public enum TypeStatut {
        ACTIF,
        INACTIF
    }

    public Site() {
    }

    @PrePersist
    public void initialiserDateCreation() {
        if (dateCreation == null) {
            dateCreation = OffsetDateTime.now();
        }

        if (statut == null) {
            statut = TypeStatut.ACTIF;
        }
    }

    public Long getIdSite() {
        return idSite;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Point getPositionGeographique() {
        return positionGeographique;
    }

    public void setPositionGeographique(Point positionGeographique) {
        this.positionGeographique = positionGeographique;
    }

    public Polygon getGeometrie() {
        return geometrie;
    }

    public void setGeometrie(Polygon geometrie) {
        this.geometrie = geometrie;
    }

    public TypeStatut getStatut() {
        return statut;
    }

    public void setStatut(TypeStatut statut) {
        this.statut = statut;
    }

    public OffsetDateTime getDateCreation() {
        return dateCreation;
    }

    public Set<Parcelle> getParcelles() {
        return parcelles;
    }
}
