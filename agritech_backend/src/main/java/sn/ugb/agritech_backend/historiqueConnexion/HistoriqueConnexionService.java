
package sn.ugb.agritech_backend.historiqueConnexion;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;

@Service
public class HistoriqueConnexionService {

    private final HistoriqueConnexionRepository historiqueRepository;
    private final UtilisateurRepository utilisateurRepository;

    public HistoriqueConnexionService(
        HistoriqueConnexionRepository historiqueRepository,
        UtilisateurRepository utilisateurRepository
    ) {
        this.historiqueRepository = historiqueRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional
    public HistoriqueConnexionReponse enregistrer(
        HistoriqueConnexionCreationRequest request
    ) {

        Utilisateur utilisateur = utilisateurRepository
            .findById(request.getIdUtilisateur())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Utilisateur introuvable"
            ));

        if (Boolean.FALSE.equals(request.getSucces())
            && (request.getMotifEchec() == null
                || request.getMotifEchec().isBlank())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Le motif de l'échec est obligatoire"
            );
        }

        HistoriqueConnexion historique = new HistoriqueConnexion(
            utilisateur,
            request.getAdresseIp(),
            request.getSucces(),
            request.getMotifEchec()
        );

        HistoriqueConnexion enregistre =
            historiqueRepository.save(historique);

        return new HistoriqueConnexionReponse(enregistre);
    }

    @Transactional(readOnly = true)
    public List<HistoriqueConnexionReponse> listerTous() {

        return historiqueRepository.findTousLesHistoriques()
            .stream()
            .map(HistoriqueConnexionReponse::new)
            .toList();
    }

    @Transactional(readOnly = true)
    public HistoriqueConnexionReponse rechercherParId(Long id) {

        HistoriqueConnexion historique = historiqueRepository
            .findHistoriqueParId(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Historique de connexion introuvable"
            ));

        return new HistoriqueConnexionReponse(historique);
    }

    @Transactional(readOnly = true)
    public List<HistoriqueConnexionReponse> rechercherParUtilisateur(
        Long idUtilisateur
    ) {

        if (!utilisateurRepository.existsById(idUtilisateur)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Utilisateur introuvable"
            );
        }

        return historiqueRepository.findByUtilisateur(idUtilisateur)
            .stream()
            .map(HistoriqueConnexionReponse::new)
            .toList();
    }
}
