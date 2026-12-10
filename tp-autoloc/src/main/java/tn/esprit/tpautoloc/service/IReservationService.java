package tn.esprit.tpautoloc.service;

import org.springframework.data.domain.Pageable;
import java.util.List;
import tn.esprit.tpautoloc.web.dto.ReservationRequestDTO;
import tn.esprit.tpautoloc.web.dto.ReservationResponseDTO;
import tn.esprit.tpautoloc.web.dto.query.TopClientDTO;

public interface IReservationService {

    ReservationResponseDTO create(ReservationRequestDTO dto);
    ReservationResponseDTO findById(Long id);
    List<ReservationResponseDTO> findAll();
    ReservationResponseDTO update(Long id, ReservationRequestDTO dto);
    void deleteById(Long id);

    // Atelier 8 — Partie II JPQL
    List<TopClientDTO> topClients(Pageable pageable);
}
