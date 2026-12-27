
package sn.ugb.agritech_backend.authentification;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/authentification")
public class AuthentificationController {

    private final AuthentificationService authentificationService;
    private final ReinitialisationMotDePasseService reinitialisationMotDePasseService;

    public AuthentificationController(
        AuthentificationService authentificationService,
        ReinitialisationMotDePasseService reinitialisationMotDePasseService
    ) {
        this.authentificationService = authentificationService;
        this.reinitialisationMotDePasseService = reinitialisationMotDePasseService;
    }

    // Première étape : connexion avec email et mot de passe
    @PostMapping("/connexion")
    public ResponseEntity<AuthentificationChallengeReponse> connecter(
        @Valid @RequestBody AuthentificationRequest request,
        HttpServletRequest requete
    ) {

        String adresseIp = requete.getRemoteAddr();

        AuthentificationChallengeReponse reponse =
            authentificationService.authentifier(request, adresseIp);

        return ResponseEntity.ok(reponse);
    }

    // Deuxième étape : validation du code OTP
    @PostMapping("/verifier-otp")
    public ResponseEntity<AuthentificationService.AuthentificationReponse>
        verifierOtp(
            @Valid @RequestBody VerificationOtpRequest request,
            HttpServletRequest requete
        ) {

        String adresseIp = requete.getRemoteAddr();

        AuthentificationService.AuthentificationReponse reponse =
            authentificationService.verifierOtp(request, adresseIp);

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

    // Demande de réinitialisation de mot de passe (réponse toujours neutre)
    @PostMapping("/mot-de-passe-oublie")
    public ResponseEntity<Map<String, String>> motDePasseOublie(
        @Valid @RequestBody MotDePasseOublieRequest request,
        HttpServletRequest requete
    ) {

        String message = reinitialisationMotDePasseService
            .demanderReinitialisation(request.getEmail(), requete.getRemoteAddr());

        return ResponseEntity.ok(Map.of("message", message));
    }
}
