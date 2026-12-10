package tn.esprit.tpautoloc.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tn.esprit.tpautoloc.config.AgenceGlobalConfig;
import tn.esprit.tpautoloc.domain.Contrat;
import tn.esprit.tpautoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Scheduler pour détecter les contrats proches de leur échéance.
 * Exécution quotidienne à 07h00.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ContratEcheanceScheduler {

    private final IContratRepository contratRepository;

    @Scheduled(cron = "*/30 * * * * *") // Toutes les 30 secondes (TEST)
    // @Scheduled(cron = "0 0 7 * * *") // Production : tous les jours à 07h00
    public void alerterContratsAEcheance() {
        int seuilHeures = AgenceGlobalConfig.getInstance().getSeuilAlerteEcheanceHeures();
        LocalDate aujourdhui = LocalDate.now();
        LocalDate dateLimite = aujourdhui.plusDays(Math.max(seuilHeures / 24, 1));

        List<Contrat> contrats = contratRepository.trouverContratsAEcheanceProche(aujourdhui, dateLimite);

        contrats.forEach(c -> log.warn(
                "[ALERTE ECHEANCE] Contrat #{} - reservation #{} - seuil {}h",
                c.getIdContrat(),
                c.getReservation() != null ? c.getReservation().getIdReservation() : "N/A",
                seuilHeures
        ));

        log.info("[SCHEDULER] {} contrat(s) detecte(s)", contrats.size());
    }
}
