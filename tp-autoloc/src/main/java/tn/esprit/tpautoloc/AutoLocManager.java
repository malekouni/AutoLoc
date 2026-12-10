package tn.esprit.tpautoloc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Partie 1 — AutoLoc v0 : classe problématique intentionnelle.
 *
 * PROBLÈMES (réponses aux questions du TP) :
 *
 * Q1 — Responsabilités présentes dans cette seule classe :
 *   1. Calcul du prix de location (logique tarifaire)
 *   2. Création et sauvegarde du contrat (persistance)
 *   3. Envoi de notifications email ET SMS (communication)
 *   4. Enregistrement du paiement (comptabilité)
 *   → Violation du SRP : une classe = une seule raison de changer.
 *
 * Q2 — Principes SOLID non respectés :
 *   • SRP (Single Responsibility) : 4 responsabilités dans une seule classe.
 *   • OCP (Open/Closed)          : ajouter un tarif impose de modifier cette classe.
 *   • DIP (Dependency Inversion) : dépendances sur des implémentations concrètes
 *                                   (logs) et non sur des abstractions.
 *
 * Q3 — Ajout d'un nouveau type "PleinesAison" :
 *   • Il faut modifier directement le code existant (nouveau else-if).
 *   • Risque de régression sur les autres types.
 *   • Violation de l'OCP : une entité logicielle doit être ouverte à l'extension
 *     mais fermée à la modification.
 */
public class AutoLocManager {

    private static final Logger log = LoggerFactory.getLogger(AutoLocManager.class);

    public void louerVehicule(String typeReservation, int nombreJours, String clientEmail) {
        double prix = 0;
        if ("LongDuree".equals(typeReservation)) {
            prix = (double) nombreJours * 120;
        } else if ("Weekend".equals(typeReservation)) {
            prix = (double) nombreJours * 180;
        } else if ("Standard".equals(typeReservation)) {
            prix = (double) nombreJours * 150;
        }
        log.info("Contrat créé");
        log.info("Prix total : {}", prix);
        envoyerEmail(clientEmail);
        enregistrerPaiement();
        sauvegarderContrat();
    }

    private void envoyerEmail(String email) {
        log.info("Email envoyé à {}", email);
    }

    private void sauvegarderContrat() {
        log.info("Contrat sauvegardé");
    }

    private void enregistrerPaiement() {
        log.info("Paiement enregistré");
    }
}
