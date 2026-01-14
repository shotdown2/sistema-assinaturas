# Arquitetura do Sistema

## Visão Geral

Este sistema segue a **Arquitetura Hexagonal (Ports and Adapters)** combinada com **Domain-Driven Design (DDD)** e **Event-Driven Architecture**.

## Diagrama de Arquitetura

```
┌─────────────────────────────────────────────────────────────────────┐
│                         CAMADA DE APRESENTAÇÃO                       │
│                         (Adapter Input - Web)                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────────┐  │
│  │  REST API    │  │ Controllers  │  │  Exception Handlers      │  │
│  │ (HTTP/JSON)  │  │              │  │                          │  │
│  └──────────────┘  └──────────────┘  └──────────────────────────┘  │
└──────────────────────────────┬──────────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────────┐
│                        CAMADA DE APLICAÇÃO                           │
│                          (Use Cases)                                 │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │ CriarAssinatura  │ RenovarAssinatura │ CancelarAssinatura   │   │
│  │ AlterarPlano     │ ConsultarAssinatura │ CriarUsuario       │   │
│  └─────────────────────────────────────────────────────────────┘   │
└──────────────────────────────┬──────────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────────┐
│                          CAMADA DE DOMÍNIO                           │
│                         (Business Logic)                             │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │                    Agregados & Entidades                      │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐                   │   │
│  │  │Assinatura│  │ Usuario  │  │Pagamento │                   │   │
│  │  │(Agregado)│  │          │  │          │                   │   │
│  │  └──────────┘  └──────────┘  └──────────┘                   │   │
│  │                                                                │   │
│  │                    Value Objects                               │   │
│  │  ┌──────────┐  ┌──────────────┐  ┌──────────────┐           │   │
│  │  │TipoPlano │  │StatusAssinatura│  │StatusPagamento│          │   │
│  │  └──────────┘  └──────────────┘  └──────────────┘           │   │
│  │                                                                │   │
│  │                    Domain Events                               │   │
│  │  AssinaturaCriadaEvent, AssinaturaRenovadaEvent, etc.        │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                                                                      │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │                     Domain Ports                              │   │
│  │  ┌─────────────┐              ┌─────────────────────────┐    │   │
│  │  │  In Ports   │              │     Out Ports           │    │   │
│  │  │  (Use Cases)│              │  (Interfaces externas)  │    │   │
│  │  └─────────────┘              └─────────────────────────┘    │   │
│  └─────────────────────────────────────────────────────────────┘   │
└──────────────────────────┬──────────────────┬───────────────────────┘
                           │                  │
           ┌───────────────┘                  └───────────────┐
           ▼                                                  ▼
┌──────────────────────────┐                  ┌─────────────────────────┐
│  ADAPTERS DE SAÍDA       │                  │  INFRASTRUCTURE         │
│  (Output Adapters)       │                  │                         │
│  ┌────────────────────┐  │                  │ ┌────────────────────┐  │
│  │ Persistence        │  │                  │ │ Scheduling         │  │
│  │ - PostgreSQL (JPA) │  │                  │ │ - Renovação Auto   │  │
│  │ - Repositories     │  │                  │ └────────────────────┘  │
│  └────────────────────┘  │                  │                         │
│                          │                  │ ┌────────────────────┐  │
│  ┌────────────────────┐  │                  │ │ Configuration      │  │
│  │ Cache              │  │                  │ │ - Spring Config    │  │
│  │ - Redis            │  │                  │ │ - RabbitMQ Setup   │  │
│  └────────────────────┘  │                  │ └────────────────────┘  │
│                          │                  │                         │
│  ┌────────────────────┐  │                  │ ┌────────────────────┐  │
│  │ Messaging          │  │                  │ │ Observability      │  │
│  │ - RabbitMQ         │  │                  │ │ - Metrics          │  │
│  │ - Event Publisher  │  │                  │ │ - Tracing          │  │
│  └────────────────────┘  │                  │ │ - Health Checks    │  │
│                          │                  │ └────────────────────┘  │
│  ┌────────────────────┐  │                  └─────────────────────────┘
│  │ Distributed Lock   │  │
│  │ - Redisson         │  │
│  └────────────────────┘  │
│                          │
│  ┌────────────────────┐  │
│  │ Payment Service    │  │
│  │ - Mock Gateway     │  │
│  └────────────────────┘  │
└──────────────────────────┘
```

## Fluxo de Requisição

### Exemplo: Criar Assinatura

```
1. HTTP POST /api/v1/assinaturas
   │
   ├─> AssinaturaController (Adapter In)
   │   │
   │   ├─> Valida Request DTO
   │   │
   │   └─> Chama CriarAssinaturaUseCase (Application)
           │
           ├─> Valida regras de negócio
           │   - Usuário existe?
           │   - Já tem assinatura ativa?
           │
           ├─> Assinatura.criar() (Domain - Factory Method)
           │   │
           │   └─> Retorna Assinatura (Agregado)
           │
           ├─> Cria Pagamento (Domain)
           │
           ├─> PagamentoServicePort.processarPagamento() (Out Port)
           │   │
           │   └─> MockPagamentoServiceAdapter (Adapter Out)
           │       │
           │       └─> Simula gateway externo
           │
           ├─> AssinaturaRepositoryPort.salvar() (Out Port)
           │   │
           │   └─> AssinaturaRepositoryAdapter (Adapter Out)
           │       │
           │       └─> AssinaturaJpaRepository (Spring Data)
           │           │
           │           └─> PostgreSQL
           │
           ├─> EventPublisherPort.publicar() (Out Port)
           │   │
           │   └─> RabbitMQEventPublisherAdapter (Adapter Out)
           │       │
           │       └─> RabbitMQ
           │
           └─> CachePort.evict() (Out Port)
               │
               └─> RedisCacheAdapter (Adapter Out)
                   │
                   └─> Redis
```

## Princípios Aplicados

### 1. Dependency Inversion Principle
O domínio não conhece a infraestrutura. Todas as dependências apontam para dentro (domínio).

### 2. Single Responsibility Principle
- Cada use case tem uma responsabilidade única
- Entidades de domínio encapsulam comportamentos específicos

### 3. Open/Closed Principle
- Novos adapters podem ser adicionados sem modificar o domínio
- Extensível através de portas e implementações

### 4. Interface Segregation Principle
- Ports específicos para cada necessidade
- Não há interfaces gordas

### 5. Liskov Substitution Principle
- Implementações de ports são intercambiáveis
- Mock de pagamento pode ser substituído por gateway real

## Estratégias de Persistência

### Mapeamento Objeto-Relacional
- **JPA Entities** separadas das **Domain Entities**
- **MapStruct** para conversão automática
- Transações gerenciadas pela camada de aplicação

### Cache Strategy
- **Cache-Aside Pattern**
- TTL configurável por tipo de dados
- Invalidação proativa em operações de escrita

## Comunicação Assíncrona

### Eventos de Domínio
1. **Gerados no domínio** - Quando algo importante acontece
2. **Publicados na aplicação** - Após commit da transação
3. **Consumidos por outros bounded contexts** - Via message broker

### Message Broker (RabbitMQ)
- **Topic Exchange** - Roteamento baseado em routing keys
- **Dead Letter Queues** - Para mensagens com falha
- **Retry com backoff** - Tentativas exponenciais

## Resiliência

### Circuit Breaker
- Protege o sistema de falhas em cascata
- Estados: CLOSED → OPEN → HALF_OPEN
- Configurável por serviço

### Distributed Lock
- Previne race conditions em ambientes distribuídos
- Implementado com Redisson sobre Redis
- Usado em renovações automáticas

### Retry Pattern
- Tentativas automáticas em falhas transientes
- Backoff exponencial
- Limite de tentativas configurável

## Observabilidade

### Three Pillars
1. **Logs** - Structured logging com SLF4J
2. **Metrics** - Prometheus + Micrometer
3. **Traces** - Zipkin + Brave

### Health Checks
- Liveness probe - Aplicação está viva?
- Readiness probe - Aplicação está pronta?
- Dependências (DB, Redis, RabbitMQ)

## Testes

### Pirâmide de Testes
```
        /\
       /  \         E2E (poucos)
      /────\
     /      \       Integração (médio)
    /────────\
   /          \     Unitários (muitos)
  /────────────\
```

### Coverage
- Domínio: 95%+
- Use Cases: 90%+
- Adapters: 80%+

## Segurança

### Validações
- Input validation em controllers (Bean Validation)
- Business validation no domínio
- Proteção contra SQL injection (JPA)

### Rate Limiting
- Limitação por usuário
- Proteção contra abuso

## Deployment

### Docker
- Multi-stage build para otimização
- Imagens Alpine para menor tamanho
- Health checks configurados

### Escalabilidade Horizontal
- Stateless application
- Shared state em Redis
- Distributed locks para coordenação

---

**Última atualização**: Janeiro 2026
