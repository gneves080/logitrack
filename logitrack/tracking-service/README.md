# tracking-service

Guarda o histórico de eventos de cada pedido. Escuta os três tópicos do sistema e grava cada evento no **DynamoDB**, simulado pelo **LocalStack** (serviço AWS exigido pelo projeto).

- **Porta:** 8085
- **Swagger UI:** http://localhost:8085/swagger-ui.html
- **Health:** http://localhost:8085/actuator/health

## Endpoints

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `GET` | `/tracking/{orderId}` | CLIENTE (dono), ADMIN, ENTREGADOR | Histórico em ordem cronológica; `404` se o pedido não tem eventos |

Sem token válido a API responde **401**; com token válido mas sem a role exigida, **403**.

## Eventos Kafka consumidos (`group-id: tracking-group`)
`order-created`, `order-status-changed` e `delivery-assigned`.

## Modelo no DynamoDB
Tabela `tracking_events` (criada automaticamente no startup):

| Atributo | Papel |
|---|---|
| `orderId` | Chave de partição |
| `sortKey` | Chave de ordenação: epoch em ms com zeros à esquerda + `#` + tipo do evento (mantém a ordem cronológica) |
| `eventType`, `description`, `occurredAt`, `source`, `customerId` | Dados do evento |

**Por que DynamoDB aqui?** O histórico é *append-only* e sempre consultado por pedido, em ordem de tempo: encaixa direto em partição + ordenação. Os dados transacionais (usuários, pedidos, entregas) ficam no PostgreSQL.

## Consultando o LocalStack direto
```bash
aws --endpoint-url=http://localhost:4566 --region us-east-1 dynamodb scan --table-name tracking_events
```
(use qualquer credencial, por exemplo `AWS_ACCESS_KEY_ID=test AWS_SECRET_ACCESS_KEY=test`)

## Configuração
`KAFKA_BOOTSTRAP`, `AWS_ENDPOINT` (padrão `http://localhost:4566`), `JWT_SECRET`.

## Estrutura de pacotes
`controller` (HTTP) → `service` (regras de negócio) → `repository` (persistência/integração), com `entity`, `dto`, `config`, `exception` e `security` conforme a necessidade do serviço.

## Executar

Pelo Docker Compose (recomendado), na raiz do repositório:

```bash
docker compose up --build
```

Isoladamente (com o Kafka e o LocalStack (`docker compose up -d kafka localstack`) no ar):

```bash
cd logitrack/tracking-service
mvn spring-boot:run
```

Imagem Docker apenas deste serviço:

```bash
docker build -t logitrack-tracking-service logitrack/tracking-service
```

## Testes

Testes unitários da camada `service` com Mockito (`TrackingServiceTest`): conversão dos eventos em histórico, eventos inválidos, pedido sem eventos e acesso do cliente ao rastreamento de outro cliente.

```bash
mvn test
```
