
package sn.ugb.agritech_backend.utilisateur;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import sn.ugb.agritech_backend.role.Role;
import sn.ugb.agritech_backend.role.RoleRepository;
import sn.ugb.agritech_backend.invitation.InvitationService;
import sn.ugb.agritech_backend.profilAgriculteur.ProfilAgriculteur;
import sn.ugb.agritech_backend.profilAgriculteur.ProfilAgriculteurRepository;
import sn.ugb.agritech_backend.profilTechnicien.ProfilTechnicien;
import sn.ugb.agritech_backend.profilTechnicien.ProfilTechnicienRepository;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final ProfilAgriculteurRepository profilAgriculteurRepository;
    private final ProfilTechnicienRepository profilTechnicienRepository;
    private final PasswordEncoder passwordEncoder;
    private final InvitationService invitationService;

    private final SecureRandom generateurAleatoire = new SecureRandom();

    public UtilisateurService(
            UtilisateurRepository utilisateurRepository,
            RoleRepository roleRepository,
            ProfilAgriculteurRepository profilAgriculteurRepository,
            ProfilTechnicienRepository profilTechnicienRepository,
            PasswordEncoder passwordEncoder,
            InvitationService invitationService) {

        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.profilAgriculteurRepository = profilAgriculteurRepository;
        this.profilTechnicienRepository = profilTechnicienRepository;
        this.passwordEncoder = passwordEncoder;
        this.invitationService = invitationService;
    }

    // 1. Création d'un utilisateur par l'administrateur
    @Transactional
    public Utilisateur creerUtilisateurParAdmin(UtilisateurCreationRequest request) {

        verifierDisponibilite(request);

        String nomRole = verifierRole(request.getNomRole());

        Role role = rechercherRole(nomRole);

        Utilisateur utilisateur = new Utilisateur();

        utilisateur.setNom(request.getNom().trim());
        utilisateur.setPrenom(request.getPrenom().trim());
        utilisateur.setEmail(request.getEmail().trim());
        utilisateur.setTelephone(request.getTelephone().trim());

        // Générer un mot de passe aléatoire temporaire et le hacher
        byte[] octets = new byte[32];
        generateurAleatoire.nextBytes(octets);

        String motDePasseTemporaire =
                Base64.getUrlEncoder().withoutPadding().encodeToString(octets);

        utilisateur.setMotDePasse(
                passwordEncoder.encode(motDePasseTemporaire)
        );

        utilisateur.setRole(role);
        utilisateur.setStatut(Utilisateur.TypeStatut.ACTIF);

        Utilisateur utilisateurEnregistre =
                utilisateurRepository.save(utilisateur);

        creerProfil(request, nomRole, utilisateurEnregistre);

        // Envoyer l'invitation pour définir le vrai mot de passe
        invitationService.creerInvitation(utilisateurEnregistre);

        return utilisateurEnregistre;
    }

    // 2. Inscription personnelle d'un agriculteur
    @Transactional
    
    public Utilisateur inscrireAgriculteur(UtilisateurCreationRequest request) {
    
        verifierDisponibilite(request);
    
        if (request.getMotDePasse() == null
                || request.getMotDePasse().length() < 8) {
    
            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 8 caractères."
            );
        }
    
        Role role = rechercherRole("AGRICULTEUR");
    
        Utilisateur utilisateur = new Utilisateur();
    
        utilisateur.setNom(request.getNom().trim());
        utilisateur.setPrenom(request.getPrenom().trim());
        utilisateur.setEmail(request.getEmail().trim());
        utilisateur.setTelephone(request.getTelephone().trim());
    
        utilisateur.setMotDePasse(
                passwordEncoder.encode(request.getMotDePasse())
        );
    
        utilisateur.setRole(role);
        utilisateur.setStatut(Utilisateur.TypeStatut.EN_ATTENTE);
    
        Utilisateur utilisateurEnregistre =
                utilisateurRepository.save(utilisateur);
    
        creerProfil(request, "AGRICULTEUR", utilisateurEnregistre);
    
        return utilisateurEnregistre;
    }
    
        // 3. Vérifier la disponibilité de l'email et du téléphone
    private void verifierDisponibilite(UtilisateurCreationRequest request) {

        if (utilisateurRepository.existsByEmail(request.getEmail().trim())) {
            throw new IllegalArgumentException(
                    "Cette adresse email est déjà utilisée."
            );
        }

        if (utilisateurRepository.existsByTelephone(request.getTelephone().trim())) {
            throw new IllegalArgumentException(
                    "Ce numéro de téléphone est déjà utilisé."
            );
        }
    }

    // 4. Vérifier le rôle autorisé
    private String verifierRole(String nomRole) {

        if (nomRole == null) {
            throw new IllegalArgumentException("Le rôle est obligatoire.");
        }

        nomRole = nomRole.trim().toUpperCase();

        if (!nomRole.equals("TECHNICIEN")
                && !nomRole.equals("AGRICULTEUR")) {

            throw new IllegalArgumentException(
                    "Le rôle doit être TECHNICIEN ou AGRICULTEUR."
            );
        }

        return nomRole;
    }

    // 5. Rechercher un rôle
    private Role rechercherRole(String nomRole) {

        return roleRepository.findByNomRole(nomRole)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Le rôle " + nomRole + " n'existe pas."
                ));
    }

    // 6. Créer le profil correspondant au rôle
    private void creerProfil(
            UtilisateurCreationRequest request,
            String nomRole,
            Utilisateur utilisateur) {

        if (nomRole.equals("AGRICULTEUR")) {

            if (estVide(request.getNomExploitation())
                    || estVide(request.getAdresse())
                    || estVide(request.getLocalisation())) {

                throw new IllegalArgumentException(
                        "Le nom de l'exploitation, l'adresse et la localisation sont obligatoires pour un agriculteur."
                );
            }

            ProfilAgriculteur profil = new ProfilAgriculteur();

            profil.setNomExploitation(request.getNomExploitation().trim());
            profil.setAdresse(request.getAdresse().trim());
            profil.setLocalisation(request.getLocalisation().trim());
            profil.setUtilisateur(utilisateur);

            profilAgriculteurRepository.save(profil);

        } else if (nomRole.equals("TECHNICIEN")) {

            if (estVide(request.getSpecialite())
                    || estVide(request.getFonction())
                    || estVide(request.getOrganisme())) {

                throw new IllegalArgumentException(
                        "La spécialité, la fonction et l'organisme sont obligatoires pour un technicien."
                );
            }

            ProfilTechnicien profil = new ProfilTechnicien();

            profil.setSpecialite(request.getSpecialite().trim());
            profil.setFonction(request.getFonction().trim());
            profil.setOrganisme(request.getOrganisme().trim());
            profil.setUtilisateur(utilisateur);

            profilTechnicienRepository.save(profil);
        }
    }

    // 7. Vérifier si une chaîne est vide ou nulle
    private boolean estVide(String valeur) {
        return valeur == null || valeur.trim().isEmpty();
    }

    // 8. Enregistrer un utilisateur (ancienne méthode conservée)
    @Transactional
    public Utilisateur enregistrerUtilisateur(Utilisateur utilisateur) {

        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new IllegalArgumentException(
                    "Cette adresse email est déjà utilisée."
            );
        }

        if (utilisateurRepository.existsByTelephone(utilisateur.getTelephone())) {
            throw new IllegalArgumentException(
                    "Ce numéro de téléphone est déjà utilisé."
            );
        }

        utilisateur.setStatut(Utilisateur.TypeStatut.EN_ATTENTE);

        return utilisateurRepository.save(utilisateur);
    }

    // 9. Lister tous les utilisateurs
    @Transactional(readOnly = true)
    public List<Utilisateur> listerUtilisateurs() {
        return utilisateurRepository.trouverTousAvecRole();
    }

    // 10. Rechercher un utilisateur par son identifiant
    @Transactional(readOnly = true)
    public Utilisateur rechercherParId(Long id) {

        return utilisateurRepository.trouverParIdAvecRole(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilisateur introuvable avec l'identifiant : " + id
                ));
    }

    // 11. Rechercher un utilisateur par son email
    @Transactional(readOnly = true)
    public Utilisateur rechercherParEmail(String email) {

        return utilisateurRepository.trouverParEmailAvecRole(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Utilisateur introuvable avec l'email : " + email
                ));
    }

    // 12. Modifier les informations d'un utilisateur
    @Transactional
    public Utilisateur modifierUtilisateur(
            Long id,
            UtilisateurModificationRequest nouvellesInformations) {

        Utilisateur utilisateur = rechercherParId(id);

        if (!utilisateur.getEmail().equals(nouvellesInformations.email())
                && utilisateurRepository.existsByEmail(nouvellesInformations.email())) {

            throw new IllegalArgumentException(
                    "Cette adresse email est déjà utilisée."
            );
        }

        if (!utilisateur.getTelephone().equals(nouvellesInformations.telephone())
                && utilisateurRepository.existsByTelephone(nouvellesInformations.telephone())) {

            throw new IllegalArgumentException(
                    "Ce numéro de téléphone est déjà utilisé."
            );
        }

        utilisateur.setNom(nouvellesInformations.nom());
        utilisateur.setPrenom(nouvellesInformations.prenom());
        utilisateur.setEmail(nouvellesInformations.email());
        utilisateur.setTelephone(nouvellesInformations.telephone());

        return utilisateurRepository.save(utilisateur);
    }

    // 13. Désactiver un utilisateur
    @Transactional
    public Utilisateur desactiverUtilisateur(Long id) {

        Utilisateur utilisateur = rechercherParId(id);

        utilisateur.setStatut(Utilisateur.TypeStatut.DESACTIVE);

        return utilisateurRepository.save(utilisateur);
    }
}
