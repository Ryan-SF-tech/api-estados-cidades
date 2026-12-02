package com.ryanmansano.estadoscidades.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CidadeRequest(

        @Schema(example = "Paranavaí")
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String nome,

        @Schema(example = "PR")
        @NotBlank(message = "A sigla do estado (uf) é obrigatória.")
        @Pattern(regexp = "[A-Za-z]{2}", message = "A uf deve ter exatamente 2 letras.")
        String uf,

        @Schema(example = "false", description = "Se não for informado, a cidade não é capital.")
        Boolean capital
) {

    public boolean ehCapital() {
        return Boolean.TRUE.equals(capital);
    }
}
