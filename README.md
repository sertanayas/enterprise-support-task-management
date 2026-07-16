# Enterprise Support & Task Management System

## Project Overview

Enterprise Support & Task Management System is a full-stack portfolio project that demonstrates how a centralized support workflow can be modeled with Java and Spring Boot. It brings tickets, responsibilities, priorities, comments, and status changes into one traceable application instead of leaving them scattered across email, chat, and informal task lists.

The project is intentionally scoped as a portfolio implementation. It demonstrates a coherent business workflow and layered backend design, but it is not presented as a production-ready enterprise product.

## Business Problem

Support requests often arrive through disconnected channels. Without a shared system, teams can lose ownership information, overlook urgent work, and struggle to reconstruct decisions or status changes.

A useful support workflow needs a single source of truth for:

- The request and its current status
- Priority, department, requester, and assignee
- Discussion associated with the request
- A chronological record of status changes
- Summary metrics for operational visibility

## Solution

This application provides a REST API and browser-based administration screen for managing the ticket lifecycle. PostgreSQL stores the domain data, Spring Boot exposes the business operations, and a lightweight HTML/CSS/TypeScript/JavaScript interface consumes the API.

## Key Features

- Create, list, view, update, and delete tickets
- Manage ticket status (`OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`)
- Manage ticket priority (`LOW`, `MEDIUM`, `HIGH`, `URGENT`)
- Associate tickets with requesters, assignees, and departments
- Add and list ticket comments
- Record and display ticket status-change history
- Display dashboard metrics for tickets, priorities, comments, departments, and users
- Validate API request payloads and return consistent error responses
- Seed development roles, departments, and users without duplicating existing records
- Use a browser-based administration screen for dashboard and ticket workflows

## Technology Stack

- Java 17
- Spring Boot 3.3.5
- Spring Web and Spring Validation
- Spring Data JPA / Hibernate
- PostgreSQL 18
- Docker Compose
- Maven Wrapper
- Lombok
- HTML, CSS, TypeScript, and compiled JavaScript

## System Architecture

The backend uses Controller–Service–Repository layers. DTOs define the external API contract, mappers translate entities to response models, and a global exception handler centralizes API error responses.

```text
Browser administration screen
             |
             v
REST Controller -> Service -> Repository -> PostgreSQL
       |             |
       v             v
 DTO + Validation  Business rules
       |
       v
Global exception handling
```

The frontend is served as static content by the same Spring Boot application and calls the `/api` endpoints with `fetch`.

## Main Data Entities

- **Ticket:** request details, status, priority, requester, assignee, department, and lifecycle timestamps
- **Comment:** a user-authored discussion entry associated with a ticket
- **TicketStatusHistory:** previous and new status, the user responsible for the change, an optional note, and timestamp
- **User:** development user record associated with a department and roles
- **Role:** one of `ADMIN`, `SUPPORT_AGENT`, or `USER`
- **Department:** organizational ownership grouping for users and tickets

## Application Workflow

1. A user creates a ticket with a title, description, requester, optional assignee and department, status, and priority.
2. The ticket appears in the shared ticket list and contributes to dashboard metrics.
3. An operator opens the ticket detail screen to update its ownership, priority, content, or status.
4. When the status changes, the application stores a history record with the responsible user and optional note.
5. Users add comments to keep ticket-specific discussion in the same traceable record.

Because authentication is not implemented, the current UI uses development user IDs to identify requesters, assignees, comment authors, and status-change actors.

## Screenshots

### Dashboard

![Dashboard](screenshots/dashboard.png)

### Ticket List

![Ticket List](screenshots/tickets.png)

### Ticket Detail

![Ticket Detail](screenshots/ticket-detail.png)

### Create Ticket

![Create Ticket](screenshots/create-ticket.png)

## Installation and Run Instructions

### Prerequisites

- Java 17 or newer
- Docker Desktop with Docker Compose
- Git

Maven does not need to be installed globally; the repository includes Maven Wrapper scripts for Windows and Unix-like systems.

### 1. Clone the repository

```powershell
git clone https://github.com/sertanayas/enterprise-support-task-management.git
cd enterprise-support-task-management
```

### 2. Configure environment variables

The application reads its database connection and server port from environment variables. Safe local-development defaults match `docker-compose.yml`, so no configuration is required for the standard Docker setup. The default `postgres` username and password are intended only for local development and must not be used in shared, staging, or production environments.

| Variable | Local default | Purpose |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/enterprise_support` | JDBC connection URL |
| `DB_USERNAME` | `postgres` | Database username |
| `DB_PASSWORD` | `postgres` | Local development password |
| `SERVER_PORT` | `8080` | HTTP server port |

Copy `.env.example` to `.env` if you want a local reference. Its credentials deliberately match the local defaults so Docker Compose and Spring Boot can connect without extra tooling. Spring Boot does not load `.env` automatically; export the values in your shell or configure them in your IDE before starting the application. The real `.env` file is ignored by Git. Replace the example credentials for any environment beyond local development.

PowerShell example:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/enterprise_support"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "postgres"
$env:SERVER_PORT = "8080"
```

If you change the database credentials used by Docker Compose, keep the application variables and Compose variables aligned.

### 3. Start PostgreSQL

```powershell
docker compose up -d
```

This starts `enterprise-postgres` and persists its data in a named Docker volume. Stop the container without removing its data with:

```powershell
docker compose down
```

### 4. Run the application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS or Linux:

```bash
./mvnw spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). Use the configured `SERVER_PORT` instead if it differs from the default.

### 5. Run verification commands

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean package
docker compose config
```

## API Endpoints

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/dashboard/summary` | Return dashboard summary metrics |
| `POST` | `/api/tickets` | Create a ticket |
| `GET` | `/api/tickets` | List all tickets |
| `GET` | `/api/tickets/{id}` | Get one ticket |
| `PUT` | `/api/tickets/{id}` | Update a ticket and record a status change when applicable |
| `DELETE` | `/api/tickets/{id}` | Delete a ticket |
| `POST` | `/api/tickets/{ticketId}/comments` | Add a ticket comment |
| `GET` | `/api/tickets/{ticketId}/comments` | List ticket comments |
| `GET` | `/api/tickets/{ticketId}/history` | List ticket status history |

Example create-ticket request:

```json
{
  "title": "Login page shows an error",
  "description": "The user receives an error while signing in.",
  "priority": "HIGH",
  "status": "OPEN",
  "departmentId": 1,
  "createdById": 1,
  "assignedToId": 2
}
```

Example comment request:

```json
{
  "authorId": 2,
  "content": "I reviewed the logs and started investigating."
}
```

When an update changes ticket status, `changedById` identifies the actor and `statusChangeNote` can capture context. Until authentication is introduced, the API falls back to `createdById` when `changedById` is omitted.

## Current Limitations

- Authentication and Spring Security are not implemented.
- Roles exist as seed data, but role-based authorization is not enforced.
- There are no automated test classes yet; the Maven test phase currently verifies compilation and reports no tests.
- GitHub Actions or another continuous-integration pipeline is not configured.
- Ticket listing does not provide pagination, filtering, or search.
- User, role, and department management endpoints are outside the current scope.
- Redis caching and WebSocket notifications are not implemented.
- The backend is not containerized and no production deployment configuration is provided.
- Development seed users contain placeholder credentials and must not be treated as production identities.
- Hibernate schema updates and SQL logging are configured for local development, not production operations.

## Future Improvements

- Add Spring Security authentication and securely encoded credentials
- Enforce role-based access for administrators, support agents, and requesters
- Add unit, repository, and API integration tests
- Add GitHub Actions for build and test verification
- Add pagination, filtering, sorting, and search to ticket queries
- Generate OpenAPI documentation
- Add database migrations with Flyway or Liquibase
- Containerize the backend and define environment-specific production configuration
- Consider Redis caching and WebSocket notifications after validating a concrete operational need

## Author

**Sertan Ayaş**

This repository is a portfolio project created to demonstrate business-oriented backend design, REST API development, relational data modeling, and a lightweight full-stack support workflow with Java and Spring Boot.
