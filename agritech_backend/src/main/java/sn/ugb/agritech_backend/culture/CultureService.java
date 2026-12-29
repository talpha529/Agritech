
package sn.ugb.agritech_backend.culture;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CultureService {

    private final CultureRepository cultureRepository;

    public CultureService(CultureRepository cultureRepository) {
        this.cultureRepository = cultureRepository;
    }

    // Convertir le statut transmis
    private Culture.TypeStatutCulture convertirStatut(String statut) {

        if (statut == null || statut.isBlank()) {
            return Culture.TypeStatutCulture.ACTIVE;
        }

        try {
            return Culture.TypeStatutCulture.valueOf(
                statut.trim().toUpperCase()
            );

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Statut de culture invalide."
            );
        }
    }

    // Créer une culture
    public CultureDTO creerCulture(CultureDTO dto) {

        Culture culture = new Culture();

        culture.setNom(dto.getNom().trim());

        culture.setVariete(
            dto.getVariete() == null || dto.getVariete().isBlank()
                ? null
                : dto.getVariete().trim()
        );

        culture.setDescription(dto.getDescription());
        culture.setDureeCycle(dto.getDureeCycle());

        culture.setStatut(
            Culture.TypeStatutCulture.ACTIVE
        );

        Culture nouvelleCulture = cultureRepository.save(culture);

        return CultureMapper.versDTO(nouvelleCulture);
    }

    // Lister toutes les cultures
    @Transactional(readOnly = true)
    public List<CultureDTO> listerCultures() {

        return cultureRepository.findAll()
            .stream()
            .map(CultureMapper::versDTO)
            .toList();
    }

    // Lister uniquement les cultures actives
    @Transactional(readOnly = true)
    public List<CultureDTO> listerCulturesActives() {

        return cultureRepository.findByStatut(
                Culture.TypeStatutCulture.ACTIVE
            )
            .stream()
            .map(CultureMapper::versDTO)
            .toList();
    }

    // Rechercher les variétés d'une culture
    @Transactional(readOnly = true)
    public List<CultureDTO> rechercherParNom(String nom) {

        return cultureRepository.findByNomIgnoreCaseAndStatut(
                nom,
                Culture.TypeStatutCulture.ACTIVE
            )
            .stream()
            .map(CultureMapper::versDTO)
            .toList();
    }

    // Consulter une culture
    @Transactional(readOnly = true)
    public CultureDTO consulterCulture(Long id) {

        Culture culture = cultureRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Culture introuvable."
            ));

        return CultureMapper.versDTO(culture);
    }

    // Modifier une culture
    public CultureDTO modifierCulture(Long id, CultureDTO dto) {

        Culture culture = cultureRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Culture introuvable."
            ));

        culture.setNom(dto.getNom().trim());

        culture.setVariete(
            dto.getVariete() == null || dto.getVariete().isBlank()
                ? null
                : dto.getVariete().trim()
        );

        culture.setDescription(dto.getDescription());
        culture.setDureeCycle(dto.getDureeCycle());

        if (dto.getStatut() != null && !dto.getStatut().isBlank()) {
            culture.setStatut(convertirStatut(dto.getStatut()));
        }

        Culture cultureModifiee = cultureRepository.save(culture);

        return CultureMapper.versDTO(cultureModifiee);
    }

    // Désactiver une culture
    public void desactiverCulture(Long id) {

        Culture culture = cultureRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Culture introuvable."
            ));

        culture.setStatut(
            Culture.TypeStatutCulture.INACTIVE
        );

        cultureRepository.save(culture);
    }
}
