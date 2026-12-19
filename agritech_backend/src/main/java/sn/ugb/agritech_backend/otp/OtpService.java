
package sn.ugb.agritech_backend.otp;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;

@Service
public class OtpService {

    private final OtpRepository otpRepository;
    private final UtilisateurRepository utilisateurRepository;

    private final SecureRandom generateur = new SecureRandom();
    private final BCryptPasswordEncoder encodeur = new BCryptPasswordEncoder();

    public OtpService(
        OtpRepository otpRepository,
        UtilisateurRepository utilisateurRepository
    ) {
        this.otpRepository = otpRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional
    public String genererOtp(Long idUtilisateur) {

        Utilisateur utilisateur = utilisateurRepository
            .findById(idUtilisateur)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Utilisateur introuvable"
            ));

        int code = 100000 + generateur.nextInt(900000);
        String codeClair = String.valueOf(code);

        String codeHash = encodeur.encode(codeClair);

        Otp otp = new Otp(
            codeHash,
            OffsetDateTime.now().plusMinutes(5),
            utilisateur
        );

        otpRepository.save(otp);

        return codeClair;
    }

    @Transactional
    public void verifierOtp(Long idUtilisateur, String code) {

        List<Otp> otpList = otpRepository.findNonUtilises(idUtilisateur);

        for (Otp otp : otpList) {

            if (otp.getDateExpiration().isBefore(OffsetDateTime.now())) {
                continue;
            }

            if (encodeur.matches(code, otp.getCodeHash())) {
                otp.setUtilise(true);
                otpRepository.save(otp);
                return;
            }
        }

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Code OTP invalide, expiré ou déjà utilisé"
        );
    }
}

