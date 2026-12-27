package sn.ugb.agritech_backend.authentification;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.Base64;
import java.util.Deque;
import java.util.HexFormat;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import sn.ugb.agritech_backend.email.EmailService;
import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;

@Service
public class ReinitialisationMotDePasseService {

    private static final Logger log =
        LoggerFactory.getLogger(ReinitialisationMotDePasseService.class);

    public static final String MESSAGE_NEUTRE =
        "Si cette adresse correspond à un compte enregistré, un lien de réinitialisation sera envoyé. Vérifiez votre boîte de réception.";

    private static final int DUREE_VALIDITE_MINUTES = 30;
    private static final int DELAI_MIN_ENTRE_DEMANDES_SECONDES = 60;
    private static final int MAX_DEMANDES_PAR_UTILISATEUR = 3;
    private static final int FENETRE_UTILISATEUR_MINUTES = 15;
    private static final int MAX_DEMANDES_PAR_IP = 10;
    private static final Duration FENETRE_IP = Duration.ofMinutes(15);

    private static final String SUJET_EMAIL =
        "AgriDécision — Demande de réinitialisation du mot de passe";

    private final ReinitialisationMotDePasseRepository reinitialisationRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EmailService emailService;
    private final TransactionTemplate transactionTemplate;

    private final SecureRandom generateurAleatoire = new SecureRandom();
    private final ConcurrentHashMap<String, Deque<Instant>> historiqueIp =
        new ConcurrentHashMap<>();

    @Value("${application.frontend.url}")
    private String urlFrontend;

    public ReinitialisationMotDePasseService(
        ReinitialisationMotDePasseRepository reinitialisationRepository,
        UtilisateurRepository utilisateurRepository,
        EmailService emailService,
        PlatformTransactionManager transactionManager
    ) {
        this.reinitialisationRepository = reinitialisationRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.emailService = emailService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public String demanderReinitialisation(String emailBrut, String adresseIp) {

        verifierLimiteIp(adresseIp);

        if (emailBrut == null || emailBrut.isBlank()) {
            return MESSAGE_NEUTRE;
        }

        String email = emailBrut.trim();

        Optional<Utilisateur> utilisateurOpt =
            utilisateurRepository.findByEmailIgnoreCase(email);

        if (utilisateurOpt.isEmpty()) {
            return MESSAGE_NEUTRE;
        }

        Utilisateur utilisateur = utilisateurOpt.get();

        // Ne pas envoyer de lien pour un compte désactivé ou bloqué
        if (utilisateur.getStatut() == Utilisateur.TypeStatut.DESACTIVE
                || utilisateur.getStatut() == Utilisateur.TypeStatut.BLOQUE) {
            return MESSAGE_NEUTRE;
        }

        String token = genererToken();
        String tokenHash = calculerHash(token);

        Long idDemande = enregistrerDemandeSiAutorisee(utilisateur, tokenHash);

        if (idDemande == null) {
            return MESSAGE_NEUTRE;
        }

        String lienReinitialisation =
            urlFrontend + "/reinitialisation-mot-de-passe?token=" + token;

        String contenu = construireContenuEmail(utilisateur, lienReinitialisation);

        try {
            emailService.envoyerEmail(
                utilisateur.getEmail(),
                SUJET_EMAIL,
                contenu
            );
        } catch (MailException exception) {
            log.error(
                "Échec de l'envoi de l'e-mail de réinitialisation pour l'utilisateur id={}.",
                utilisateur.getIdUtilisateur()
            );
            // Invalider le jeton si l'e-mail n'a pas pu être envoyé
            invaliderDemande(idDemande);
        }

        return MESSAGE_NEUTRE;
    }

    private Long enregistrerDemandeSiAutorisee(
        Utilisateur utilisateur,
        String tokenHash
    ) {
        return transactionTemplate.execute(status -> {
            OffsetDateTime maintenant = OffsetDateTime.now(ZoneOffset.UTC);
            Long idUtilisateur = utilisateur.getIdUtilisateur();

            long demandesRecentes = reinitialisationRepository
                .countByUtilisateur_IdUtilisateurAndDateCreationAfter(
                    idUtilisateur,
                    maintenant.minusMinutes(FENETRE_UTILISATEUR_MINUTES)
                );

            if (demandesRecentes >= MAX_DEMANDES_PAR_UTILISATEUR) {
                return null;
            }

            long demandeTresRecente = reinitialisationRepository
                .countByUtilisateur_IdUtilisateurAndDateCreationAfter(
                    idUtilisateur,
                    maintenant.minusSeconds(DELAI_MIN_ENTRE_DEMANDES_SECONDES)
                );

            if (demandeTresRecente > 0) {
                return null;
            }

            // Invalider les anciens jetons non utilisés pour ne garder que le plus récent
            reinitialisationRepository.invaliderAnciennesDemandes(
                idUtilisateur,
                maintenant
            );

            ReinitialisationMotDePasse demande = new ReinitialisationMotDePasse();
            demande.setTokenHash(tokenHash);
            demande.setDateCreation(maintenant);
            demande.setDateExpiration(maintenant.plusMinutes(DUREE_VALIDITE_MINUTES));
            demande.setUtilisateur(utilisateur);

            return reinitialisationRepository.save(demande).getIdReinitialisation();
        });
    }

    private void invaliderDemande(Long idDemande) {
        transactionTemplate.executeWithoutResult(status ->
            reinitialisationRepository.findById(idDemande).ifPresent(demande -> {
                demande.setDateUtilisation(OffsetDateTime.now(ZoneOffset.UTC));
                reinitialisationRepository.save(demande);
            })
        );
    }

    private void verifierLimiteIp(String adresseIp) {
        String cle = (adresseIp == null || adresseIp.isBlank()) ? "inconnue" : adresseIp;
        Instant maintenant = Instant.now();
        Instant limite = maintenant.minus(FENETRE_IP);

        Deque<Instant> timestamps = historiqueIp.computeIfAbsent(
            cle,
            k -> new ArrayDeque<>()
        );

        synchronized (timestamps) {
            while (!timestamps.isEmpty() && timestamps.peekFirst().isBefore(limite)) {
                timestamps.pollFirst();
            }

            if (timestamps.size() >= MAX_DEMANDES_PAR_IP) {
                throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Trop de demandes effectuées. Veuillez réessayer dans quelques minutes."
                );
            }

            timestamps.addLast(maintenant);
        }

        // Nettoyage léger si la table grossit
        if (historiqueIp.size() > 1000) {
            historiqueIp.entrySet().removeIf(entry -> {
                synchronized (entry.getValue()) {
                    return entry.getValue().isEmpty()
                        || entry.getValue().peekLast().isBefore(limite);
                }
            });
        }
    }

    private String genererToken() {
        byte[] octets = new byte[32];
        generateurAleatoire.nextBytes(octets);

        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(octets);
    }

    private String calculerHash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                "Impossible de calculer le hash du jeton.",
                e
            );
        }
    }

    private String construireContenuEmail(
        Utilisateur utilisateur,
        String lienReinitialisation
    ) {
        return "Bonjour " + utilisateur.getPrenom() + ",\n\n"
            + "Nous avons reçu une demande de réinitialisation du mot de passe "
            + "pour votre compte AgriDécision.\n\n"
            + "Pour choisir un nouveau mot de passe, veuillez utiliser le lien "
            + "sécurisé ci-dessous :\n\n"
            + lienReinitialisation + "\n\n"
            + "Ce lien est valable pendant " + DUREE_VALIDITE_MINUTES + " minutes "
            + "et ne peut être utilisé qu'une seule fois.\n\n"
            + "Si vous n'êtes pas à l'origine de cette demande, vous pouvez "
            + "ignorer cet e-mail en toute sécurité : votre mot de passe actuel "
            + "restera inchangé.\n\n"
            + "Cordialement,\n"
            + "L'équipe AgriDécision — Vallée du Fleuve Sénégal";
    }
}
