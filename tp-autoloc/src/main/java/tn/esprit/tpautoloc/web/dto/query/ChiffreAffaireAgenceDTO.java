package tn.esprit.tpautoloc.web.dto.query;

import java.math.BigDecimal;

/**
 * Projection DTO (record) — Exercice 9 : Chiffre d'affaires par agence.
 */
public record ChiffreAffaireAgenceDTO(
        Long agenceId,
        String nomAgence,
        BigDecimal chiffreAffaires) {
}
