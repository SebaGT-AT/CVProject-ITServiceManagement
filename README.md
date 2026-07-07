# ITSM - Sistema de Gestion de Incidentes y Mesa de Ayuda

Proyecto portfolio orientado a construir una plataforma ITSM inspirada en Jira Service Management, ServiceNow y Freshservice, con foco en buenas practicas backend Java.

## Stack

- Backend: Java 21, Spring Boot 3, Spring Security, Spring Data JPA, Hibernate, Maven
- Base de datos: PostgreSQL
- Frontend: React, Vite, Bootstrap, Axios
- DevOps: Docker, Docker Compose, GitHub Actions, Swagger/OpenAPI
- Testing: JUnit 5, Mockito, H2

## Estado actual

Las etapas implementadas hasta ahora son:

- `Etapa 1`: fundacion profesional del monorepo
- `Etapa 2`: autenticacion JWT, roles persistidos y modulo base de tickets
- `Etapa 3`: categorias y prioridades persistidas, asignacion de agente y workflow inicial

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

Endpoints principales actuales:

- `GET /api/v1/health`
- `POST /api/v1/auth/login`
- `GET /api/v1/auth/me`
- `POST /api/v1/tickets`
- `GET /api/v1/tickets`
- `GET /api/v1/tickets/{ticketId}`
- `PATCH /api/v1/tickets/{ticketId}/assignment`
- `PATCH /api/v1/tickets/{ticketId}/status`
- `GET /api/v1/tickets/catalog/categories`
- `GET /api/v1/tickets/catalog/priorities`

Usuarios bootstrap de desarrollo:

- `admin / Admin123!`
- `agent / Agent123!`
- `client / Client123!`

## Como levantar el frontend

```bash
cd frontend
npm install
npm run dev
```

## Documentacion

- [Etapa 1 - Fundacion](/C:/Users/sebag/Documents/ITServiceManagement/docs/etapa-01-fundacion.md)
- [Etapa 2 - Autenticacion y Tickets Base](/C:/Users/sebag/Documents/ITServiceManagement/docs/etapa-02-auth-tickets-base.md)
- [Etapa 3 - Workflow y Catalogos de Tickets](/C:/Users/sebag/Documents/ITServiceManagement/docs/etapa-03-workflow-catalogos.md)
