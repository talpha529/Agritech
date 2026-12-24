
package sn.ugb.agritech_backend.utilisateur;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    // 1. Lister tous les utilisateurs : administrateur uniquement
    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<List<UtilisateurReponse>> listerUtilisateurs() {

        List<UtilisateurReponse> utilisateurs =
            utilisateurService.listerUtilisateurs()
                .stream()
                .map(UtilisateurReponse::depuis)
                .toList();

        return ResponseEntity.ok(utilisateurs);
    }

    // 2. Rechercher un utilisateur : administrateur ou propriétaire du compte
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR') or authentication.principal.claims['idUtilisateur'].toString() == #id.toString()")
    public ResponseEntity<UtilisateurReponse> rechercherParId(
            @PathVariable Long id) {

        Utilisateur utilisateur = utilisateurService.rechercherParId(id);

        return ResponseEntity.ok(UtilisateurReponse.depuis(utilisateur));
    }

    // 3. Rechercher par email : administrateur uniquement
    @GetMapping("/email/{email}")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<UtilisateurReponse> rechercherParEmail(
            @PathVariable String email) {

        Utilisateur utilisateur =
            utilisateurService.rechercherParEmail(email);

        return ResponseEntity.ok(UtilisateurReponse.depuis(utilisateur));
    }

    // 4. Modifier : administrateur ou propriétaire du compte
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRATEUR') or authentication.principal.claims['idUtilisateur'].toString() == #id.toString()")
    public ResponseEntity<UtilisateurReponse> modifierUtilisateur(
            @PathVariable Long id,
            @Valid @RequestBody UtilisateurModificationRequest informations) {

        Utilisateur utilisateur =
            utilisateurService.modifierUtilisateur(id, informations);

        return ResponseEntity.ok(UtilisateurReponse.depuis(utilisateur));
    }

    // 5. Désactiver : administrateur uniquement
    @PatchMapping("/{id}/desactiver")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<UtilisateurReponse> desactiverUtilisateur(
            @PathVariable Long id) {

        Utilisateur utilisateur =
            utilisateurService.desactiverUtilisateur(id);

        return ResponseEntity.ok(UtilisateurReponse.depuis(utilisateur));
    }

    // 6. Création par administrateur
    @PostMapping("/admin")
    @PreAuthorize("hasRole('ADMINISTRATEUR')")
    public ResponseEntity<UtilisateurReponse> creerUtilisateurParAdmin(
            @Valid @RequestBody UtilisateurCreationRequest request) {

        Utilisateur utilisateur =
            utilisateurService.creerUtilisateurParAdmin(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UtilisateurReponse.depuis(utilisateur));
    }

    // 7. Inscription personnelle : accessible sans authentification
    @PostMapping("/inscription")
    public ResponseEntity<UtilisateurReponse> inscrireAgriculteur(
            @Valid @RequestBody UtilisateurCreationRequest request) {

        Utilisateur utilisateur =
            utilisateurService.inscrireAgriculteur(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UtilisateurReponse.depuis(utilisateur));
    }
}
