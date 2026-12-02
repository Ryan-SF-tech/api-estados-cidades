package com.ryanmansano.estadoscidades.service;

import com.ryanmansano.estadoscidades.dto.CidadeRequest;
import com.ryanmansano.estadoscidades.dto.CidadeResponse;
import com.ryanmansano.estadoscidades.exception.RecursoNaoEncontradoException;
import com.ryanmansano.estadoscidades.exception.RegraDeNegocioException;
import com.ryanmansano.estadoscidades.model.Cidade;
import com.ryanmansano.estadoscidades.model.Estado;
import com.ryanmansano.estadoscidades.repository.CidadeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CidadeService {

    private final CidadeRepository cidadeRepository;
    private final EstadoService estadoService;

    public CidadeService(CidadeRepository cidadeRepository, EstadoService estadoService) {
        this.cidadeRepository = cidadeRepository;
        this.estadoService = estadoService;
    }

    @Transactional(readOnly = true)
    public Page<CidadeResponse> buscar(String nome, String uf, Pageable pageable) {
        String filtroNome = (nome == null || nome.isBlank()) ? null : nome.trim();
        String filtroUf = (uf == null || uf.isBlank()) ? null : EstadoService.normalizarSigla(uf);
        return cidadeRepository.buscar(filtroNome, filtroUf, pageable).map(CidadeResponse::de);
    }

    @Transactional(readOnly = true)
    public CidadeResponse buscarPorId(Long id) {
        return CidadeResponse.de(buscarEntidade(id));
    }

    @Transactional
    public CidadeResponse criar(CidadeRequest request) {
        Estado estado = estadoService.buscarEntidade(request.uf());
        String nome = request.nome().trim();

        if (cidadeRepository.existsByEstadoIdAndNomeIgnoreCase(estado.getId(), nome)) {
            throw new RegraDeNegocioException("A cidade " + nome + " já está cadastrada em " + estado.getSigla() + ".");
        }
        if (request.ehCapital() && cidadeRepository.existsByEstadoIdAndCapitalTrue(estado.getId())) {
            throw new RegraDeNegocioException("O estado " + estado.getSigla() + " já tem uma capital cadastrada.");
        }

        Cidade cidade = cidadeRepository.save(new Cidade(nome, request.ehCapital(), estado));
        return CidadeResponse.de(cidade);
    }

    @Transactional
    public CidadeResponse atualizar(Long id, CidadeRequest request) {
        Cidade cidade = buscarEntidade(id);
        Estado estado = estadoService.buscarEntidade(request.uf());
        String nome = request.nome().trim();

        if (cidadeRepository.existsByEstadoIdAndNomeIgnoreCaseAndIdNot(estado.getId(), nome, id)) {
            throw new RegraDeNegocioException("A cidade " + nome + " já está cadastrada em " + estado.getSigla() + ".");
        }
        if (request.ehCapital() && cidadeRepository.existsByEstadoIdAndCapitalTrueAndIdNot(estado.getId(), id)) {
            throw new RegraDeNegocioException("O estado " + estado.getSigla() + " já tem uma capital cadastrada.");
        }

        cidade.atualizar(nome, request.ehCapital(), estado);
        return CidadeResponse.de(cidade);
    }

    @Transactional
    public void excluir(Long id) {
        cidadeRepository.delete(buscarEntidade(id));
    }

    private Cidade buscarEntidade(Long id) {
        return cidadeRepository.buscarComEstado(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cidade com id " + id + " não encontrada."));
    }
}
