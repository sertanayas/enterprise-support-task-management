# Enterprise Support & Task Management System

## 1. Project Overview

Enterprise Support & Task Management System is a portfolio project built to demonstrate enterprise-level Java Spring Boot application development skills for an Application Software Engineer role.

The application provides a support/helpdesk workflow with ticket management, comments, status history tracking, dashboard metrics, PostgreSQL persistence, Docker Compose database setup, and a simple frontend admin dashboard.

## 2. Features

- Dashboard summary metrics
- Ticket CRUD operations
- Ticket status update
- Ticket priority management
- Comment API
- Ticket status history tracking
- Seed data for roles, users, and departments
- PostgreSQL 18 with Docker Compose
- Frontend admin dashboard
- Error handling and validation
- RESTful API design

## 3. Tech Stack

- Java 17
- Spring Boot
- Spring Data JPA
- PostgreSQL 18
- Docker Compose
- HTML
- CSS
- TypeScript / JavaScript
- Maven Wrapper

## 4. Architecture

The backend follows a layered architecture:

- Controller
- Service
- Repository
- Entity
- DTO
- Mapper
- Exception Handling
- Config

Request flow:

```text
Controller -> Service -> Repository -> Database
```

Controllers expose REST endpoints, services contain business logic, repositories handle persistence, and DTOs keep API request/response models separate from JPA entities.

## 5. Project Structure

```text
enterprise-support-task-management
|-- docker-compose.yml
|-- pom.xml
|-- mvnw
|-- mvnw.cmd
|-- README.md
|-- src
    |-- main
        |-- java
        |   |-- com.enterprise.support
        |       |-- config
        |       |-- controller
        |       |-- dto
        |       |-- entity
        |       |-- exception
        |       |-- mapper
        |       |-- repository
        |       |-- service
        |-- resources
            |-- application.yml
            |-- static
                |-- index.html
                |-- styles.css
                |-- app.ts
                |-- app.js
```

## 6. Database & Seed Data

The project uses PostgreSQL 18.

Database configuration:

```text
database: enterprise_support
username: postgres
password: postgres
port: 5432
```

Seed data is inserted on application startup if it does not already exist.

Seeded roles:

- `ADMIN`
- `SUPPORT_AGENT`
- `USER`

Seeded departments:

- `IT Support`
- `Software`

Seeded users:

- `admin@example.com` with role `ADMIN`
- `agent@example.com` with role `SUPPORT_AGENT`
- `user@example.com` with role `USER`

Authentication is not implemented yet. These users are development seed records for testing API workflows.

## 7. How to Run

### Prerequisites

- Java 17 or newer
- Docker Desktop
- Windows PowerShell

Maven does not need to be installed globally because the project includes Maven Wrapper.

### Start PostgreSQL With Docker Compose

```powershell
docker compose up -d
```

This starts a PostgreSQL container named `enterprise-postgres` with a persistent volume named `enterprise-postgres-data`.

To stop PostgreSQL:

```powershell
docker compose down
```

To stop PostgreSQL and remove the database volume:

```powershell
docker compose down -v
```

### Run Spring Boot Backend

```powershell
.\mvnw.cmd spring-boot:run
```

If port `8080` is already in use, update `server.port` in:

```text
src/main/resources/application.yml
```

### Open Frontend

After the backend starts, open:

```text
http://localhost:8080
```

The frontend is served by Spring Boot from:

```text
src/main/resources/static
```

## 8. API Endpoints

### Dashboard

```text
GET /api/dashboard/summary
```

Returns summary metrics:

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

### Tickets

```text
POST   /api/tickets
GET    /api/tickets
GET    /api/tickets/{id}
PUT    /api/tickets/{id}
DELETE /api/tickets/{id}
```

Valid `TicketStatus` values:

- `OPEN`
- `IN_PROGRESS`
- `RESOLVED`
- `CLOSED`

Valid `TicketPriority` values:

- `LOW`
- `MEDIUM`
- `HIGH`
- `URGENT`

### Comments

```text
POST /api/tickets/{ticketId}/comments
GET  /api/tickets/{ticketId}/comments
```

### Status History

```text
GET /api/tickets/{ticketId}/history
```

A status history record is created when a ticket status changes through:

```text
PUT /api/tickets/{id}
```

## 9. Example Request Bodies

### Create Ticket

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

### Update Ticket Status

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

If `changedById` is omitted, `createdById` is used for now because authentication is not implemented yet.

### Add Comment

```json
{
  "authorId": 2,
  "content": "I checked the login logs and started investigating."
}
```

## 10. Screenshots

### Dashboard

![Dashboard](screenshots/dashboard.png)

### Ticket List

![Ticket List](screenshots/tickets.png)

### Ticket Detail

![Ticket Detail](screenshots/ticket-detail.png)

### Create Ticket

![Create Ticket](screenshots/create-ticket.png)

## 11. What This Project Demonstrates

- Building a Java 17 Spring Boot backend with clean layered architecture
- Designing RESTful APIs with DTO-based request and response models
- Using Spring Data JPA with PostgreSQL
- Modeling relational data with users, roles, departments, tickets, comments, and history records
- Implementing validation and global exception handling
- Creating seed data safely without duplicates
- Using Docker Compose for local database infrastructure
- Building a simple admin dashboard with HTML, CSS, and TypeScript / JavaScript
- Keeping the project runnable with Maven Wrapper

## 12. Future Improvements

- Add Spring Security authentication
- Add role-based authorization
- Add pagination and filtering for tickets
- Add ticket assignment workflows
- Add Redis caching
- Add WebSocket notifications
- Add automated tests
- Add GitHub Actions CI
- Dockerize the Spring Boot backend
- Add API documentation with OpenAPI / Swagger

## 13. Author

Portfolio project for demonstrating enterprise Java Spring Boot development skills.

Author: Sertan Ayaş
