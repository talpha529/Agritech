
package sn.ugb.agritech_backend.authentification;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;

@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurDetailsService(
        UtilisateurRepository utilisateurRepository
    ) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Utilisateur utilisateur = utilisateurRepository
            .trouverParEmailAvecRole(email)
            .orElseThrow(() -> new UsernameNotFoundException(
                "Aucun utilisateur trouvé avec cet email."
            ));

        return User.builder()
            .username(utilisateur.getEmail())
            .password(utilisateur.getMotDePasse())
            .roles(utilisateur.getRole().getNomRole())
            .disabled(
                utilisateur.getStatut()
                    != Utilisateur.TypeStatut.ACTIF
            )
            .build();
    }
}
