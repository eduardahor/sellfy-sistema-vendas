# Sellfy — Sistema de Gestão de Vendas

Sistema web de gestão comercial desenvolvido para portfólio, cobrindo o fluxo completo de uma pequena loja: cadastro de produtos, clientes, funcionários e fornecedores, entrada de mercadorias (compras) e registro de vendas, com atualização automática de estoque.

Projeto construído como exercício de Java e Spring Boot, com nomenclatura de classes e variáveis em inglês (seguindo convenção de mercado) e interface em português.

## Stack Tecnológica

**Back-end**
- Java 17
- Spring Boot 4.1 (Spring MVC, Spring Data JPA, Spring Data JDBC)
- Hibernate / Jakarta Persistence (JPA)
- PostgreSQL
- Maven

**Front-end**
- Thymeleaf
- Bootstrap 5
- jQuery
- DataTables
- Font Awesome

## Funcionalidades

- **Cadastros:** Estado, Cidade, Cliente, Funcionário, Fornecedor e Produto (CRUD completo — criar, listar, editar, remover)
- **Entrada de produtos:** registro de compras de fornecedores com múltiplos itens, atualizando estoque e custo/preço de venda do produto
- **Vendas:** registro de vendas com múltiplos itens, baixa automática de estoque e cálculo de subtotal por item e total da venda
- **Listagens:** tabelas interativas com busca, ordenação e paginação (DataTables)

## Arquitetura

O projeto segue o padrão **MVC** em camadas simples:

```
Controller  →  Repository (Spring Data JPA)  →  Model (Entity)
     ↓
  Thymeleaf (View)
```

- `models/` — entidades JPA (`City`, `State`, `Client`, `Employee`, `Provider`, `Product`, `Entry`, `EntryItem`, `Sale`, `SaleItem`)
- `repository/` — interfaces `JpaRepository`, com métodos `@Query` customizados onde necessário (ex.: buscar itens por venda/entrada)
- `controllers/` — um controller por entidade, expondo rotas de registro, listagem, edição e remoção
- `templates/admin/` — telas Thymeleaf organizadas por módulo

### Modelo de dados

- `State` 1—N `City` 1—N `Client` / `Employee` / `Provider`
- `Sale` 1—N `SaleItem` N—1 `Product`
- `Entry` 1—N `EntryItem` N—1 `Product`

Cada venda/entrada é composta por múltiplos itens, e a gravação dos itens dispara o ajuste de estoque e de preços do produto correspondente.

## Como executar o projeto

### Pré-requisitos
- JDK 17+
- Maven 3.9+
- PostgreSQL rodando localmente

### Passos

1. Crie um banco de dados PostgreSQL chamado `loja`.
2. Ajuste as credenciais de acesso ao banco em `DataBaseConfig.java` (ou migre-as para `application.properties`, veja observação abaixo).
3. Clone o repositório e execute:

```bash
./mvnw spring-boot:run
```

4. Acesse `http://localhost:8080/admin`.

## Observações técnicas e próximos passos

Este é um projeto de estudo/portfólio, e alguns pontos foram deixados conscientemente simples ou ficaram como pendências para evolução:

- **Credenciais de banco hardcoded:** a conexão com o PostgreSQL está fixa em `DataBaseConfig.java` (usuário/senha `postgres`). Em um cenário real, isso deveria migrar para `application.properties`/variáveis de ambiente.
- **Autenticação/autorização:** as dependências de Spring Security e Thymeleaf Security já estão no `pom.xml`, mas o login ainda não foi implementado — é a próxima evolução natural do projeto.
- **Estado de itens em memória:** durante o cadastro de uma venda/entrada, os itens adicionados ficam temporariamente em uma lista no próprio controller (campo de instância), o que funciona para uso individual, mas não é seguro para múltiplos usuários simultâneos — o ideal seria mover esse estado para sessão HTTP ou para o lado do cliente.
- **Sem testes automatizados:** o módulo de testes do Spring Boot está configurado no `pom.xml`, mas ainda não há testes escritos.
- **Validações:** as validações de formulário (`BindingResult`) estão preparadas nos controllers, mas as anotações de validação (`@NotNull`, `@NotBlank` etc.) ainda não foram adicionadas às entidades.

## Autor

Desenvolvido como projeto de portfólio para prática de Java, Spring Boot e integração com PostgreSQL.
