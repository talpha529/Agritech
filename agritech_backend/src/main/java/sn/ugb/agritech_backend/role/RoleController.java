
package sn.ugb.agritech_backend.role;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    // GET : Lister tous les rôles
    @GetMapping
    public ResponseEntity<List<RoleReponse>> listerRoles() {

        List<RoleReponse> roles = roleService.listerRoles()
            .stream()
            .map(RoleReponse::depuis)
            .toList();

        return ResponseEntity.ok(roles);
    }

    // GET : Rechercher un rôle par ID
    @GetMapping("/{id}")
    public ResponseEntity<RoleReponse> rechercherParId(
            @PathVariable Long id) {

        Role role = roleService.rechercherParId(id);

        return ResponseEntity.ok(RoleReponse.depuis(role));
    }

    // GET : Rechercher un rôle par nom
    @GetMapping("/nom/{nomRole}")
    public ResponseEntity<RoleReponse> rechercherParNom(
            @PathVariable String nomRole) {

        Role role = roleService.rechercherParNom(nomRole);

        return ResponseEntity.ok(RoleReponse.depuis(role));
    }
}
