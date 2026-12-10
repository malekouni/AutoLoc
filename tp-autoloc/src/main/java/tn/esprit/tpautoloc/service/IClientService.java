package tn.esprit.tpautoloc.service;

import java.util.List;
import java.util.Optional;
import tn.esprit.tpautoloc.web.dto.ClientDto;

public interface IClientService {

    ClientDto create(ClientDto dto);
    ClientDto findById(Long id);
    List<ClientDto> findAll();
    ClientDto update(Long id, ClientDto dto);
    void deleteById(Long id);

    // Atelier 8
    Optional<ClientDto> findByEmail(String email);
    Optional<ClientDto> findByNumPermis(String numPermis);
    List<ClientDto> findByNomContaining(String nom);
    boolean existsByEmail(String email);
}
