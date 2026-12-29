
package sn.ugb.agritech_backend.affectationParcelle;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sn.ugb.agritech_backend.parcelle.Parcelle;
import sn.ugb.agritech_backend.parcelle.ParcelleRepository;

import sn.ugb.agritech_backend.utilisateur.Utilisateur;
import sn.ugb.agritech_backend.utilisateur.UtilisateurRepository;

import sn.ugb.agritech_backend.campagneAgricole.CampagneAgricole;
import sn.ugb.agritech_backend.campagneAgricole.CampagneAgricoleRepository;

import java.util.List;

@Service
@Transactional
public class AffectationParcelleService {

    private final AffectationParcelleRepository affectationRepository;
    private final ParcelleRepository parcelleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final CampagneAgricoleRepository campagneRepository;

    public AffectationParcelleService(
            AffectationParcelleRepository affectationRepository,
            ParcelleRepository parcelleRepository,
            UtilisateurRepository utilisateurRepository,
            CampagneAgricoleRepository campagneRepository) {

        this.affectationRepository = affectationRepository;
        this.parcelleRepository = parcelleRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.campagneRepository = campagneRepository;
    }

    // Création d'une affectation
    public AffectationParcelleDTO creerAffectation(
            AffectationParcelleDTO dto) {

        Parcelle parcelle = obtenirParcelle(dto.getIdParcelle());

        Utilisateur agriculteur =
                obtenirAgriculteur(dto.getIdAgriculteur());

        CampagneAgricole campagne =
                obtenirCampagne(dto.getIdCampagne());

        verifierCampagne(campagne);

        verifierAffectationExistante(
                dto.getIdParcelle(),
                dto.getIdCampagne(),
                null
        );

        AffectationParcelle affectation = new AffectationParcelle();

        affectation.setParcelle(parcelle);
        affectation.setAgriculteur(agriculteur);
        affectation.setCampagne(campagne);
        affectation.setObservation(dto.getObservation());

        affectation.setStatut(
                AffectationParcelle.TypeStatut.ACTIVE
        );

        AffectationParcelle enregistree =
                affectationRepository.save(affectation);

        return AffectationParcelleMapper.versDTO(enregistree);
    }

    // Consultation de toutes les affectations
    @Transactional(readOnly = true)
    public List<AffectationParcelleDTO> obtenirToutesLesAffectations() {

        return affectationRepository.findAll()
                .stream()
                .map(AffectationParcelleMapper::versDTO)
                .toList();
    }

    // Consultation d'une affectation
    @Transactional(readOnly = true)
    public AffectationParcelleDTO obtenirAffectation(Long id) {

        AffectationParcelle affectation =
                affectationRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Affectation introuvable"
                                ));

        return AffectationParcelleMapper.versDTO(affectation);
    }

    // Consultation des affectations d'une parcelle
    @Transactional(readOnly = true)
    public List<AffectationParcelleDTO> obtenirParcellesAffectees(
            Long idParcelle) {

        if (!parcelleRepository.existsById(idParcelle)) {
            throw new RuntimeException("Parcelle introuvable");
        }

        return affectationRepository
                .findByParcelle_IdParcelle(idParcelle)
                .stream()
                .map(AffectationParcelleMapper::versDTO)
                .toList();
    }

    // Consultation des affectations d'un agriculteur
    @Transactional(readOnly = true)
    public List<AffectationParcelleDTO> obtenirAffectationsAgriculteur(
            Long idAgriculteur) {

        if (!utilisateurRepository.existsById(idAgriculteur)) {
            throw new RuntimeException("Agriculteur introuvable");
        }

        return affectationRepository
                .findByAgriculteur_IdUtilisateur(idAgriculteur)
                .stream()
                .map(AffectationParcelleMapper::versDTO)
                .toList();
    }

    // Consultation des affectations d'une campagne
    @Transactional(readOnly = true)
    public List<AffectationParcelleDTO> obtenirAffectationsCampagne(
            Long idCampagne) {

        if (!campagneRepository.existsById(idCampagne)) {
            throw new RuntimeException("Campagne introuvable");
        }

        return affectationRepository
                .findByCampagne_IdCampagne(idCampagne)
                .stream()
                .map(AffectationParcelleMapper::versDTO)
                .toList();
    }

    // Modification d'une affectation
    public AffectationParcelleDTO modifierAffectation(
            Long id,
            AffectationParcelleDTO dto) {

        AffectationParcelle affectation =
                affectationRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Affectation introuvable"
                                ));

        if (affectation.getStatut()
                != AffectationParcelle.TypeStatut.ACTIVE) {

            throw new RuntimeException(
                    "Seule une affectation active peut être modifiée"
            );
        }

        Parcelle parcelle = obtenirParcelle(dto.getIdParcelle());

        Utilisateur agriculteur =
                obtenirAgriculteur(dto.getIdAgriculteur());

        CampagneAgricole campagne =
                obtenirCampagne(dto.getIdCampagne());

        verifierCampagne(campagne);

        verifierAffectationExistante(
                dto.getIdParcelle(),
                dto.getIdCampagne(),
                id
        );

        affectation.setParcelle(parcelle);
        affectation.setAgriculteur(agriculteur);
        affectation.setCampagne(campagne);
        affectation.setObservation(dto.getObservation());

        return AffectationParcelleMapper.versDTO(
                affectationRepository.save(affectation)
        );
    }

    // Terminer une affectation
    public AffectationParcelleDTO terminerAffectation(Long id) {

        AffectationParcelle affectation =
                obtenirEntite(id);

        if (affectation.getStatut()
                != AffectationParcelle.TypeStatut.ACTIVE) {

            throw new RuntimeException(
                    "Seule une affectation active peut être terminée"
            );
        }

        affectation.setStatut(
                AffectationParcelle.TypeStatut.TERMINEE
        );

        return AffectationParcelleMapper.versDTO(
                affectationRepository.save(affectation)
        );
    }

    // Annuler une affectation
    public AffectationParcelleDTO annulerAffectation(Long id) {

        AffectationParcelle affectation =
                obtenirEntite(id);

        if (affectation.getStatut()
                != AffectationParcelle.TypeStatut.ACTIVE) {

            throw new RuntimeException(
                    "Seule une affectation active peut être annulée"
            );
        }

        affectation.setStatut(
                AffectationParcelle.TypeStatut.ANNULEE
        );

        return AffectationParcelleMapper.versDTO(
                affectationRepository.save(affectation)
        );
    }

    // Vérifier l'existence d'une parcelle
    private Parcelle obtenirParcelle(Long id) {

        return parcelleRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Parcelle introuvable"));
    }

    // Vérifier l'existence et le rôle de l'agriculteur
    private Utilisateur obtenirAgriculteur(Long id) {

        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Agriculteur introuvable"));

        if (utilisateur.getRole() == null
                || !"AGRICULTEUR".equals(
                        utilisateur.getRole().getNomRole())) {

            throw new RuntimeException(
                    "L'utilisateur sélectionné n'a pas le rôle AGRICULTEUR"
            );
        }

        if (utilisateur.getStatut()
                != Utilisateur.TypeStatut.ACTIF) {

            throw new RuntimeException(
                    "Le compte de cet agriculteur n'est pas actif"
            );
        }

        return utilisateur;
    }

    // Vérifier l'existence de la campagne
    private CampagneAgricole obtenirCampagne(Long id) {

        return campagneRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Campagne introuvable"));
    }

    // Vérifier que la campagne peut recevoir une affectation
    private void verifierCampagne(CampagneAgricole campagne) {

        if (campagne.getStatut()
                == CampagneAgricole.TypeStatut.ANNULEE
                || campagne.getStatut()
                == CampagneAgricole.TypeStatut.TERMINEE) {

            throw new RuntimeException(
                    "Impossible d'affecter une parcelle à une campagne annulée ou terminée"
            );
        }
    }

    // Vérifier qu'une parcelle n'est pas déjà affectée
    private void verifierAffectationExistante(
            Long idParcelle,
            Long idCampagne,
            Long idAffectation) {

        boolean existe;

        if (idAffectation == null) {

            existe = affectationRepository
                    .existsByParcelle_IdParcelleAndCampagne_IdCampagneAndStatutNot(
                            idParcelle,
                            idCampagne,
                            AffectationParcelle.TypeStatut.ANNULEE
                    );

        } else {

            existe = affectationRepository
                    .existsByParcelle_IdParcelleAndCampagne_IdCampagneAndStatutNotAndIdAffectationNot(
                            idParcelle,
                            idCampagne,
                            AffectationParcelle.TypeStatut.ANNULEE,
                            idAffectation
                    );
        }

        if (existe) {
            throw new RuntimeException(
                    "Cette parcelle possède déjà une affectation pour cette campagne"
            );
        }
    }

    // Récupérer une affectation existante
    private AffectationParcelle obtenirEntite(Long id) {

        return affectationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Affectation introuvable"));
    }
}
