#!/bin/bash

echo "🚀 Starting MyAiSistant RAG Pipeline"
echo "===================================="
echo ""

# Check Ollama
echo "📋 Checking Ollama..."
if ! command -v ollama &> /dev/null; then
    echo "❌ Ollama not installed!"
    exit 1
fi

# Check model
if ! ollama list | grep -q "llama3.2"; then
    echo "⬇️  Pulling llama3.2 model..."
    ollama pull llama3.2
fi
echo "✅ Ollama ready with llama3.2"
echo ""

# Start Docker services
echo "🐳 Starting Docker services..."
docker-compose up -d

echo "⏳ Waiting for services to start..."
sleep 5

# Wait for PostgreSQL
echo "📋 Checking PostgreSQL..."
for i in {1..30}; do
    if docker exec myaisistant_postgres pg_isready -U postgres > /dev/null 2>&1; then
        echo "✅ PostgreSQL ready"
        break
    fi
    echo "   Waiting for PostgreSQL... ($i/30)"
    sleep 1
done

# Wait for Chroma
echo "📋 Checking Chroma..."
for i in {1..30}; do
    if curl -f -s http://localhost:8000/api/v1/heartbeat > /dev/null 2>&1; then
        echo "✅ Chroma ready"
        break
    fi
    echo "   Waiting for Chroma... ($i/30)"
    sleep 1
done

echo ""
echo "🔨 Building application with latest changes..."
mvn clean install -DskipTests

if [ $? -ne 0 ]; then
    echo "❌ Build failed! Fix errors and try again."
    exit 1
fi

echo "✅ Build successful"
echo ""
echo "🚀 Starting application in background..."
nohup java -jar target/MyAiSistant-1.0-SNAPSHOT.jar > app.log 2>&1 &
APP_PID=$!
echo $APP_PID > app.pid

echo "   Application started with PID: $APP_PID"
echo "   Log file: app.log"
echo ""

# Wait for application to start
echo "⏳ Waiting for application to start..."
for i in {1..30}; do
    if curl -f -s http://localhost:8080/api/rag/health > /dev/null 2>&1; then
        echo "✅ Application is ready!"
        echo ""
        echo "🎉 All services are running!"
        echo ""
        echo "📊 Service Status:"
        echo "   - PostgreSQL: http://localhost:5432"
        echo "   - Chroma: http://localhost:8000"
        echo "   - Application: http://localhost:8080"
        echo ""
        echo "🌐 Open test page:"
        echo "   file://$(pwd)/test-rag.html"
        echo ""
        echo "📝 View logs:"
        echo "   tail -f app.log"
        echo ""
        echo "🛑 To stop all services:"
        echo "   ./stop.sh"
        exit 0
    fi
    echo "   Waiting... ($i/30)"
    sleep 2
done

echo "⚠️  Application may still be starting. Check logs:"
echo "   tail -f app.log"


