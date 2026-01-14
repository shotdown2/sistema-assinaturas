@echo off
REM Script de inicialização do Sistema de Assinaturas para Windows

echo ==================================================
echo   Sistema de Gestao de Assinaturas
echo   Inicializando...
echo ==================================================
echo.

REM Verificar se Docker está instalado
where docker >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [ERRO] Docker nao esta instalado!
    echo Por favor, instale o Docker: https://docs.docker.com/get-docker/
    exit /b 1
)

REM Verificar se Docker Compose está instalado
where docker-compose >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo [ERRO] Docker Compose nao esta instalado!
    echo Por favor, instale o Docker Compose: https://docs.docker.com/compose/install/
    exit /b 1
)

echo [OK] Docker verificado
echo [OK] Docker Compose verificado
echo.

REM Parar containers antigos
echo Parando containers antigos...
docker-compose down >nul 2>nul
echo.

REM Subir serviços
echo Iniciando servicos...
docker-compose up -d

echo.
echo Aguardando servicos ficarem prontos...
timeout /t 10 /nobreak >nul

REM Verificar status dos serviços
echo.
echo Status dos servicos:
docker-compose ps

echo.
echo ==================================================
echo [SUCESSO] Sistema inicializado com sucesso!
echo ==================================================
echo.
echo Endpoints disponiveis:
echo.
echo   Aplicacao:         http://localhost:8080
echo   Swagger UI:        http://localhost:8080/swagger-ui.html
echo   Health Check:      http://localhost:8080/actuator/health
echo.
echo   RabbitMQ:          http://localhost:15672 (guest/guest)
echo   Prometheus:        http://localhost:9090
echo   Grafana:           http://localhost:3000 (admin/admin)
echo   Zipkin:            http://localhost:9411
echo.
echo Para ver logs:
echo   docker-compose logs -f app
echo.
echo Para parar:
echo   docker-compose down
echo.
echo ==================================================
pause
