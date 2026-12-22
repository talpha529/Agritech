
package sn.ugb.agritech_backend.historiqueConnexion;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/historiques-connexions")
public class HistoriqueConnexionController {

    private final HistoriqueConnexionService historiqueService;

    public HistoriqueConnexionController(
        HistoriqueConnexionService historiqueService
    ) {
        this.historiqueService = historiqueService;
    }

    @PostMapping
    public ResponseEntity<HistoriqueConnexionReponse> enregistrer(
        @Valid @RequestBody HistoriqueConnexionCreationRequest request
    ) {

        HistoriqueConnexionReponse reponse =
            historiqueService.enregistrer(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(reponse);
    }

    @GetMapping
    public ResponseEntity<List<HistoriqueConnexionReponse>> listerTous() {

        return ResponseEntity.ok(historiqueService.listerTous());
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistoriqueConnexionReponse> rechercherParId(
        @PathVariable Long id
    ) {

        return ResponseEntity.ok(
            historiqueService.rechercherParId(id)
        );
    }

    @GetMapping("/utilisateur/{idUtilisateur}")
    public ResponseEntity<List<HistoriqueConnexionReponse>>
        rechercherParUtilisateur(
            @PathVariable Long idUtilisateur
        ) {

        return ResponseEntity.ok(
            historiqueService.rechercherParUtilisateur(idUtilisateur)
        );
    }
}
