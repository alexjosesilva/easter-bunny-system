# 🐰 Sistema de Gerenciamento de Pedidos ao Coelho da Páscoa

Um sistema completo em arquitetura de microserviços para gerenciar pedidos de Páscoa, desde o cadastro até a entrega, com frontend moderno em Angular e backend robusto em Java Spring Boot.

## 📋 Objetivo

Demonstrar uma solução moderna de microserviços com:
- **Backend:** Java 17, Spring Boot 3.2+, WebFlux, MongoDB, PostgreSQL, Redis
- **Frontend:** Angular 16+
- **Arquitetura:** Microserviços, API Gateway, Service Discovery (Eureka)
- **Testes:** Unit, Integration, E2E (Cypress)
- **DevOps:** Docker, Docker Compose, CI/CD ready

## 🏗️ Arquitetura de Microserviços

```
┌─────────────────────────────────────────────────────┐
│                  Frontend (Angular)                 │
│              http://localhost:4200                  │
└──────────────────────┬──────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────┐
│               API Gateway (Port 8000)               │
│            Spring Cloud Gateway                      │
│         (Autenticação, Roteamento, CORS)           │
└─┬─────┬────��─┬──────────┬────────┬─────────┬───────┘
  │     │      │          │        │         │
  ▼     ▼      ▼          ▼        ▼         ▼
┌──┐ ┌──┐ ┌──┐ ┌──────┐ ┌──────┐ ┌──────┐
│AU│ │OR│ │QU│ │DELIV │ │NOTIF │ │VALID │
│TH│ │DE│ │EU│ │ ERY  │ │ ATION│ │ATION │
│  │ │R │ │E │ │      │ │      │ │      │
└──┘ └──┘ └──┘ └──────┘ └──────┘ └──────┘
 8001  8002  8003  8004   8005   8006

───��────────────────────────────────────
        Eureka Service Discovery
            (Port 8761)
────────────────────────────────────────

┌─────────────────────────────────────────────────────┐
│           Data Stores & Message Queue               │
├─────────────────────────────────────────────────────┤
│  PostgreSQL (Auth) │ MongoDB │ Redis │ Elasticsearch│
│   Port 5432    │  27017  │  6379  │   9200        │
└─────────────────────────────────────────────────────┘
```

## 🚀 Quick Start

### Pré-requisitos
- Java 17+
- Maven 3.8+
- Node.js 18+
- Docker & Docker Compose
- Git

### 1. Clonar o Repositório

```bash
git clone https://github.com/alexjosesilva/easter-bunny-system.git
cd easter-bunny-system
```

### 2. Executar com Docker Compose

```bash
# Fazer o build de todas as imagens
docker-compose build

# Iniciar todos os serviços
docker-compose up -d

# Verificar status dos containers
docker-compose ps
```

### 3. Acessar a Aplicação

- **Frontend:** http://localhost:4200
- **API Gateway:** http://localhost:8000
- **Eureka Dashboard:** http://localhost:8761

### Credenciais Padrão
```
Username: admin
Password: admin123
```

## 📦 Estrutura do Projeto

```
easter-bunny-system/
├── shared-libs/                    # Bibliotecas compartilhadas
│   ├── domain/                     # Enums e domínio
│   ├── dto/                        # Data Transfer Objects
│   ├── exception/                  # Exceções customizadas
│   └── security/                   # JWT Token Provider
│
├── auth-service/                   # Serviço de Autenticação
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/easterbunny/auth/
│   │   │   │   ├── controller/     # REST Controllers
│   │   │   │   ├── service/        # Business Logic
│   │   │   │   ├── repository/     # Data Access
│   │   │   │   └── domain/         # Entidades
│   │   │   └── resources/
│   │   │       └── application.yml
│   │   └── test/
│   │       ├── java/               # Unit Tests
│   │       └── resources/
│   └── pom.xml
│
├── order-service/                  # Serviço de Pedidos
│   ├── src/
│   ├── pom.xml
│
├── queue-service/                  # Fila de Processamento
│   ├── src/
│   ├── pom.xml
│
├── validation-service/             # Validação de Pedidos
│   ├── src/
│   ├── pom.xml
│
├── delivery-service/               # Gerenciamento de Entregas
│   ├── src/
│   ├── pom.xml
│
├── notification-service/           # Notificações
│   ├── src/
│   ├── pom.xml
│
├── api-gateway/                    # Spring Cloud Gateway
│   ├── src/
│   ├── pom.xml
│
├── frontend/                       # Angular 16+
│   ├── src/
│   │   ├── app/
│   │   │   ├── shared/
│   │   │   │   ├── models/
│   │   │   │   ├── services/
│   │   │   │   ├── guards/
│   │   │   │   └── interceptors/
│   │   │   ├── features/
│   │   │   │   ├── auth/
│   │   │   │   ├── orders/
│   │   │   │   ├── dashboard/
│   │   │   │   └── delivery/
│   │   │   └── app-routing.module.ts
│   │   ├── assets/
│   │   └── styles/
│   ├── cypress/                    # E2E Tests
│   │   └── e2e/
│   │       ├── auth.cy.js
│   │       └── orders.cy.js
│   ├── package.json
│   └── angular.json
│
├── infra/                          # Configurações de Infra
│   ├── docker-compose.yml
│   ├── Dockerfile.backend
│   ├── Dockerfile.frontend
│   └── kubernetes/
│
├── docs/                           # Documentação
│   ├── ARCHITECTURE.md
│   ├── API.md
│   └── SETUP.md
│
├── scripts/
│   ├── run.sh
│   ├── test.sh
│   └── stop.sh
│
├── pom.xml                         # Parent POM (Monorepo Maven)
└── README.md
```

## 🔧 Desenvolvimento Local

### Executar serviços individuais em modo desenvolvimento

```bash
# Auth Service
cd auth-service
mvn spring-boot:run

# Order Service (em outro terminal)
cd order-service
mvn spring-boot:run

# Frontend (em outro terminal)
cd frontend
npm start
```

## 🧪 Testes

### Executar todos os testes

```bash
chmod +x test.sh
./test.sh
```

### Testes específicos

```bash
# Unit tests backend
mvn test

# Integration tests
mvn verify

# E2E tests frontend
cd frontend
npx cypress run

# Testes em modo watch
cd frontend
npm test
```

## 📊 Endpoints da API

### Autenticação
```
POST   /api/v1/auth/login          - Fazer login
POST   /api/v1/auth/register       - Registrar novo usuário
GET    /api/v1/auth/validate       - Validar token JWT
```

### Pedidos
```
POST   /api/v1/orders              - Criar novo pedido
GET    /api/v1/orders/{id}         - Obter pedido por ID
GET    /api/v1/orders/user/{userId}   - Listar pedidos do usuário
GET    /api/v1/orders/status/{status} - Filtrar por status
PUT    /api/v1/orders/{id}/status/{status} - Atualizar status
PUT    /api/v1/orders/{id}/reject  - Rejeitar pedido
GET    /api/v1/orders/high-priority/list - Pedidos de alta prioridade
```

### Fila
```
POST   /api/v1/queue/add           - Adicionar à fila
GET    /api/v1/queue/pending       - Listar pedidos na fila
GET    /api/v1/queue/next          - Próximo pedido
GET    /api/v1/queue/size          - Tamanho da fila
POST   /api/v1/queue/{id}/process  - Mover para processamento
GET    /api/v1/queue/processing    - Pedidos em processamento
```

### Entregas
```
POST   /api/v1/deliveries          - Criar entrega
GET    /api/v1/deliveries/{id}     - Obter entrega
GET    /api/v1/deliveries/order/{orderId} - Entrega do pedido
PUT    /api/v1/deliveries/{id}/assign - Atribuir operador
PUT    /api/v1/deliveries/{id}/status - Atualizar status
GET    /api/v1/deliveries/location - Entregas por localização
```

## 🔐 Autenticação e Autorização

O sistema utiliza **JWT (JSON Web Token)** para autenticação:

1. Usuário faz login com credenciais
2. Sistema gera token JWT com role do usuário
3. Token é incluído em cada requisição no header `Authorization: Bearer <token>`
4. API Gateway valida token antes de rotear para serviços
5. Serviços recebem `X-User-Id` e `X-User-Role` nos headers

### Roles Disponíveis
- `ADMIN` - Acesso total
- `MODERATOR` - Análise e aprovação de pedidos
- `DELIVERY_OPERATOR` - Gerencia entregas
- `USER` - Usuário comum (criar pedidos)

## 🗄️ Banco de Dados

### PostgreSQL
- **Host:** localhost:5432
- **Database:** easter_bunny_db
- **User:** postgres
- **Password:** postgres
- **Tabelas:** users, audit_logs

### MongoDB
- **Host:** localhost:27017
- **Databases:** 
  - `easter_bunny_orders` - Coleção de pedidos
  - `easter_bunny_deliveries` - Coleção de entregas

### Redis
- **Host:** localhost:6379
- **Uso:** Fila de prioridade de pedidos

## 📈 Fluxo de Pedidos

```
1. PENDING         - Pedido criado, aguardando análise
2. IN_QUEUE        - Pedido na fila para análise
3. PROCESSING      - Sendo analisado pelo moderador
4. APPROVED        - Aprovado para processamento
   (ou REJECTED)
5. PROCESSING      - Sendo preparado na fábrica
6. READY_TO_DELIVER - Pronto para entrega
7. DELIVERED       - Entregue ao destinatário
```

## 🚀 Deploy

### Kubernetes

```bash
# Criar namespace
kubectl create namespace easter-bunny

# Aplicar configurações
kubectl apply -f infra/kubernetes/ -n easter-bunny

# Verificar deploy
kubectl get pods -n easter-bunny
kubectl get svc -n easter-bunny
```

### Cloud (AWS, GCP, Azure)

Veja [DEPLOYMENT.md](docs/DEPLOYMENT.md) para guias específicos.

## 📝 Documentação Completa

- [Arquitetura](docs/ARCHITECTURE.md)
- [API Reference](docs/API.md)
- [Setup e Configuração](docs/SETUP.md)
- [Deployment](docs/DEPLOYMENT.md)
- [Troubleshooting](docs/TROUBLESHOOTING.md)

## 🛠️ Tecnologias Utilizadas

### Backend
- **Java 17** - Linguagem de programação
- **Spring Boot 3.2** - Framework web
- **Spring WebFlux** - Programação reativa
- **Spring Data JPA/R2DBC** - Acesso a dados
- **Spring Security** - Segurança
- **Spring Cloud** - Microserviços
- **JWT** - Autenticação sem estado
- **MongoDB** - NoSQL Database
- **PostgreSQL** - Banco relacional
- **Redis** - Cache e fila de mensagens
- **JUnit 5 + Mockito** - Testes unitários
- **Reactor Test** - Testes reativo

### Frontend
- **Angular 16** - Framework web
- **TypeScript** - Linguagem de programação
- **RxJS** - Programação reativa
- **Bootstrap 5** - UI Framework
- **Cypress** - E2E Tests
- **Karma + Jasmine** - Unit Tests

### DevOps
- **Docker** - Containerização
- **Docker Compose** - Orquestração local
- **Kubernetes** - Orquestração produção
- **Nginx** - Web server/reverse proxy
- **CI/CD** - GitHub Actions

## 🐛 Troubleshooting

### Portas em uso
```bash
# Liberar porta (Linux/Mac)
lsof -i :8000  # Verifica quem está usando a porta
kill -9 <PID>  # Mata o processo
```

### Container não inicia
```bash
# Ver logs
docker-compose logs <service-name>

# Reiniciar serviço específico
docker-compose restart <service-name>
```

### Banco de dados não conecta
```bash
# Verificar status do container
docker-compose ps

# Acessar PostgreSQL
psql -h localhost -U postgres -d easter_bunny_db

# Acessar MongoDB
mongosh "mongodb://root:root@localhost:27017"
```

## 📞 Suporte

Para reportar bugs ou sugerir melhorias, abra uma [issue](https://github.com/alexjosesilva/easter-bunny-system/issues).

## 📄 Licença

Este projeto está sob licença MIT - veja o arquivo LICENSE para detalhes.

## 👨‍💻 Autor

**Alex Jose Silva**
- GitHub: [@alexjosesilva](https://github.com/alexjosesilva)
- LinkedIn: [alex-jose-silva](https://linkedin.com/in/alex-jose-silva)

---

**⭐ Se este projeto ajudou você, deixe uma estrela!**

Feito com ❤️ e ☕