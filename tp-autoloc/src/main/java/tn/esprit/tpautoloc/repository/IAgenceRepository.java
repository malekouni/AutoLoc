package tn.esprit.tpautoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.tpautoloc.domain.Agence;

import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // Exercice 5 — Recherche d'agences
    List<Agence> findByVille(String ville);
    List<Agence> findByNomContaining(String nom);
}
