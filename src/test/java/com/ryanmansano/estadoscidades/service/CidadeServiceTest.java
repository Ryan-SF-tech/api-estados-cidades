package com.ryanmansano.estadoscidades.service;

import com.ryanmansano.estadoscidades.dto.CidadeRequest;
import com.ryanmansano.estadoscidades.dto.CidadeResponse;
import com.ryanmansano.estadoscidades.exception.RecursoNaoEncontradoException;
import com.ryanmansano.estadoscidades.exception.RegraDeNegocioException;
import com.ryanmansano.estadoscidades.model.Cidade;
import com.ryanmansano.estadoscidades.model.Estado;
import com.ryanmansano.estadoscidades.model.Regiao;
import com.ryanmansano.estadoscidades.repository.CidadeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CidadeServiceTest {

    @Mock
    private CidadeRepository cidadeRepository;

    @Mock
    private EstadoService estadoService;

    @InjectMocks
    private CidadeService cidadeService;

    private final Estado parana = new Estado("PR", "Paraná", Regiao.SUL);

    @Test
    void criarCidadeValida() {
        when(estadoService.buscarEntidade("pr")).thenReturn(parana);
        when(cidadeRepository.existsByEstadoIdAndNomeIgnoreCase(parana.getId(), "Paranavaí")).thenReturn(false);
        when(cidadeRepository.save(any(Cidade.class))).thenAnswer(inv -> inv.getArgument(0));

        CidadeResponse resposta = cidadeService.criar(new CidadeRequest("  Paranavaí ", "pr", null));

        assertThat(resposta.nome()).isEqualTo("Paranavaí");
        assertThat(resposta.uf()).isEqualTo("PR");
        assertThat(resposta.capital()).isFalse();
    }

    @Test
    void criarCidadeRepetidaNoMesmoEstadoLancaRegraDeNegocio() {
        when(estadoService.buscarEntidade("PR")).thenReturn(parana);
        when(cidadeRepository.existsByEstadoIdAndNomeIgnoreCase(parana.getId(), "maringá")).thenReturn(true);

        assertThatThrownBy(() -> cidadeService.criar(new CidadeRequest("maringá", "PR", false)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("já está cadastrada");
        verify(cidadeRepository, never()).save(any());
    }

    @Test
    void criarSegundaCapitalNoMesmoEstadoLancaRegraDeNegocio() {
        when(estadoService.buscarEntidade("PR")).thenReturn(parana);
        when(cidadeRepository.existsByEstadoIdAndNomeIgnoreCase(parana.getId(), "Londrina")).thenReturn(false);
        when(cidadeRepository.existsByEstadoIdAndCapitalTrue(parana.getId())).thenReturn(true);

        assertThatThrownBy(() -> cidadeService.criar(new CidadeRequest("Londrina", "PR", true)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("capital");
        verify(cidadeRepository, never()).save(any());
    }

    @Test
    void criarEmEstadoInexistentePropagaNaoEncontrado() {
        when(estadoService.buscarEntidade("XX"))
                .thenThrow(new RecursoNaoEncontradoException("Estado com sigla XX não encontrado."));

        assertThatThrownBy(() -> cidadeService.criar(new CidadeRequest("Cidade", "XX", false)))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void buscarPorIdInexistenteLancaNaoEncontrado() {
        when(cidadeRepository.buscarComEstado(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cidadeService.buscarPorId(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("99");
    }

    @Test
    void atualizarPermiteManterOProprioNome() {
        Cidade cidade = new Cidade("Umuarama", false, parana);
        when(cidadeRepository.buscarComEstado(5L)).thenReturn(Optional.of(cidade));
        when(estadoService.buscarEntidade("PR")).thenReturn(parana);
        when(cidadeRepository.existsByEstadoIdAndNomeIgnoreCaseAndIdNot(parana.getId(), "Umuarama", 5L)).thenReturn(false);

        CidadeResponse resposta = cidadeService.atualizar(5L, new CidadeRequest("Umuarama", "PR", false));

        assertThat(resposta.nome()).isEqualTo("Umuarama");
    }
}
