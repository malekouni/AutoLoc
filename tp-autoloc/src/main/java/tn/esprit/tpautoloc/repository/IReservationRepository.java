package tn.esprit.tpautoloc.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.tpautoloc.domain.Reservation;
import tn.esprit.tpautoloc.domain.enums.StatutReservation;
import tn.esprit.tpautoloc.web.dto.query.TopClientDTO;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    // Exercice 3 — Recherche de réservations
    List<Reservation> findByClientIdClient(Long idClient);
    List<Reservation> findByVehicule_IdVehiculeAndStatutNot(Long vehiculeId, StatutReservation statut);
    List<Reservation> findByStatut(StatutReservation statut);
    List<Reservation> findByDateDebutBetween(LocalDate debut, LocalDate fin);
    List<Reservation> findByDateFinAfter(LocalDate date);
    List<Reservation> findByStatutAndVehiculeAgenceIdAgence(StatutReservation statut, Long agenceId);
    boolean existsByVehicule_IdVehiculeAndStatut(Long vehiculeId, StatutReservation statut);

    // Exercice 8 — Top 5 clients par nombre de réservations
    @Query("SELECT new tn.esprit.tpautoloc.web.dto.query.TopClientDTO(" +
           "r.client.idClient, r.client.nom, r.client.prenom, COUNT(r)) " +
           "FROM Reservation r " +
           "GROUP BY r.client.idClient, r.client.nom, r.client.prenom " +
           "ORDER BY COUNT(r) DESC")
    List<TopClientDTO> topClients(Pageable pageable);
}
