
package sn.ugb.agritech_backend.otp;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/otp")
public class OtpController {

    private final OtpService otpService;

    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    @PostMapping("/generer")
    public ResponseEntity<Map<String, String>> genererOtp(
        @Valid @RequestBody OtpCreationRequest request
    ) {

        String code = otpService.genererOtp(request.getIdUtilisateur());

        return ResponseEntity.status(HttpStatus.CREATED).body(
            Map.of(
                "message", "Code OTP généré avec succès",
                "code", code
            )
        );
    }

    @PostMapping("/verifier/{idUtilisateur}")
    public ResponseEntity<Map<String, String>> verifierOtp(
        @PathVariable Long idUtilisateur,
        @RequestBody Map<String, String> request
    ) {

        String code = request.get("code");

        otpService.verifierOtp(idUtilisateur, code);

        return ResponseEntity.ok(
            Map.of("message", "Code OTP vérifié avec succès")
        );
    }
}

