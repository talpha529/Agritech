
package sn.ugb.agritech_backend.invitation;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invitations")
public class InvitationController {

    private final InvitationService invitationService;

    public InvitationController(
            InvitationService invitationService) {
        this.invitationService = invitationService;
    }

    @GetMapping("/verifier")
    public ResponseEntity<VerificationInvitationResponse>
            verifierInvitation(@RequestParam String token) {

        try {
            invitationService.verifierInvitation(token);

            return ResponseEntity.ok(
                    new VerificationInvitationResponse(
                            true,
                            "Invitation valide. Vous pouvez définir votre mot de passe."
                    )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                    new VerificationInvitationResponse(
                            false,
                            e.getMessage()
                    )
            );
        }
    }

    @PostMapping("/definir-mot-de-passe")
    public ResponseEntity<String> definirMotDePasse(
            @Valid @RequestBody DefinirMotDePasseRequest requete) {

        try {
            invitationService.definirMotDePasse(
                    requete.getToken(),
                    requete.getNouveauMotDePasse()
            );

            return ResponseEntity.ok(
                    "Votre mot de passe a été défini avec succès."
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
