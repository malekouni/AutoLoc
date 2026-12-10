package tn.esprit.tpautoloc.service;

import java.util.List;
import tn.esprit.tpautoloc.web.dto.ContratDto;
import tn.esprit.tpautoloc.web.dto.query.ChiffreAffaireAgenceDTO;

public interface IContratService {

    ContratDto create(ContratDto dto);
    ContratDto findById(Long id);
    List<ContratDto> findAll();
    ContratDto update(Long id, ContratDto dto);
    void deleteById(Long id);

    // Atelier 8 — Partie II JPQL
    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();
}
