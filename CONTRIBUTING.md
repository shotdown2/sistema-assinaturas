# Guia de Contribuição

Obrigado por considerar contribuir com o Sistema de Assinaturas!

## Como Contribuir

### Reportar Bugs
1. Verifique se o bug já foi reportado nas Issues
2. Se não, crie uma nova Issue com:
   - Título descritivo
   - Passos para reproduzir
   - Comportamento esperado vs. atual
   - Logs relevantes
   - Versão do Java, Docker, etc.

### Sugerir Features
1. Abra uma Issue com a tag `enhancement`
2. Descreva a feature e o problema que ela resolve
3. Aguarde feedback antes de começar a implementação

### Pull Requests

#### Antes de Começar
1. Fork o repositório
2. Clone seu fork localmente
3. Configure o upstream:
   ```bash
   git remote add upstream https://github.com/original/sistema-assinaturas.git
   ```

#### Desenvolvendo
1. Crie uma branch descritiva:
   ```bash
   git checkout -b feature/nova-funcionalidade
   # ou
   git checkout -b fix/correcao-bug
   ```

2. Faça commits atômicos e descritivos:
   ```bash
   git commit -m "feat: adiciona validação de email duplicado"
   git commit -m "fix: corrige erro de concorrência na renovação"
   ```

3. Mantenha seu fork atualizado:
   ```bash
   git fetch upstream
   git rebase upstream/main
   ```

#### Padrões de Código

##### Commits Semânticos
Use o padrão [Conventional Commits](https://www.conventionalcommits.org/):

- `feat:` - Nova funcionalidade
- `fix:` - Correção de bug
- `docs:` - Documentação
- `style:` - Formatação (sem mudança de código)
- `refactor:` - Refatoração
- `test:` - Adicionar/alterar testes
- `chore:` - Manutenção

Exemplos:
```
feat(assinatura): adiciona suporte a plano anual
fix(pagamento): corrige retry infinito em falhas
docs(readme): atualiza instruções de instalação
test(assinatura): adiciona testes de renovação
```

##### Código Java
- Seguir convenções do Google Java Style Guide
- Usar Lombok para reduzir boilerplate
- Javadoc em classes e métodos públicos
- Nomes descritivos (evitar abreviações)
- Métodos pequenos (< 20 linhas idealmente)

##### Arquitetura
- **Domínio** - Sem dependências de frameworks
- **Application** - Orquestra use cases
- **Adapters** - Implementa ports
- **Infrastructure** - Configurações Spring

##### Testes
- Cobertura mínima: 90%
- Testes unitários para domínio e use cases
- Testes de integração para adapters
- Nomenclatura: `shouldDoSomethingWhenCondition()`

Exemplo:
```java
@Test
@DisplayName("Deve criar assinatura quando usuário não possui assinatura ativa")
void shouldCreateSubscriptionWhenUserHasNoActiveSubscription() {
    // Given
    // When
    // Then
}
```

#### Checklist do PR
Antes de submeter seu PR, verifique:

- [ ] Código segue os padrões do projeto
- [ ] Testes adicionados/atualizados
- [ ] Todos os testes passando (`mvn verify`)
- [ ] Cobertura de testes mantida (>90%)
- [ ] Documentação atualizada (se necessário)
- [ ] Commits seguem padrão semântico
- [ ] Sem conflitos com a branch main
- [ ] Build do Docker funciona

#### Submetendo o PR
1. Push para seu fork:
   ```bash
   git push origin feature/nova-funcionalidade
   ```

2. Abra PR no GitHub
3. Preencha o template do PR
4. Aguarde code review
5. Faça ajustes solicitados
6. Aguarde aprovação e merge

## Estrutura de Branches

- `main` - Código em produção (protegida)
- `develop` - Integração de features
- `feature/*` - Novas funcionalidades
- `fix/*` - Correções de bugs
- `hotfix/*` - Correções urgentes em produção

## Code Review

### O que procuramos
- **Funcionalidade**: Funciona conforme esperado?
- **Testes**: Cobertura adequada?
- **Design**: Segue princípios SOLID?
- **Legibilidade**: Código claro?
- **Performance**: Sem gargalos óbvios?
- **Segurança**: Sem vulnerabilidades?

### Tempo de Resposta
- Primeiros comentários: ~2 dias úteis
- Aprovação/Merge: ~5 dias úteis
- Hotfixes: Prioridade (< 1 dia)

## Configuração de Desenvolvimento

### Ferramentas Necessárias
- Java 21 JDK
- Maven 3.9+
- Docker & Docker Compose
- IDE (IntelliJ IDEA recomendada)
- Git

### Setup Inicial
```bash
# Clone o repositório
git clone https://github.com/seu-usuario/sistema-assinaturas.git
cd sistema-assinaturas

# Instale dependências
mvn clean install

# Suba infraestrutura
docker-compose up -d postgres redis rabbitmq

# Execute a aplicação
mvn spring-boot:run

# Em outro terminal, execute os testes
mvn test
```

### Plugins IDE Recomendados (IntelliJ)
- Lombok
- SonarLint
- MapStruct Support
- Docker

## Boas Práticas

### Domain-Driven Design
- Modele comportamentos ricos no domínio
- Evite entidades anêmicas
- Use Value Objects para conceitos imutáveis
- Agregados protegem invariantes

### Arquitetura Hexagonal
- Domínio no centro (independente)
- Ports definem contratos
- Adapters implementam ports
- Infraestrutura na borda

### Eventos de Domínio
- Nomeie eventos no passado (AssinaturaCriada)
- Inclua dados relevantes no evento
- Publique após commit da transação
- Mantenha eventos imutáveis

### Testes
```java
// ✅ BOM
@Test
void shouldRenewSubscriptionWhenPaymentSucceeds() {
    var subscription = Assinatura.criar(usuarioId, PREMIUM);
    subscription.renovar(pagamentoId);
    assertThat(subscription.getStatus()).isEqualTo(ATIVA);
}

// ❌ RUIM
@Test
void test1() {
    var s = new Assinatura();
    s.setStatus("ATIVA");
    assertEquals("ATIVA", s.getStatus());
}
```

## Comunicação

### Onde Pedir Ajuda
- GitHub Discussions - Dúvidas gerais
- GitHub Issues - Bugs e features
- Pull Requests - Code review

### Código de Conduta
- Seja respeitoso
- Aceite feedback construtivo
- Foque no código, não na pessoa
- Ajude outros contribuidores

## Agradecimentos

Toda contribuição é valiosa! Obrigado por tornar este projeto melhor! 🚀

---

**Dúvidas?** Abra uma Discussion no GitHub!
