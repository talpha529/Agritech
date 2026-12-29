
package sn.ugb.agritech_backend.campagneAgricole;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sn.ugb.agritech_backend.site.Site;
import sn.ugb.agritech_backend.site.SiteRepository;

import sn.ugb.agritech_backend.culture.Culture;
import sn.ugb.agritech_backend.culture.CultureRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CampagneAgricoleService {

    private final CampagneAgricoleRepository campagneRepository;
    private final SiteRepository siteRepository;
    private final CultureRepository cultureRepository;

    public CampagneAgricoleService(
            CampagneAgricoleRepository campagneRepository,
            SiteRepository siteRepository,
            CultureRepository cultureRepository) {

        this.campagneRepository = campagneRepository;
        this.siteRepository = siteRepository;
        this.cultureRepository = cultureRepository;
    }

    // Création d'une campagne
    public CampagneAgricoleDTO creerCampagne(CampagneAgricoleDTO dto) {

        verifierDates(dto);

        Site site = siteRepository.findById(dto.getIdSite())
                .orElseThrow(() ->
                        new RuntimeException("Site introuvable"));

        Culture culture = cultureRepository.findById(dto.getIdCulture())
                .orElseThrow(() ->
                        new RuntimeException("Culture introuvable"));

        verifierChevauchement(
                dto.getIdSite(),
                dto.getDateDebut(),
                dto.getDateFin(),
                null
        );

        CampagneAgricole campagne = new CampagneAgricole();

        remplirCampagne(campagne, dto, site, culture);

        campagne.setStatut(CampagneAgricole.TypeStatut.PLANIFIEE);

        CampagneAgricole campagneEnregistree =
                campagneRepository.save(campagne);

        return CampagneAgricoleMapper.versDTO(campagneEnregistree);
    }

    // Liste de toutes les campagnes
    @Transactional(readOnly = true)
    public List<CampagneAgricoleDTO> obtenirToutesLesCampagnes() {

        return campagneRepository.findAll()
                .stream()
                .map(CampagneAgricoleMapper::versDTO)
                .toList();
    }

    // Liste des campagnes d'un site
    @Transactional(readOnly = true)
    public List<CampagneAgricoleDTO> obtenirCampagnesParSite(Long idSite) {

        if (!siteRepository.existsById(idSite)) {
            throw new RuntimeException("Site introuvable");
        }

        return campagneRepository.findBySite_IdSite(idSite)
                .stream()
                .map(CampagneAgricoleMapper::versDTO)
                .toList();
    }

    // Liste des campagnes d'une culture
    @Transactional(readOnly = true)
    public List<CampagneAgricoleDTO> obtenirCampagnesParCulture(Long idCulture) {

        if (!cultureRepository.existsById(idCulture)) {
            throw new RuntimeException("Culture introuvable");
        }

        return campagneRepository.findByCulture_IdCulture(idCulture)
                .stream()
                .map(CampagneAgricoleMapper::versDTO)
                .toList();
    }

    // Recherche d'une campagne par son identifiant
    @Transactional(readOnly = true)
    public CampagneAgricoleDTO obtenirCampagne(Long id) {

        CampagneAgricole campagne = campagneRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Campagne agricole introuvable"));

        return CampagneAgricoleMapper.versDTO(campagne);
    }

    // Modification d'une campagne
    public CampagneAgricoleDTO modifierCampagne(
            Long id,
            CampagneAgricoleDTO dto) {

        verifierDates(dto);

        CampagneAgricole campagne = campagneRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Campagne agricole introuvable"));

        if (campagne.getStatut() == CampagneAgricole.TypeStatut.ANNULEE) {
            throw new RuntimeException(
                    "Une campagne annulée ne peut pas être modifiée"
            );
        }

        Site site = siteRepository.findById(dto.getIdSite())
                .orElseThrow(() ->
                        new RuntimeException("Site introuvable"));

        Culture culture = cultureRepository.findById(dto.getIdCulture())
                .orElseThrow(() ->
                        new RuntimeException("Culture introuvable"));

        verifierChevauchement(
                dto.getIdSite(),
                dto.getDateDebut(),
                dto.getDateFin(),
                id
        );

        remplirCampagne(campagne, dto, site, culture);

        CampagneAgricole campagneModifiee =
                campagneRepository.save(campagne);

        return CampagneAgricoleMapper.versDTO(campagneModifiee);
    }

    // Modification du statut d'une campagne
    public CampagneAgricoleDTO modifierStatut(
            Long id,
            CampagneAgricole.TypeStatut nouveauStatut) {

        CampagneAgricole campagne = campagneRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Campagne agricole introuvable"));

        if (campagne.getStatut() == CampagneAgricole.TypeStatut.ANNULEE) {
            throw new RuntimeException(
                    "Une campagne annulée ne peut plus changer de statut"
            );
        }

        if (nouveauStatut == null) {
            throw new RuntimeException("Le nouveau statut est obligatoire");
        }

        campagne.setStatut(nouveauStatut);

        return CampagneAgricoleMapper.versDTO(
                campagneRepository.save(campagne)
        );
    }

    // Annulation d'une campagne
    public CampagneAgricoleDTO annulerCampagne(Long id) {

        CampagneAgricole campagne = campagneRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Campagne agricole introuvable"));

        if (campagne.getStatut() == CampagneAgricole.TypeStatut.TERMINEE) {
            throw new RuntimeException(
                    "Une campagne terminée ne peut pas être annulée"
            );
        }

        campagne.setStatut(CampagneAgricole.TypeStatut.ANNULEE);

        return CampagneAgricoleMapper.versDTO(
                campagneRepository.save(campagne)
        );
    }

    // Vérification de la cohérence des dates
    private void verifierDates(CampagneAgricoleDTO dto) {

        if (dto.getDateDebut().isAfter(dto.getDateFin())) {
            throw new RuntimeException(
                    "La date de début doit être antérieure à la date de fin"
            );
        }

        verifierPeriode(
                dto.getDateDebutSemis(),
                dto.getDateFinSemis(),
                "La période de semis"
        );

        verifierPeriode(
                dto.getDateDebutCulture(),
                dto.getDateFinCulture(),
                "La période de culture"
        );

        verifierInclusion(
                dto.getDateDebutSemis(),
                dto.getDateFinSemis(),
                dto.getDateDebut(),
                dto.getDateFin(),
                "La période de semis doit être comprise dans la campagne"
        );

        verifierInclusion(
                dto.getDateDebutCulture(),
                dto.getDateFinCulture(),
                dto.getDateDebut(),
                dto.getDateFin(),
                "La période de culture doit être comprise dans la campagne"
        );
    }

    private void verifierPeriode(
            LocalDate debut,
            LocalDate fin,
            String nomPeriode) {

        if ((debut == null) != (fin == null)) {
            throw new RuntimeException(
                    nomPeriode + " doit avoir une date de début et une date de fin"
            );
        }

        if (debut != null && debut.isAfter(fin)) {
            throw new RuntimeException(
                    "La date de début de " + nomPeriode.toLowerCase()
                            + " doit précéder sa date de fin"
            );
        }
    }

    private void verifierInclusion(
            LocalDate debutPeriode,
            LocalDate finPeriode,
            LocalDate debutCampagne,
            LocalDate finCampagne,
            String message) {

        if (debutPeriode != null
                && (debutPeriode.isBefore(debutCampagne)
                || finPeriode.isAfter(finCampagne))) {
            throw new RuntimeException(message);
        }
    }

    // Vérification des chevauchements sur un site
    private void verifierChevauchement(
            Long idSite,
            LocalDate dateDebut,
            LocalDate dateFin,
            Long idCampagne) {

        boolean chevauchement = campagneRepository.existeChevauchement(
                idSite,
                dateDebut,
                dateFin,
                idCampagne,
                CampagneAgricole.TypeStatut.ANNULEE
        );

        if (chevauchement) {
            throw new RuntimeException(
                    "Une autre campagne chevauche déjà cette période sur ce site"
            );
        }
    }

    // Remplissage de l'entité
    private void remplirCampagne(
            CampagneAgricole campagne,
            CampagneAgricoleDTO dto,
            Site site,
            Culture culture) {

        campagne.setNom(dto.getNom());
        campagne.setTypeSaison(dto.getTypeSaison());

        campagne.setDateDebut(dto.getDateDebut());
        campagne.setDateFin(dto.getDateFin());

        campagne.setDateDebutSemis(dto.getDateDebutSemis());
        campagne.setDateFinSemis(dto.getDateFinSemis());

        campagne.setDateDebutCulture(dto.getDateDebutCulture());
        campagne.setDateFinCulture(dto.getDateFinCulture());

        campagne.setDescription(dto.getDescription());

        campagne.setSite(site);
        campagne.setCulture(culture);
    }
}
