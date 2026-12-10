package tn.esprit.tpautoloc.web.dto.query;

/**
 * Projection DTO (record) — Exercice 8 : Top clients par nombre de réservations.
 */
public record TopClientDTO(
        Long clientId,
        String nom,
        String prenom,
        Long nombreReservations) {
}
