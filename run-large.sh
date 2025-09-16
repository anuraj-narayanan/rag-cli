#!/bin/bash

# RAG CLI Startup Script for Large Files

echo "🚀 Starting RAG CLI Application (Large File Mode)..."
echo "=================================================="

# Check if Java 21 is available
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 21 or higher."
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 21 ]; then
    echo "❌ Java 21 or higher is required. Current version: $JAVA_VERSION"
    exit 1
fi

echo "✅ Java version: $JAVA_VERSION"

# Check if Ollama is running
if ! curl -s http://localhost:11434/api/tags > /dev/null 2>&1; then
    echo "⚠️  Ollama is not running. Please start it with: ollama serve"
    echo "   The application will still start but may not work properly."
else
    echo "✅ Ollama is running"
fi

# Build and run the application
echo "🔨 Building application..."
mvn clean compile -q

if [ $? -eq 0 ]; then
    echo "✅ Build successful"
    echo "🎯 Starting RAG CLI (Large File Mode)..."
    echo "💡 Optimized for files with 3000+ lines"
    echo "🧠 Memory: 2GB heap, G1GC garbage collector"
    echo ""
    # Set JVM options for large file processing
    export MAVEN_OPTS="-Xmx2g -Xms512m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
    mvn spring-boot:run -Dspring-boot.run.profiles=large
else
    echo "❌ Build failed. Please check the error messages above."
    exit 1
fi
