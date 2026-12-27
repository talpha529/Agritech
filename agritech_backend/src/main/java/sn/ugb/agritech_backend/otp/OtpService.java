
package sn.ugb.agritech_backend.otp;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import sn.ugb.agritech_backend.email.EmailService;
import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;

@Service
public class OtpService {

    private final OtpRepository otpRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final EmailService emailService;

    private final SecureRandom generateur = new SecureRandom();
    private final BCryptPasswordEncoder encodeur = new BCryptPasswordEncoder();

    public OtpService(
        OtpRepository otpRepository,
        UtilisateurRepository utilisateurRepository,
        EmailService emailService
    ) {
        this.otpRepository = otpRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.emailService = emailService;
    }

    @Transactional
    public void genererOtp(Long idUtilisateur) {

        Utilisateur utilisateur = utilisateurRepository
            .findById(idUtilisateur)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Utilisateur introuvable"
            ));

        // Invalider les anciens OTP non utilisés
        List<Otp> anciensOtp = otpRepository.findNonUtilises(idUtilisateur);

        for (Otp ancienOtp : anciensOtp) {
            ancienOtp.setUtilise(true);
        }

        otpRepository.saveAll(anciensOtp);

        // Générer un nouveau code à 6 chiffres
        int code = 100000 + generateur.nextInt(900000);
        String codeClair = String.valueOf(code);

        String codeHash = encodeur.encode(codeClair);

        Otp otp = new Otp(
            codeHash,
            OffsetDateTime.now().plusMinutes(5),
            utilisateur
        );

        otpRepository.save(otp);

        // Envoyer le code par email
        emailService.envoyerEmail(
            utilisateur.getEmail(),
            "Code de vérification AgriDécision",
            "Bonjour " + utilisateur.getPrenom() + ",\n\n"
                + "Votre code de vérification est : " + codeClair
                + "\n\nCe code est valable pendant 5 minutes."
                + "\n\nNe partagez ce code avec personne."
                + "\n\nL'équipe AgriDécision."
        );
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public void verifierOtp(Long idUtilisateur, String code) {

        if (code == null || !code.matches("\\d{6}")) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Le code OTP doit contenir exactement 6 chiffres"
            );
        }

        List<Otp> otpList = otpRepository.findNonUtilises(idUtilisateur);

        OffsetDateTime maintenant = OffsetDateTime.now();

        for (Otp otp : otpList) {

            if (otp.getDateExpiration().isBefore(maintenant)) {
                otp.setUtilise(true);
                otpRepository.save(otp);
                continue;
            }

            if (otp.getNombreTentatives() >= 5) {
                otp.setUtilise(true);
                otpRepository.save(otp);
                continue;
            }

            if (encodeur.matches(code, otp.getCodeHash())) {
                otp.setUtilise(true);
                otpRepository.save(otp);
                return;
            }

            // Incrémenter le nombre de tentatives
            otp.setNombreTentatives(otp.getNombreTentatives() + 1);

            if (otp.getNombreTentatives() >= 5) {
                otp.setUtilise(true);
            }

            otpRepository.save(otp);
        }

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Code OTP invalide, expiré ou déjà utilisé"
        );
    }
}
