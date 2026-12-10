package tn.esprit.tpautoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
import tn.esprit.tpautoloc.exception.ResourceNotFoundException;
import tn.esprit.tpautoloc.service.IAgenceService;
import tn.esprit.tpautoloc.web.dto.AgenceDto;

@RestController
@RequestMapping("/agences")
@RequiredArgsConstructor
@Tag(name = "Agences", description = "Gestion des agences")
public class AgenceController {

    private final IAgenceService agenceService;

    @Operation(summary = "Lister les agences")
    @ApiResponse(responseCode = "200", description = "Liste des agences")
    @GetMapping
    public ResponseEntity<List<AgenceDto>> findAll() {
        return ResponseEntity.ok(agenceService.findAll());
    }

    @Operation(summary = "Consulter une agence")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("/{id}")
    public ResponseEntity<AgenceDto> findById(
            @Parameter(description = "Identifiant de l'agence") @PathVariable Long id) {
        return ResponseEntity.ok(agenceService.findById(id));
    }

    @Operation(summary = "Créer une agence")
    @ApiResponse(responseCode = "201", description = "Agence créée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    public ResponseEntity<AgenceDto> create(@Valid @RequestBody AgenceDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(agenceService.create(dto));
    }

    @Operation(summary = "Modifier une agence")
    @ApiResponse(responseCode = "200", description = "Agence modifiée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PutMapping("/{id}")
    public ResponseEntity<AgenceDto> update(
            @Parameter(description = "Identifiant de l'agence") @PathVariable Long id,
            @Valid @RequestBody AgenceDto dto) {
        return ResponseEntity.ok(agenceService.update(id, dto));
    }

    @Operation(summary = "Supprimer une agence")
    @ApiResponse(responseCode = "204", description = "Agence supprimée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant de l'agence") @PathVariable Long id) {
        agenceService.deleteById(id);
    }

    // =========================================================================
    // Atelier 8 — Query Methods
    // GET /agences/recherche/ville?ville=Tunis
    // GET /agences/recherche/nom?nom=Principale
    // =========================================================================

    @Operation(summary = "Rechercher des agences par ville")
    @ApiResponse(responseCode = "200", description = "Liste des agences de cette ville")
    @GetMapping("/recherche/ville")
    public ResponseEntity<List<AgenceDto>> findByVille(@RequestParam String ville) {
        return ResponseEntity.ok(agenceService.findByVille(ville));
    }

    @Operation(summary = "Rechercher des agences par nom (contient)")
    @ApiResponse(responseCode = "200", description = "Liste des agences correspondantes")
    @GetMapping("/recherche/nom")
    public ResponseEntity<List<AgenceDto>> findByNomContaining(@RequestParam String nom) {
        return ResponseEntity.ok(agenceService.findByNomContaining(nom));
    }

    // -------------------------------------------------------------------------
    // Atelier 10 — Endpoint temporaire pour tester ExceptionHandlingAspect
    // -------------------------------------------------------------------------

    @Operation(summary = "Test d'exception AOP (temporaire)")
    @ApiResponse(responseCode = "500", description = "Exception volontaire")
    @GetMapping("/test-exception")
    public ResponseEntity<Void> testerExceptionAOP() {
        agenceService.testerExceptionAOP();
        return ResponseEntity.noContent().build();
    }
}

