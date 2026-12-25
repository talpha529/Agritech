
package sn.ugb.agritech_backend.authentification;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;
import sn.ugb.agritech_backend.refreshToken.RefreshTokenService;
import sn.ugb.agritech_backend.historiqueConnexion.HistoriqueConnexionCreationRequest;
import sn.ugb.agritech_backend.historiqueConnexion.HistoriqueConnexionService;

import org.springframework.transaction.annotation.Transactional;
@Service
public class AuthentificationService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final HistoriqueConnexionService historiqueService;

    public AuthentificationService(
        UtilisateurRepository utilisateurRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        RefreshTokenService refreshTokenService,
        HistoriqueConnexionService historiqueService
    ) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.historiqueService = historiqueService;
    }

    public AuthentificationReponse authentifier(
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
            enregistrerHistorique(utilisateur, adresseIp, false,
                "Mot de passe incorrect.");

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Email ou mot de passe incorrect."
            );
        }

        if (utilisateur.getStatut() != Utilisateur.TypeStatut.ACTIF) {
            enregistrerHistorique(utilisateur, adresseIp, false,
                "Compte non actif.");

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Votre compte n'est pas actif."
            );
        }

        enregistrerHistorique(utilisateur, adresseIp, true, null);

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
    )
    {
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
