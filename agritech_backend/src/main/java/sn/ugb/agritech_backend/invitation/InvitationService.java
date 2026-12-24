
package sn.ugb.agritech_backend.invitation;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sn.ugb.agritech_backend.email.EmailService;
import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;

@Service
public class InvitationService {

    private final InvitationRepository invitationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom generateurAleatoire = new SecureRandom();

    @Value("${application.frontend.url}")
    private String urlFrontend;

    public InvitationService(
            InvitationRepository invitationRepository,
            UtilisateurRepository utilisateurRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder) {

        this.invitationRepository = invitationRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    // Générer un jeton sécurisé
    private String genererToken() {

        byte[] octets = new byte[32];
        generateurAleatoire.nextBytes(octets);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(octets);
    }

    // Calculer le hash SHA-256 du jeton
    private String calculerHash(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Impossible de calculer le hash du jeton.", e
            );
        }
    }

    // Créer et envoyer une invitation
    @Transactional
    public void creerInvitation(Utilisateur utilisateur) {

        String token = genererToken();
        String tokenHash = calculerHash(token);

        OffsetDateTime maintenant =
                OffsetDateTime.now(ZoneOffset.UTC);

        Invitation invitation = new Invitation();

        invitation.setTokenHash(tokenHash);
        invitation.setDateCreation(maintenant);
        invitation.setDateExpiration(maintenant.plusHours(24));
        invitation.setUtilisateur(utilisateur);

        invitationRepository.save(invitation);

        String lienInvitation =
                urlFrontend + "/definir-mot-de-passe?token=" + token;

        String contenu =
                "Bonjour " + utilisateur.getPrenom() + ",\n\n"
                + "Votre compte AgriDécision a été créé.\n"
                + "Pour définir votre mot de passe, veuillez "
                + "cliquer sur le lien suivant :\n\n"
                + lienInvitation + "\n\n"
                + "Ce lien est valable pendant 24 heures.\n\n"
                + "L'équipe AgriDécision";

        emailService.envoyerEmail(
                utilisateur.getEmail(),
                "Invitation à rejoindre AgriDécision",
                contenu
        );
    }

    // Vérifier la validité d'une invitation
    @Transactional(readOnly = true)
    public Invitation verifierInvitation(String token) {

        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException(
                    "Le jeton d'invitation est obligatoire."
            );
        }

        String tokenHash = calculerHash(token);

        Invitation invitation = invitationRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invitation introuvable ou invalide."
                ));

        OffsetDateTime maintenant =
                OffsetDateTime.now(ZoneOffset.UTC);

        if (invitation.getDateUtilisation() != null) {
            throw new IllegalArgumentException(
                    "Cette invitation a déjà été utilisée."
            );
        }

        if (!invitation.getDateExpiration().isAfter(maintenant)) {
            throw new IllegalArgumentException(
                    "Cette invitation a expiré."
            );
        }

        return invitation;
    }

    // Définir le mot de passe et invalider l'invitation
    @Transactional
    public void definirMotDePasse(String token, String nouveauMotDePasse) {

        if (nouveauMotDePasse == null
                || nouveauMotDePasse.length() < 8) {
            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 8 caractères."
            );
        }

        Invitation invitation = verifierInvitation(token);

        Utilisateur utilisateur = invitation.getUtilisateur();

        utilisateur.setMotDePasse(
                passwordEncoder.encode(nouveauMotDePasse)
        );

        utilisateurRepository.save(utilisateur);

        invitation.setDateUtilisation(
                OffsetDateTime.now(ZoneOffset.UTC)
        );

        invitationRepository.save(invitation);
    }
}
