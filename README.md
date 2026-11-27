# LogiTrack — Rastreamento de Entregas com Microsserviços

Sistema de rastreamento de entregas dividido em 5 microsserviços independentes, que se comunicam por **REST** (autenticação) e por **eventos no Apache Kafka** (fluxo de pedidos). Usa autenticação **JWT** com autorização por **roles**, bancos **SQL (PostgreSQL)** e **NoSQL (DynamoDB simulado pelo LocalStack)**, e sobe inteiro com um único comando via **Docker Compose**.

## Arquitetura

```
                       ┌──────────────┐  POST /internal/auth/verify   ┌──────────────┐
   login ────────────► │ auth-service │ ────────────────────────────► │ user-service │──► Postgres (userdb)
   (JWT)               │    :8081     │                               │    :8082     │
                       └──────────────┘                               └──────────────┘

                       ┌──────────────┐   order-created               ┌──────────────────┐
   POST /orders ─────► │ order-service│ ─────────┬──────────────────► │ delivery-service │──► Postgres (deliverydb)
                       │    :8083     │          │                    │      :8084       │
                       └──────┬───────┘          │                    └────────┬─────────┘
                              │                  │                             │ delivery-assigned
                  Postgres    │ order-status-    │                             │
                  (orderdb)   │ changed          ▼                             ▼
                              └────────────► ┌──────────────────────────────────────┐
                                             │            tracking-service :8085    │──► DynamoDB (LocalStack)
                                             └──────────────────────────────────────┘
                                                  (consome os 3 tópicos Kafka)
```

| Serviço | Porta | Responsabilidade | Persistência |
|---|---|---|---|
| `auth-service` | 8081 | Login e emissão de tokens JWT | — (valida no `user-service`) |
| `user-service` | 8082 | Usuários, senhas (BCrypt) e roles | PostgreSQL `userdb` |
| `order-service` | 8083 | Criação, consulta e cancelamento de pedidos; transições de status | PostgreSQL `orderdb` |
| `delivery-service` | 8084 | Atribui entregador ao pedido criado | PostgreSQL `deliverydb` |
| `tracking-service` | 8085 | Histórico de eventos do pedido | DynamoDB (LocalStack) |

Infraestrutura: PostgreSQL `5432`, Kafka `9092` (host) / `kafka:19092` (rede interna), LocalStack `4566`.

## Eventos Kafka

| Tópico | Produtor | Consumidores | Quando |
|---|---|---|---|
| `order-created` | order-service | delivery-service, tracking-service | Pedido criado |
| `order-status-changed` | order-service | tracking-service | Status alterado ou pedido cancelado |
| `delivery-assigned` | delivery-service | tracking-service | Entregador atribuído |

Cada consumidor usa um `group-id` próprio (`delivery-group`, `tracking-group`), então todos recebem todas as mensagens do tópico.

## Autenticação e autorização

1. `POST /auth/login` (auth-service) devolve um JWT assinado com HS256, com as claims `sub`, `userId` e `role`.
2. Cada serviço valida o token **localmente** com o mesmo segredo (`JWT_SECRET`), sem chamar o auth-service a cada requisição.
3. Sem token ou com token inválido: **401**. Token válido sem a role exigida: **403**.

| Ação | ADMIN | CLIENTE | ENTREGADOR |
|---|:-:|:-:|:-:|
| Criar pedido | ✅ | ✅ | ❌ |
| Ver pedidos | todos | só os seus | todos |
| Cancelar pedido (enquanto `CRIADO`) | ✅ | só os seus | ❌ |
| Avançar status do pedido | ✅ | ❌ | ✅ |
| Ver entregas e entregadores | ✅ | ❌ | ✅ |
| Cadastrar entregador | ✅ | ❌ | ❌ |
| Gerenciar usuários | ✅ | ❌ | ❌ |
| Ver rastreamento | todos | só os seus | todos |

## Como executar

Pré-requisitos: **Docker** com Docker Compose. Não é preciso ter Java nem Maven: o build acontece dentro das imagens.

```bash
git clone <url-do-repositorio>
cd <pasta-do-repositorio>
docker compose up --build
```

Na primeira vez o build leva alguns minutos (o Maven baixa as dependências de cada serviço). Quando os logs dos 5 serviços mostrarem `Started ...Application`, o ambiente está pronto. Para rodar em segundo plano: `docker compose up --build -d`.

Para parar: `docker compose down` (mantém os dados) ou `docker compose down -v` (apaga os volumes).

> Os serviços reiniciam sozinhos (`restart: on-failure`) se subirem antes de uma dependência ficar pronta, então algumas mensagens de erro de conexão nos primeiros segundos são normais.

### Usuários de demonstração

| E-mail | Senha | Role |
|---|---|---|
| `admin@logitrack.com` | `admin123` | ADMIN |
| `cliente@logitrack.com` | `cliente123` | CLIENTE |
| `entregador@logitrack.com` | `entregador123` | ENTREGADOR |

### Documentação das APIs (Swagger / OpenAPI)

| Serviço | Swagger UI |
|---|---|
| auth-service | http://localhost:8081/swagger-ui.html |
| user-service | http://localhost:8082/swagger-ui.html |
| order-service | http://localhost:8083/swagger-ui.html |
| delivery-service | http://localhost:8084/swagger-ui.html |
| tracking-service | http://localhost:8085/swagger-ui.html |

Para testar pelo Swagger: faça o login em `POST /auth/login`, copie o `accessToken`, clique em **Authorize** no outro serviço e cole o token.

## Testando o fluxo completo

### Automático

```bash
./scripts/smoke-test.sh
```

O script faz login com os três perfis, cria pedidos, percorre `CRIADO → COLETADO → EM_ROTA → ENTREGUE`, confere os erros `401`, `403` e `422`, e consulta a entrega e o histórico de rastreamento.

### Manual (curl)

```bash
# 1. Login do cliente
TOKEN=$(curl -s -X POST localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"email":"cliente@logitrack.com","password":"cliente123"}' | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p')

# 2. Criar pedido (publica order-created no Kafka)
curl -X POST localhost:8083/orders -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"origin":"Rua das Flores, 100","destination":"Av. Central, 200","description":"Caixa pequena"}'

# 3. O delivery-service atribui um entregador e o tracking-service grava o histórico
ENTREGADOR=$(curl -s -X POST localhost:8081/auth/login -H "Content-Type: application/json" \
  -d '{"email":"entregador@logitrack.com","password":"entregador123"}' | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p')
curl localhost:8084/deliveries -H "Authorization: Bearer $ENTREGADOR"
curl localhost:8085/tracking/<id-do-pedido> -H "Authorization: Bearer $TOKEN"
```

## Testes unitários

Cada serviço tem testes da camada `service` com JUnit 5 e Mockito, isolando repositórios, publishers e clientes externos.

```bash
cd logitrack/order-service && mvn test      # repita para os demais serviços
```

## Estrutura do repositório

```
.
├── docker-compose.yml          # ambiente completo: Postgres, Kafka, LocalStack e os 5 serviços
├── docker/postgres/init.sql    # cria os bancos userdb, orderdb e deliverydb
├── scripts/smoke-test.sh       # teste de fumaça do fluxo completo
├── .env.example                # variáveis opcionais (segredos)
└── logitrack/
    ├── auth-service/           # cada serviço tem src/, Dockerfile, pom.xml e README.md próprios
    ├── user-service/
    ├── order-service/
    ├── delivery-service/
    └── tracking-service/
```

Cada serviço segue as camadas `controller` → `service` → `repository`, com `entity`, `dto`, `config` e `exception`.

## Decisões de arquitetura

- **Um banco por serviço:** cada serviço só acessa o próprio banco; a integração acontece por eventos ou por API. (No Compose, um único container Postgres hospeda os três bancos para economizar recursos.)
- **SQL + NoSQL com motivo:** dados relacionais e transacionais (usuários, pedidos, entregas) no PostgreSQL; histórico de eventos, *append-only* e consultado por pedido e por tempo, no DynamoDB.
- **JWT validado localmente:** cada serviço verifica a assinatura sozinho, então o auth-service não vira gargalo nem ponto único de falha em cada requisição.
- **Credenciais só no user-service:** o auth-service não tem banco; chama um endpoint interno protegido por chave compartilhada.
- **Mensageria atrás de interfaces:** `OrderEventPublisher` e `DeliveryEventPublisher` isolam o Kafka das regras de negócio, o que facilita os testes com Mockito.
- **Consumidores idempotentes:** o delivery-service ignora eventos repetidos do mesmo pedido.
- **Contratos duplicados por serviço:** cada serviço declara os próprios DTOs de evento, em vez de uma biblioteca compartilhada, para evitar acoplamento de build entre serviços.

## Limitações conhecidas (e próximos passos)

- O evento é publicado dentro da transação do pedido: se o *commit* falhar depois do envio, o evento já foi emitido. O padrão **Outbox** resolve isso.
- O delivery-service não vincula o entregador cadastrado a um usuário `ENTREGADOR` do user-service, e entregas `PENDENTE_ENTREGADOR` não são reatribuídas automaticamente.
- Credenciais e segredos fixos no Compose servem só para ambiente de estudo; em produção viriam de um gerenciador de segredos.
- Um API Gateway (Spring Cloud Gateway) e service discovery (Eureka) seriam a evolução natural.
