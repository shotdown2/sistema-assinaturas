@echo off
echo Limpando projeto Maven...

REM Remover diretório target
if exist target (
    echo Removendo target...
    rmdir /s /q target
)

REM Remover arquivos do IntelliJ
if exist .idea\compiler.xml (
    echo Removendo cache do IntelliJ...
    del /q .idea\compiler.xml
)

if exist *.iml (
    echo Removendo arquivos .iml...
    del /q *.iml
)

echo.
echo Limpeza concluída!
echo.
echo Agora execute no IntelliJ:
echo 1. File ^> Invalidate Caches ^> Invalidate and Restart
echo 2. Após reiniciar, clique com botão direito em pom.xml
echo 3. Maven ^> Reload Project
echo.
pause