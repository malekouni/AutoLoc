package tn.esprit.tpautoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.tpautoloc.domain.Client;

import java.util.List;
import java.util.Optional;

public interface IClientRepository extends JpaRepository<Client, Long> {

    // Exercice 2 — Recherche de clients
    Optional<Client> findByEmail(String email);
    
    @Query("SELECT c FROM Client c WHERE TRIM(c.numPermis) = TRIM(:numPermis)")
    Optional<Client> findByNumPermis(@Param("numPermis") String numPermis);
    
    List<Client> findByNomContaining(String nom);
    boolean existsByEmail(String email);
}
