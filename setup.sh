#!/bin/bash

echo "🐰 Easter Bunny System - Setup Inicial"
echo "======================================"

# 1. Clone do repositório
echo "📥 Clone do repositório..."
# git clone ... (já feito)

# 2. Verificar pré-requisitos
echo ""
echo "✅ Verificando pré-requisitos..."

if ! command -v java &> /dev/null; then
    echo "❌ Java não instalado"
    exit 1
fi

if ! command -v mvn &> /dev/null; then
    echo "❌ Maven não instalado"
    exit 1
fi

if ! command -v node &> /dev/null; then
    echo "❌ Node.js não instalado"
    exit 1
fi

if ! command -v docker &> /dev/null; then
    echo "❌ Docker não instalado"
    exit 1
fi

echo "✅ Todos os pré-requisitos atendidos!"

# 3. Instalar dependências do frontend
echo ""
echo "📦 Instalando dependências do frontend..."
cd frontend
npm install
npm install cypress --save-dev
cd ..

# 4. Build do Maven
echo ""
echo "🔨 Compilando projeto Maven..."
mvn clean install -DskipTests

# 5. Criar arquivo .env
echo ""
echo "⚙️ Criando configurações..."
cat > .env << EOF
# Database
POSTGRES_DB=easter_bunny_db
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres

# MongoDB
MONGO_INITDB_ROOT_USERNAME=root
MONGO_INITDB_ROOT_PASSWORD=root

# Services
AUTH_SERVICE_PORT=8001
ORDER_SERVICE_PORT=8002
QUEUE_SERVICE_PORT=8003
DELIVERY_SERVICE_PORT=8004
NOTIFICATION_SERVICE_PORT=8005
VALIDATION_SERVICE_PORT=8006
API_GATEWAY_PORT=8000
EUREKA_PORT=8761

# Frontend
FRONTEND_PORT=4200
EOF

echo "✅ Setup concluído!"
echo ""
echo "Próximos passos:"
echo "1. Execute './run.sh' para iniciar todos os serviços"
echo "2. Acesse http://localhost:4200 no navegador"
echo "3. Use 'admin' / 'admin123' para login"
echo ""