package com.ryanmansano.estadoscidades.dto;

import com.ryanmansano.estadoscidades.model.Estado;
import com.ryanmansano.estadoscidades.model.Regiao;

public record EstadoResponse(Long id, String sigla, String nome, Regiao regiao) {

    public static EstadoResponse de(Estado estado) {
        return new EstadoResponse(estado.getId(), estado.getSigla(), estado.getNome(), estado.getRegiao());
    }
}
