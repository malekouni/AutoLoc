package tn.esprit.tpautoloc.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.tpautoloc.scheduler.ContratEcheanceScheduler;
import tn.esprit.tpautoloc.scheduler.VehiculeReleaseScheduler;

/**
 * Contrôleur temporaire pour tester manuellement les schedulers.
 * À supprimer ou protéger avant la mise en production.
 */
@RestController
@RequestMapping("/test-scheduler")
@RequiredArgsConstructor
public class SchedulerTestController {

    private final ContratEcheanceScheduler contratScheduler;
    private final VehiculeReleaseScheduler vehiculeScheduler;

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("Pong! Le controleur fonctionne.");
    }

    @PostMapping("/contrats-echeance")
    public ResponseEntity<String> testerEcheances() {
        contratScheduler.alerterContratsAEcheance();
        return ResponseEntity.ok("Traitement execute. Verifier les logs.");
    }

    @PostMapping("/liberation-vehicules")
    public ResponseEntity<String> testerLiberation() {
        vehiculeScheduler.libererVehicules();
        return ResponseEntity.ok("Traitement execute. Verifier les logs.");
    }
}
