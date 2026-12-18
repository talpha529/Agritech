
package sn.ugb.agritech_backend.profilTechnicien;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/profils-techniciens")
public class ProfilTechnicienController {

    private final ProfilTechnicienService service;

    public ProfilTechnicienController(ProfilTechnicienService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ProfilTechnicienReponse>> lister() {
        return ResponseEntity.ok(service.lister());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfilTechnicienReponse> rechercherParId(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.rechercherParId(id));
    }

    @GetMapping("/utilisateur/{idUtilisateur}")
    public ResponseEntity<ProfilTechnicienReponse> rechercherParUtilisateur(
            @PathVariable Long idUtilisateur) {
        return ResponseEntity.ok(
            service.rechercherParUtilisateur(idUtilisateur)
        );
    }

    @PostMapping
    public ResponseEntity<ProfilTechnicienReponse> creer(
            @Valid @RequestBody ProfilTechnicienCreationRequest demande) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(service.creer(demande));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProfilTechnicienReponse> modifier(
            @PathVariable Long id,
            @RequestBody ProfilTechnicienModificationRequest demande) {
        return ResponseEntity.ok(service.modifier(id, demande));
    }
}
