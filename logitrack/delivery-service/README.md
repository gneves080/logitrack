# delivery-service

Consome o evento `order-created` e atribui um entregador ao pedido (o entregador ativo com menos entregas). Depois publica `delivery-assigned`. Banco: PostgreSQL (`deliverydb`).

- **Porta:** 8084
- **Swagger UI:** http://localhost:8084/swagger-ui.html
- **Health:** http://localhost:8084/actuator/health

## Endpoints

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `GET` | `/deliveries` | ADMIN, ENTREGADOR | Lista as entregas |
| `GET` | `/deliveries/order/{orderId}` | ADMIN, ENTREGADOR | Entrega de um pedido |
| `GET` | `/drivers` | ADMIN, ENTREGADOR | Lista entregadores |
| `POST` | `/drivers` | ADMIN | Cadastra entregador |

Sem token válido a API responde **401**; com token válido mas sem a role exigida, **403**.

## Eventos Kafka
| Tópico | Direção | Detalhe |
|---|---|---|
| `order-created` | consome (`group-id: delivery-group`) | Dispara a atribuição |
| `delivery-assigned` | publica | `{orderId, driverId, driverName, eventType, occurredAt}` |

## Decisões
- **Idempotência:** `orderId` é único na tabela de entregas; evento reentregue não cria uma segunda entrega.
- **Sem entregadores ativos:** a entrega fica `PENDENTE_ENTREGADOR` e nenhum evento é publicado.
- **Entregadores de demonstração** (Carlos, Marina e Paulo) são cadastrados na primeira execução.
- Mensagens com erro são reprocessadas 3 vezes (1 s de intervalo) antes de serem descartadas.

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
cd logitrack/delivery-service
mvn spring-boot:run
```

Imagem Docker apenas deste serviço:

```bash
docker build -t logitrack-delivery-service logitrack/delivery-service
```

## Testes

Testes unitários da camada `service` com Mockito (`DeliveryServiceTest`): escolha do entregador com menos entregas, idempotência, ausência de entregadores e entrega inexistente.

```bash
mvn test
```
