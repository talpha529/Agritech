
package sn.ugb.agritech_backend.utilisateur;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    // Injection du service par constructeur
    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    // 1. Lister tous les utilisateurs
    @GetMapping
    public ResponseEntity<List<UtilisateurReponse>> listerUtilisateurs() {

        List<UtilisateurReponse> utilisateurs =
            utilisateurService.listerUtilisateurs()
                .stream()
                .map(UtilisateurReponse::depuis)
                .toList();

        return ResponseEntity.ok(utilisateurs);
    }

    // 2. Rechercher un utilisateur par son identifiant
    @GetMapping("/{id}")
    public ResponseEntity<UtilisateurReponse> rechercherParId(
            @PathVariable Long id) {

        Utilisateur utilisateur = utilisateurService.rechercherParId(id);

        return ResponseEntity.ok(UtilisateurReponse.depuis(utilisateur));
    }

    // 3. Rechercher un utilisateur par son email
    @GetMapping("/email/{email}")
    public ResponseEntity<UtilisateurReponse> rechercherParEmail(
            @PathVariable String email) {

        Utilisateur utilisateur =
            utilisateurService.rechercherParEmail(email);

        return ResponseEntity.ok(UtilisateurReponse.depuis(utilisateur));
    }

    // 4. Modifier les informations d'un utilisateur
    @PutMapping("/{id}")
    public ResponseEntity<UtilisateurReponse> modifierUtilisateur(
            @PathVariable Long id,
            @Valid @RequestBody UtilisateurModificationRequest informations) {

        Utilisateur utilisateur =
            utilisateurService.modifierUtilisateur(id, informations);

        return ResponseEntity.ok(UtilisateurReponse.depuis(utilisateur));
    }

    // 5. Désactiver un utilisateur
    @PatchMapping("/{id}/desactiver")
    public ResponseEntity<UtilisateurReponse> desactiverUtilisateur(
            @PathVariable Long id) {

        Utilisateur utilisateur =
            utilisateurService.desactiverUtilisateur(id);

        return ResponseEntity.ok(UtilisateurReponse.depuis(utilisateur));
    }
}
