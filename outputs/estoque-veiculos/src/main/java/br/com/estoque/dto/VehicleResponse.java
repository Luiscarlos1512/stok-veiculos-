package br.com.estoque.dto;

import br.com.estoque.domain.VehicleStatus;

import java.math.BigDecimal;

public record VehicleResponse(
        Long id,
        Long modelId,
        String modelName,
        Long brandId,
        String brandName,
        Integer year,
        String color,
        BigDecimal price,
        Long mileage,
        VehicleStatus status
) {
}
