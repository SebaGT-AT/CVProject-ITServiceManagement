# ITSM - Sistema de Gestion de Incidentes y Mesa de Ayuda

Proyecto portfolio orientado a construir una plataforma ITSM inspirada en Jira Service Management, ServiceNow y Freshservice, con foco en buenas practicas backend Java.

## Stack

- Backend: Java 21, Spring Boot 3, Spring Security, Spring Data JPA, Hibernate, Maven
- Base de datos: PostgreSQL
- Frontend: React, Vite, Bootstrap, Axios
- DevOps: Docker, Docker Compose, GitHub Actions, Swagger/OpenAPI
- Testing: JUnit 5, Mockito, H2

## Estado actual

La `Etapa 1` deja lista la base profesional del proyecto:

- Monorepo con `backend` y `frontend`
- Backend Spring Boot con estructura limpia inicial
- Frontend React + Vite + Bootstrap
- Docker Compose con PostgreSQL
- Pipeline inicial de CI
- Documentacion de arquitectura y roadmap

## Estructura

```text
ITServiceManagement/
|-- backend/
|-- frontend/
|-- docs/
|-- docker-compose.yml
`-- README.md
```

## Como levantar el backend

```bash
cd backend
mvn spring-boot:run
```

El endpoint de salud inicial queda disponible en `GET /api/v1/health`.

## Como levantar el frontend

```bash
cd frontend
npm install
npm run dev
```

## Documentacion

La documentacion de la primera etapa esta en [docs/etapa-01-fundacion.md](/C:/Users/sebag/Documents/ITServiceManagement/docs/etapa-01-fundacion.md).
