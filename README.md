# OxynHub — Painel de Gestão e Integração de Chamados Internos

Aplicação Full Stack desenvolvida em **Java 21 + Spring Boot 3.4 + MySQL 8** com painel web integrado (`HTML5 + Tailwind CSS + Chart.js + Fetch API`) para gestão de chamados internos, auditoria automática de status, integração com a API pública **ViaCEP** e monitoramento de SLA via `@Scheduled`.

---

## Sumário

- [Objetivo do Projeto](#objetivo-do-projeto)
- [Stack Tecnológica](#stack-tecnológica)
- [Arquitetura em Camadas](#arquitetura-em-camadas)
- [Modelagem de Dados](#modelagem-de-dados)
- [Como Rodar o Projeto](#como-rodar-o-projeto)
- [Endpoints Principais](#endpoints-principais)
- [Regras de Negócio e Automações](#regras-de-negócio-e-automações)
- [Testes Unitários](#testes-unitários)
- [Decisões Técnicas](#decisões-técnicas)

---

## Objetivo do Projeto

Centralizar o registro, acompanhamento e auditoria de chamados internos de TI/operações, oferecendo:
- **CRUD completo** de chamados com filtros por status e prioridade.
- **Trilha de auditoria** automática a cada transição de status.
- **Enriquecimento de endereço por CEP** via API externa ViaCEP com tratamento resiliente de falhas (fallback).
- **Detecção automática de atrasos** em chamados `EM_ANDAMENTO` via tarefa agendada.
- **Dashboard gerencial** com KPIs e gráficos alimentados por queries `GROUP BY`.

---

## Stack Tecnológica

- **Back-end:** Java 21, Spring Boot 3.4.5 (Spring Web, Spring Data JPA, Spring Validation, Springdoc OpenAPI/Swagger)
- **Banco de Dados:** MySQL 8.0 (produção/dev) e H2 em memória (modo MySQL para testes automatizados)
- **Front-end:** HTML5, Tailwind CSS (CDN), Chart.js (CDN) e JavaScript puro (Fetch API) servido em `src/main/resources/static`
- **Testes:** JUnit 5 + Mockito
- **Infraestrutura & Build:** Docker Compose e Maven Wrapper (`mvnw` / `mvnw.cmd`)

---

## Arquitetura em Camadas

```text
src/main/java/com/oxynhub
├── client/       # Clientes HTTP externos (ViaCepClient com RestClient e fallback)
├── config/       # Configurações (OpenAPI/Swagger, RestClient com timeouts, Scheduling)
├── controller/   # Camada REST (recebe e retorna apenas DTOs)
├── dto/          # Records de entrada/saída com Bean Validation (@NotBlank, @NotNull, @Pattern)
├── exception/    # Exceções de domínio e @RestControllerAdvice padronizado
├── model/        # Entidades JPA e Enums (Usuario, Categoria, Chamado, HistoricoStatus)
├── repository/   # Interfaces Spring Data JPA e queries @Query com GROUP BY
├── scheduler/    # Tarefas agendadas (@Scheduled) para detecção de chamados atrasados
└── service/      # Regras de negócio, transações (@Transactional) e auditoria
```

---

## Modelagem de Dados

4 tabelas relacionais no MySQL com chaves estrangeiras:

1. **`usuarios`** (`id`, `nome`, `email`, `cargo`, `ativo`)
2. **`categorias`** (`id`, `nome`, `descricao`)
3. **`chamados`** (`id`, `titulo`, `descricao`, `status`, `prioridade`, `cep`, `endereco_completo`, `atrasado`, `data_criacao`, `data_atualizacao`, `categoria_id`, `responsavel_id`)
4. **`historico_status`** (`id`, `chamado_id`, `status_anterior`, `status_novo`, `data_alteracao`, `observacao`)

Dados iniciais de exemplo são carregados automaticamente via [`src/main/resources/data.sql`](src/main/resources/data.sql).

---

## Como Rodar o Projeto

### 1. Subindo o MySQL 8 com Docker Compose (recomendado)

```bash
docker compose up -d
```

O arquivo `docker-compose.yml` sobe um container `mysql:8.0` na porta `3306` com banco `oxynhub_db`, usuário `oxynhub` e senha `oxynhub123` (customizáveis via variáveis de ambiente).

### 2. Rodando sem MySQL (Profile `h2` em memória)

Para testar ou demonstrar o projeto rapidamente sem Docker/MySQL instalados, utilize o profile `h2` (que sobe um banco H2 em memória populado com [`src/main/resources/data-h2.sql`](src/main/resources/data-h2.sql) e habilita o console em `/h2-console`):

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
```

### 3. Rodando localmente com MySQL já instalado

Crie o banco `oxynhub_db` (ou deixe `createDatabaseIfNotExist=true` criá-lo) e ajuste as credenciais pelas variáveis `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` e `DB_PASSWORD` ou diretamente em `application.properties`.

### 4. Executando a aplicação (MySQL)

No Windows (usando o Maven Wrapper incluso):

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux/macOS:

```bash
./mvnw spring-boot:run
```

Acesse:
- **Dashboard Web:** `http://localhost:8080`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`

---

## Endpoints Principais

### Chamados
| Verbo | Rota | Descrição | Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/chamados` | Cria um novo chamado e registra histórico inicial | `201` |
| `GET` | `/api/chamados` | Lista chamados com filtros opcionais `?status=&prioridade=` | `200` |
| `GET` | `/api/chamados/{id}` | Busca chamado por ID com histórico de status | `200` / `404` |
| `PUT` | `/api/chamados/{id}` | Atualiza dados de um chamado | `200` / `404` |
| `PATCH` | `/api/chamados/{id}/status` | Altera o status e salva auditoria | `200` / `400` / `404` |
| `DELETE` | `/api/chamados/{id}` | Exclui um chamado e seu histórico | `204` / `404` |

### Auxiliares, CEP e Dashboard
| Verbo | Rota | Descrição |
| :--- | :--- | :--- |
| `GET` | `/api/usuarios` | Lista usuários ativos |
| `GET` | `/api/categorias` | Lista categorias disponíveis |
| `GET` | `/api/cep/{cep}` | Consulta endereço na API ViaCEP com fallback |
| `GET` | `/api/dashboard/indicadores` | KPIs e contagens `GROUP BY` por status e categoria |

---

## Regras de Negócio e Automações

- **Bloqueio de alteração após finalização:** Chamados com status `CONCLUIDO` ou `CANCELADO` não podem ter o status alterado; a tentativa lança `RegraDeNegocioException` tratada pelo `@RestControllerAdvice` (`400 Bad Request`).
- **Auditoria automática:** Toda criação ou mudança de status gera automaticamente um registro em `historico_status`.
- **Fallback na integração ViaCEP:** Caso a API externa esteja indisponível, exceda o timeout (`3000ms`) ou o CEP não exista, o chamado continua sendo salvo normalmente e retorna um aviso amigável no campo `avisoIntegracao`.
- **Monitoramento de SLA (`@Scheduled`):** A cada `60000ms` (1 minuto, configurável), `ChamadoAtrasoScheduler` verifica chamados `EM_ANDAMENTO` sem atualização há mais de `5` minutos (configurável em `oxynhub.chamados.atraso-minutos`), marca `atrasado = true` e registra log no console.

---

## Testes Unitários

Para executar toda a suíte de testes (JUnit 5 + Mockito e carregamento de contexto com H2 em memória):

```powershell
.\mvnw.cmd test
```

Cenários cobertos em `ChamadoServiceTest`:
1. Criação de chamado com sucesso, preenchimento via ViaCEP e registro do histórico inicial.
2. Alteração de status com sucesso e verificação (`verify`) do salvamento em `historico_status`.
3. Lançamento de `RegraDeNegocioException` ao tentar alterar status de chamado já `CONCLUIDO`.
4. Resiliência (fallback) mantendo a criação do chamado com aviso amigável quando o ViaCEP falha.

---

## Decisões Técnicas

- **DTOs com Java `record`:** Imutabilidade, código enxuto e isolamento total das entidades JPA na camada web.
- **`RestClient` com timeout explícito:** Cliente HTTP moderno do Spring Boot 3.2+ configurado com timeout de conexão e leitura para evitar bloqueio de threads em falhas externas.
- **`@RestControllerAdvice` centralizado:** Respostas de erro consistentes (`status`, `erro`, `mensagem`, `timestamp`, `detalhes`) para validação, regras de negócio e recursos não encontrados.
- **`@EntityGraph` e queries `GROUP BY`:** Evita problema de N+1 na listagem/detalhamento e delega agregações diretamente ao banco de dados.
- **Front-end servido pelo próprio Spring Boot:** Elimina problemas de CORS em desenvolvimento e permite rodar toda a aplicação com um único comando.
