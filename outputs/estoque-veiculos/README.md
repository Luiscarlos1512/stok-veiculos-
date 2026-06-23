# AutoStock - Gestão de Estoque de Veículos

CRUD desenvolvido em Java com Spring Boot a partir do enunciado do trabalho de Object Oriented Programming. O sistema administra marcas, modelos e veículos, com API REST e uma interface web responsiva.

## Funcionalidades

- CRUD completo de marcas, modelos e veículos.
- Relacionamento `Marca -> Modelo -> Veículo`.
- Filtros combináveis por marca, modelo, faixa de preço, ano e status.
- Estados: disponível, reservado, vendido e descontinuado.
- Paginação na consulta de veículos.
- Validação dos dados e mensagens de erro padronizadas.
- Interface web para demonstrar todas as operações.
- Banco H2 para execução imediata e perfil MySQL para produção.
- Testes de integração do fluxo CRUD e das validações.

## Tecnologias e arquitetura

- Java 21 e Spring Boot 3.4.
- Spring Web, Spring Data JPA e Bean Validation.
- MySQL 8.4 e H2.
- Arquitetura em camadas: `controller`, `service`, `repository`, `domain` e `dto`.
- DTOs separam o contrato HTTP das entidades persistidas.

## Executar rapidamente

Pré-requisitos: Java 21 ou superior e Maven 3.9 ou superior.

```bash
mvn spring-boot:run
```

Abra `http://localhost:8080`. Por padrão, os dados ficam no H2 em memória e são reiniciados quando a aplicação é encerrada.

No IntelliJ IDEA, abra o arquivo `pom.xml` como projeto Maven, aguarde a importação das dependências e execute a classe `EstoqueVeiculosApplication`. Essa opção não exige uma instalação global do Maven.

### IntelliJ no Windows, sem Docker

1. Clique em **Trust project** na faixa amarela do IntelliJ.
2. Aguarde a importação do Maven terminar.
3. Selecione **AutoStock (H2 - sem Docker)** no topo da IDE.
4. Clique no botão verde para executar e abra `http://localhost:8080`.

O painel Docker pode permanecer desconectado: ele não é necessário para essa forma de execução.

## Executar com MySQL

Inicie o banco com Docker:

```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

O perfil usa `autostock/autostock` por padrão. As configurações podem ser alteradas por `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`. O modelo físico também está disponível em `database/schema.sql`.

## Testes

```bash
mvn test
```

## API REST

| Método | Rota | Operação |
|---|---|---|
| `POST` | `/api/brands` | Criar marca |
| `GET` | `/api/brands` | Listar marcas |
| `PUT` | `/api/brands/{id}` | Atualizar marca |
| `DELETE` | `/api/brands/{id}` | Excluir marca |
| `POST` | `/api/models` | Criar modelo |
| `GET` | `/api/models?brandId=1` | Listar/filtrar modelos |
| `PUT` | `/api/models/{id}` | Atualizar modelo |
| `DELETE` | `/api/models/{id}` | Excluir modelo |
| `POST` | `/api/vehicles` | Criar veículo |
| `GET` | `/api/vehicles` | Listar/filtrar veículos |
| `GET` | `/api/vehicles/{id}` | Consultar um veículo |
| `PUT` | `/api/vehicles/{id}` | Atualizar veículo |
| `DELETE` | `/api/vehicles/{id}` | Excluir veículo |

Exemplo de cadastro de veículo:

```json
{
  "modelId": 1,
  "year": 2024,
  "color": "Prata",
  "price": 129900.00,
  "mileage": 15000,
  "status": "AVAILABLE"
}
```

Exemplo de consulta filtrada:

```text
GET /api/vehicles?brandId=1&minPrice=80000&maxPrice=150000&year=2024&status=AVAILABLE
```

## Organização

```text
src/main/java/br/com/estoque
├── controller   endpoints REST
├── domain       entidades e enum
├── dto          contratos da API
├── exception    erros padronizados
├── repository   acesso aos dados
└── service      regras de negócio e filtros
```

Marcas associadas a modelos e modelos associados a veículos não podem ser removidos. Essa proteção evita registros órfãos e preserva a consistência do estoque.
