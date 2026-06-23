package br.com.estoque.dto;

import br.com.estoque.domain.VehicleStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record VehicleRequest(
        @NotNull(message = "O modelo e obrigatorio") Long modelId,
        @NotNull(message = "O ano e obrigatorio")
        @Min(value = 1886, message = "O ano deve ser igual ou posterior a 1886")
        @Max(value = 2100, message = "O ano deve ser igual ou anterior a 2100") Integer year,
        @NotBlank(message = "A cor e obrigatoria")
        @Size(max = 40, message = "A cor deve ter no maximo 40 caracteres") String color,
        @NotNull(message = "O preco e obrigatorio")
        @DecimalMin(value = "0.01", message = "O preco deve ser maior que zero") BigDecimal price,
        @NotNull(message = "A quilometragem e obrigatoria")
        @Min(value = 0, message = "A quilometragem nao pode ser negativa") Long mileage,
        @NotNull(message = "O status e obrigatorio") VehicleStatus status
) {
}
