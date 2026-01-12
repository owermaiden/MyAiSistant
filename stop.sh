#!/bin/bash

echo "🛑 Stopping MyAiSistant RAG Pipeline"
echo "===================================="
echo ""

# Stop application
echo "🛑 Stopping application..."
if [ -f app.pid ]; then
    APP_PID=$(cat app.pid)
    if ps -p $APP_PID > /dev/null 2>&1; then
        kill $APP_PID
        echo "   Stopped application (PID: $APP_PID)"
        rm app.pid
    else
        echo "   Application not running (PID: $APP_PID not found)"
        rm app.pid
    fi
else
    # Try to find by jar name
    if pkill -f "MyAiSistant-1.0-SNAPSHOT.jar"; then
        echo "   Stopped application"
    else
        echo "   No application process found"
    fi
fi

# Stop Docker services
echo "🐳 Stopping Docker services..."
docker-compose down

echo ""
echo "✅ All services stopped"
echo ""
echo "📋 Stopped:"
echo "   - Spring Boot Application"
echo "   - PostgreSQL (Docker)"
echo "   - Chroma (Docker)"
echo ""
echo "Note: Ollama continues running in background (managed by macOS)"
echo "To stop Ollama manually, use: pgrep ollama | xargs kill"



