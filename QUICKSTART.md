# Guia Rápido - Sistema de Assinaturas

## Início Rápido (5 minutos)

### 1. Subir o Sistema
```bash
docker-compose up -d
```

Aguarde aproximadamente 1 minuto para todos os serviços iniciarem.

### 2. Verificar se está funcionando
```bash
curl http://localhost:8080/actuator/health
```

Resposta esperada:
```json
{"status":"UP"}
```

### 3. Acessar Swagger
Abra no navegador: http://localhost:8080/swagger-ui.html

## Fluxo Completo de Teste

### Passo 1: Criar um Usuário
```bash
curl -X POST http://localhost:8080/api/v1/usuarios \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Maria Silva",
    "email": "maria@email.com",
    "cpf": "123.456.789-09"
  }'
```

Resposta:
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "nome": "Maria Silva",
  "email": "maria@email.com",
  "cpf": "123.456.789-09",
  "ativo": true,
  "dataCriacao": "2026-01-06T10:30:00",
  "dataAtualizacao": "2026-01-06T10:30:00"
}
```

**Copie o `id` retornado - você vai precisar dele!**

### Passo 2: Criar uma Assinatura
```bash
curl -X POST http://localhost:8080/api/v1/assinaturas \
  -H "Content-Type: application/json" \
  -d '{
    "usuarioId": "550e8400-e29b-41d4-a716-446655440000",
    "plano": "PREMIUM"
  }'
```

Resposta:
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "usuarioId": "550e8400-e29b-41d4-a716-446655440000",
  "plano": "PREMIUM",
  "status": "ATIVA",
  "dataInicio": "2026-01-06",
  "dataExpiracao": "2026-02-06",
  "dataCancelamento": null,
  "diasRestantes": 31
}
```

**Copie o `id` da assinatura!**

### Passo 3: Consultar Assinatura
```bash
curl http://localhost:8080/api/v1/assinaturas/660e8400-e29b-41d4-a716-446655440001
```

### Passo 4: Alterar Plano (Upgrade)
```bash
curl -X PUT "http://localhost:8080/api/v1/assinaturas/660e8400-e29b-41d4-a716-446655440001/plano?usuarioId=550e8400-e29b-41d4-a716-446655440000&novoPlano=FAMILIA"
```

### Passo 5: Cancelar Assinatura
```bash
curl -X DELETE "http://localhost:8080/api/v1/assinaturas/660e8400-e29b-41d4-a716-446655440001?usuarioId=550e8400-e29b-41d4-a716-446655440000"
```

## Visualizar Mensagens no RabbitMQ

1. Acesse: http://localhost:15672
2. Login: `guest` / `guest`
3. Vá em **Queues** para ver as mensagens sendo processadas

## Ver Métricas

### Prometheus
1. Acesse: http://localhost:9090
2. Digite: `http_server_requests_seconds_count`
3. Clique em **Execute**

### Grafana
1. Acesse: http://localhost:3000
2. Login: `admin` / `admin`
3. Add data source → Prometheus
4. URL: `http://prometheus:9090`

## Ver Tracing Distribuído

1. Acesse: http://localhost:9411
2. Clique em **Run Query**
3. Veja o fluxo completo das requisições

## Ver Logs
```bash
# Todos os serviços
docker-compose logs -f

# Apenas a aplicação
docker-compose logs -f app

# Últimas 100 linhas
docker-compose logs --tail=100 app
```

## Cenários de Teste

### Cenário 1: Pagamento Falha (10% de chance)
O mock de pagamento falha aleatoriamente em 10% das tentativas. Se isso acontecer:
```json
{
  "status": 402,
  "message": "Pagamento recusado pelo gateway (mock)"
}
```

Tente novamente!

### Cenário 2: Usuário já tem Assinatura
Tente criar uma segunda assinatura para o mesmo usuário:
```json
{
  "status": 409,
  "message": "Usuário 550e8400-e29b-41d4-a716-446655440000 já possui uma assinatura ativa"
}
```

### Cenário 3: CPF Inválido
```bash
curl -X POST http://localhost:8080/api/v1/usuarios \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "João",
    "email": "joao@email.com",
    "cpf": "111.111.111-11"
  }'
```

Resposta:
```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": {
    "cpf": "CPF inválido"
  }
}
```

## Testar Renovação Automática

Por padrão, o scheduler roda às 3h da manhã. Para testar agora:

### Opção 1: Mudar o cron no application.yml
```yaml
app:
  scheduling:
    renovacao:
      cron: "0 * * * * ?"  # A cada minuto
```

### Opção 2: Renovar manualmente
```bash
curl -X POST http://localhost:8080/api/v1/assinaturas/{id}/renovar
```

## Parar o Sistema
```bash
# Parar containers
docker-compose down

# Parar e remover volumes (LIMPA TUDO)
docker-compose down -v
```

## Troubleshooting

### Aplicação não sobe
```bash
# Ver logs de erro
docker-compose logs app

# Verificar se PostgreSQL está pronto
docker-compose logs postgres | grep "ready to accept connections"
```

### Erro de conexão com banco
```bash
# Reiniciar PostgreSQL
docker-compose restart postgres

# Verificar se está saudável
docker-compose ps
```

### Cache não funciona
```bash
# Verificar Redis
docker-compose logs redis

# Testar conexão
docker-compose exec redis redis-cli ping
```

### Mensagens não são consumidas
```bash
# Verificar RabbitMQ
docker-compose logs rabbitmq

# Ver filas
curl -u guest:guest http://localhost:15672/api/queues
```

## Executar Testes

```bash
# Testes unitários
mvn test

# Com cobertura
mvn verify

# Apenas um teste específico
mvn test -Dtest=AssinaturaTest
```

## Build Local

```bash
# Compilar
mvn clean package -DskipTests

# Executar JAR
java -jar target/sistema-assinaturas-1.0.0.jar
```

## Próximos Passos

- Leia o [README.md](README.md) para documentação completa
- Veja [ARCHITECTURE.md](ARCHITECTURE.md) para entender a arquitetura
- Explore o código começando por `domain/model/`
- Customize as configurações em `application.yml`

## Dicas

### Gerar CPF válido
Use ferramentas online como https://www.4devs.com.br/gerador_de_cpf

### Formato de CPF
Sempre use o formato: `XXX.XXX.XXX-XX`

### UUIDs
Use `uuidgen` (Linux/Mac) ou sites como https://www.uuidgenerator.net/

### Pretty JSON
```bash
curl ... | jq .
```

---

Divirta-se explorando o sistema!
