
package sn.ugb.agritech_backend.suiviAgriculteur;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suivis-agriculteurs")
@PreAuthorize("hasRole('ADMINISTRATEUR')")
public class SuiviAgriculteurController {

    private final SuiviAgriculteurService suiviService;

    public SuiviAgriculteurController(
            SuiviAgriculteurService suiviService) {

        this.suiviService = suiviService;
    }

    // Créer un suivi
    @PostMapping
    public ResponseEntity<SuiviAgriculteurDTO> creerSuivi(
            @Valid @RequestBody SuiviAgriculteurDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(suiviService.creerSuivi(dto));
    }

    // Obtenir tous les suivis
    @GetMapping
    public ResponseEntity<List<SuiviAgriculteurDTO>> obtenirTousLesSuivis() {

        return ResponseEntity.ok(
                suiviService.obtenirTousLesSuivis()
        );
    }

    // Obtenir un suivi
    @GetMapping("/{id}")
    public ResponseEntity<SuiviAgriculteurDTO> obtenirSuivi(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                suiviService.obtenirSuivi(id)
        );
    }

    // Obtenir les suivis d'un technicien
    @GetMapping("/technicien/{idTechnicien}")
    public ResponseEntity<List<SuiviAgriculteurDTO>>
            obtenirSuivisTechnicien(
                    @PathVariable Long idTechnicien) {

        return ResponseEntity.ok(
                suiviService.obtenirSuivisTechnicien(idTechnicien)
        );
    }

    // Obtenir les suivis d'un agriculteur
    @GetMapping("/agriculteur/{idAgriculteur}")
    public ResponseEntity<List<SuiviAgriculteurDTO>>
            obtenirSuivisAgriculteur(
                    @PathVariable Long idAgriculteur) {

        return ResponseEntity.ok(
                suiviService.obtenirSuivisAgriculteur(idAgriculteur)
        );
    }

    // Obtenir les suivis selon leur statut
    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<SuiviAgriculteurDTO>>
            obtenirSuivisParStatut(
                    @PathVariable SuiviAgriculteur.TypeStatut statut) {

        return ResponseEntity.ok(
                suiviService.obtenirSuivisParStatut(statut)
        );
    }

    // Modifier un suivi
    @PutMapping("/{id}")
    public ResponseEntity<SuiviAgriculteurDTO> modifierSuivi(
            @PathVariable Long id,
            @Valid @RequestBody SuiviAgriculteurDTO dto) {

        return ResponseEntity.ok(
                suiviService.modifierSuivi(id, dto)
        );
    }

    // Terminer un suivi
    @PatchMapping("/{id}/terminer")
    public ResponseEntity<SuiviAgriculteurDTO> terminerSuivi(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                suiviService.terminerSuivi(id)
        );
    }

    // Annuler un suivi
    @PatchMapping("/{id}/annulation")
    public ResponseEntity<SuiviAgriculteurDTO> annulerSuivi(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                suiviService.annulerSuivi(id)
        );
    }
}
