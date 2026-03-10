#!/bin/bash

echo "🐰 Easter Bunny System - Starting All Services"
echo "================================================"

# Criar diretórios se não existirem
mkdir -p logs

# Build Java Services
echo "🔨 Building Java services..."
mvn clean package -DskipTests

# Build Frontend
echo "📦 Building Angular frontend..."
cd frontend
npm install
npm run build
cd ..

# Start Docker Compose
echo "🚀 Starting Docker containers..."
docker-compose up -d

echo ""
echo "✅ All services started!"
echo ""
echo "Services available at:"
echo "  - API Gateway: http://localhost:8000"
echo "  - Auth Service: http://localhost:8001"
echo "  - Order Service: http://localhost:8002"
echo "  - Queue Service: http://localhost:8003"
echo "  - Delivery Service: http://localhost:8004"
echo "  - Notification Service: http://localhost:8005"
echo "  - Frontend: http://localhost:4200"
echo "  - Eureka Server: http://localhost:8761"
echo ""
echo "Default credentials:"
echo "  - Username: admin"
echo "  - Password: admin123"