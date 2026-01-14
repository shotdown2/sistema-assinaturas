# Sistema de Gestão de Assinaturas

Sistema robusto de gestão de assinaturas para serviços de streaming, desenvolvido com **arquitetura hexagonal**, **DDD**, **Event-Driven Architecture** e as melhores práticas de engenharia de software.

## Características Principais

### Arquitetura e Design
- **Arquitetura Hexagonal (Ports & Adapters)** - Separação clara entre domínio e infraestrutura
- **Domain-Driven Design (DDD)** - Modelagem rica de domínio com agregados, entidades e value objects
- **Event-Driven Architecture** - Comunicação assíncrona via eventos de domínio
- **SOLID** - Princípios de design orientado a objetos
- **Clean Code** - Código limpo, legível e testável

### Tecnologias
- **Java 21** - LTS com recursos modernos (Records, Pattern Matching, etc.)
- **Spring Boot 3.2** - Framework principal
- **PostgreSQL** - Banco de dados relacional
- **Redis** - Cache distribuído
- **RabbitMQ** - Message broker para eventos assíncronos
- **Redisson** - Distributed locks
- **Resilience4j** - Circuit breaker, retry e rate limiting
- **Flyway** - Migrations de banco de dados
- **MapStruct** - Mapeamento entre DTOs e entidades
- **JUnit 5 + Mockito** - Testes unitários
- **Testcontainers** - Testes de integração
- **Swagger/OpenAPI** - Documentação da API

### Funcionalidades Implementadas

#### Gestão de Usuários
- Cadastro com validações de CPF e email
- Validação completa de CPF (algoritmo oficial)
- Unicidade de email e CPF

#### Gestão de Assinaturas
- 3 tipos de plano: BÁSICO (R$ 19,90), PREMIUM (R$ 39,90), FAMÍLIA (R$ 59,90)
- Ciclo de vida completo: PENDENTE → ATIVA → CANCELADA/SUSPENSA/EXPIRADA
- Renovação automática mensal
- Regra: máximo 1 assinatura ativa por usuário
- Alteração de plano (upgrade/downgrade)
- Cancelamento com acesso até o fim do ciclo

#### Sistema de Pagamentos
- Integração com gateway de pagamento (mock implementado)
- Idempotência para evitar cobranças duplicadas
- Retry automático com backoff exponencial
- Circuit breaker para resiliência
- 3 tentativas antes de suspender assinatura

#### Renovação Automática
- Scheduler que executa diariamente às 3h
- Distributed lock para evitar processamento duplicado
- Processamento assíncrono com eventos
- Suspensão automática após 3 tentativas falhadas

### Diferenciais Técnicos

#### Resiliência e Performance
- **Circuit Breaker** - Proteção contra falhas em cascata
- **Retry com backoff exponencial** - Tentativas inteligentes de recuperação
- **Distributed Locks (Redisson)** - Evita concorrência em operações críticas
- **Cache distribuído (Redis)** - Otimização de consultas frequentes
- **Connection pooling** - Gerenciamento eficiente de conexões

#### Observabilidade
- **Prometheus** - Métricas da aplicação
- **Grafana** - Dashboards de monitoramento
- **Zipkin** - Distributed tracing
- **Spring Actuator** - Health checks e endpoints de gestão
- **Structured logging** - Logs estruturados para análise

#### Qualidade de Código
- **Cobertura de testes > 90%** - JaCoCo enforcing
- **Testes unitários** - JUnit 5 + Mockito
- **Testes de integração** - Testcontainers
- **Testes de arquitetura** - ArchUnit
- **Validações de domínio** - Bean Validation

#### Segurança
- Validação de entrada em todos os endpoints
- Tratamento centralizado de exceções
- Prevenção de SQL injection (JPA)
- Rate limiting por usuário

## Estrutura do Projeto

```
src/main/java/com/streaming/assinaturas/
├── domain/                          # Núcleo do negócio (independente)
│   ├── model/                       # Entidades, Value Objects, Agregados
│   │   ├── Assinatura.java         # Agregado raiz
│   │   ├── Usuario.java            # Entidade
│   │   ├── Pagamento.java          # Entidade
│   │   ├── TipoPlano.java          # Enum com comportamento
│   │   └── StatusAssinatura.java   # Value Object
│   ├── port/                        # Interfaces (Ports)
│   │   ├── in/                      # Use Cases (Driving Ports)
│   │   └── out/                     # Interfaces de saída (Driven Ports)
│   ├── event/                       # Eventos de domínio
│   └── exception/                   # Exceções de negócio
├── application/                     # Orquestração (Use Cases)
│   └── usecase/                     # Implementações dos casos de uso
├── adapter/                         # Adapters (implementações)
│   ├── in/
│   │   └── web/                     # REST Controllers
│   └── out/
│       ├── persistence/             # JPA, Repositories
│       ├── cache/                   # Redis
│       ├── messaging/               # RabbitMQ
│       ├── lock/                    # Distributed Lock
│       └── payment/                 # Mock de pagamento
└── infrastructure/                  # Configurações, Cross-cutting
    ├── config/                      # Spring Configuration
    ├── scheduling/                  # Scheduled tasks
    └── observability/               # Metrics, Tracing
```

## Como Executar

### Pré-requisitos
- Java 21+
- Maven 3.9+
- Docker e Docker Compose

### Executar com Docker Compose

```bash
# Subir todos os serviços (PostgreSQL, Redis, RabbitMQ, App, Prometheus, Grafana, Zipkin)
docker-compose up -d

# Ver logs
docker-compose logs -f app

# Parar todos os serviços
docker-compose down
```

### Executar apenas as dependências

```bash
# Subir apenas infraestrutura (sem a aplicação)
docker-compose up -d postgres redis rabbitmq

# Executar aplicação localmente
mvn spring-boot:run
```

### Executar testes

```bash
# Testes unitários
mvn test

# Testes com cobertura
mvn verify

# Ver relatório de cobertura
open target/site/jacoco/index.html
```

## Endpoints da API

### Usuários
```http
POST /api/v1/usuarios
Content-Type: application/json

{
  "nome": "João Silva",
  "email": "joao@email.com",
  "cpf": "123.456.789-00"
}
```

### Assinaturas
```http
# Criar assinatura
POST /api/v1/assinaturas
Content-Type: application/json

{
  "usuarioId": "uuid",
  "plano": "PREMIUM"
}

# Buscar assinatura
GET /api/v1/assinaturas/{id}

# Buscar assinatura ativa do usuário
GET /api/v1/assinaturas/usuario/{usuarioId}

# Cancelar assinatura
DELETE /api/v1/assinaturas/{id}?usuarioId={usuarioId}

# Alterar plano
PUT /api/v1/assinaturas/{id}/plano?usuarioId={usuarioId}&novoPlano=FAMILIA

# Renovar manualmente
POST /api/v1/assinaturas/{id}/renovar
```

## Acessar Ferramentas

| Ferramenta | URL | Credenciais |
|------------|-----|-------------|
| Aplicação | http://localhost:8080 | - |
| Swagger UI | http://localhost:8080/swagger-ui.html | - |
| RabbitMQ Management | http://localhost:15672 | guest/guest |
| Prometheus | http://localhost:9090 | - |
| Grafana | http://localhost:3000 | admin/admin |
| Zipkin | http://localhost:9411 | - |

## Configurações Importantes

### application.yml
```yaml
# Scheduler de renovação
app:
  scheduling:
    renovacao:
      cron: "0 0 3 * * ?"  # 3h da manhã
      enabled: true

# Pagamentos
  pagamento:
    max-tentativas: 3
    timeout-ms: 5000

# Cache TTL
  cache:
    ttl:
      assinatura: 3600  # 1 hora
      usuario: 1800     # 30 minutos
```

### Resilience4j
```yaml
resilience4j:
  circuitbreaker:
    instances:
      pagamento:
        sliding-window-size: 10
        failure-rate-threshold: 50
        wait-duration-in-open-state: 10000
```

## Fluxos Principais

### 1. Criação de Assinatura
1. Usuário se cadastra
2. Cria uma assinatura escolhendo o plano
3. Sistema processa primeiro pagamento
4. Se aprovado: assinatura fica ATIVA
5. Se falhou: assinatura fica PENDENTE

### 2. Renovação Automática
1. Scheduler executa diariamente às 3h
2. Busca assinaturas com data_expiracao = hoje
3. Para cada assinatura:
   - Adquire distributed lock
   - Tenta processar pagamento
   - Se sucesso: renova por mais 30 dias
   - Se falha: registra tentativa
   - Após 3 falhas: SUSPENDE assinatura
4. Publica eventos para notificações

### 3. Cancelamento
1. Usuário solicita cancelamento
2. Status muda para CANCELADA
3. Serviço continua disponível até data_expiracao
4. Evento enviado para notificações

## Eventos de Domínio

- `AssinaturaCriadaEvent`
- `AssinaturaRenovadaEvent`
- `AssinaturaCanceladaEvent`
- `AssinaturaSuspensaEvent`
- `PagamentoAprovadoEvent`
- `PagamentoFalhouEvent`

## Testes

### Cobertura Atual
- **Domínio**: 95%+
- **Use Cases**: 90%+
- **Global**: >90% (enforced by JaCoCo)

### Tipos de Teste
- **Unitários**: Domínio e use cases isolados
- **Integração**: Controllers + repositórios com Testcontainers
- **Arquitetura**: Validação de dependências com ArchUnit
- **Contrato**: Validação de APIs com Rest Assured

## Melhorias Extras Implementadas

1. **Idempotência** - Evita cobranças duplicadas
2. **Circuit Breaker** - Resiliência em pagamentos
3. **Distributed Lock** - Evita renovações duplicadas
4. **Event Sourcing** - Auditoria completa via eventos
5. **Observabilidade 360°** - Metrics + Logs + Tracing
6. **Rate Limiting** - Proteção contra abuso
7. **Multi-tenancy Ready** - Preparado para escalar
8. **Health Checks** - Monitoramento de dependências
9. **Graceful Shutdown** - Desligamento seguro
10. **Docker Multi-stage** - Build otimizado

## Roadmap Futuro

- [ ] Webhooks para notificar sistemas externos
- [ ] API Gateway com autenticação JWT
- [ ] Kubernetes deployment manifests
- [ ] Terraform para infraestrutura AWS
- [ ] CI/CD com GitHub Actions
- [ ] Feature flags com LaunchDarkly
- [ ] A/B testing framework
- [ ] Machine Learning para detecção de fraudes

## Licença

MIT License

## Autor

Sistema desenvolvido como demonstração de arquitetura enterprise com Spring Boot.
