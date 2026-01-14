'#!/bin/bash

# Script de inicialização do Sistema de Assinaturas

set -e

echo "=================================================="
echo "  Sistema de Gestão de Assinaturas"
echo "  Inicializando..."
echo "=================================================="
echo ""

# Cores para output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Verificar se Docker está instalado
if ! command -v docker &> /dev/null; then
    echo -e "${RED}❌ Docker não está instalado!${NC}"
    echo "Por favor, instale o Docker: https://docs.docker.com/get-docker/"
    exit 1
fi

# Verificar se Docker Compose está instalado
if ! command -v docker-compose &> /dev/null; then
    echo -e "${RED}❌ Docker Compose não está instalado!${NC}"
    echo "Por favor, instale o Docker Compose: https://docs.docker.com/compose/install/"
    exit 1
fi

echo -e "${GREEN}✓${NC} Docker verificado"
echo -e "${GREEN}✓${NC} Docker Compose verificado"
echo ""

# Parar containers antigos
echo "🛑 Parando containers antigos..."
docker-compose down 2>/dev/null || true
echo ""

# Subir serviços
echo "🚀 Iniciando serviços..."
docker-compose up -d

echo ""
echo "⏳ Aguardando serviços ficarem prontos..."
sleep 10

# Verificar status dos serviços
echo ""
echo "📊 Status dos serviços:"
docker-compose ps

echo ""
echo "=================================================="
echo -e "${GREEN}✅ Sistema inicializado com sucesso!${NC}"
echo "=================================================="
echo ""
echo "📍 Endpoints disponíveis:"
echo ""
echo "  🌐 Aplicação:         http://localhost:8080"
echo "  📚 Swagger UI:        http://localhost:8080/swagger-ui.html"
echo "  💚 Health Check:      http://localhost:8080/actuator/health"
echo ""
echo "  🐰 RabbitMQ:          http://localhost:15672 (guest/guest)"
echo "  📊 Prometheus:        http://localhost:9090"
echo "  📈 Grafana:           http://localhost:3000 (admin/admin)"
echo "  🔍 Zipkin:            http://localhost:9411"
echo ""
echo "📝 Para ver logs:"
echo "  docker-compose logs -f app"
echo ""
echo "🛑 Para parar:"
echo "  docker-compose down"
echo ""
echo "=================================================="
