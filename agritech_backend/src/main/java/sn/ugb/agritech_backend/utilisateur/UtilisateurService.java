
package sn.ugb.agritech_backend.utilisateur;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;

    // Injection du Repository par constructeur
    public UtilisateurService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    // 1. Enregistrer un nouvel utilisateur
    @Transactional
    public Utilisateur enregistrerUtilisateur(Utilisateur utilisateur) {

        // Vérifier si l'email existe déjà
        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new IllegalArgumentException(
                "Cette adresse email est déjà utilisée."
            );
        }

        // Vérifier si le téléphone existe déjà
        if (utilisateurRepository.existsByTelephone(utilisateur.getTelephone())) {
            throw new IllegalArgumentException(
                "Ce numéro de téléphone est déjà utilisé."
            );
        }

        // Définir le statut initial
        utilisateur.setStatut(Utilisateur.TypeStatut.EN_ATTENTE);

        // Enregistrer l'utilisateur
        return utilisateurRepository.save(utilisateur);
    }

    // 2. Lister tous les utilisateurs
    @Transactional(readOnly = true)
        public List<Utilisateur> listerUtilisateurs() {
            return utilisateurRepository.trouverTousAvecRole();
}

    // 3. Rechercher un utilisateur par son identifiant
    @Transactional(readOnly = true)
public Utilisateur rechercherParId(Long id) {
    return utilisateurRepository.trouverParIdAvecRole(id)
        .orElseThrow(() -> new IllegalArgumentException(
            "Utilisateur introuvable avec l'identifiant : " + id
        ));
}

    // 4. Rechercher un utilisateur par son email
    @Transactional(readOnly = true)
public Utilisateur rechercherParEmail(String email) {

    return utilisateurRepository.trouverParEmailAvecRole(email)
        .orElseThrow(() -> new IllegalArgumentException(
            "Utilisateur introuvable avec l'email : " + email
        ));
}

    // 5. Modifier les informations d'un utilisateur
    @Transactional
    public Utilisateur modifierUtilisateur(
            Long id,
            UtilisateurModificationRequest nouvellesInformations) {

        Utilisateur utilisateur = rechercherParId(id);

        // Vérifier si l'email appartient à un autre utilisateur
        if (!utilisateur.getEmail().equals(nouvellesInformations.email())
                && utilisateurRepository.existsByEmail(nouvellesInformations.email())) {

            throw new IllegalArgumentException(
                "Cette adresse email est déjà utilisée."
            );
        }

        // Vérifier si le téléphone appartient à un autre utilisateur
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


    // 6. Désactiver un utilisateur
    @Transactional
    public Utilisateur desactiverUtilisateur(Long id) {

        Utilisateur utilisateur = rechercherParId(id);

        utilisateur.setStatut(Utilisateur.TypeStatut.DESACTIVE);

        return utilisateurRepository.save(utilisateur);
    }
}
