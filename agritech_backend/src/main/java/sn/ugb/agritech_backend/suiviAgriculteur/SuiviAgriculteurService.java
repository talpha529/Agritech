
package sn.ugb.agritech_backend.suiviAgriculteur;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@Transactional
public class SuiviAgriculteurService {

    private final SuiviAgriculteurRepository suiviRepository;
    private final UtilisateurRepository utilisateurRepository;

    public SuiviAgriculteurService(
            SuiviAgriculteurRepository suiviRepository,
            UtilisateurRepository utilisateurRepository) {

        this.suiviRepository = suiviRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // Créer un suivi
    public SuiviAgriculteurDTO creerSuivi(
            SuiviAgriculteurDTO dto) {

        if (dto.getIdTechnicien().equals(dto.getIdAgriculteur())) {
            throw new RuntimeException(
                    "Un utilisateur ne peut pas être son propre technicien"
            );
        }

        Utilisateur technicien =
                obtenirUtilisateur(dto.getIdTechnicien());

        Utilisateur agriculteur =
                obtenirUtilisateur(dto.getIdAgriculteur());

        verifierRoleEtStatut(
                technicien,
                "TECHNICIEN"
        );

        verifierRoleEtStatut(
                agriculteur,
                "AGRICULTEUR"
        );

        verifierSuiviExistant(
                dto.getIdTechnicien(),
                dto.getIdAgriculteur(),
                null
        );

        SuiviAgriculteur suivi = new SuiviAgriculteur();

        suivi.setTechnicien(technicien);
        suivi.setAgriculteur(agriculteur);
        suivi.setObservation(dto.getObservation());

        suivi.setStatut(
                SuiviAgriculteur.TypeStatut.EN_COURS
        );

        SuiviAgriculteur suiviEnregistre =
                suiviRepository.save(suivi);

        return SuiviAgriculteurMapper.versDTO(suiviEnregistre);
    }

    // Obtenir tous les suivis
    @Transactional(readOnly = true)
    public List<SuiviAgriculteurDTO> obtenirTousLesSuivis() {

        return suiviRepository.findAll()
                .stream()
                .map(SuiviAgriculteurMapper::versDTO)
                .toList();
    }

    // Obtenir un suivi par son identifiant
    @Transactional(readOnly = true)
    public SuiviAgriculteurDTO obtenirSuivi(Long id) {

        SuiviAgriculteur suivi = obtenirEntite(id);

        return SuiviAgriculteurMapper.versDTO(suivi);
    }

    // Obtenir les suivis d'un technicien
    @Transactional(readOnly = true)
    public List<SuiviAgriculteurDTO> obtenirSuivisTechnicien(
            Long idTechnicien) {

        Utilisateur technicien = obtenirUtilisateur(idTechnicien);

        verifierRoleEtStatut(technicien, "TECHNICIEN");

        return suiviRepository
                .findByTechnicien_IdUtilisateur(idTechnicien)
                .stream()
                .map(SuiviAgriculteurMapper::versDTO)
                .toList();
    }

    // Obtenir les suivis d'un agriculteur
    @Transactional(readOnly = true)
    public List<SuiviAgriculteurDTO> obtenirSuivisAgriculteur(
            Long idAgriculteur) {

        Utilisateur agriculteur = obtenirUtilisateur(idAgriculteur);

        verifierRoleEtStatut(agriculteur, "AGRICULTEUR");

        return suiviRepository
                .findByAgriculteur_IdUtilisateur(idAgriculteur)
                .stream()
                .map(SuiviAgriculteurMapper::versDTO)
                .toList();
    }

    // Obtenir les suivis selon leur statut
    @Transactional(readOnly = true)
    public List<SuiviAgriculteurDTO> obtenirSuivisParStatut(
            SuiviAgriculteur.TypeStatut statut) {

        if (statut == null) {
            throw new RuntimeException("Le statut est obligatoire");
        }

        return suiviRepository.findByStatut(statut)
                .stream()
                .map(SuiviAgriculteurMapper::versDTO)
                .toList();
    }

    // Modifier les informations d'un suivi en cours
    public SuiviAgriculteurDTO modifierSuivi(
            Long id,
            SuiviAgriculteurDTO dto) {

        SuiviAgriculteur suivi = obtenirEntite(id);

        if (suivi.getStatut()
                != SuiviAgriculteur.TypeStatut.EN_COURS) {

            throw new RuntimeException(
                    "Seul un suivi en cours peut être modifié"
            );
        }

        if (dto.getIdTechnicien().equals(dto.getIdAgriculteur())) {
            throw new RuntimeException(
                    "Un utilisateur ne peut pas être son propre technicien"
            );
        }

        Utilisateur technicien =
                obtenirUtilisateur(dto.getIdTechnicien());

        Utilisateur agriculteur =
                obtenirUtilisateur(dto.getIdAgriculteur());

        verifierRoleEtStatut(technicien, "TECHNICIEN");
        verifierRoleEtStatut(agriculteur, "AGRICULTEUR");

        verifierSuiviExistant(
                dto.getIdTechnicien(),
                dto.getIdAgriculteur(),
                id
        );

        suivi.setTechnicien(technicien);
        suivi.setAgriculteur(agriculteur);
        suivi.setObservation(dto.getObservation());

        return SuiviAgriculteurMapper.versDTO(
                suiviRepository.save(suivi)
        );
    }

    // Terminer un suivi
    public SuiviAgriculteurDTO terminerSuivi(Long id) {

        SuiviAgriculteur suivi = obtenirEntite(id);

        verifierSuiviEnCours(suivi);

        suivi.setStatut(
                SuiviAgriculteur.TypeStatut.TERMINE
        );

        suivi.setDateFinSuivi(OffsetDateTime.now());

        return SuiviAgriculteurMapper.versDTO(
                suiviRepository.save(suivi)
        );
    }

    // Annuler un suivi
    public SuiviAgriculteurDTO annulerSuivi(Long id) {

        SuiviAgriculteur suivi = obtenirEntite(id);

        verifierSuiviEnCours(suivi);

        suivi.setStatut(
                SuiviAgriculteur.TypeStatut.ANNULE
        );

        suivi.setDateFinSuivi(OffsetDateTime.now());

        return SuiviAgriculteurMapper.versDTO(
                suiviRepository.save(suivi)
        );
    }

    // Récupérer un utilisateur
    private Utilisateur obtenirUtilisateur(Long id) {

        return utilisateurRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Utilisateur introuvable"));
    }

    // Vérifier le rôle et le statut d'un utilisateur
    private void verifierRoleEtStatut(
            Utilisateur utilisateur,
            String roleAttendu) {

        if (utilisateur.getRole() == null
                || !roleAttendu.equals(
                        utilisateur.getRole().getNomRole())) {

            throw new RuntimeException(
                    "L'utilisateur doit posséder le rôle " + roleAttendu
            );
        }

        if (utilisateur.getStatut()
                != Utilisateur.TypeStatut.ACTIF) {

            throw new RuntimeException(
                    "Le compte de l'utilisateur n'est pas actif"
            );
        }
    }

    // Vérifier qu'il n'existe pas déjà un suivi en cours
    private void verifierSuiviExistant(
            Long idTechnicien,
            Long idAgriculteur,
            Long idSuivi) {

        boolean existe;

        if (idSuivi == null) {

            existe = suiviRepository
                    .existsByTechnicien_IdUtilisateurAndAgriculteur_IdUtilisateurAndStatut(
                            idTechnicien,
                            idAgriculteur,
                            SuiviAgriculteur.TypeStatut.EN_COURS
                    );

        } else {

            existe = suiviRepository
                    .existsByTechnicien_IdUtilisateurAndAgriculteur_IdUtilisateurAndStatutAndIdSuiviNot(
                            idTechnicien,
                            idAgriculteur,
                            SuiviAgriculteur.TypeStatut.EN_COURS,
                            idSuivi
                    );
        }

        if (existe) {
            throw new RuntimeException(
                    "Ce technicien assure déjà le suivi de cet agriculteur"
            );
        }
    }

    // Vérifier qu'un suivi est encore en cours
    private void verifierSuiviEnCours(SuiviAgriculteur suivi) {

        if (suivi.getStatut()
                != SuiviAgriculteur.TypeStatut.EN_COURS) {

            throw new RuntimeException(
                    "Ce suivi n'est plus en cours"
            );
        }
    }

    // Récupérer une entité de suivi
    private SuiviAgriculteur obtenirEntite(Long id) {

        return suiviRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Suivi introuvable"));
    }
}
