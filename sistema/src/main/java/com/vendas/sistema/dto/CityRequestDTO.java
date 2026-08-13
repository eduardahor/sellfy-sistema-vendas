package com.vendas.sistema.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CityRequestDTO(
    Long id,

    @NotBlank(message = "O nome da cidade é obrigatório")
    String name,

    @NotBlank(message = "O CEP é obrigatório")
    @Pattern(regexp = "\\d{5}-\\d{3}", message = "CEP inválido, use o formato 00000-000")
    String cep,

    @NotNull(message = "O estado é obrigatório")
    Long stateId
) {}
