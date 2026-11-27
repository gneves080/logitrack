#!/usr/bin/env bash
# Teste de fumaça do fluxo completo. Requer o ambiente no ar (docker compose up --build).
# Uso: ./scripts/smoke-test.sh
set -u

AUTH=http://localhost:8081
ORDER=http://localhost:8083
DELIVERY=http://localhost:8084
TRACKING=http://localhost:8085

token() { # email senha
  curl -s -X POST "$AUTH/auth/login" -H "Content-Type: application/json" \
    -d "{\"email\":\"$1\",\"password\":\"$2\"}" | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p'
}
code() { # método url token [corpo]
  local m=$1 u=$2 t=$3 b=${4:-}
  if [ -n "$b" ]; then
    curl -s -o /dev/null -w "%{http_code}" -X "$m" "$u" -H "Authorization: Bearer $t" -H "Content-Type: application/json" -d "$b"
  else
    curl -s -o /dev/null -w "%{http_code}" -X "$m" "$u" -H "Authorization: Bearer $t"
  fi
}
check() { # descrição esperado obtido
  if [ "$2" = "$3" ]; then echo "  OK    $1 (HTTP $3)"; else echo "  FALHA $1 (esperado $2, obtido $3)"; FAIL=1; fi
}
FAIL=0

echo "1) Login"
ADMIN=$(token admin@logitrack.com admin123)
CLIENTE=$(token cliente@logitrack.com cliente123)
ENTREGADOR=$(token entregador@logitrack.com entregador123)
[ -n "$ADMIN" ] && [ -n "$CLIENTE" ] && [ -n "$ENTREGADOR" ] && echo "  OK    3 tokens emitidos" || { echo "  FALHA login"; exit 1; }
BAD=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$AUTH/auth/login" -H "Content-Type: application/json" -d '{"email":"admin@logitrack.com","password":"errada"}')
check "login com senha errada" 401 "$BAD"

echo "2) Autenticação e autorização"
check "sem token -> 401" 401 "$(curl -s -o /dev/null -w '%{http_code}' $ORDER/orders)"
check "token inválido -> 401" 401 "$(code GET $ORDER/orders abc.def.ghi)"
check "ENTREGADOR criando pedido -> 403" 403 "$(code POST $ORDER/orders "$ENTREGADOR" '{"origin":"A","destination":"B"}')"
check "CLIENTE listando usuários -> 403" 403 "$(code GET http://localhost:8082/users "$CLIENTE")"

echo "3) Criar pedido (CLIENTE)"
RESP=$(curl -s -X POST $ORDER/orders -H "Authorization: Bearer $CLIENTE" -H "Content-Type: application/json" \
  -d '{"origin":"Rua das Flores, 100","destination":"Av. Central, 200","description":"Caixa pequena"}')
echo "  $RESP"
ID=$(echo "$RESP" | sed -n 's/.*"id":"\([^"]*\)".*/\1/p')
[ -n "$ID" ] || { echo "  FALHA ao criar pedido"; exit 1; }

echo "4) Fluxo de status (ENTREGADOR)"
check "CLIENTE alterando status -> 403" 403 "$(code PATCH $ORDER/orders/$ID/status "$CLIENTE" '{"status":"COLETADO"}')"
check "CRIADO -> ENTREGUE (inválida) -> 422" 422 "$(code PATCH $ORDER/orders/$ID/status "$ENTREGADOR" '{"status":"ENTREGUE"}')"
check "CRIADO -> COLETADO" 200 "$(code PATCH $ORDER/orders/$ID/status "$ENTREGADOR" '{"status":"COLETADO"}')"
check "cancelar pedido COLETADO -> 422" 422 "$(code POST $ORDER/orders/$ID/cancel "$CLIENTE")"
check "COLETADO -> EM_ROTA" 200 "$(code PATCH $ORDER/orders/$ID/status "$ENTREGADOR" '{"status":"EM_ROTA"}')"
check "EM_ROTA -> ENTREGUE" 200 "$(code PATCH $ORDER/orders/$ID/status "$ENTREGADOR" '{"status":"ENTREGUE"}')"

echo "5) Cancelamento de outro pedido"
ID2=$(curl -s -X POST $ORDER/orders -H "Authorization: Bearer $CLIENTE" -H "Content-Type: application/json" \
  -d '{"origin":"X","destination":"Y"}' | sed -n 's/.*"id":"\([^"]*\)".*/\1/p')
check "CLIENTE cancela pedido CRIADO" 200 "$(code POST $ORDER/orders/$ID2/cancel "$CLIENTE")"

echo "6) Aguardando o processamento assíncrono (Kafka)..."
sleep 5

echo "7) Entrega atribuída pelo delivery-service"
curl -s $DELIVERY/deliveries/order/$ID -H "Authorization: Bearer $ENTREGADOR"; echo

echo "8) Histórico de rastreamento (DynamoDB via LocalStack)"
curl -s $TRACKING/tracking/$ID -H "Authorization: Bearer $CLIENTE"; echo

[ "$FAIL" = 0 ] && echo "Tudo certo." || { echo "Há falhas acima."; exit 1; }
