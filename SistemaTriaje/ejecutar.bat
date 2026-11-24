@echo off
cd /d "%~dp0"
java -jar "dist\SistemaTriaje.jar"
if errorlevel 1 (
    echo No se pudo ejecutar. Verifique que Java este instalado y que exista dist\SistemaTriaje.jar.
    pause
)
