package com.vendas.sistema.dto;

import com.vendas.sistema.models.City;

public record CityResponseDTO(
    Long id,
    String name,
    String cep,
    String stateName
) {
    public static CityResponseDTO fromEntity(City city) {
        return new CityResponseDTO(
            city.getId(),
            city.getName(),
            city.getCep(),
            city.getState() != null ? city.getState().getName() : null
        );
    }
}
