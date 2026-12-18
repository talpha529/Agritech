
package sn.ugb.agritech_backend.role;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    // Lister tous les rôles
    @Transactional(readOnly = true)
    public List<Role> listerRoles() {
        return roleRepository.findAll();
    }

    // Rechercher un rôle par son identifiant
    @Transactional(readOnly = true)
    public Role rechercherParId(Long id) {
        return roleRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Rôle introuvable avec l'identifiant : " + id
            ));
    }

    // Rechercher un rôle par son nom
    @Transactional(readOnly = true)
    public Role rechercherParNom(String nomRole) {
        return roleRepository.findByNomRole(nomRole)
            .orElseThrow(() -> new IllegalArgumentException(
                "Aucun rôle trouvé avec le nom : " + nomRole
            ));
    }
}
