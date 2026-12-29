
package sn.ugb.agritech_backend.parcelle;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parcelles")
public class ParcelleController {

    private final ParcelleService parcelleService;

    public ParcelleController(ParcelleService parcelleService) {
        this.parcelleService = parcelleService;
    }

    // =====================================================
    // CONSULTATION DES PARCELLES
    // =====================================================

    // Consulter toutes les parcelles accessibles
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN', 'AGRICULTEUR')")
    public ResponseEntity<List<ParcelleDTO>> obtenirToutesLesParcelles(
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                parcelleService.obtenirToutesLesParcelles(
                        obtenirIdUtilisateur(jwt),
                        obtenirRole(jwt)
                )
        );
    }

    // Consulter les parcelles accessibles d'un site
    @GetMapping("/site/{idSite}")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN', 'AGRICULTEUR')")
    public ResponseEntity<List<ParcelleDTO>> obtenirParcellesParSite(
            @PathVariable Long idSite,
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                parcelleService.obtenirParcellesParSite(
                        idSite,
                        obtenirIdUtilisateur(jwt),
                        obtenirRole(jwt)
                )
        );
    }

    // Consulter une parcelle accessible
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATEUR', 'TECHNICIEN', 'AGRICULTEUR')")
    public ResponseEntity<ParcelleDTO> obtenirParcelle(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        return ResponseEntity.ok(
                parcelleService.obtenirParcelleAccessible(
                        id,
                        obtenirIdUtilisateur(jwt),
                        obtenirRole(jwt)
                )
        );
    }

    // =====================================================
    // CREATION ET MODIFICATION
    // =====================================================

    // Créer une parcelle
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ParcelleDTO creerParcelle(
            @Valid @RequestBody ParcelleDTO dto) {

        return parcelleService.creerParcelle(dto);
    }

    // Modifier une parcelle
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ParcelleDTO modifierParcelle(
            @PathVariable Long id,
            @Valid @RequestBody ParcelleDTO dto) {

        return parcelleService.modifierParcelle(id, dto);
    }

    // Désactiver une parcelle
    @PatchMapping("/{id}/desactivation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public void desactiverParcelle(
            @PathVariable Long id) {

        parcelleService.desactiverParcelle(id);
    }

    // =====================================================
    // INFORMATIONS DE L'UTILISATEUR CONNECTE
    // =====================================================

    // Récupérer l'identifiant depuis le JWT
    private Long obtenirIdUtilisateur(Jwt jwt) {

        Object id = jwt.getClaims().get("idUtilisateur");

        if (!(id instanceof Number)) {
            throw new IllegalStateException(
                    "Identifiant utilisateur absent du JWT"
            );
        }

        return ((Number) id).longValue();
    }

    // Récupérer le rôle depuis le JWT
    private String obtenirRole(Jwt jwt) {
        return jwt.getClaimAsString("role");
    }
}
