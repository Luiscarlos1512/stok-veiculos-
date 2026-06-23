package br.com.estoque.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BrandRequest(
        @NotBlank(message = "O nome da marca e obrigatorio")
        @Size(max = 80, message = "O nome da marca deve ter no maximo 80 caracteres")
        String name
) {
}
