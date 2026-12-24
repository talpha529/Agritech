
package sn.ugb.agritech_backend.refreshToken;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.List;

import org.springframework.http.HttpStatus;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UtilisateurRepository utilisateurRepository;
    
    private final SecureRandom generateur = new SecureRandom();
    private final PasswordEncoder encodeur;

    public RefreshTokenService(
        RefreshTokenRepository refreshTokenRepository,
        UtilisateurRepository utilisateurRepository,
        PasswordEncoder encodeur
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.encodeur = encodeur;
    }

    @Transactional
    public String genererToken(Long idUtilisateur) {

        Utilisateur utilisateur = utilisateurRepository
            .findById(idUtilisateur)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Utilisateur introuvable"
            ));

        byte[] aleatoire = new byte[32];
        generateur.nextBytes(aleatoire);

        String tokenClair = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(aleatoire);

        String tokenHash = encodeur.encode(tokenClair);

        RefreshToken token = new RefreshToken(
            tokenHash,
            OffsetDateTime.now().plusDays(7),
            utilisateur
        );

        refreshTokenRepository.save(token);

        return tokenClair;
    }

    @Transactional(readOnly = true)
    public boolean verifierToken(Long idUtilisateur, String tokenClair) {

        if (tokenClair == null || tokenClair.isBlank()) {
            return false;
        }

        List<RefreshToken> tokens =
            refreshTokenRepository.findTokensActifs(idUtilisateur);

        OffsetDateTime maintenant = OffsetDateTime.now();

        for (RefreshToken token : tokens) {

            if (token.getDateExpiration().isAfter(maintenant)
                && encodeur.matches(tokenClair, token.getTokenHash())) {
                return true;
            }
        }

        return false;
    }

    @Transactional
    public void revoquerToken(Long idUtilisateur, String tokenClair) {

        if (tokenClair == null || tokenClair.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Token obligatoire"
            );
        }

        List<RefreshToken> tokens =
            refreshTokenRepository.findTokensActifs(idUtilisateur);

        for (RefreshToken token : tokens) {

            if (encodeur.matches(tokenClair, token.getTokenHash())) {

                token.setRevoque(true);
                refreshTokenRepository.save(token);
                return;
            }
        }

        throw new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Token introuvable ou déjà révoqué"
        );
    }
}
