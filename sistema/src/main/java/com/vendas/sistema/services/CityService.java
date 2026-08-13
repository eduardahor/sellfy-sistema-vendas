package com.vendas.sistema.services;

import com.vendas.sistema.dto.CityRequestDTO;
import com.vendas.sistema.dto.CityResponseDTO;
import com.vendas.sistema.models.City;
import com.vendas.sistema.models.State;
import com.vendas.sistema.repository.CityRepository;
import com.vendas.sistema.repository.StateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CityService {

    private final CityRepository cityRepository;
    private final StateRepository stateRepository;

    public CityService(CityRepository cityRepository, StateRepository stateRepository) {
        this.cityRepository = cityRepository;
        this.stateRepository = stateRepository;
    }

    @Transactional(readOnly = true)
    public List<CityResponseDTO> findAll() {
        return cityRepository.findAll()
                .stream()
                .map(CityResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public CityResponseDTO save(CityRequestDTO dto) {
        State state = stateRepository.findById(dto.stateId())
                .orElseThrow(() -> new IllegalArgumentException("Estado não encontrado com o ID: " + dto.stateId()));

        City city = new City();
        city.setId(dto.id());
        city.setName(dto.name());
        city.setCep(dto.cep());
        city.setState(state);

        City savedCity = cityRepository.save(city);
        return CityResponseDTO.fromEntity(savedCity);
    }

    @Transactional(readOnly = true)
    public CityRequestDTO findByIdForEdit(Long id) {
        City city = cityRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cidade não encontrada com o ID: " + id));
        return new CityRequestDTO(city.getId(), city.getName(), city.getCep(), city.getState().getId());
    }

    @Transactional
    public void deleteById(Long id) {
        if (!cityRepository.existsById(id)) {
            throw new IllegalArgumentException("Cidade não encontrada com o ID: " + id);
        }
        cityRepository.deleteById(id);
    }
}
