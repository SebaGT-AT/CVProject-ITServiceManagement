# Etapa 1 - Fundacion del Proyecto

## 1. Objetivo

Construir una base profesional y mantenible para el sistema ITSM, dejando listo el monorepo, la arquitectura inicial, la configuracion local y una primera vertical tecnica verificable.

## 2. Arquitectura propuesta

Durante esta etapa usamos una arquitectura modular simple, preparada para evolucionar hacia Clean Architecture:

- `domain`: contratos y modelos del negocio
- `application`: casos de uso y servicios de aplicacion
- `infrastructure`: persistencia, seguridad, integraciones y configuracion
- `interfaces`: controladores REST y DTOs

## 3. Diagrama de modulos

```mermaid
flowchart LR
    UI["Frontend React"] --> API["REST API Spring Boot"]
    API --> APP["Application Layer"]
    APP --> DOM["Domain Layer"]
    APP --> INF["Infrastructure Layer"]
    INF --> DB["PostgreSQL"]
```

## 4. Estructura de carpetas

```text
backend/src/main/java/com/sebag/itsm
|-- application
|   `-- health
|-- domain
|   `-- shared
|-- infrastructure
|   `-- config
`-- interfaces
    `-- rest

frontend/src
|-- api
|-- components
|-- pages
`-- styles
```

## 5. Codigo entregado

Se entrega:

- Backend Spring Boot con endpoint de salud
- Configuracion base para PostgreSQL y H2
- Usuarios bootstrap de desarrollo con `BCrypt`
- Manejo global de respuestas de error
- OpenAPI listo para documentar futuros modulos
- Frontend React base con dashboard placeholder
- Docker Compose para base de datos
- Workflow de GitHub Actions para compilar y probar backend

## 6. Explicacion detallada

La primera etapa no implementa aun tickets, usuarios ni seguridad completa. La prioridad fue crear una fundacion solida que permita crecer sin reestructuraciones costosas. El backend ya nace con separacion por capas y el frontend con una organizacion clara para vistas, componentes y servicios HTTP.

## 7. Buenas practicas aplicadas

- Separacion de responsabilidades desde el inicio
- Configuracion externalizada
- DTO de respuesta consistente para errores
- Perfil de pruebas con H2
- Documentacion viva en el repositorio
- CI desde la primera etapa

## 8. Posibles mejoras siguientes

- Incorporar modulo de autenticacion JWT
- Crear entidades base de usuarios, roles y tickets
- Agregar migraciones con Flyway
- Dockerizar backend y frontend

## 9. Commit sugerido

```text
chore: bootstrap professional ITSM monorepo foundation
```
