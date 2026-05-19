# Enterprise Support & Task Management System

## Ticket API Enum Values

Use these string values when creating or updating tickets.

### TicketStatus

- `OPEN`
- `IN_PROGRESS`
- `RESOLVED`
- `CLOSED`

### TicketPriority

- `LOW`
- `MEDIUM`
- `HIGH`
- `URGENT`

Example:

```json
{
  "title": "Login page shows an error",
  "description": "User receives an error message while signing in.",
  "priority": "HIGH",
  "status": "OPEN",
  "departmentId": 1,
  "createdById": 1,
  "assignedToId": 2
}
```

## Ticket Endpoints

- `POST /api/tickets`
- `GET /api/tickets`
- `GET /api/tickets/{id}`
- `PUT /api/tickets/{id}`
- `DELETE /api/tickets/{id}`

When updating ticket status with `PUT /api/tickets/{id}`, a status history record is created if the status changes. You may pass `changedById` and `statusChangeNote`; when `changedById` is omitted, `createdById` is used for now because authentication is not implemented yet.

```json
{
  "title": "Login page shows an updated error",
  "description": "User receives an error message while signing in.",
  "priority": "HIGH",
  "status": "IN_PROGRESS",
  "departmentId": 1,
  "createdById": 1,
  "assignedToId": 2,
  "changedById": 2,
  "statusChangeNote": "Agent started investigating the issue."
}
```

## Comment Endpoints

### Add Comment

`POST /api/tickets/{ticketId}/comments`

```json
{
  "authorId": 2,
  "content": "I checked the login logs and started investigating."
}
```

### List Ticket Comments

`GET /api/tickets/{ticketId}/comments`

## Ticket Status History Endpoint

`GET /api/tickets/{ticketId}/history`

## Dashboard Endpoint

`GET /api/dashboard/summary`

Response fields:

- `totalTickets`
- `openTickets`
- `inProgressTickets`
- `resolvedTickets`
- `closedTickets`
- `highPriorityTickets`
- `urgentPriorityTickets`
- `totalComments`
- `totalDepartments`
- `totalUsers`

## Local PostgreSQL With Docker Compose

Start PostgreSQL:

```powershell
docker compose up -d
```

This starts a PostgreSQL container named `enterprise-postgres` with:

- database: `enterprise_support`
- username: `postgres`
- password: `postgres`
- port: `5432`
- persistent volume: `enterprise-postgres-data`
- volume mount path: `/var/lib/postgresql`

Run the Spring Boot app separately with Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

Stop PostgreSQL:

```powershell
docker compose down
```

Stop PostgreSQL and remove the database volume:

```powershell
docker compose down -v
```

## Frontend

The admin dashboard is served by Spring Boot from:

- `src/main/resources/static/index.html`
- `src/main/resources/static/styles.css`
- `src/main/resources/static/app.js`
- `src/main/resources/static/app.ts`

Start the backend, then open:

```text
http://localhost:8080
```

The frontend uses plain HTML, CSS, and TypeScript source with no UI framework.
