
package sn.ugb.agritech_backend.authentification;

import java.time.Instant;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final long dureeExpiration;

    public JwtService(
        @Value("${application.security.jwt.secret}") String cleSecrete,
        @Value("${application.security.jwt.expiration}") long dureeExpiration
    ) {

        byte[] cleDecodee = Base64.getDecoder().decode(cleSecrete);

        SecretKey cle = new SecretKeySpec(
            cleDecodee,
            "HmacSHA256"
        );

        this.jwtEncoder = new NimbusJwtEncoder(
            new ImmutableSecret<>(cle)
        );

        this.dureeExpiration = dureeExpiration;
    }

    // Génération du véritable token d'accès
    public String genererToken(Utilisateur utilisateur) {

        Instant maintenant = Instant.now();

        String nomRole = utilisateur.getRole().getNomRole();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("AgriDecision")
            .issuedAt(maintenant)
            .expiresAt(maintenant.plusMillis(dureeExpiration))
            .subject(utilisateur.getEmail())
            .claim("idUtilisateur", utilisateur.getIdUtilisateur())
            .claim("role", nomRole)
            .claim("purpose", "ACCESS")
            .build();

        return encoderToken(claims);
    }

    // Génération du token temporaire pour la vérification OTP
    public String genererTokenOtp(Utilisateur utilisateur) {

        Instant maintenant = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("AgriDecision")
            .issuedAt(maintenant)
            .expiresAt(maintenant.plusSeconds(300))
            .subject(utilisateur.getEmail())
            .claim("idUtilisateur", utilisateur.getIdUtilisateur())
            .claim("purpose", "OTP")
            .build();

        return encoderToken(claims);
    }

    private String encoderToken(JwtClaimsSet claims) {

        JwsHeader entete = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(
            JwtEncoderParameters.from(entete, claims)
        ).getTokenValue();
    }
}
