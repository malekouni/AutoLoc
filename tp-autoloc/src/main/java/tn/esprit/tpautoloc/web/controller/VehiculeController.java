package tn.esprit.tpautoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.tpautoloc.domain.enums.CategorieVehicule;
import tn.esprit.tpautoloc.domain.enums.StatutVehicule;
import tn.esprit.tpautoloc.service.IVehiculeService;
import tn.esprit.tpautoloc.web.dto.VehiculeDto;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules", description = "Gestion des véhicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    // =========================================================================
    // CRUD de base
    // =========================================================================

    @Operation(summary = "Lister les véhicules")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules")
    @GetMapping
    public ResponseEntity<List<VehiculeDto>> findAll() {
        return ResponseEntity.ok(vehiculeService.findAll());
    }

    @Operation(summary = "Consulter un véhicule")
    @ApiResponse(responseCode = "200", description = "Véhicule trouvé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @GetMapping("/{id}")
    public ResponseEntity<VehiculeDto> findById(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        return ResponseEntity.ok(vehiculeService.findById(id));
    }

    @Operation(summary = "Créer un véhicule")
    @ApiResponse(responseCode = "201", description = "Véhicule créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    public ResponseEntity<VehiculeDto> create(@Valid @RequestBody VehiculeDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeService.create(dto));
    }

    @Operation(summary = "Modifier un véhicule")
    @ApiResponse(responseCode = "200", description = "Véhicule modifié")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PutMapping("/{id}")
    public ResponseEntity<VehiculeDto> update(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long id,
            @Valid @RequestBody VehiculeDto dto) {
        return ResponseEntity.ok(vehiculeService.update(id, dto));
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponse(responseCode = "204", description = "Véhicule supprimé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    // =========================================================================
    // Affectation / Désaffectation (Atelier 7)
    // =========================================================================

    @Operation(summary = "Affecter un véhicule à une agence")
    @ApiResponse(responseCode = "204", description = "Véhicule affecté")
    @ApiResponse(responseCode = "404", description = "Véhicule ou agence introuvable")
    @PutMapping("/{vehiculeId}/affecter/{agenceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecterAAgence(
            @PathVariable Long vehiculeId,
            @PathVariable Long agenceId) {
        vehiculeService.affecterVehiculeAAgence(vehiculeId, agenceId);
    }

    @Operation(summary = "Désaffecter un véhicule de son agence")
    @ApiResponse(responseCode = "204", description = "Véhicule désaffecté")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @PutMapping("/{vehiculeId}/desaffecter")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desaffecterDeAgence(@PathVariable Long vehiculeId) {
        vehiculeService.desaffecterVehiculeDeAgence(vehiculeId);
    }

    // =========================================================================
    // Atelier 8 — Partie I : Query Methods
    // GET /vehicules/recherche/ville?ville=Tunis
    // GET /vehicules/recherche/statut?statut=DISPONIBLE&page=0&size=5
    // GET /vehicules/recherche/ville-categorie?ville=Tunis&categorie=CITADINE
    // GET /vehicules/recherche/statut-exists?vehiculeId=1&statut=DISPONIBLE
    // GET /vehicules/recherche/statut-count?statut=DISPONIBLE
    // GET /vehicules/recherche/tarif-moins?tarif=100
    // GET /vehicules/recherche/tarif-plus?tarif=100
    // GET /vehicules/recherche/tri-tarif
    // =========================================================================

    @Operation(summary = "Véhicules d'une ville donnée")
    @ApiResponse(responseCode = "200", description = "Liste filtrée par ville")
    @GetMapping("/recherche/ville")
    public ResponseEntity<List<VehiculeDto>> findByVille(@RequestParam String ville) {
        return ResponseEntity.ok(vehiculeService.findByAgenceVille(ville));
    }

    @Operation(summary = "Véhicules par statut avec pagination")
    @ApiResponse(responseCode = "200", description = "Page de véhicules filtrés par statut")
    @GetMapping("/recherche/statut")
    public ResponseEntity<Page<VehiculeDto>> findByStatut(
            @RequestParam StatutVehicule statut,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(vehiculeService.findByStatut(statut, PageRequest.of(page, size)));
    }

    @Operation(summary = "Véhicules par ville et catégorie")
    @ApiResponse(responseCode = "200", description = "Liste filtrée par ville et catégorie")
    @GetMapping("/recherche/ville-categorie")
    public ResponseEntity<List<VehiculeDto>> findByVilleAndCategorie(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie) {
        return ResponseEntity.ok(vehiculeService.findByAgenceVilleAndCategorie(ville, categorie));
    }

    @Operation(summary = "Vérifier si un véhicule a un statut donné")
    @ApiResponse(responseCode = "200", description = "Résultat boolean")
    @GetMapping("/recherche/statut-exists")
    public ResponseEntity<Map<String, Boolean>> existsByStatut(
            @RequestParam Long vehiculeId,
            @RequestParam StatutVehicule statut) {
        return ResponseEntity.ok(Map.of("existe", vehiculeService.existsByIdAndStatut(vehiculeId, statut)));
    }

    @Operation(summary = "Compter les véhicules par statut")
    @ApiResponse(responseCode = "200", description = "Nombre de véhicules")
    @GetMapping("/recherche/statut-count")
    public ResponseEntity<Map<String, Long>> countByStatut(@RequestParam StatutVehicule statut) {
        return ResponseEntity.ok(Map.of("total", vehiculeService.countByStatut(statut)));
    }

    @Operation(summary = "Véhicules dont le tarif est inférieur à une valeur")
    @ApiResponse(responseCode = "200", description = "Liste filtrée par tarif maximum")
    @GetMapping("/recherche/tarif-moins")
    public ResponseEntity<List<VehiculeDto>> findByTarifMoins(@RequestParam BigDecimal tarif) {
        return ResponseEntity.ok(vehiculeService.findByTarifLessThan(tarif));
    }

    @Operation(summary = "Véhicules dont le tarif est supérieur à une valeur")
    @ApiResponse(responseCode = "200", description = "Liste filtrée par tarif minimum")
    @GetMapping("/recherche/tarif-plus")
    public ResponseEntity<List<VehiculeDto>> findByTarifPlus(@RequestParam BigDecimal tarif) {
        return ResponseEntity.ok(vehiculeService.findByTarifGreaterThan(tarif));
    }

    @Operation(summary = "Tous les véhicules triés par tarif croissant")
    @ApiResponse(responseCode = "200", description = "Liste triée")
    @GetMapping("/recherche/tri-tarif")
    public ResponseEntity<List<VehiculeDto>> findAllSortedByTarif() {
        return ResponseEntity.ok(vehiculeService.findAllOrderByTarifAsc());
    }

    // =========================================================================
    // Atelier 8 — Partie II : JPQL
    // GET /vehicules/disponibles?ville=Tunis&categorie=CITADINE&dateDebut=2027-01-01&dateFin=2027-01-07
    // GET /vehicules/a-releaser?date=2027-01-13
    // =========================================================================

    @Operation(summary = "Rechercher les véhicules disponibles par ville, catégorie et période")
    @ApiResponse(responseCode = "200", description = "Véhicules disponibles sans réservation chevauchante")
    @GetMapping("/disponibles")
    public ResponseEntity<List<VehiculeDto>> rechercherDisponibles(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return ResponseEntity.ok(vehiculeService.rechercherVehiculesDisponibles(ville, categorie, dateDebut, dateFin));
    }

    @Operation(summary = "Véhicules dont la réservation est terminée à une date donnée")
    @ApiResponse(responseCode = "200", description = "Véhicules à libérer")
    @GetMapping("/a-releaser")
    public ResponseEntity<List<VehiculeDto>> trouverAReleaser(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(vehiculeService.trouverVehiculesAReleaser(date));
    }

    // -------------------------------------------------------------------------
    // Atelier 10 — Endpoint temporaire pour tester PerformanceAspect
    // -------------------------------------------------------------------------

    @Operation(summary = "Test de performance AOP (temporaire)")
    @ApiResponse(responseCode = "200", description = "Test exécuté")
    @GetMapping("/test-performance")
    public ResponseEntity<String> testerPerformanceAOP() {
        long iterations = vehiculeService.testerPerformanceAOP();
        return ResponseEntity.ok("Test terminé. Nombre d'itérations : " + iterations);
    }
}

