# API de Estados e Cidades

[![CI](https://github.com/Ryan-SF-tech/api-estados-cidades/actions/workflows/ci.yml/badge.svg)](https://github.com/Ryan-SF-tech/api-estados-cidades/actions/workflows/ci.yml)
[![Licença: MIT](https://img.shields.io/badge/licen%C3%A7a-MIT-blue.svg)](LICENSE)

API REST em **Java 21 + Spring Boot** com os **26 estados e o Distrito Federal** do Brasil e suas cidades. Permite consultar, filtrar e paginar, além de cadastrar, editar e excluir respeitando regras de negócio.

Roda com **um comando só**: o banco é um **H2 em memória** que já sobe preenchido com todos os estados, as 27 capitais e algumas cidades de exemplo.

## Funcionalidades

- **Estados:** listar todos, filtrar por região, buscar pela sigla, ver as cidades e a capital de cada um
- **Cidades:** busca por parte do nome e por UF, com **paginação e ordenação**
- **Cadastro completo (CRUD)** de estados e cidades, com validação dos dados
- **Regras de negócio:**
  - a sigla do estado é única e sempre gravada em maiúsculas (`pr` vira `PR`)
  - não pode haver duas cidades com o mesmo nome no mesmo estado (sem diferenciar maiúsculas)
  - cada estado tem no máximo uma capital
  - um estado com cidades cadastradas não pode ser excluído
- **Erros padronizados** no formato *Problem Details* (RFC 9457), com a lista de campos inválidos
- **Documentação interativa** com Swagger UI

## Tecnologias

| Camada | Tecnologias |
|---|---|
| Linguagem e framework | Java 21, Spring Boot 3, Spring Web, Spring Data JPA, Bean Validation |
| Banco de dados | H2 em memória (dados carregados pelo `data.sql`) |
| Documentação | springdoc-openapi (Swagger UI) |
| Testes | JUnit 5, Mockito, AssertJ, MockMvc |
| CI | GitHub Actions (compila e roda os testes a cada push) |

## Como executar

Pré-requisito: **Java 21**.

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

Ou abra a pasta no IntelliJ e rode a classe `EstadosCidadesApplication`.

Depois de subir:

| O quê | Endereço |
|---|---|
| Swagger UI (testar a API pelo navegador) | http://localhost:8080/swagger-ui.html |
| Console do H2 | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:estadoscidades`, usuário `sa`, sem senha) |

## Exemplos

```bash
# Estados da região Sul
curl "http://localhost:8080/estados?regiao=SUL"

# Capital do Paraná
curl http://localhost:8080/estados/PR/capital

# Cidades do Paraná que têm "mar" no nome, ordenadas pelo nome
curl "http://localhost:8080/cidades?uf=PR&nome=mar&sort=nome"

# Cadastrar uma cidade
curl -X POST http://localhost:8080/cidades \
  -H "Content-Type: application/json" \
  -d '{"nome": "Cianorte", "uf": "PR"}'
```

Exemplo de erro (cidade repetida no mesmo estado):

```json
{
  "type": "about:blank",
  "title": "Regra de negócio violada",
  "status": 409,
  "detail": "A cidade Paranavaí já está cadastrada em PR.",
  "instance": "/cidades"
}
```

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET | `/estados?regiao=` | Lista os estados (filtro opcional: `NORTE`, `NORDESTE`, `CENTRO_OESTE`, `SUDESTE`, `SUL`) |
| GET | `/estados/{sigla}` | Busca um estado pela sigla |
| GET | `/estados/{sigla}/cidades` | Lista as cidades de um estado |
| GET | `/estados/{sigla}/capital` | Retorna a capital de um estado |
| POST | `/estados` | Cadastra um estado |
| PUT | `/estados/{sigla}` | Atualiza um estado |
| DELETE | `/estados/{sigla}` | Exclui um estado sem cidades |
| GET | `/cidades?nome=&uf=&page=&size=&sort=` | Busca paginada de cidades |
| GET | `/cidades/{id}` | Busca uma cidade pelo id |
| POST | `/cidades` | Cadastra uma cidade |
| PUT | `/cidades/{id}` | Atualiza uma cidade |
| DELETE | `/cidades/{id}` | Exclui uma cidade |

## Testes

```bash
./mvnw test
```

- **Unitários (JUnit + Mockito):** regras de negócio dos serviços de estados e cidades.
- **Integração (MockMvc + H2):** sobe a aplicação inteira e testa a API de ponta a ponta: filtros, paginação, cadastro, validação e códigos de erro (400, 404 e 409).

## Estrutura

```
src/main/java/com/ryanmansano/estadoscidades/
├── controller/   # endpoints REST
├── service/      # regras de negócio
├── repository/   # acesso a dados (Spring Data JPA)
├── model/        # entidades Estado e Cidade
├── dto/          # dados de entrada (com validação) e de saída
├── exception/    # exceções e tratamento global de erros
└── config/       # configuração do Swagger
src/main/resources/
├── application.properties
└── data.sql      # estados, capitais e cidades de exemplo
```

## Licença

Distribuído sob a licença MIT. Veja o arquivo [LICENSE](LICENSE).
