package com.ryanmansano.estadoscidades.controller;

import com.ryanmansano.estadoscidades.dto.CidadeRequest;
import com.ryanmansano.estadoscidades.dto.CidadeResponse;
import com.ryanmansano.estadoscidades.service.CidadeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

@RestController
@RequestMapping("/cidades")
@Tag(name = "Cidades", description = "Cidades brasileiras")
public class CidadeController {

    private final CidadeService cidadeService;

    public CidadeController(CidadeService cidadeService) {
        this.cidadeService = cidadeService;
    }

    @GetMapping
    @Operation(summary = "Busca cidades com filtros opcionais por nome e uf, com paginação")
    public Page<CidadeResponse> buscar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String uf,
            @ParameterObject @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        return cidadeService.buscar(nome, uf, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma cidade pelo id")
    public CidadeResponse buscarPorId(@PathVariable Long id) {
        return cidadeService.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Cadastra uma cidade")
    public ResponseEntity<CidadeResponse> criar(@Valid @RequestBody CidadeRequest request) {
        CidadeResponse criada = cidadeService.criar(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(location).body(criada);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza uma cidade")
    public CidadeResponse atualizar(@PathVariable Long id, @Valid @RequestBody CidadeRequest request) {
        return cidadeService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui uma cidade")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        cidadeService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
