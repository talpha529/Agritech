
package sn.ugb.agritech_backend.affectationParcelle;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/affectations-parcelles")
@PreAuthorize("hasRole('ADMINISTRATEUR')")
public class AffectationParcelleController {

    private final AffectationParcelleService affectationService;

    public AffectationParcelleController(
            AffectationParcelleService affectationService) {

        this.affectationService = affectationService;
    }

    // Création d'une affectation
    @PostMapping
    public ResponseEntity<AffectationParcelleDTO> creerAffectation(
            @Valid @RequestBody AffectationParcelleDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(affectationService.creerAffectation(dto));
    }

    // Liste de toutes les affectations
    @GetMapping
    public ResponseEntity<List<AffectationParcelleDTO>>
            obtenirToutesLesAffectations() {

        return ResponseEntity.ok(
                affectationService.obtenirToutesLesAffectations()
        );
    }

    // Consultation d'une affectation
    @GetMapping("/{id}")
    public ResponseEntity<AffectationParcelleDTO> obtenirAffectation(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                affectationService.obtenirAffectation(id)
        );
    }

    // Affectations d'une parcelle
    @GetMapping("/parcelle/{idParcelle}")
    public ResponseEntity<List<AffectationParcelleDTO>>
            obtenirParcellesAffectees(
                    @PathVariable Long idParcelle) {

        return ResponseEntity.ok(
                affectationService.obtenirParcellesAffectees(idParcelle)
        );
    }

    // Affectations d'un agriculteur
    @GetMapping("/agriculteur/{idAgriculteur}")
    public ResponseEntity<List<AffectationParcelleDTO>>
            obtenirAffectationsAgriculteur(
                    @PathVariable Long idAgriculteur) {

        return ResponseEntity.ok(
                affectationService.obtenirAffectationsAgriculteur(
                        idAgriculteur
                )
        );
    }

    // Affectations d'une campagne
    @GetMapping("/campagne/{idCampagne}")
    public ResponseEntity<List<AffectationParcelleDTO>>
            obtenirAffectationsCampagne(
                    @PathVariable Long idCampagne) {

        return ResponseEntity.ok(
                affectationService.obtenirAffectationsCampagne(idCampagne)
        );
    }

    // Modification d'une affectation
    @PutMapping("/{id}")
    public ResponseEntity<AffectationParcelleDTO> modifierAffectation(
            @PathVariable Long id,
            @Valid @RequestBody AffectationParcelleDTO dto) {

        return ResponseEntity.ok(
                affectationService.modifierAffectation(id, dto)
        );
    }

    // Terminer une affectation
    @PatchMapping("/{id}/terminer")
    public ResponseEntity<AffectationParcelleDTO> terminerAffectation(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                affectationService.terminerAffectation(id)
        );
    }

    // Annuler une affectation
    @PatchMapping("/{id}/annulation")
    public ResponseEntity<AffectationParcelleDTO> annulerAffectation(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                affectationService.annulerAffectation(id)
        );
    }
}
