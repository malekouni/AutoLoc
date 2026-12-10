package tn.esprit.tpautoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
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
import tn.esprit.tpautoloc.service.IClientService;
import tn.esprit.tpautoloc.web.dto.ClientDto;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "Gestion des clients")
public class ClientController {

    private final IClientService clientService;

    // =========================================================================
    // CRUD de base
    // =========================================================================

    @Operation(summary = "Lister les clients")
    @ApiResponse(responseCode = "200", description = "Liste des clients")
    @GetMapping
    public ResponseEntity<List<ClientDto>> findAll() {
        return ResponseEntity.ok(clientService.findAll());
    }

    @Operation(summary = "Consulter un client")
    @ApiResponse(responseCode = "200", description = "Client trouvé")
    @ApiResponse(responseCode = "404", description = "Client introuvable")
    @GetMapping("/{id}")
    public ResponseEntity<ClientDto> findById(
            @Parameter(description = "Identifiant du client") @PathVariable Long id) {
        return ResponseEntity.ok(clientService.findById(id));
    }

    @Operation(summary = "Créer un client")
    @ApiResponse(responseCode = "201", description = "Client créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    public ResponseEntity<ClientDto> create(@Valid @RequestBody ClientDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.create(dto));
    }

    @Operation(summary = "Modifier un client")
    @ApiResponse(responseCode = "200", description = "Client modifié")
    @ApiResponse(responseCode = "404", description = "Client introuvable")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PutMapping("/{id}")
    public ResponseEntity<ClientDto> update(
            @Parameter(description = "Identifiant du client") @PathVariable Long id,
            @Valid @RequestBody ClientDto dto) {
        return ResponseEntity.ok(clientService.update(id, dto));
    }

    @Operation(summary = "Supprimer un client")
    @ApiResponse(responseCode = "204", description = "Client supprimé")
    @ApiResponse(responseCode = "404", description = "Client introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(
            @Parameter(description = "Identifiant du client") @PathVariable Long id) {
        clientService.deleteById(id);
    }

    // =========================================================================
    // Atelier 8 — Query Methods
    // =========================================================================

    @Operation(summary = "Rechercher un client par email")
    @ApiResponse(responseCode = "200", description = "Client trouvé")
    @ApiResponse(responseCode = "404", description = "Aucun client avec cet email")
    @GetMapping("/recherche/email")
    public ResponseEntity<ClientDto> findByEmail(@RequestParam String email) {
        return clientService.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'email " + email));
    }

    @Operation(summary = "Rechercher un client par numéro de permis")
    @ApiResponse(responseCode = "200", description = "Client trouvé")
    @ApiResponse(responseCode = "404", description = "Aucun client avec ce permis")
    @GetMapping("/recherche/permis")
    public ResponseEntity<ClientDto> findByNumPermis(@RequestParam String numPermis) {
        return clientService.findByNumPermis(numPermis)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec le permis " + numPermis));
    }

    @Operation(summary = "Rechercher des clients par nom (contient)")
    @ApiResponse(responseCode = "200", description = "Liste des clients correspondants")
    @GetMapping("/recherche/nom")
    public ResponseEntity<List<ClientDto>> findByNomContaining(@RequestParam String nom) {
        return ResponseEntity.ok(clientService.findByNomContaining(nom));
    }

    @Operation(summary = "Vérifier si un email existe")
    @ApiResponse(responseCode = "200", description = "Résultat boolean")
    @GetMapping("/recherche/email-exists")
    public ResponseEntity<Map<String, Boolean>> existsByEmail(@RequestParam String email) {
        return ResponseEntity.ok(Map.of("existe", clientService.existsByEmail(email)));
    }
}
