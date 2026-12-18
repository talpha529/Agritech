
package sn.ugb.agritech_backend.role;

public record RoleReponse(
    Long idRole,
    String nomRole,
    String description
) {

    public static RoleReponse depuis(Role role) {
        return new RoleReponse(
            role.getIdRole(),
            role.getNomRole(),
            role.getDescription()
        );
    }
}
