
package sn.ugb.agritech_backend.authentification;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/authentification")
public class AuthentificationController {

    private final AuthentificationService authentificationService;

    public AuthentificationController(
        AuthentificationService authentificationService
    ) {
        this.authentificationService = authentificationService;
    }

    @PostMapping("/connexion")
    public ResponseEntity<AuthentificationService.AuthentificationReponse>
        connecter(
            @Valid @RequestBody AuthentificationRequest request,
            HttpServletRequest requete
        ) {

        String adresseIp = requete.getRemoteAddr();

        AuthentificationService.AuthentificationReponse reponse =
            authentificationService.authentifier(request, adresseIp);

        return ResponseEntity.ok(reponse);
    }
    
    @PostMapping("/renouveler")
    public ResponseEntity<AuthentificationService.AuthentificationReponse>
        renouveler(
            @Valid @RequestBody RenouvellementTokenRequest request
        ) {

        AuthentificationService.AuthentificationReponse reponse =
            authentificationService.renouvelerSession(request);

        return ResponseEntity.ok(reponse);
    }

    @PostMapping("/deconnexion")
    public ResponseEntity<String> deconnecter(
        @Valid @RequestBody RenouvellementTokenRequest request
    ) {

        authentificationService.deconnecter(request);

        return ResponseEntity.ok("Déconnexion réussie.");
    }

}
