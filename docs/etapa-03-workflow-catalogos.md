# Etapa 3 - Workflow y Catalogos de Tickets

## 1. Objetivo

Convertir el modulo base de tickets en un flujo operativo mas realista, agregando catalogos persistidos para categorias y prioridades, asignacion manual de agentes y un workflow de estados con validaciones por rol.

## 2. Arquitectura propuesta

En esta etapa el modulo de tickets se expande en tres frentes:

- `catalog`: entidades persistidas para `Category` y `PriorityPolicy`
- `workflow`: reglas de asignacion y transiciones validas de estado
- `rest`: endpoints para catalogos, asignacion y actualizacion de estado

## 3. Diagrama de modulos

```mermaid
flowchart LR
    Client["Cliente"] --> TicketApi["TicketController"]
    Agent["Agente"] --> TicketApi
    Admin["Admin"] --> TicketApi
    TicketApi --> TicketApp["TicketService"]
    TicketApp --> CategoryRepo["CategoryRepository"]
    TicketApp --> PriorityRepo["PriorityPolicyRepository"]
    TicketApp --> TicketRepo["TicketRepository"]
    TicketApp --> UserRepo["UserAccountRepository"]
    CategoryRepo --> DB["PostgreSQL / H2"]
    PriorityRepo --> DB
    TicketRepo --> DB
    UserRepo --> DB
```

## 4. Estructura de carpetas

```text
backend/src/main/java/com/sebag/itsm
|-- application
|   `-- ticket
|-- domain
|   |-- shared
|   `-- ticket
|-- infrastructure
|   |-- config
|   `-- persistence
`-- interfaces
    `-- rest
```

## 5. Codigo entregado

Se entrega:

- Entidad `Category` con catalogo bootstrap de categorias ITSM
- Entidad `PriorityPolicy` con tiempos de respuesta y resolucion
- Ticket enlazado a categoria y politica de prioridad persistidas
- Endpoint de asignacion manual de tickets a agentes
- Endpoint de cambio de estado con workflow validado
- Endpoints de consulta de catalogos activos
- Reglas por rol:
  - admin asigna tickets
  - agente opera tickets asignados
  - cliente solo puede cerrar tickets resueltos propios

## 6. Explicacion detallada

La principal mejora de esta etapa es sacar del ticket toda configuracion "hardcodeada" que no deberia vivir como texto libre. Ahora categoria y prioridad nacen desde catalogos persistidos, lo que prepara al sistema para futuras pantallas de administracion y configuracion real.

Tambien se introduce un workflow controlado para evitar cambios arbitrarios de estado. Esto es importante porque un ITSM profesional no solo guarda tickets: impone reglas operativas. Con este paso el proyecto empieza a reflejar mejor procesos reales de service desk.

## 7. Buenas practicas aplicadas

- Reemplazo de strings libres por relaciones persistidas
- Validacion explicita de reglas de negocio
- Separacion entre catalogos, workflow y transporte HTTP
- Bootstrap controlado para datos esenciales de entorno local
- Tests de integracion para asignacion, catalogos y transiciones invalidas

## 8. Posibles mejoras siguientes

- Historico de cambios y auditoria de tickets
- Comentarios internos y comentarios visibles para cliente
- SLA incumplido, tiempo restante y vencimiento real
- Dashboard con metricas y agregaciones
- Administracion CRUD de categorias y prioridades desde API/UI

## 9. Commit sugerido

```text
feat: add ticket workflow, assignment and support catalogs
```
