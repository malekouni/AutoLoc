package tn.esprit.tpautoloc.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import tn.esprit.tpautoloc.domain.enums.CategorieVehicule;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.web.dto.VehiculeDto;

public interface IVehiculeService {

    VehiculeDto create(VehiculeDto dto);
    VehiculeDto findById(Long id);
    List<VehiculeDto> findAll();
    VehiculeDto update(Long id, VehiculeDto dto);
    void deleteById(Long id);
    void affecterVehiculeAAgence(Long vehiculeId, Long agenceId);
    void desaffecterVehiculeDeAgence(Long vehiculeId);

    // Atelier 8 — Partie I
    List<VehiculeDto> findByAgenceVille(String ville);
    Page<VehiculeDto> findByStatut(StatutVehicule statut, Pageable pageable);
    List<VehiculeDto> findByAgenceVilleAndCategorie(String ville, CategorieVehicule categorie);
    boolean existsByIdAndStatut(Long vehiculeId, StatutVehicule statut);
    long countByStatut(StatutVehicule statut);
    List<VehiculeDto> findByTarifLessThan(BigDecimal tarif);
    List<VehiculeDto> findByTarifGreaterThan(BigDecimal tarif);
    List<VehiculeDto> findAllOrderByTarifAsc();

    // Atelier 8 — Partie II JPQL
    List<VehiculeDto> rechercherVehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                     LocalDate dateDebut, LocalDate dateFin);
    List<VehiculeDto> trouverVehiculesAReleaser(LocalDate aujourdhui);

    // Atelier 10 — Test de performance AOP (méthode temporaire)
    long testerPerformanceAOP();
}
