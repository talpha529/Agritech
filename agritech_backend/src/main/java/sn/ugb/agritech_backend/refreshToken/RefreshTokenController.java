
package sn.ugb.agritech_backend.refreshToken;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/refresh-tokens")
public class RefreshTokenController {

    private final RefreshTokenService refreshTokenService;

    public RefreshTokenController(
        RefreshTokenService refreshTokenService
    ) {
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/generer")
    public ResponseEntity<Map<String, String>> genererToken(
        @Valid @RequestBody RefreshTokenCreationRequest request
    ) {

        String token = refreshTokenService.genererToken(
            request.getIdUtilisateur()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                "message", "Refresh token généré avec succès",
                "token", token
            )
        );
    }

    @PostMapping("/verifier/{idUtilisateur}")
    public ResponseEntity<Map<String, Object>> verifierToken(
        @PathVariable Long idUtilisateur,
        @RequestBody RefreshTokenRevoquerRequest request
    ) {

        boolean valide = refreshTokenService.verifierToken(
            idUtilisateur,
            request.getToken()
        );

        if (!valide) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of(
                    "valide", false,
                    "message", "Token invalide, expiré ou révoqué"
                )
            );
        }

        return ResponseEntity.ok(
            Map.of(
                "valide", true,
                "message", "Refresh token valide"
            )
        );
    }

    @PostMapping("/revoquer/{idUtilisateur}")
    public ResponseEntity<Map<String, String>> revoquerToken(
        @PathVariable Long idUtilisateur,
        @Valid @RequestBody RefreshTokenRevoquerRequest request
    ) {

        refreshTokenService.revoquerToken(
            idUtilisateur,
            request.getToken()
        );

        return ResponseEntity.ok(
            Map.of("message", "Refresh token révoqué avec succès")
        );
    }
}
