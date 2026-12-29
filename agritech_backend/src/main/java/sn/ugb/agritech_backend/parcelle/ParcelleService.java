
package sn.ugb.agritech_backend.parcelle;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import sn.ugb.agritech_backend.affectationParcelle.AffectationParcelle;
import sn.ugb.agritech_backend.affectationParcelle.AffectationParcelleRepository;
import sn.ugb.agritech_backend.site.Site;
import sn.ugb.agritech_backend.site.SiteRepository;
import sn.ugb.agritech_backend.suiviAgriculteur.SuiviAgriculteur;
import sn.ugb.agritech_backend.parcelle.ParcelleRepository;
@Service
@Transactional
public class ParcelleService {

    private final ParcelleRepository parcelleRepository;
    private final SiteRepository siteRepository;
    private final AffectationParcelleRepository affectationRepository;
    
    public ParcelleService(
     ParcelleRepository parcelleRepository,
     SiteRepository siteRepository,
     AffectationParcelleRepository affectationRepository) {

     this.parcelleRepository = parcelleRepository;
     this.siteRepository = siteRepository;
     this.affectationRepository = affectationRepository;
     }


     // Créer une parcelle avec calcul automatique de la superficie
     public ParcelleDTO creerParcelle(ParcelleDTO dto) {
     
         // Vérifier l'existence du site
         Site site = siteRepository.findById(dto.getIdSite())
             .orElseThrow(() -> new ResponseStatusException(
                 HttpStatus.NOT_FOUND,
                 "Site introuvable."
             ));
     
         // Vérifier les doublons
         if (parcelleRepository.existsByNomAndSite_IdSite(
                 dto.getNom(), dto.getIdSite())) {
     
             throw new ResponseStatusException(
                 HttpStatus.CONFLICT,
                 "Une parcelle portant ce nom existe déjà dans ce site."
             );
         }
     
         // Convertir le GeoJSON en géométrie JTS
         org.locationtech.jts.geom.Polygon geometrie =
             ParcelleMapper.versGeometrie(dto.getGeometrieGeoJson());
     
         // Vérifier la géométrie
         if (geometrie == null || geometrie.isEmpty() || !geometrie.isValid()) {
             throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "La géométrie de la parcelle est absente ou invalide."
             );
         }
     
         // Calculer la superficie avant l'enregistrement
         Double superficie =
             parcelleRepository.calculerSuperficieDepuisGeometrie(
                 geometrie.toText()
             );
     
         if (superficie == null || !Double.isFinite(superficie) || superficie <= 0) {
             throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Impossible de calculer une superficie valide pour cette parcelle."
             );
         }
     
         // Construire la parcelle avec sa superficie réelle
         Parcelle parcelle = new Parcelle();
     
         parcelle.setNom(dto.getNom());
         parcelle.setDescription(dto.getDescription());
         parcelle.setGeometrie(geometrie);
         parcelle.setSuperficie(superficie);
         parcelle.setSite(site);
         parcelle.setStatut(
             Parcelle.TypeStatutParcelle.ACTIVE
         );
     
         // Enregistrer la parcelle
         Parcelle nouvelleParcelle =
             parcelleRepository.saveAndFlush(parcelle);
     
         return ParcelleMapper.versDTO(nouvelleParcelle);
     }
     // Modifier une parcelle avec recalcul automatique de la superficie
     public ParcelleDTO modifierParcelle(Long id, ParcelleDTO dto) {
     
         Parcelle parcelle = parcelleRepository.findById(id)
             .orElseThrow(() -> new ResponseStatusException(
                 HttpStatus.NOT_FOUND,
                 "Parcelle introuvable."
             ));
     
         Site site = siteRepository.findById(dto.getIdSite())
             .orElseThrow(() -> new ResponseStatusException(
                 HttpStatus.NOT_FOUND,
                 "Site introuvable."
             ));
     
         boolean nomDejaUtilise =
             parcelleRepository.existsByNomAndSite_IdSite(
                 dto.getNom(), dto.getIdSite()
             );
     
         if (nomDejaUtilise
                 && !(parcelle.getNom().equals(dto.getNom())
                 && parcelle.getSite().getIdSite().equals(dto.getIdSite()))) {
     
             throw new ResponseStatusException(
                 HttpStatus.CONFLICT,
                 "Une autre parcelle porte déjà ce nom dans ce site."
             );
         }
     
          // Convertir et vérifier la nouvelle géométrie
          org.locationtech.jts.geom.Polygon geometrie =
          ParcelleMapper.versGeometrie(dto.getGeometrieGeoJson());

          if (geometrie == null || geometrie.isEmpty() || !geometrie.isValid()) {
          throw new ResponseStatusException(
               HttpStatus.BAD_REQUEST,
               "La géométrie de la parcelle est absente ou invalide."
          );
          }

          // Calculer la nouvelle superficie avant l'enregistrement
          Double superficie =
          parcelleRepository.calculerSuperficieDepuisGeometrie(
               geometrie.toText()
          );

          if (superficie == null || !Double.isFinite(superficie) || superficie <= 0) {
          throw new ResponseStatusException(
               HttpStatus.BAD_REQUEST,
               "Impossible de calculer une superficie valide pour cette parcelle."
          );
          }

          // Mettre à jour les informations
          parcelle.setNom(dto.getNom());
          parcelle.setDescription(dto.getDescription());
          parcelle.setGeometrie(geometrie);
          parcelle.setSuperficie(superficie);
          parcelle.setSite(site);

          if (dto.getStatut() != null && !dto.getStatut().isBlank()) {
          try {
               parcelle.setStatut(
                    Parcelle.TypeStatutParcelle.valueOf(
                         dto.getStatut().toUpperCase()
                    )
               );
          } catch (IllegalArgumentException e) {
               throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Statut de parcelle invalide."
               );
          }
          }

          // Enregistrer les modifications
          Parcelle parcelleModifiee =
          parcelleRepository.saveAndFlush(parcelle);

          return ParcelleMapper.versDTO(parcelleModifiee);
     
     }
     
     // Désactiver une parcelle
    public void desactiverParcelle(Long id) {

        Parcelle parcelle = parcelleRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Parcelle introuvable."
            ));

        parcelle.setStatut(
            Parcelle.TypeStatutParcelle.INACTIVE
        );

        parcelleRepository.save(parcelle);
    }

    // Obtenir toutes les parcelles accessibles à l'utilisateur
    @Transactional(readOnly = true)
    public List<ParcelleDTO> obtenirToutesLesParcelles(
            Long idUtilisateur,
            String role) {

        List<Parcelle> parcelles =
                obtenirParcellesAutorisees(idUtilisateur, role);

        return parcelles.stream()
                .map(ParcelleMapper::versDTO)
                .toList();
    }

    // Obtenir les parcelles accessibles dans un site
    @Transactional(readOnly = true)
    public List<ParcelleDTO> obtenirParcellesParSite(
            Long idSite,
            Long idUtilisateur,
            String role) {

        List<Parcelle> parcelles;

        if ("ADMINISTRATEUR".equals(role)) {

            parcelles = parcelleRepository.findBySite_IdSite(idSite);

        } else if ("TECHNICIEN".equals(role)) {

            parcelles = affectationRepository
                    .trouverParcellesTechnicienParSite(
                            idUtilisateur,
                            idSite,
                            SuiviAgriculteur.TypeStatut.EN_COURS,
                            AffectationParcelle.TypeStatut.ANNULEE
                    );

        } else if ("AGRICULTEUR".equals(role)) {

            parcelles = affectationRepository
                    .trouverParcellesAgriculteurParSite(
                            idUtilisateur,
                            idSite,
                            AffectationParcelle.TypeStatut.ANNULEE
                    );

        } else {
            throw new RuntimeException("Rôle non autorisé");
        }

        return parcelles.stream()
                .map(ParcelleMapper::versDTO)
                .toList();
    }

    // Obtenir une parcelle si l'utilisateur y a accès
    @Transactional(readOnly = true)
    public ParcelleDTO obtenirParcelleAccessible(
            Long idParcelle,
            Long idUtilisateur,
            String role) {

        Parcelle parcelle = parcelleRepository.findById(idParcelle)
                .orElseThrow(() ->
                        new RuntimeException("Parcelle introuvable"));

        if (!"ADMINISTRATEUR".equals(role)) {

            boolean autorise = obtenirParcellesAutorisees(
                    idUtilisateur,
                    role
            ).stream().anyMatch(p ->
                    p.getIdParcelle().equals(idParcelle)
            );

            if (!autorise) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "Vous n'avez pas accès à cette parcelle"
                );
            }
        }

        return ParcelleMapper.versDTO(parcelle);
    }

    // Déterminer les parcelles autorisées selon le rôle
    private List<Parcelle> obtenirParcellesAutorisees(
            Long idUtilisateur,
            String role) {

        if ("ADMINISTRATEUR".equals(role)) {

            return parcelleRepository.findAll();

        } else if ("TECHNICIEN".equals(role)) {

            return affectationRepository.trouverParcellesTechnicien(
                    idUtilisateur,
                    SuiviAgriculteur.TypeStatut.EN_COURS,
                    AffectationParcelle.TypeStatut.ANNULEE
            );

        } else if ("AGRICULTEUR".equals(role)) {

            return affectationRepository.trouverParcellesAgriculteur(
                    idUtilisateur,
                    AffectationParcelle.TypeStatut.ANNULEE
            );

        }

        throw new RuntimeException("Rôle non autorisé");
    }
}
