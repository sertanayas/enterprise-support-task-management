# Enterprise Support & Task Management System

## Goal
Build a Java Spring Boot project that demonstrates enterprise software development skills for an Application Software Engineer role.

## Tech Stack
- Java 17
- Spring Boot
- Spring Data JPA
- PostgreSQL
- HTML
- CSS
- TypeScript
- Docker Compose
- Redis later
- Optional WebSocket notifications later

## Architecture
Use a layered backend architecture:
- controller
- service
- repository
- entity
- dto
- mapper
- config
- exception

## Main Features
- User login structure
- Role-based users: ADMIN, SUPPORT_AGENT, USER
- Create, list, update, delete support tickets
- Assign ticket to department or support agent
- Change ticket status: OPEN, IN_PROGRESS, RESOLVED, CLOSED
- Add comments to tickets
- Keep ticket status history
- Dashboard summary endpoint
- PostgreSQL relational database design
- RESTful API design
- Clean README and API documentation

## Frontend
Create a simple HTML, CSS and TypeScript frontend:
- Login page
- Dashboard
- Ticket list page
- Ticket detail page
- Create ticket form
- Basic responsive layout

## DevOps
- Docker Compose for PostgreSQL and backend
- Git-friendly project structure
- README with setup instructions
- Later: Redis cache
- Later: WebSocket notification
- Later: GitHub Actions CI

## Development Rule
Do not generate everything at once.
Start with backend project structure, entities, repositories and database configuration.
Explain each step shortly.