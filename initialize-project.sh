#!/bin/bash

echo "🐰 Inicializando Easter Bunny System..."
echo "========================================"

# 1. Criar estrutura de pastas
mkdir -p easter-bunny-system
cd easter-bunny-system

# Initialize Git
git init
git config user.name "Your Name"
git config user.email "your-email@example.com"

# 2. Criar estrutura do projeto
mkdir -p {shared-libs,auth-service,order-service,queue-service,validation-service,delivery-service,notification-service,api-gateway,frontend,infra,docs}

# 3. Criar arquivos raiz
cat > pom.xml << 'EOF'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.easterbunny</groupId>
    <artifactId>easter-bunny-system</artifactId>
    <version>1.0.0</version>
    <packaging>pom</packaging>
    <name>Easter Bunny Orders System</name>
    <description>Microservices for Easter orders management</description>
    
    <modules>
        <module>shared-libs</module>
        <module>auth-service</module>
        <module>order-service</module>
        <module>queue-service</module>
        <module>validation-service</module>
        <module>delivery-service</module>
        <module>notification-service</module>
        <module>api-gateway</module>
    </modules>
    
    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <spring-boot.version>3.2.3</spring-boot.version>
        <spring-cloud.version>2023.0.0</spring-cloud.version>
    </properties>
    
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring-boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <version>${spring-boot.version}</version>
            </plugin>
        </plugins>
    </build>
</project>
EOF

cat > README.md << 'EOF'
# 🐰 Easter Bunny Orders System

Sistema de gerenciamento de pedidos de Páscoa em microserviços.

## Setup Rápido

```bash
chmod +x setup.sh run.sh test.sh
./setup.sh
./run.sh