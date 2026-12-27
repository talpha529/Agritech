
package sn.ugb.agritech_backend.authentification;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Qualifier;
import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;
import sn.ugb.agritech_backend.refreshToken.RefreshTokenService;
import sn.ugb.agritech_backend.historiqueConnexion.HistoriqueConnexionCreationRequest;
import sn.ugb.agritech_backend.historiqueConnexion.HistoriqueConnexionService;
import sn.ugb.agritech_backend.otp.OtpService;

@Service
public class AuthentificationService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtDecoder jwtDecoder;
    private final RefreshTokenService refreshTokenService;
    private final HistoriqueConnexionService historiqueService;
    private final OtpService otpService;

    public AuthentificationService(
        UtilisateurRepository utilisateurRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        @Qualifier("otpJwtDecoder") JwtDecoder jwtDecoder,
        RefreshTokenService refreshTokenService,
        HistoriqueConnexionService historiqueService,
        OtpService otpService
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtDecoder = jwtDecoder;
        this.refreshTokenService = refreshTokenService;
        this.historiqueService = historiqueService;
        this.otpService = otpService;
    }

    // Première étape : vérification de l'e-mail et du mot de passe
    public AuthentificationChallengeReponse authentifier(
        AuthentificationRequest request,
        String adresseIp
    ) {

        Utilisateur utilisateur = utilisateurRepository
            .trouverParEmailAvecRole(request.getEmail())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Email ou mot de passe incorrect."
            ));

        if (!passwordEncoder.matches(
            request.getMotDePasse(),
            utilisateur.getMotDePasse()
        )) {
            enregistrerHistorique(
                utilisateur,
                adresseIp,
                false,
                "Mot de passe incorrect."
            );

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Email ou mot de passe incorrect."
            );
        }

        if (utilisateur.getStatut() != Utilisateur.TypeStatut.ACTIF) {
            enregistrerHistorique(
                utilisateur,
                adresseIp,
                false,
                "Compte non actif."
            );

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Votre compte n'est pas actif."
            );
        }

        // Génération et envoi du code OTP
        otpService.genererOtp(utilisateur.getIdUtilisateur());

        // Création du jeton temporaire
        String tokenVerification = jwtService.genererTokenOtp(utilisateur);

        return new AuthentificationChallengeReponse(
            tokenVerification,
            "Un code de vérification a été envoyé par email.",
            300
        );
    }
    
    
    // Deuxième étape : vérification du code OTP
    @Transactional(noRollbackFor = ResponseStatusException.class)
public AuthentificationReponse verifierOtp(
    VerificationOtpRequest request,
    String adresseIp
) {

        Jwt jwt;

        try {
            jwt = jwtDecoder.decode(request.getTokenVerification());
        
        } catch (JwtException | IllegalArgumentException exception) {
        
            exception.printStackTrace();
        
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Jeton de vérification invalide ou expiré."
            );
        }

        // Vérifier la finalité du jeton
        String finalite = jwt.getClaimAsString("purpose");

        if (!"OTP".equals(finalite)) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Ce jeton n'est pas destiné à la vérification OTP."
            );
        }

        Object idClaim = jwt.getClaim("idUtilisateur");

        Long idUtilisateur = null;
        
        if (idClaim instanceof Number) {
            idUtilisateur = ((Number) idClaim).longValue();
        }
        if (idUtilisateur == null || jwt.getSubject() == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Jeton de vérification incomplet."
            );
        }

        Utilisateur utilisateur = utilisateurRepository
            .trouverParIdAvecRoleEtVerrou(idUtilisateur)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Utilisateur introuvable."
            ));

        // Vérifier la correspondance entre le jeton et l'utilisateur
        if (!utilisateur.getEmail().equals(jwt.getSubject())) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Jeton de vérification invalide."
            );
        }

        if (utilisateur.getStatut() != Utilisateur.TypeStatut.ACTIF) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Votre compte n'est pas actif."
            );
        }

        // Vérification du code à six chiffres
        otpService.verifierOtp(idUtilisateur, request.getCode());

        // L'authentification est considérée comme réussie après le OTP
        enregistrerHistorique(utilisateur, adresseIp, true, null);

        // Génération des vrais tokens de session
        String accessToken = jwtService.genererToken(utilisateur);

        String refreshToken = refreshTokenService.genererToken(
            utilisateur.getIdUtilisateur()
        );

        return new AuthentificationReponse(
            accessToken,
            refreshToken,
            utilisateur.getIdUtilisateur(),
            utilisateur.getNom(),
            utilisateur.getPrenom(),
            utilisateur.getEmail(),
            utilisateur.getRole().getNomRole()
        );
    }

    private void enregistrerHistorique(
        Utilisateur utilisateur,
        String adresseIp,
        boolean succes,
        String motif
    ) {

        HistoriqueConnexionCreationRequest historique =
            new HistoriqueConnexionCreationRequest();

        historique.setIdUtilisateur(utilisateur.getIdUtilisateur());
        historique.setAdresseIp(adresseIp);
        historique.setSucces(succes);
        historique.setMotifEchec(motif);

        historiqueService.enregistrer(historique);
    }

    public record AuthentificationReponse(
        String accessToken,
        String refreshToken,
        Long idUtilisateur,
        String nom,
        String prenom,
        String email,
        String role
    ) {
    }

    @Transactional
    public AuthentificationReponse renouvelerSession(
        RenouvellementTokenRequest request
    ) {

        Utilisateur utilisateur = utilisateurRepository
            .trouverParIdAvecRoleEtVerrou(request.getIdUtilisateur())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Utilisateur introuvable."
            ));

        if (utilisateur.getStatut() != Utilisateur.TypeStatut.ACTIF) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Ce compte n'est pas actif."
            );
        }

        boolean tokenValide = refreshTokenService.verifierToken(
            utilisateur.getIdUtilisateur(),
            request.getRefreshToken()
        );

        if (!tokenValide) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Refresh token invalide ou expiré."
            );
        }

        refreshTokenService.revoquerToken(
            utilisateur.getIdUtilisateur(),
            request.getRefreshToken()
        );

        String nouvelAccessToken = jwtService.genererToken(utilisateur);

        String nouveauRefreshToken = refreshTokenService.genererToken(
            utilisateur.getIdUtilisateur()
        );

        return new AuthentificationReponse(
            nouvelAccessToken,
            nouveauRefreshToken,
            utilisateur.getIdUtilisateur(),
            utilisateur.getNom(),
            utilisateur.getPrenom(),
            utilisateur.getEmail(),
            utilisateur.getRole().getNomRole()
        );
    }

    @Transactional
    public void deconnecter(RenouvellementTokenRequest request) {

        boolean tokenValide = refreshTokenService.verifierToken(
            request.getIdUtilisateur(),
            request.getRefreshToken()
        );

        if (!tokenValide) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Refresh token invalide ou déjà révoqué."
            );
        }

        refreshTokenService.revoquerToken(
            request.getIdUtilisateur(),
            request.getRefreshToken()
        );
    }
}
