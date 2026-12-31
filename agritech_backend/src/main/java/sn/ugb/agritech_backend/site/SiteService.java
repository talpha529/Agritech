
package sn.ugb.agritech_backend.site;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class SiteService {

    private final SiteRepository siteRepository;

    public SiteService(SiteRepository siteRepository) {
        this.siteRepository = siteRepository;
    }

    // Créer un site
    public SiteDTO creerSite(SiteDTO dto) {

        if (siteRepository.existsByCode(dto.getCode())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Un site possède déjà ce code."
            );
        }

        Site site = SiteMapper.versEntite(dto);

        site.setStatut(Site.TypeStatut.ACTIF);

        Site siteEnregistre = siteRepository.save(site);

        return SiteMapper.versDTO(siteEnregistre);
    }

    // Lister tous les sites
    @Transactional(readOnly = true)
    public List<SiteDTO> listerSites() {

        return siteRepository.findAll()
            .stream()
            .map(SiteMapper::versDTO)
            .toList();
    }

    // Consulter un site
    @Transactional(readOnly = true)
    public SiteDTO consulterSite(Long id) {

        Site site = siteRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Site introuvable."
            ));

        return SiteMapper.versDTO(site);
    }

    // Modifier un site
    public SiteDTO modifierSite(Long id, SiteDTO dto) {

        Site site = siteRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Site introuvable."
            ));

        siteRepository.findByCode(dto.getCode())
            .filter(autreSite -> !autreSite.getIdSite().equals(id))
            .ifPresent(autreSite -> {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ce code est déjà utilisé par un autre site."
                );
            });

        Site donnees = SiteMapper.versEntite(dto);

        site.setNom(donnees.getNom());
        site.setCode(donnees.getCode());
        site.setDescription(donnees.getDescription());
        site.setPositionGeographique(
            donnees.getPositionGeographique()
        );
        site.setGeometrie(donnees.getGeometrie());

        if (dto.getStatut() != null) {
            try {
                site.setStatut(
                    Site.TypeStatut.valueOf(dto.getStatut())
                );
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Statut invalide. Valeurs acceptées : ACTIF, INACTIF."
                );
            }
        }

        Site siteModifie = siteRepository.save(site);

        return SiteMapper.versDTO(siteModifie);
    }
    // Désactiver un site
public void desactiverSite(Long id) {

    Site site = siteRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Site introuvable."
        ));

    site.setStatut(Site.TypeStatut.INACTIF);

    siteRepository.save(site);
}
}
