# auth-service

Autentica usuários e emite tokens JWT (HS256) com as claims `sub` (e-mail), `userId` e `role`. Não guarda dados: valida e-mail e senha chamando o `user-service` (endpoint interno protegido por chave).

- **Porta:** 8081
- **Swagger UI:** http://localhost:8081/swagger-ui.html
- **Health:** http://localhost:8081/actuator/health

## Endpoints

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `POST` | `/auth/login` | Público | Recebe `{email, password}` e devolve `{accessToken, tokenType, expiresIn}` |

Sem token válido a API responde **401**; com token válido mas sem a role exigida, **403**.

## Como funciona
1. O cliente envia e-mail e senha para `POST /auth/login`.
2. O `auth-service` chama `POST /internal/auth/verify` no `user-service`, enviando o header `X-Internal-Key`.
3. Se as credenciais forem válidas, assina o token com o segredo `JWT_SECRET` e o devolve (validade padrão de 1 hora).

Os demais serviços validam o token localmente com o mesmo segredo, sem chamar o `auth-service` a cada requisição (autenticação *stateless*).

## Configuração
| Variável | Padrão | Uso |
|---|---|---|
| `JWT_SECRET` | segredo de desenvolvimento | Assinatura do token (mínimo de 32 caracteres) |
| `INTERNAL_API_KEY` | chave de desenvolvimento | Autoriza a chamada ao `user-service` |
| `USER_SERVICE_URL` | `http://localhost:8082` | Endereço do `user-service` |

Erros: `401` credenciais inválidas, `503` quando o `user-service` está indisponível.

## Estrutura de pacotes
`controller` (HTTP) → `service` (regras de negócio) → `repository` (persistência/integração), com `entity`, `dto`, `config`, `exception` e `security` conforme a necessidade do serviço.

## Executar

Pelo Docker Compose (recomendado), na raiz do repositório:

```bash
docker compose up --build
```

Isoladamente (com o `user-service` no ar):

```bash
cd logitrack/auth-service
mvn spring-boot:run
```

Imagem Docker apenas deste serviço:

```bash
docker build -t logitrack-auth-service logitrack/auth-service
```

## Testes

Testes unitários da camada `service` com Mockito (`AuthServiceTest`): login válido gera token; credenciais inválidas não geram token.

```bash
mvn test
```
