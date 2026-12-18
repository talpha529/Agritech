
package sn.ugb.agritech_backend.role;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long idRole;

    @Column(name = "nom_role", nullable = false, unique = true, length = 30)
    private String nomRole;

    @Column(name = "description", length = 255)
    private String description;

    public Role() {
    }

    public Role(String nomRole, String description) {
        this.nomRole = nomRole;
        this.description = description;
    }

    public Long getIdRole() {
        return idRole;
    }

    public void setIdRole(Long idRole) {
        this.idRole = idRole;
    }

    public String getNomRole() {
        return nomRole;
    }

    public void setNomRole(String nomRole) {
        this.nomRole = nomRole;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
