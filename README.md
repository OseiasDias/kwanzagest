# KwanzaGest 🇦🇴

## Sistema de Gestão Financeira Pessoal

**KwanzaGest** é uma API REST de gestão financeira pessoal, desenvolvida
com **Java 21** e **Spring Boot 3.5.9**, orientada à realidade angolana
e com o **Kwanza (AOA)** como moeda predefinida.

A plataforma permite gerir contas financeiras, receitas, despesas,
transferências, orçamentos e metas de poupança. Disponibiliza ainda
relatórios, indicadores financeiros, notificações e mecanismos de
auditoria.

> **Objectivo:** construir um backend seguro, consistente, testável e
> documentado, aplicando boas práticas de engenharia de software ao
> desenvolvimento de sistemas financeiros.

------------------------------------------------------------------------

## 1. Objectivos e público-alvo

### Objectivos

1.  Registar e acompanhar receitas e despesas.
2.  Gerir várias contas financeiras por utilizador.
3.  Consultar saldos e histórico de movimentações.
4.  Classificar operações através de categorias.
5.  Criar orçamentos por período e categoria.
6.  Definir metas de poupança e acompanhar contribuições.
7.  Gerar relatórios e indicadores financeiros.
8.  Emitir notificações sobre limites orçamentais e metas.
9.  Proteger os dados e garantir o isolamento entre utilizadores.
10. Manter rastreabilidade das operações financeiras.

### Público-alvo

-   Pessoas que pretendem organizar as finanças pessoais.
-   Trabalhadores por conta própria.
-   Pequenos empreendedores.
-   Estudantes universitários.
-   Utilizadores que pretendem acompanhar rendimentos, despesas e
    poupanças.

------------------------------------------------------------------------

## 2. Módulos funcionais

  ------------------------------------------------------------------------
                            Nº Módulo                Responsabilidade
  ---------------------------- --------------------- ---------------------
                            01 Autenticação          Registo, login,
                                                     renovação e
                                                     encerramento de
                                                     sessão

                            02 Utilizadores          Perfil, papéis e
                                                     preferências

                            03 Contas financeiras    Contas, saldos e
                                                     estado das contas

                            04 Categorias            Classificação de
                                                     receitas e despesas

                            05 Transacções           Registo e consulta de
                                                     receitas e despesas

                            06 Transferências        Movimentação entre
                                                     contas do mesmo
                                                     utilizador

                            07 Orçamentos            Limites financeiros
                                                     por período e
                                                     categoria

                            08 Metas financeiras     Objectivos de
                                                     poupança e
                                                     contribuições

                            09 Notificações          Alertas e
                                                     preferências de
                                                     comunicação

                            10 Relatórios            Resumos e análises
                                                     financeiras

                            11 Painel (Dashboard)    Indicadores e dados
                                                     para gráficos

                            12 Auditoria             Registo de operações
                                                     sensíveis
  ------------------------------------------------------------------------

------------------------------------------------------------------------

## 3. Stack tecnológica

  ------------------------------------------------------------------------------
  Tecnologia              Versão / componente            Finalidade
  ----------------------- ------------------------------ -----------------------
  Java                    21                             Linguagem principal

  Spring Boot             3.5.9                          Framework da aplicação

  Spring Web              Starter gerido pelo Spring     API REST
                          Boot                           

  Spring Security         Starter gerido pelo Spring     Autenticação e
                          Boot                           autorização

  Spring Data JPA         Starter gerido pelo Spring     Persistência
                          Boot                           

  Hibernate               Gerido pelo Spring Boot        ORM

  PostgreSQL              Versão estável compatível      Base de dados
                                                         relacional

  Flyway                  `flyway-core` +                Migrações do esquema
                          `flyway-database-postgresql`   

  JJWT                    0.12.3                         Criação e validação de
                                                         JWT

  Lombok                  Versão gerida/compatível       Redução de código
                                                         repetitivo

  Springdoc OpenAPI       2.x compatível com Spring Boot Documentação Swagger
                          3                              

  JUnit 5 + Mockito       Geridos pelo Spring Boot Test  Testes

  Testcontainers          Versão compatível              Testes de integração
                                                         com PostgreSQL

  Docker + Compose        Versões instaladas             Containerização

  Maven                   3.9+ ou Maven Wrapper          Build e dependências
  ------------------------------------------------------------------------------

**Gestão de versões:** utilizar o `spring-boot-starter-parent` ou o BOM
do Spring Boot para gerir as versões das dependências Spring. Evitar
declarar versões manualmente quando já são geridas pelo Spring Boot.
Para bibliotecas externas, confirmar a compatibilidade e a versão
publicada no Maven Central e na documentação oficial.

### Dependências Maven principais

Exemplo para Spring Boot 3.5.x. As versões geridas pelo Spring Boot
devem, preferencialmente, ficar sem `<version>`.

``` xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>

    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-core</artifactId>
    </dependency>

    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-database-postgresql</artifactId>
    </dependency>

    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.12.3</version>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-impl</artifactId>
        <version>0.12.3</version>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-jackson</artifactId>
        <version>0.12.3</version>
        <scope>runtime</scope>
    </dependency>

    <dependency>
        <groupId>org.springdoc</groupId>
        <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
        <!-- Definir uma versão 2.x exacta e compatível com Spring Boot 3 -->
    </dependency>

    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>

    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>junit-jupiter</artifactId>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.testcontainers</groupId>
        <artifactId>postgresql</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

> **Nota de configuração:** o exemplo acima é uma referência de
> dependências, não substitui a validação das versões. A versão do
> Springdoc deve ser uma versão 2.x compatível com Spring Boot 3.
> Corrigir o elemento `<version>` com uma versão exacta publicada antes
> de compilar. Se for utilizado o BOM do Testcontainers, importar esse
> BOM no `dependencyManagement` para gerir as versões dos módulos.

------------------------------------------------------------------------

## 4. Arquitectura e organização do código

A aplicação segue uma arquitectura modular por funcionalidade. Cada
módulo separa as responsabilidades de exposição HTTP, regras de negócio,
persistência e representação dos dados.

``` text
kwanzagest/
├── src/
│   ├── main/
│   │   ├── java/com/kwanzagest/
│   │   │   ├── configuracao/
│   │   │   ├── seguranca/
│   │   │   ├── autenticacao/
│   │   │   ├── utilizador/
│   │   │   ├── conta/
│   │   │   ├── categoria/
│   │   │   ├── transacao/
│   │   │   ├── transferencia/
│   │   │   ├── orcamento/
│   │   │   ├── meta/
│   │   │   ├── notificacao/
│   │   │   ├── relatorio/
│   │   │   ├── painel/
│   │   │   ├── auditoria/
│   │   │   ├── configuracoes/
│   │   │   ├── cambio/
│   │   │   ├── comum/
│   │   │   └── excecao/
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/
│   └── test/java/com/kwanzagest/
├── Dockerfile
├── compose.yaml
├── pom.xml
├── .env.example
├── .gitignore
└── README.md
```

Estrutura interna recomendada para cada módulo:

``` text
modulo/
├── controller/    # endpoints REST
├── service/       # regras de negócio
├── repository/    # acesso à base de dados
├── entity/        # entidades JPA
├── dto/           # objectos de entrada e saída
├── mapper/        # conversão entre Entity e DTO
└── enums/         # enumerações do domínio
```

------------------------------------------------------------------------

## 5. Modelo de dados --- 19 entidades

### 5.1. Autenticação e utilizadores

  -----------------------------------------------------------------------
  Entidade                            Responsabilidade
  ----------------------------------- -----------------------------------
  `User`                              Dados da conta e identidade do
                                      utilizador

  `Role`                              Papéis de autorização, por exemplo
                                      `USER` e `ADMIN`

  `RefreshToken`                      Sessões renováveis, expiração e
                                      revogação de refresh tokens

  `PasswordResetToken`                Recuperação segura da palavra-passe

  `UserSetting`                       Preferências gerais, moeda e
                                      apresentação

  `NotificationPreference`            Preferências de alertas e canais de
                                      notificação
  -----------------------------------------------------------------------

### 5.2. Gestão financeira

  -----------------------------------------------------------------------
  Entidade                            Responsabilidade
  ----------------------------------- -----------------------------------
  `FinancialAccount`                  Contas bancárias, carteira,
                                      dinheiro em mão e poupança

  `Category`                          Categorias de receitas e despesas

  `Transaction`                       Registo de receitas e despesas

  `Transfer`                          Transferências entre contas do
                                      mesmo utilizador

  `TransactionAttachment`             Comprovativos associados a
                                      transacções
  -----------------------------------------------------------------------

### 5.3. Planeamento financeiro

  -----------------------------------------------------------------------
  Entidade                            Responsabilidade
  ----------------------------------- -----------------------------------
  `Budget`                            Orçamento definido para um período

  `BudgetCategory`                    Associação de categorias e
                                      montantes alocados ao orçamento

  `BudgetAlert`                       Alertas emitidos ao atingir limites
                                      de orçamento

  `SavingsGoal`                       Meta de poupança do utilizador

  `GoalContribution`                  Contribuições efectuadas para uma
                                      meta
  -----------------------------------------------------------------------

### 5.4. Comunicação, auditoria e câmbio

  -----------------------------------------------------------------------
  Entidade                            Responsabilidade
  ----------------------------------- -----------------------------------
  `Notification`                      Notificações apresentadas ou
                                      enviadas ao utilizador

  `AuditLog`                          Registo de operações relevantes e
                                      alterações

  `CurrencyRate`                      Taxas de câmbio para futura
                                      funcionalidade multi-moeda
  -----------------------------------------------------------------------

**Total: 19 entidades principais.** Relatórios e Dashboard são módulos
de consulta e agregação; não precisam de ser entidades persistidas nesta
primeira versão.

### Relacionamentos principais

-   `User` 1:N `FinancialAccount`
-   `User` 1:N `Transaction`
-   `User` 1:N `Category` (categorias personalizadas)
-   `User` N:M `Role`
-   `User` 1:N `RefreshToken`
-   `User` 1:N `PasswordResetToken`
-   `User` 1:1 `UserSetting`
-   `User` 1:1 `NotificationPreference`
-   `User` 1:N `Budget`
-   `User` 1:N `SavingsGoal`
-   `User` 1:N `Notification`
-   `User` 1:N `AuditLog`
-   `FinancialAccount` 1:N `Transaction`
-   `Category` 1:N `Transaction`
-   `FinancialAccount` 1:N `Transfer` como conta de origem
-   `FinancialAccount` 1:N `Transfer` como conta de destino
-   `Budget` 1:N `BudgetCategory`
-   `Category` 1:N `BudgetCategory`
-   `Budget` 1:N `BudgetAlert`
-   `SavingsGoal` 1:N `GoalContribution`
-   `FinancialAccount` 1:N `GoalContribution`
-   `Transaction` 1:N `TransactionAttachment`

As relações devem ser implementadas com chaves estrangeiras e restrições
adequadas. O utilizador proprietário deve ser validado no serviço, não
apenas através do ID recebido no pedido.

------------------------------------------------------------------------

## 6. Regras de negócio fundamentais

  -----------------------------------------------------------------------
  Código                              Regra
  ----------------------------------- -----------------------------------
  RN01                                Receita concluída aumenta o saldo;
                                      despesa concluída diminui;
                                      transferência movimenta saldo entre
                                      contas. Operações pendentes ou
                                      canceladas não alteram saldo.

  RN02                                Impedir saldo insuficiente em
                                      despesas, transferências e
                                      contribuições, excepto se a
                                      política de saldo negativo estiver
                                      explicitamente activa.

  RN03                                Cada utilizador só pode consultar e
                                      alterar os seus próprios recursos.

  RN04                                Categorias `EXPENSE` só classificam
                                      despesas; categorias `INCOME` só
                                      classificam receitas. Categorias
                                      utilizadas não devem ser apagadas
                                      fisicamente.

  RN05                                Orçamentos consideram despesas
                                      efectivamente concluídas dentro do
                                      período. Os alertas são
                                      configuráveis e não devem ser
                                      duplicados para o mesmo limite e
                                      período.

  RN06                                Transferências exigem contas
                                      diferentes, pertencentes ao mesmo
                                      utilizador, valor positivo e
                                      execução atómica. Não são receitas
                                      nem despesas.

  RN07                                Passwords protegidas com BCrypt;
                                      access JWT de curta duração;
                                      refresh tokens com rotação e
                                      revogação; operações sensíveis
                                      auditadas.
  -----------------------------------------------------------------------

### Regras adicionais de integridade financeira

-   Utilizar `BigDecimal` em Java e `NUMERIC` no PostgreSQL para valores
    monetários; nunca utilizar `float` ou `double`.
-   Definir a moeda em cada conta e validar a moeda das operações.
-   Não somar directamente saldos de moedas diferentes.
-   Executar débitos e créditos relacionados na mesma transacção de base
    de dados.
-   Proteger actualizações de saldo contra concorrência, usando bloqueio
    ou controlo optimista devidamente implementado.
-   Definir uma política explícita para edição e anulação de operações
    já contabilizadas.
-   Preferir anulação lógica e registo de estorno a apagar movimentos
    financeiros.
-   Garantir idempotência nas operações críticas, sobretudo em
    transferências e pedidos que possam ser repetidos.

------------------------------------------------------------------------

## 7. API REST --- endpoints principais

Prefixo: `/api/v1`

### Autenticação

  Método   Endpoint                  Descrição
  -------- ------------------------- ------------------------------
  POST     `/auth/register`          Registar utilizador
  POST     `/auth/login`             Autenticar utilizador
  POST     `/auth/refresh`           Renovar access token
  POST     `/auth/logout`            Revogar sessão/refresh token
  POST     `/auth/forgot-password`   Solicitar recuperação
  POST     `/auth/reset-password`    Redefinir palavra-passe

### Utilizadores

  Método   Endpoint      Descrição
  -------- ------------- ------------------------------
  GET      `/users/me`   Consultar perfil autenticado
  PUT      `/users/me`   Actualizar perfil

### Contas financeiras

  Método   Endpoint           Descrição
  -------- ------------------ -----------------------------
  POST     `/accounts`        Criar conta
  GET      `/accounts`        Listar contas do utilizador
  GET      `/accounts/{id}`   Consultar conta
  PUT      `/accounts/{id}`   Actualizar conta
  DELETE   `/accounts/{id}`   Desactivar conta

### Categorias

  Método   Endpoint             Descrição
  -------- -------------------- ----------------------
  POST     `/categories`        Criar categoria
  GET      `/categories`        Listar categorias
  GET      `/categories/{id}`   Consultar categoria
  PUT      `/categories/{id}`   Actualizar categoria
  DELETE   `/categories/{id}`   Desactivar categoria

### Transacções

  -----------------------------------------------------------------------
  Método                  Endpoint                Descrição
  ----------------------- ----------------------- -----------------------
  POST                    `/transactions`         Registar receita ou
                                                  despesa

  GET                     `/transactions`         Listar com filtros e
                                                  paginação

  GET                     `/transactions/{id}`    Consultar transacção

  PUT                     `/transactions/{id}`    Editar transacção
                                                  segundo as regras de
                                                  contabilização

  DELETE                  `/transactions/{id}`    Anular transacção
  -----------------------------------------------------------------------

### Transferências

  Método   Endpoint            Descrição
  -------- ------------------- -------------------------
  POST     `/transfers`        Criar transferência
  GET      `/transfers`        Listar transferências
  GET      `/transfers/{id}`   Consultar transferência

### Orçamentos e metas

  Método   Endpoint                      Descrição
  -------- ----------------------------- -----------------------
  POST     `/budgets`                    Criar orçamento
  GET      `/budgets`                    Listar orçamentos
  GET      `/budgets/{id}`               Consultar orçamento
  PUT      `/budgets/{id}`               Actualizar orçamento
  POST     `/goals`                      Criar meta
  GET      `/goals`                      Listar metas
  GET      `/goals/{id}`                 Consultar meta
  POST     `/goals/{id}/contributions`   Registar contribuição

### Notificações, relatórios e painel

  Método   Endpoint                     Descrição
  -------- ---------------------------- -------------------------
  GET      `/notifications`             Listar notificações
  PATCH    `/notifications/{id}/read`   Marcar como lida
  GET      `/reports/summary`           Resumo financeiro
  GET      `/reports/income-expenses`   Receitas e despesas
  GET      `/reports/categories`        Despesas por categoria
  GET      `/reports/monthly`           Relatório mensal
  GET      `/dashboard`                 Indicadores do painel
  GET      `/settings`                  Consultar preferências
  PUT      `/settings`                  Actualizar preferências

Os endpoints devem aceitar filtros e paginação quando aplicável. Os DTOs
de resposta não devem expor entidades JPA directamente.

------------------------------------------------------------------------

## 8. Dashboard e relatórios

### Indicadores

-   Saldo por conta e por moeda.
-   Total de receitas no período.
-   Total de despesas no período.
-   Diferença entre receitas e despesas.
-   Percentagem de orçamento consumida.
-   Número de metas activas.
-   Progresso das metas de poupança.

### Gráficos

1.  Receitas versus despesas por mês.
2.  Despesas por categoria.
3.  Evolução do saldo por conta.
4.  Consumo dos orçamentos.
5.  Progresso das metas.

### Filtros

-   Hoje.
-   Últimos 7 dias.
-   Últimos 30 dias.
-   Mês actual.
-   Mês anterior.
-   Ano actual.
-   Intervalo personalizado.

Os cálculos e agregações devem ser executados no backend, através de
consultas optimizadas. O frontend recebe apenas os dados necessários
para apresentar os indicadores.

------------------------------------------------------------------------

## 9. Segurança

-   Autenticação stateless com Spring Security e JWT.
-   Passwords armazenadas com BCrypt.
-   Access tokens de curta duração.
-   Refresh tokens armazenados de forma segura, com hash, expiração,
    rotação e revogação.
-   Autorização por papéis (`USER`, `ADMIN`) e validação de propriedade
    dos recursos.
-   Validação de entrada com Jakarta Bean Validation.
-   Protecção contra acesso a recursos de outros utilizadores.
-   Auditoria de operações sensíveis.
-   Segredos e credenciais apenas em variáveis de ambiente ou gestor de
    segredos.
-   Não registar passwords, tokens ou dados sensíveis nos logs.

### Variáveis sensíveis

Nunca enviar o ficheiro `.env` para o Git. Manter um `.env.example` sem
credenciais reais.

------------------------------------------------------------------------

## 10. Configuração e execução

### Pré-requisitos

-   JDK 21.
-   Maven 3.9+ ou Maven Wrapper.
-   Docker e Docker Compose.
-   Git.

### Clonar o repositório

``` bash
git clone https://github.com/OseiasDias/kwanzagest.git
cd kwanzagest
```

### Preparar variáveis de ambiente

``` bash
cp .env.example .env
```

Editar o `.env` com os valores locais. Não utilizar os exemplos de
desenvolvimento em produção.

### Iniciar a base de dados

``` bash
docker compose up -d
```

### Compilar e executar

Linux/macOS:

``` bash
./mvnw clean verify
./mvnw spring-boot:run
```

Windows:

``` powershell
mvnw.cmd clean verify
mvnw.cmd spring-boot:run
```

A aplicação deverá ficar disponível em `http://localhost:8080`, conforme
a configuração local.

### Documentação OpenAPI

Com a aplicação em execução:

-   Swagger UI: `http://localhost:8080/swagger-ui/index.html`
-   OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Confirmar os caminhos efectivos na configuração do Springdoc.

------------------------------------------------------------------------

## 11. Testes

``` bash
# Executar todos os testes
./mvnw test

# Executar a verificação completa
./mvnw clean verify

# Executar uma classe de teste específica
./mvnw test -Dtest=TransactionServiceTest
```

### Cenários prioritários

-   Registo, login, refresh e logout.
-   Acesso não autorizado e isolamento entre utilizadores.
-   Criação de receitas e despesas.
-   Actualização correcta dos saldos.
-   Transferências atómicas.
-   Saldo insuficiente.
-   Pedidos duplicados e idempotência.
-   Cálculo de orçamentos e alertas.
-   Contribuições para metas.
-   Consultas e filtros dos relatórios.

Os testes de integração devem utilizar PostgreSQL real através de
Testcontainers, evitando diferenças entre a base de dados de teste e a
base de dados de produção.

------------------------------------------------------------------------

## 12. Docker

### Iniciar os serviços

``` bash
docker compose up -d
```

### Construir a imagem da aplicação

``` bash
docker build -t kwanzagest:latest .
```

### Executar a aplicação

``` bash
docker run --env-file .env -p 8080:8080 kwanzagest:latest
```

Em ambiente Docker Compose, a aplicação deve utilizar o nome do serviço
PostgreSQL como host da base de dados, e não `localhost`.

------------------------------------------------------------------------

## 13. Variáveis de ambiente

  --------------------------------------------------------------------------
  Variável                   Descrição               Exemplo de
                                                     desenvolvimento
  -------------------------- ----------------------- -----------------------
  `DB_HOST`                  Host PostgreSQL         `localhost`

  `DB_PORT`                  Porta PostgreSQL        `5432`

  `DB_NAME`                  Nome da base de dados   `kwanzagest`

  `DB_USER`                  Utilizador da base de   `kwanzagest`
                             dados                   

  `DB_PASSWORD`              Palavra-passe da base   Definida localmente
                             de dados                

  `JWT_SECRET`               Segredo para assinatura Segredo Base64 com pelo
                             JWT                     menos 256 bits,
                                                     conforme algoritmo

  `JWT_ACCESS_EXPIRATION`    Duração do access token `900000`
                             em ms                   

  `JWT_REFRESH_EXPIRATION`   Duração do refresh      `604800000`
                             token em ms             
  --------------------------------------------------------------------------

Os valores são exemplos de configuração local. Em produção, utilizar
segredos fortes e únicos.

------------------------------------------------------------------------

## 14. Migrações da base de dados

O Flyway será responsável por versionar e aplicar as alterações do
esquema.

Localização:

``` text
src/main/resources/db/migration/
```

Exemplo de sequência:

``` text
V1__create_users_and_roles.sql
V2__create_auth_tokens.sql
V3__create_financial_accounts.sql
V4__create_categories.sql
V5__create_transactions.sql
V6__create_transfers.sql
V7__create_budgets.sql
V8__create_budget_alerts.sql
V9__create_savings_goals.sql
V10__create_goal_contributions.sql
V11__create_notifications.sql
V12__create_audit_and_settings.sql
V13__create_attachments_and_currency_rates.sql
```

As migrações já aplicadas não devem ser editadas em ambientes
partilhados ou de produção. Para alterações posteriores, criar uma nova
migração versionada.

------------------------------------------------------------------------

## 15. Plano de desenvolvimento

    Fase Actividade                                     Estado
  ------ ---------------------------------------------- -----------------
      01 Configuração do projecto e ambiente            Em preparação
      02 User, Role e autenticação JWT                  Por desenvolver
      03 Contas financeiras                             Por desenvolver
      04 Categorias                                     Por desenvolver
      05 Receitas e despesas                            Por desenvolver
      06 Transferências                                 Por desenvolver
      07 Orçamentos e categorias de orçamento           Por desenvolver
      08 Alertas de orçamento                           Por desenvolver
      09 Metas e contribuições                          Por desenvolver
      10 Notificações                                   Por desenvolver
      11 Relatórios e Dashboard                         Por desenvolver
      12 Auditoria e configurações                      Por desenvolver
      13 Testes automatizados                           Por desenvolver
      14 Docker, documentação e preparação de entrega   Por desenvolver

------------------------------------------------------------------------

## 16. Critérios de conclusão

-   [ ] Registo e autenticação funcionais.
-   [ ] JWT, refresh e revogação implementados.
-   [ ] Isolamento dos dados por utilizador.
-   [ ] Gestão de contas e categorias.
-   [ ] Registo de receitas e despesas.
-   [ ] Saldos consistentes.
-   [ ] Transferências atómicas.
-   [ ] Orçamentos e alertas funcionais.
-   [ ] Metas e contribuições funcionais.
-   [ ] Notificações e preferências.
-   [ ] Relatórios e indicadores.
-   [ ] Auditoria de operações sensíveis.
-   [ ] Migrações Flyway.
-   [ ] Documentação Swagger/OpenAPI.
-   [ ] Testes unitários e de integração.
-   [ ] Execução através de Docker Compose.
-   [ ] README e instruções de instalação actualizados.

------------------------------------------------------------------------

## 17. Contribuição

1.  Fazer fork do repositório.
2.  Criar uma branch para a funcionalidade:

``` bash
git checkout -b feature/nova-funcionalidade
```

3.  Implementar e testar as alterações.
4.  Criar um commit:

``` bash
git commit -m "feat: adiciona nova funcionalidade"
```

5.  Enviar a branch:

``` bash
git push origin feature/nova-funcionalidade
```

6.  Abrir um Pull Request.

### Convenção de commits

-   `feat:` nova funcionalidade.
-   `fix:` correcção de erro.
-   `docs:` documentação.
-   `refactor:` melhoria estrutural sem alterar comportamento.
-   `test:` testes.
-   `chore:` manutenção e configuração.

------------------------------------------------------------------------

## 18. Licença

Este projecto está licenciado sob a **MIT License**. Consultar o
ficheiro `LICENSE` para os termos completos.

------------------------------------------------------------------------

## 19. Autor

**Oséias Dias**

-   GitHub: [@OseiasDias](https://github.com/OseiasDias)

------------------------------------------------------------------------

## 20. Referências técnicas

-   [Spring Boot](https://spring.io/projects/spring-boot)
-   [Spring Security](https://spring.io/projects/spring-security)
-   [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
-   [PostgreSQL](https://www.postgresql.org/docs/)
-   [Flyway](https://documentation.red-gate.com/flyway)
-   [Maven Central](https://central.sonatype.com/)
-   [Spring Initializr](https://start.spring.io/)

------------------------------------------------------------------------

**KwanzaGest --- Controle as suas finanças, em Kwanza. 🇦🇴**
