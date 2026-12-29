
package sn.ugb.agritech_backend.culture;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cultures")
public class CultureController {

    private final CultureService cultureService;

    public CultureController(CultureService cultureService) {
        this.cultureService = cultureService;
    }

    // Consulter toutes les cultures
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN')")
    public List<CultureDTO> listerCultures() {

        return cultureService.listerCultures();
    }

    // Consulter les cultures actives
    @GetMapping("/actives")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN')")
    public List<CultureDTO> listerCulturesActives() {

        return cultureService.listerCulturesActives();
    }

    // Rechercher les variétés d'une culture
    @GetMapping("/recherche")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN')")
    public List<CultureDTO> rechercherParNom(
            @RequestParam String nom) {

        return cultureService.rechercherParNom(nom);
    }

    // Consulter une culture
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN')")
    public CultureDTO consulterCulture(@PathVariable Long id) {

        return cultureService.consulterCulture(id);
    }

    // Créer une culture ou une variété
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public CultureDTO creerCulture(
            @Valid @RequestBody CultureDTO dto) {

        return cultureService.creerCulture(dto);
    }

    // Modifier une culture ou une variété
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public CultureDTO modifierCulture(
            @PathVariable Long id,
            @Valid @RequestBody CultureDTO dto) {

        return cultureService.modifierCulture(id, dto);
    }

    // Désactiver une culture ou une variété
    @PatchMapping("/{id}/desactivation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public void desactiverCulture(@PathVariable Long id) {

        cultureService.desactiverCulture(id);
    }
}
