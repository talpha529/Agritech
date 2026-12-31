
package sn.ugb.agritech_backend.site;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sites")
public class SiteController {

    private final SiteService siteService;

    public SiteController(SiteService siteService) {
        this.siteService = siteService;
    }

    // Consulter tous les sites
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN')")
    public ResponseEntity<List<SiteDTO>> listerSites() {

        return ResponseEntity.ok(siteService.listerSites());
    }

    // Consulter un site par son identifiant
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN')")
    public ResponseEntity<SiteDTO> consulterSite(
            @PathVariable Long id) {

        return ResponseEntity.ok(siteService.consulterSite(id));
    }

    // Créer un site
    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<SiteDTO> creerSite(
            @Valid @RequestBody SiteDTO dto) {

        SiteDTO site = siteService.creerSite(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(site);
    }

    // Modifier un site
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<SiteDTO> modifierSite(
            @PathVariable Long id,
            @Valid @RequestBody SiteDTO dto) {

        return ResponseEntity.ok(
            siteService.modifierSite(id, dto)
        );
    }
    // Désactiver un site
    @PatchMapping("/{id}/desactivation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public void desactiverSite(
            @PathVariable Long id) {

        siteService.desactiverSite(id);
    }
}
