package com.ryanmansano.estadoscidades.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Sobe a aplicação inteira com o H2 e os dados do data.sql e testa a API de ponta a ponta.
 * Cada teste roda numa transação desfeita no final, então um não interfere no outro.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listaOs27Estados() throws Exception {
        mockMvc.perform(get("/estados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(27)));
    }

    @Test
    void filtraEstadosPorRegiao() throws Exception {
        mockMvc.perform(get("/estados").param("regiao", "SUL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].sigla", hasItem("PR")));
    }

    @Test
    void regiaoInvalidaRetorna400() throws Exception {
        mockMvc.perform(get("/estados").param("regiao", "LESTE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscaEstadoSemDiferenciarMaiusculas() throws Exception {
        mockMvc.perform(get("/estados/pr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Paraná"))
                .andExpect(jsonPath("$.regiao").value("SUL"));
    }

    @Test
    void estadoInexistenteRetorna404ComProblemDetail() throws Exception {
        mockMvc.perform(get("/estados/XX"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.detail", containsString("XX")));
    }

    @Test
    void retornaCapitalDoEstado() throws Exception {
        mockMvc.perform(get("/estados/PR/capital"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Curitiba"))
                .andExpect(jsonPath("$.capital").value(true));
    }

    @Test
    void listaCidadesDoEstado() throws Exception {
        mockMvc.perform(get("/estados/PR/cidades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nome", hasItem("Paranavaí")));
    }

    @Test
    void buscaCidadesPorNomeEUfComPaginacao() throws Exception {
        mockMvc.perform(get("/cidades").param("nome", "mar").param("uf", "pr"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].nome", hasItem("Maringá")))
                .andExpect(jsonPath("$.page.size").value(20));
    }

    @Test
    void cadastraCidade() throws Exception {
        mockMvc.perform(post("/cidades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "Cianorte", "uf": "pr"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.nome").value("Cianorte"))
                .andExpect(jsonPath("$.uf").value("PR"))
                .andExpect(jsonPath("$.capital").value(false));
    }

    @Test
    void cadastroInvalidoRetorna400ComCampos() throws Exception {
        mockMvc.perform(post("/cidades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "", "uf": "PRX"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.uf").exists());
    }

    @Test
    void cidadeRepetidaRetorna409() throws Exception {
        mockMvc.perform(post("/cidades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome": "paranavaí", "uf": "PR"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void naoExcluiEstadoComCidades() throws Exception {
        mockMvc.perform(delete("/estados/PR"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail", containsString("cidade")));
    }
}
