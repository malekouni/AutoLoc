package tn.esprit.tpautoloc.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.tpautoloc.domain.enums.CategorieVehicule;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.domain.Agence;
import tn.esprit.tpautoloc.domain.Equipement;
import tn.esprit.tpautoloc.domain.Vehicule;
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.repository.IAgenceRepository;
import tn.esprit.tpautoloc.repository.IEquipementRepository;
import tn.esprit.tpautoloc.repository.IVehiculeRepository;
import tn.esprit.tpautoloc.service.IVehiculeService;
import tn.esprit.tpautoloc.web.dto.VehiculeDto;
import tn.esprit.tpautoloc.web.mapper.VehiculeMapper;

@Service
@RequiredArgsConstructor
@Transactional
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final VehiculeMapper vehiculeMapper;

    @Override
    public VehiculeDto create(VehiculeDto dto) {
        if (dto.getIdVehicule() != null) {
            throw new IllegalArgumentException("Un nouveau véhicule ne doit pas avoir d'identifiant");
        }
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        if (dto.getIdAgence() != null) {
            Agence agence = agenceRepository.findById(dto.getIdAgence())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", dto.getIdAgence()));
            vehicule.setAgence(agence);
        }
        if (dto.getIdEquipements() != null && !dto.getIdEquipements().isEmpty()) {
            List<Equipement> equipements = dto.getIdEquipements().stream()
                    .map(idEq -> equipementRepository.findById(idEq)
                            .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEq)))
                    .toList();
            vehicule.setEquipements(equipements);
        }
        return vehiculeMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeDto findById(Long id) {
        return vehiculeMapper.toDto(
                vehiculeRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDto> findAll() {
        return vehiculeRepository.findAll().stream()
                .map(vehiculeMapper::toDto)
                .toList();
    }

    @Override
    public VehiculeDto update(Long id, VehiculeDto dto) {
        Vehicule existant = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
        existant.setImmatriculation(dto.getImmatriculation());
        existant.setMarque(dto.getMarque());
        existant.setModele(dto.getModele());
        existant.setCategorie(dto.getCategorie());
        existant.setTarifJournalier(dto.getTarifJournalier());
        existant.setStatut(dto.getStatut());
        return vehiculeMapper.toDto(vehiculeRepository.save(existant));
    }

    @Override
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        vehiculeRepository.deleteById(id);
    }

    @Override
    public void affecterVehiculeAAgence(Long vehiculeId, Long agenceId) {
        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", vehiculeId));
        Agence agence = agenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", agenceId));
        vehicule.setAgence(agence);
        vehiculeRepository.save(vehicule);
    }

    @Override
    public void desaffecterVehiculeDeAgence(Long vehiculeId) {
        Vehicule vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", vehiculeId));
        if (vehicule.getAgence() == null) {
            throw new IllegalStateException("Le véhicule " + vehiculeId + " n'est rattaché à aucune agence");
        }
        vehicule.setAgence(null);
        vehiculeRepository.save(vehicule);
    }

    // -------------------------------------------------------------------------
    // Atelier 8 — Partie I : Query Methods
    // -------------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDto> findByAgenceVille(String ville) {
        return vehiculeRepository.findByAgenceVilleIgnoreCase(ville).stream()
                .map(vehiculeMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehiculeDto> findByStatut(StatutVehicule statut, Pageable pageable) {
        return vehiculeRepository.findByStatut(statut, pageable)
                .map(vehiculeMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDto> findByAgenceVilleAndCategorie(String ville, CategorieVehicule categorie) {
        return vehiculeRepository.findByAgence_VilleAndCategorie(ville, categorie).stream()
                .map(vehiculeMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByIdAndStatut(Long vehiculeId, StatutVehicule statut) {
        return vehiculeRepository.existsByIdVehiculeAndStatut(vehiculeId, statut);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatut(StatutVehicule statut) {
        return vehiculeRepository.countByStatut(statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDto> findByTarifLessThan(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierLessThan(tarif).stream()
                .map(vehiculeMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDto> findByTarifGreaterThan(BigDecimal tarif) {
        return vehiculeRepository.findByTarifJournalierGreaterThan(tarif).stream()
                .map(vehiculeMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDto> findAllOrderByTarifAsc() {
        return vehiculeRepository.findAllByOrderByTarifJournalierAsc().stream()
                .map(vehiculeMapper::toDto).toList();
    }

    // -------------------------------------------------------------------------
    // Atelier 8 — Partie II : JPQL
    // -------------------------------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDto> rechercherVehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                             LocalDate dateDebut, LocalDate dateFin) {
        return vehiculeRepository.rechercherVehiculesDisponibles(ville, categorie, dateDebut, dateFin)
                .stream().map(vehiculeMapper::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDto> trouverVehiculesAReleaser(LocalDate aujourdhui) {
        return vehiculeRepository.trouverVehiculesAReleaser(aujourdhui).stream()
                .map(vehiculeMapper::toDto).toList();
    }

    // -------------------------------------------------------------------------
    // Atelier 10 — Méthode temporaire pour tester PerformanceAspect
    // -------------------------------------------------------------------------

    @Override
    public long testerPerformanceAOP() {
        long debut = System.nanoTime();
        long compteur = 0;
        // Boucle temporaire : charge CPU pendant environ 1,5 seconde
        while (System.nanoTime() - debut < 1_500_000_000L) {
            compteur++;
        }
        return compteur;
    }
}

