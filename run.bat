@echo off
REM RAG CLI Startup Script for Windows

echo 🚀 Starting RAG CLI Application...
echo ==================================

REM Check if Java is available
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Java is not installed. Please install Java 21 or higher.
    pause
    exit /b 1
)

echo ✅ Java is available

REM Check if Ollama is running
curl -s http://localhost:11434/api/tags >nul 2>&1
if %errorlevel% neq 0 (
    echo ⚠️  Ollama is not running. Please start it with: ollama serve
    echo    The application will still start but may not work properly.
) else (
    echo ✅ Ollama is running
)

REM Build and run the application
echo 🔨 Building application...
call mvn clean compile -q

if %errorlevel% equ 0 (
    echo ✅ Build successful
    echo 🎯 Starting RAG CLI...
    echo 💡 For large files (3000+ lines), the app will use more memory
    echo.
    REM Set JVM options for better memory management
    set MAVEN_OPTS=-Xmx2g -Xms512m -XX:+UseG1GC
    call mvn spring-boot:run
) else (
    echo ❌ Build failed. Please check the error messages above.
    pause
    exit /b 1
)
