package com.ryanmansano.estadoscidades.service;

import com.ryanmansano.estadoscidades.dto.CidadeResponse;
import com.ryanmansano.estadoscidades.dto.EstadoRequest;
import com.ryanmansano.estadoscidades.dto.EstadoResponse;
import com.ryanmansano.estadoscidades.exception.RecursoNaoEncontradoException;
import com.ryanmansano.estadoscidades.exception.RegraDeNegocioException;
import com.ryanmansano.estadoscidades.model.Estado;
import com.ryanmansano.estadoscidades.model.Regiao;
import com.ryanmansano.estadoscidades.repository.CidadeRepository;
import com.ryanmansano.estadoscidades.repository.EstadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class EstadoService {

    private final EstadoRepository estadoRepository;
    private final CidadeRepository cidadeRepository;

    public EstadoService(EstadoRepository estadoRepository, CidadeRepository cidadeRepository) {
        this.estadoRepository = estadoRepository;
        this.cidadeRepository = cidadeRepository;
    }

    @Transactional(readOnly = true)
    public List<EstadoResponse> listar(Regiao regiao) {
        List<Estado> estados = regiao == null
                ? estadoRepository.findAllByOrderByNomeAsc()
                : estadoRepository.findByRegiaoOrderByNomeAsc(regiao);
        return estados.stream().map(EstadoResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public EstadoResponse buscar(String sigla) {
        return EstadoResponse.de(buscarEntidade(sigla));
    }

    @Transactional(readOnly = true)
    public List<CidadeResponse> listarCidades(String sigla) {
        Estado estado = buscarEntidade(sigla);
        return cidadeRepository.listarPorEstado(estado.getId()).stream().map(CidadeResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public CidadeResponse buscarCapital(String sigla) {
        Estado estado = buscarEntidade(sigla);
        return cidadeRepository.buscarCapital(estado.getId())
                .map(CidadeResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "O estado " + estado.getSigla() + " não tem capital cadastrada."));
    }

    @Transactional
    public EstadoResponse criar(EstadoRequest request) {
        String sigla = normalizarSigla(request.sigla());
        if (estadoRepository.existsBySigla(sigla)) {
            throw new RegraDeNegocioException("Já existe um estado com a sigla " + sigla + ".");
        }
        Estado estado = new Estado(sigla, request.nome().trim(), request.regiao());
        return EstadoResponse.de(estadoRepository.save(estado));
    }

    @Transactional
    public EstadoResponse atualizar(String sigla, EstadoRequest request) {
        Estado estado = buscarEntidade(sigla);
        String novaSigla = normalizarSigla(request.sigla());
        if (!novaSigla.equals(estado.getSigla()) && estadoRepository.existsBySigla(novaSigla)) {
            throw new RegraDeNegocioException("Já existe um estado com a sigla " + novaSigla + ".");
        }
        estado.atualizar(novaSigla, request.nome().trim(), request.regiao());
        return EstadoResponse.de(estado);
    }

    @Transactional
    public void excluir(String sigla) {
        Estado estado = buscarEntidade(sigla);
        long quantidade = cidadeRepository.countByEstadoId(estado.getId());
        if (quantidade > 0) {
            throw new RegraDeNegocioException(
                    "Não é possível excluir " + estado.getSigla() + ": existem " + quantidade + " cidade(s) cadastrada(s).");
        }
        estadoRepository.delete(estado);
    }

    /**
     * Usado também pelo serviço de cidades para localizar o estado pela sigla.
     */
    @Transactional(readOnly = true)
    public Estado buscarEntidade(String sigla) {
        String siglaNormalizada = normalizarSigla(sigla);
        return estadoRepository.findBySigla(siglaNormalizada)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Estado com sigla " + siglaNormalizada + " não encontrado."));
    }

    static String normalizarSigla(String sigla) {
        return sigla == null ? null : sigla.trim().toUpperCase(Locale.ROOT);
    }
}
