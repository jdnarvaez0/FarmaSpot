# 🏥 FarmaSpot - Sistema de Farmacias de Turno

Sistema para localizar farmacias de turno en Argentina, comenzando con CABA.

## 🚀 Quick Start

```bash
# Levantar infraestructura
docker-compose up -d

# Ejecutar scraper CABA
./mvnw spring-boot:run -pl data-ingestion-service

# Iniciar servicios
./mvnw spring-boot:run -pl pharmacy-service
```

## 📁 Estructura

```
pharmacy-system/
├── pharmacy-eureka-server/    # Service Discovery
├── pharmacy-api-gateway/      # API Gateway
├── pharmacy-service/          # Core: Farmacias + Turnos
├── data-ingestion-service/    # Scraper CABA
├── pharmacy-frontend/         # Next.js 14
└── scripts/                   # SQL, utilidades
```

## 🛠️ Tech Stack

- **Backend**: Java 21, Spring Boot 3.2
- **Database**: PostgreSQL + PostGIS
- **Frontend**: Next.js 14, Leaflet
- **DevOps**: Docker, GitHub Actions

## 📊 Cobertura

- CABA: 23 barrios, ~850 farmacias
