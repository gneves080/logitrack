# order-service

Cria, consulta e cancela pedidos, controlando a sequência de status. A cada criação publica o evento `order-created` no Kafka, e a cada mudança de status publica `order-status-changed`. Banco: PostgreSQL (`orderdb`).

- **Porta:** 8083
- **Swagger UI:** http://localhost:8083/swagger-ui.html
- **Health:** http://localhost:8083/actuator/health

## Endpoints

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `POST` | `/orders` | CLIENTE, ADMIN | Cria pedido (status `CRIADO`) e publica `order-created` |
| `GET` | `/orders` | CLIENTE, ADMIN, ENTREGADOR | CLIENTE vê só os seus pedidos |
| `GET` | `/orders/{id}` | CLIENTE (dono), ADMIN, ENTREGADOR | Consulta um pedido |
| `PATCH` | `/orders/{id}/status` | ADMIN, ENTREGADOR | Avança o status; transição inválida retorna `422` |
| `POST` | `/orders/{id}/cancel` | CLIENTE (dono), ADMIN | Cancela; só é permitido enquanto `CRIADO` |

Sem token válido a API responde **401**; com token válido mas sem a role exigida, **403**.

## Status
```
CRIADO ──► COLETADO ──► EM_ROTA ──► ENTREGUE
   └────► CANCELADO   (somente a partir de CRIADO)
```
Qualquer outra transição (ex.: `CRIADO → ENTREGUE`) é rejeitada com `422`.

## Eventos Kafka publicados
| Tópico | Quando | Chave |
|---|---|---|
| `order-created` | Pedido criado | `orderId` |
| `order-status-changed` | Mudança de status (inclui cancelamento) | `orderId` |

Payload: `{orderId, customerId, eventType, status, origin, destination, occurredAt}`.

A publicação é síncrona (timeout de 5 s) e dentro da transação: se o Kafka estiver indisponível, o pedido não é gravado e a API responde `503`.

## Configuração
`DB_URL`, `DB_USER`, `DB_PASSWORD`, `KAFKA_BOOTSTRAP`, `JWT_SECRET`.

## Estrutura de pacotes
`controller` (HTTP) → `service` (regras de negócio) → `repository` (persistência/integração), com `entity`, `dto`, `config`, `exception` e `security` conforme a necessidade do serviço.

## Executar

Pelo Docker Compose (recomendado), na raiz do repositório:

```bash
docker compose up --build
```

Isoladamente (com o PostgreSQL e o Kafka (`docker compose up -d postgres kafka`) no ar):

```bash
cd logitrack/order-service
mvn spring-boot:run
```

Imagem Docker apenas deste serviço:

```bash
docker build -t logitrack-order-service logitrack/order-service
```

## Testes

Testes unitários da camada `service` com Mockito (`OrderServiceTest`): criação com evento, sequência de status, transições inválidas, cancelamento (dono, admin, status inadequado) e controle de acesso por pedido.

```bash
mvn test
```
