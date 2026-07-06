# Etapa 2 - Autenticacion y Tickets Base

## 1. Objetivo

Implementar una base de seguridad profesional con usuarios persistidos, autenticacion JWT y un primer modulo de tickets que ya permita crear y consultar incidencias con reglas de acceso por rol.

## 2. Arquitectura propuesta

La etapa se apoya en cuatro bloques:

- `auth`: login, token JWT, usuario autenticado y configuracion de seguridad
- `persistence`: repositorios JPA para usuarios, roles y tickets
- `ticket`: caso de uso base para crear y consultar tickets
- `rest`: controladores HTTP, validaciones y respuestas consistentes

## 3. Diagrama de modulos

```mermaid
flowchart LR
    Client["Cliente / Agente / Admin"] --> AuthApi["AuthController"]
    Client --> TicketApi["TicketController"]
    AuthApi --> AuthApp["AuthService + JwtService"]
    TicketApi --> TicketApp["TicketService"]
    AuthApp --> UserRepo["UserAccountRepository"]
    TicketApp --> TicketRepo["TicketRepository"]
    TicketApp --> UserRepo
    UserRepo --> DB["PostgreSQL / H2"]
    TicketRepo --> DB
```

## 4. Estructura de carpetas

```text
backend/src/main/java/com/sebag/itsm
|-- application
|   |-- auth
|   `-- ticket
|-- domain
|   |-- auth
|   |-- shared
|   `-- ticket
|-- infrastructure
|   |-- config
|   |-- persistence
|   `-- security
`-- interfaces
    `-- rest
```

## 5. Codigo entregado

Se entrega:

- Entidades `Role`, `UserAccount` y `Ticket`
- Roles persistidos `ROLE_ADMIN`, `ROLE_AGENT` y `ROLE_CLIENT`
- Login JWT con endpoint `POST /api/v1/auth/login`
- Endpoint `GET /api/v1/auth/me`
- Creacion y consulta de tickets protegida por token
- Reglas de visibilidad: admin/agente ven todo, cliente solo sus tickets
- Usuarios bootstrap persistidos en base de datos
- Tests de integracion para autenticacion y acceso a tickets

## 6. Explicacion detallada

La etapa reemplaza la seguridad temporal de la fundacion por una autenticacion real basada en JWT. En vez de dejar usuarios solo en memoria, ahora se crean en base de datos mediante bootstrap controlado. Esto deja el proyecto mucho mas cercano a una arquitectura empresarial.

El modulo de tickets no intenta resolver aun todo el workflow ITSM, pero ya deja un agregado principal del negocio con codigo unico, prioridad, estado inicial y fecha limite basada en SLA simplificado por prioridad. Esto permite empezar a mostrar logica de negocio desde temprano sin mezclar todavia asignaciones, comentarios o auditoria.

## 7. Buenas practicas aplicadas

- Seguridad stateless con JWT
- Passwords cifradas con `BCrypt`
- Entidades separadas de contratos REST
- Validacion de entrada con Bean Validation
- Errores HTTP consistentes
- Reglas de acceso centralizadas por servicio
- Tests de integracion para escenarios reales de login y autorizacion

## 8. Posibles mejoras siguientes

- Refactorizar bootstrap a migraciones con Flyway
- Implementar refresh token
- Agregar categorias y prioridades configurables como entidades
- Incorporar asignacion de agente y workflow de estados
- Registrar historial y auditoria del ticket

## 9. Commit sugerido

```text
feat: add jwt auth and base ticket module
```
