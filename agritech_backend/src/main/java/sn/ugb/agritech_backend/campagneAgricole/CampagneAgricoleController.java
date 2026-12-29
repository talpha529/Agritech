
package sn.ugb.agritech_backend.campagneAgricole;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campagnes")
public class CampagneAgricoleController {

    private final CampagneAgricoleService campagneService;

    public CampagneAgricoleController(
            CampagneAgricoleService campagneService) {
        this.campagneService = campagneService;
    }

    // Création d'une campagne
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<CampagneAgricoleDTO> creerCampagne(
            @Valid @RequestBody CampagneAgricoleDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(campagneService.creerCampagne(dto));
    }

    // Récupération de toutes les campagnes
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN')")
    public ResponseEntity<List<CampagneAgricoleDTO>> obtenirToutesLesCampagnes() {

        return ResponseEntity.ok(
                campagneService.obtenirToutesLesCampagnes()
        );
    }

    // Récupération d'une campagne
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN')")
    public ResponseEntity<CampagneAgricoleDTO> obtenirCampagne(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                campagneService.obtenirCampagne(id)
        );
    }

    // Récupération des campagnes d'un site
    @GetMapping("/site/{idSite}")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN')")
    public ResponseEntity<List<CampagneAgricoleDTO>> obtenirCampagnesParSite(
            @PathVariable Long idSite) {

        return ResponseEntity.ok(
                campagneService.obtenirCampagnesParSite(idSite)
        );
    }

    // Récupération des campagnes d'une culture
    @GetMapping("/culture/{idCulture}")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN')")
    public ResponseEntity<List<CampagneAgricoleDTO>> obtenirCampagnesParCulture(
            @PathVariable Long idCulture) {

        return ResponseEntity.ok(
                campagneService.obtenirCampagnesParCulture(idCulture)
        );
    }

    // Modification d'une campagne
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<CampagneAgricoleDTO> modifierCampagne(
            @PathVariable Long id,
            @Valid @RequestBody CampagneAgricoleDTO dto) {

        return ResponseEntity.ok(
                campagneService.modifierCampagne(id, dto)
        );
    }

    // Modification du statut
    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<CampagneAgricoleDTO> modifierStatut(
            @PathVariable Long id,
            @RequestBody CampagneAgricole.TypeStatut statut) {

        return ResponseEntity.ok(
                campagneService.modifierStatut(id, statut)
        );
    }

    // Annulation d'une campagne
    @PatchMapping("/{id}/annulation")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<CampagneAgricoleDTO> annulerCampagne(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                campagneService.annulerCampagne(id)
        );
    }
}
