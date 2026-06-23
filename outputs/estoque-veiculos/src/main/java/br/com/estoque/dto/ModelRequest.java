package br.com.estoque.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ModelRequest(
        @NotBlank(message = "O nome do modelo e obrigatorio")
        @Size(max = 100, message = "O nome do modelo deve ter no maximo 100 caracteres")
        String name,
        @NotNull(message = "A marca e obrigatoria")
        Long brandId
) {
}
