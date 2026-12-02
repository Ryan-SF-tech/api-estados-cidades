package com.ryanmansano.estadoscidades.controller;

import com.ryanmansano.estadoscidades.dto.CidadeResponse;
import com.ryanmansano.estadoscidades.dto.EstadoRequest;
import com.ryanmansano.estadoscidades.dto.EstadoResponse;
import com.ryanmansano.estadoscidades.model.Regiao;
import com.ryanmansano.estadoscidades.service.EstadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/estados")
@Tag(name = "Estados", description = "Unidades federativas do Brasil")
public class EstadoController {

    private final EstadoService estadoService;

    public EstadoController(EstadoService estadoService) {
        this.estadoService = estadoService;
    }

    @GetMapping
    @Operation(summary = "Lista os estados, com filtro opcional por região")
    public List<EstadoResponse> listar(@RequestParam(required = false) Regiao regiao) {
        return estadoService.listar(regiao);
    }

    @GetMapping("/{sigla}")
    @Operation(summary = "Busca um estado pela sigla (ex.: PR)")
    public EstadoResponse buscar(@PathVariable String sigla) {
        return estadoService.buscar(sigla);
    }

    @GetMapping("/{sigla}/cidades")
    @Operation(summary = "Lista as cidades de um estado")
    public List<CidadeResponse> listarCidades(@PathVariable String sigla) {
        return estadoService.listarCidades(sigla);
    }

    @GetMapping("/{sigla}/capital")
    @Operation(summary = "Retorna a capital de um estado")
    public CidadeResponse buscarCapital(@PathVariable String sigla) {
        return estadoService.buscarCapital(sigla);
    }

    @PostMapping
    @Operation(summary = "Cadastra um estado")
    public ResponseEntity<EstadoResponse> criar(@Valid @RequestBody EstadoRequest request) {
        EstadoResponse criado = estadoService.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{sigla}").buildAndExpand(criado.sigla()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{sigla}")
    @Operation(summary = "Atualiza um estado")
    public EstadoResponse atualizar(@PathVariable String sigla, @Valid @RequestBody EstadoRequest request) {
        return estadoService.atualizar(sigla, request);
    }

    @DeleteMapping("/{sigla}")
    @Operation(summary = "Exclui um estado (somente se não tiver cidades)")
    public ResponseEntity<Void> excluir(@PathVariable String sigla) {
        estadoService.excluir(sigla);
        return ResponseEntity.noContent().build();
    }
}
