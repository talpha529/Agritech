
package sn.ugb.agritech_backend.profilAgriculteur;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/profils-agriculteurs")
public class ProfilAgriculteurController {

    private final ProfilAgriculteurService service;

    public ProfilAgriculteurController(
            ProfilAgriculteurService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ProfilAgriculteurReponse>> lister() {
        return ResponseEntity.ok(service.lister());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfilAgriculteurReponse> rechercherParId(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.rechercherParId(id));
    }

    @GetMapping("/utilisateur/{idUtilisateur}")
    public ResponseEntity<ProfilAgriculteurReponse> rechercherParUtilisateur(
            @PathVariable Long idUtilisateur) {
        return ResponseEntity.ok(
            service.rechercherParUtilisateur(idUtilisateur)
        );
    }

    @PostMapping
    public ResponseEntity<ProfilAgriculteurReponse> creer(
            @Valid @RequestBody ProfilAgriculteurCreationRequest demande) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.creer(demande));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfilAgriculteurReponse> modifier(
            @PathVariable Long id,
            @RequestBody ProfilAgriculteurModificationRequest demande) {
        return ResponseEntity.ok(service.modifier(id, demande));
    }
}
