-- Tabela de usuários
CREATE TABLE usuarios (
    id UUID PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    ativo BOOLEAN NOT NULL DEFAULT true,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_usuario_email ON usuarios(email);
CREATE INDEX idx_usuario_cpf ON usuarios(cpf);

-- Tabela de assinaturas
CREATE TABLE assinaturas (
    id UUID PRIMARY KEY,
    usuario_id UUID NOT NULL REFERENCES usuarios(id),
    plano VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    data_inicio DATE NOT NULL,
    data_expiracao DATE NOT NULL,
    data_cancelamento DATE,
    tentativas_renovacao_falhadas INTEGER NOT NULL DEFAULT 0,
    ultimo_pagamento_id UUID,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_plano CHECK (plano IN ('BASICO', 'PREMIUM', 'FAMILIA')),
    CONSTRAINT chk_status CHECK (status IN ('ATIVA', 'CANCELADA', 'SUSPENSA', 'EXPIRADA', 'PENDENTE'))
);

CREATE INDEX idx_assinatura_usuario ON assinaturas(usuario_id);
CREATE INDEX idx_assinatura_status ON assinaturas(status);
CREATE INDEX idx_assinatura_data_expiracao ON assinaturas(data_expiracao);

-- Tabela de histórico de pagamentos da assinatura
CREATE TABLE assinatura_historico_pagamentos (
    assinatura_id UUID NOT NULL REFERENCES assinaturas(id) ON DELETE CASCADE,
    pagamento_id UUID NOT NULL,
    PRIMARY KEY (assinatura_id, pagamento_id)
);

-- Tabela de pagamentos
CREATE TABLE pagamentos (
    id UUID PRIMARY KEY,
    assinatura_id UUID NOT NULL REFERENCES assinaturas(id),
    valor DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    numero_tentativa INTEGER NOT NULL,
    motivo_falha VARCHAR(500),
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    transacao_externa_id VARCHAR(255),
    data_processamento TIMESTAMP,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_pagamento_status CHECK (status IN ('PENDENTE', 'PROCESSANDO', 'APROVADO', 'FALHOU', 'CANCELADO', 'ESTORNADO'))
);

CREATE INDEX idx_pagamento_assinatura ON pagamentos(assinatura_id);
CREATE INDEX idx_pagamento_idempotency ON pagamentos(idempotency_key);
CREATE INDEX idx_pagamento_status ON pagamentos(status);

-- Comentários
COMMENT ON TABLE usuarios IS 'Tabela de usuários do sistema';
COMMENT ON TABLE assinaturas IS 'Tabela de assinaturas dos usuários aos planos';
COMMENT ON TABLE pagamentos IS 'Tabela de pagamentos das assinaturas';
