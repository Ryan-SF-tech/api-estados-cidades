package com.ryanmansano.estadoscidades.dto;

import com.ryanmansano.estadoscidades.model.Regiao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EstadoRequest(

        @Schema(example = "PR")
        @NotBlank(message = "A sigla é obrigatória.")
        @Pattern(regexp = "[A-Za-z]{2}", message = "A sigla deve ter exatamente 2 letras.")
        String sigla,

        @Schema(example = "Paraná")
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 60, message = "O nome deve ter no máximo 60 caracteres.")
        String nome,

        @Schema(example = "SUL")
        @NotNull(message = "A região é obrigatória.")
        Regiao regiao
) {
}
