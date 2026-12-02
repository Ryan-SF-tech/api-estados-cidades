package com.ryanmansano.estadoscidades.service;

import com.ryanmansano.estadoscidades.dto.EstadoRequest;
import com.ryanmansano.estadoscidades.dto.EstadoResponse;
import com.ryanmansano.estadoscidades.exception.RecursoNaoEncontradoException;
import com.ryanmansano.estadoscidades.exception.RegraDeNegocioException;
import com.ryanmansano.estadoscidades.model.Estado;
import com.ryanmansano.estadoscidades.model.Regiao;
import com.ryanmansano.estadoscidades.repository.CidadeRepository;
import com.ryanmansano.estadoscidades.repository.EstadoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
class EstadoServiceTest {

    @Mock
    private EstadoRepository estadoRepository;

    @Mock
    private CidadeRepository cidadeRepository;

    @InjectMocks
    private EstadoService estadoService;

    @Test
    void criarNormalizaSiglaParaMaiusculas() {
        when(estadoRepository.existsBySigla("PR")).thenReturn(false);
        when(estadoRepository.save(any(Estado.class))).thenAnswer(inv -> inv.getArgument(0));

        EstadoResponse resposta = estadoService.criar(new EstadoRequest(" pr ", " Paraná ", Regiao.SUL));

        ArgumentCaptor<Estado> salvo = ArgumentCaptor.forClass(Estado.class);
        verify(estadoRepository).save(salvo.capture());
        assertThat(salvo.getValue().getSigla()).isEqualTo("PR");
        assertThat(salvo.getValue().getNome()).isEqualTo("Paraná");
        assertThat(resposta.regiao()).isEqualTo(Regiao.SUL);
    }

    @Test
    void criarComSiglaRepetidaLancaRegraDeNegocio() {
        when(estadoRepository.existsBySigla("SP")).thenReturn(true);

        assertThatThrownBy(() -> estadoService.criar(new EstadoRequest("sp", "São Paulo", Regiao.SUDESTE)))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("SP");
        verify(estadoRepository, never()).save(any());
    }

    @Test
    void buscarSiglaInexistenteLancaNaoEncontrado() {
        when(estadoRepository.findBySigla("XX")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> estadoService.buscar("xx"))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("XX");
    }

    @Test
    void excluirEstadoComCidadesLancaRegraDeNegocio() {
        Estado parana = new Estado("PR", "Paraná", Regiao.SUL);
        when(estadoRepository.findBySigla("PR")).thenReturn(Optional.of(parana));
        when(cidadeRepository.countByEstadoId(parana.getId())).thenReturn(3L);

        assertThatThrownBy(() -> estadoService.excluir("PR"))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("3 cidade");
        verify(estadoRepository, never()).delete(any());
    }

    @Test
    void excluirEstadoSemCidadesRemove() {
        Estado novo = new Estado("XY", "Teste", Regiao.NORTE);
        when(estadoRepository.findBySigla("XY")).thenReturn(Optional.of(novo));
        when(cidadeRepository.countByEstadoId(novo.getId())).thenReturn(0L);

        estadoService.excluir("xy");

        verify(estadoRepository).delete(novo);
    }

    @Test
    void atualizarParaSiglaDeOutroEstadoLancaRegraDeNegocio() {
        Estado parana = new Estado("PR", "Paraná", Regiao.SUL);
        when(estadoRepository.findBySigla("PR")).thenReturn(Optional.of(parana));
        when(estadoRepository.existsBySigla("SC")).thenReturn(true);

        assertThatThrownBy(() -> estadoService.atualizar("PR", new EstadoRequest("SC", "Paraná", Regiao.SUL)))
                .isInstanceOf(RegraDeNegocioException.class);
    }
}
