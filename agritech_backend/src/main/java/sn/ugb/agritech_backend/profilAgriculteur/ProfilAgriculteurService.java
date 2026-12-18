package sn.ugb.agritech_backend.profilAgriculteur;


import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;
import sn.ugb.agritech_backend.profilTechnicien.ProfilTechnicienRepository;

@Service
public class ProfilAgriculteurService {

    private final ProfilAgriculteurRepository profilRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProfilTechnicienRepository technicienRepository;

    public ProfilAgriculteurService(
            ProfilAgriculteurRepository profilRepository,
            UtilisateurRepository utilisateurRepository,
            ProfilTechnicienRepository technicienRepository) {

        this.profilRepository = profilRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.technicienRepository = technicienRepository;
    }

    @Transactional(readOnly = true)
    public List<ProfilAgriculteurReponse> lister() {
        return profilRepository.trouverTousAvecUtilisateur()
            .stream()
            .map(ProfilAgriculteurReponse::depuis)
            .toList();
    }

    @Transactional(readOnly = true)
    public ProfilAgriculteurReponse rechercherParId(Long id) {
        ProfilAgriculteur profil = profilRepository
            .trouverParIdAvecUtilisateur(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Profil agriculteur introuvable : " + id
            ));

        return ProfilAgriculteurReponse.depuis(profil);
    }

    @Transactional(readOnly = true)
    public ProfilAgriculteurReponse rechercherParUtilisateur(Long id) {
        ProfilAgriculteur profil = profilRepository
            .trouverParUtilisateur(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Aucun profil agriculteur pour l'utilisateur : " + id
            ));

        return ProfilAgriculteurReponse.depuis(profil);
    }

    @Transactional
    public ProfilAgriculteurReponse creer(
            ProfilAgriculteurCreationRequest demande) {

        Utilisateur utilisateur = utilisateurRepository
            .findById(demande.idUtilisateur())
            .orElseThrow(() -> new IllegalArgumentException(
                "Utilisateur introuvable : " + demande.idUtilisateur()
            ));

        if (!"AGRICULTEUR".equals(
                utilisateur.getRole().getNomRole())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "L'utilisateur ne possède pas le rôle AGRICULTEUR."
            );
        }

        if (profilRepository.existsByUtilisateur_IdUtilisateur(
                demande.idUtilisateur())
            || technicienRepository.existsByUtilisateur_IdUtilisateur(
                demande.idUtilisateur())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Un profil existe déjà pour cet utilisateur."
            );
        }

        ProfilAgriculteur profil = new ProfilAgriculteur();
        profil.setUtilisateur(utilisateur);
        profil.setNomExploitation(demande.nomExploitation());
        profil.setAdresse(demande.adresse());
        profil.setLocalisation(demande.localisation());

        return ProfilAgriculteurReponse.depuis(
            profilRepository.save(profil)
        );
    }

    @Transactional
    public ProfilAgriculteurReponse modifier(
            Long id,
            ProfilAgriculteurModificationRequest demande) {

        ProfilAgriculteur profil = profilRepository
            .trouverParIdAvecUtilisateur(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Profil agriculteur introuvable : " + id
            ));

        profil.setNomExploitation(demande.nomExploitation());
        profil.setAdresse(demande.adresse());
        profil.setLocalisation(demande.localisation());

        return ProfilAgriculteurReponse.depuis(
            profilRepository.save(profil)
        );
    }
}
