# user-service

Gerencia usuários e roles (`ADMIN`, `CLIENTE`, `ENTREGADOR`). É o dono das credenciais: guarda as senhas com BCrypt e valida o login para o `auth-service`. Banco: PostgreSQL (`userdb`).

- **Porta:** 8082
- **Swagger UI:** http://localhost:8082/swagger-ui.html
- **Health:** http://localhost:8082/actuator/health

## Endpoints

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `POST` | `/users/register` | Público | Auto-cadastro; sempre cria um `CLIENTE` |
| `POST` | `/users` | ADMIN | Cria usuário com a role escolhida |
| `GET` | `/users` | ADMIN | Lista usuários |
| `GET` | `/users/me` | Autenticado | Dados do próprio usuário |
| `GET` | `/users/{id}` | ADMIN ou o próprio | Busca usuário por id |
| `PUT` | `/users/{id}/role` | ADMIN | Altera a role |
| `DELETE` | `/users/{id}` | ADMIN | Remove o usuário |
| `POST` | `/internal/auth/verify` | Chave interna | Valida credenciais (uso do `auth-service`; oculto no Swagger) |

Sem token válido a API responde **401**; com token válido mas sem a role exigida, **403**.

## Usuários de demonstração
Criados automaticamente na primeira execução (apenas ambiente de estudo):

| E-mail | Senha | Role |
|---|---|---|
| `admin@logitrack.com` | `admin123` | ADMIN |
| `cliente@logitrack.com` | `cliente123` | CLIENTE |
| `entregador@logitrack.com` | `entregador123` | ENTREGADOR |

## Decisões
- O auto-cadastro nunca cria ADMIN ou ENTREGADOR: só um ADMIN atribui essas roles.
- E-mails são normalizados (minúsculas) e únicos (`409` se repetido).
- O endpoint interno compara a chave `X-Internal-Key` em tempo constante.

## Configuração
`DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `INTERNAL_API_KEY`.

## Estrutura de pacotes
`controller` (HTTP) → `service` (regras de negócio) → `repository` (persistência/integração), com `entity`, `dto`, `config`, `exception` e `security` conforme a necessidade do serviço.

## Executar

Pelo Docker Compose (recomendado), na raiz do repositório:

```bash
docker compose up --build
```

Isoladamente (com o PostgreSQL (`docker compose up -d postgres`) no ar):

```bash
cd logitrack/user-service
mvn spring-boot:run
```

Imagem Docker apenas deste serviço:

```bash
docker build -t logitrack-user-service logitrack/user-service
```

## Testes

Testes unitários da camada `service` com Mockito (`UserServiceTest`): cadastro com senha criptografada, e-mail duplicado, verificação de credenciais, acesso a outro usuário e usuário inexistente.

```bash
mvn test
```
