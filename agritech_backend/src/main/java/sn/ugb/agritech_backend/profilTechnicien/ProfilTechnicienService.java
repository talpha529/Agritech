
package sn.ugb.agritech_backend.profilTechnicien;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;
import sn.ugb.agritech_backend.profilAgriculteur.ProfilAgriculteurRepository;

@Service
public class ProfilTechnicienService {

    private final ProfilTechnicienRepository profilRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProfilAgriculteurRepository agriculteurRepository;

    public ProfilTechnicienService(
            ProfilTechnicienRepository profilRepository,
            UtilisateurRepository utilisateurRepository,
            ProfilAgriculteurRepository agriculteurRepository) {

        this.profilRepository = profilRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.agriculteurRepository = agriculteurRepository;
    }

    @Transactional(readOnly = true)
    public List<ProfilTechnicienReponse> lister() {
        return profilRepository.trouverTousAvecUtilisateur()
            .stream()
            .map(ProfilTechnicienReponse::depuis)
            .toList();
    }

    @Transactional(readOnly = true)
    public ProfilTechnicienReponse rechercherParId(Long id) {
        ProfilTechnicien profil = profilRepository
            .trouverParIdAvecUtilisateur(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Profil technicien introuvable : " + id
            ));

        return ProfilTechnicienReponse.depuis(profil);
    }

    @Transactional(readOnly = true)
    public ProfilTechnicienReponse rechercherParUtilisateur(Long id) {
        ProfilTechnicien profil = profilRepository
            .trouverParUtilisateur(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Aucun profil technicien pour l'utilisateur : " + id
            ));

        return ProfilTechnicienReponse.depuis(profil);
    }

    @Transactional
    public ProfilTechnicienReponse creer(
            ProfilTechnicienCreationRequest demande) {

        Utilisateur utilisateur = utilisateurRepository
            .findById(demande.idUtilisateur())
            .orElseThrow(() -> new IllegalArgumentException(
                "Utilisateur introuvable : " + demande.idUtilisateur()
            ));

        if (!"TECHNICIEN".equals(
                utilisateur.getRole().getNomRole())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "L'utilisateur ne possède pas le rôle TECHNICIEN."
            );
        }

        if (profilRepository.existsByUtilisateur_IdUtilisateur(
                demande.idUtilisateur())
            || agriculteurRepository.existsByUtilisateur_IdUtilisateur(
                demande.idUtilisateur())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Un profil existe déjà pour cet utilisateur."
            );
        }

        ProfilTechnicien profil = new ProfilTechnicien();
        profil.setUtilisateur(utilisateur);
        profil.setSpecialite(demande.specialite());
        profil.setFonction(demande.fonction());
        profil.setOrganisme(demande.organisme());

        return ProfilTechnicienReponse.depuis(
            profilRepository.save(profil)
        );
    }

    @Transactional
    public ProfilTechnicienReponse modifier(
            Long id,
            ProfilTechnicienModificationRequest demande) {

        ProfilTechnicien profil = profilRepository
            .trouverParIdAvecUtilisateur(id)
            .orElseThrow(() -> new IllegalArgumentException(
                "Profil technicien introuvable : " + id
            ));

        profil.setSpecialite(demande.specialite());
        profil.setFonction(demande.fonction());
        profil.setOrganisme(demande.organisme());

        return ProfilTechnicienReponse.depuis(
            profilRepository.save(profil)
        );
    }
}
