package com.ryanmansano.estadoscidades.dto;

import com.ryanmansano.estadoscidades.model.Cidade;

public record CidadeResponse(Long id, String nome, boolean capital, String uf, String estado) {

    public static CidadeResponse de(Cidade cidade) {
        return new CidadeResponse(
                cidade.getId(),
                cidade.getNome(),
                cidade.isCapital(),
                cidade.getEstado().getSigla(),
                cidade.getEstado().getNome());
    }
}
