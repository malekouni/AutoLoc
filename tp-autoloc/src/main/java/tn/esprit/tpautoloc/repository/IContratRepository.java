package tn.esprit.tpautoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpautoloc.domain.Contrat;
import tn.esprit.tpautoloc.web.dto.query.ChiffreAffaireAgenceDTO;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {

    // Exercice 9.1 — Chiffre d'affaires par agence
    @Query("SELECT new tn.esprit.tpautoloc.web.dto.query.ChiffreAffaireAgenceDTO(" +
           "v.agence.idAgence, v.agence.nom, SUM(c.montantTotal)) " +
           "FROM Reservation r " +
           "JOIN r.vehicule v " +
           "JOIN r.contrat c " +
           "WHERE c.valide = true " +
           "AND v.agence IS NOT NULL " +
           "AND c IS NOT NULL " +
           "GROUP BY v.agence.idAgence, v.agence.nom")
    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();

    // Exercice 9.2 — Contrats arrivant à échéance proche (basé sur dateSignature)
    @Query("SELECT c FROM Contrat c JOIN c.reservation r " +
           "WHERE r.dateFin BETWEEN :dateDebut AND :dateFin")
    List<Contrat> trouverContratsAEcheanceProche(
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin);
}
