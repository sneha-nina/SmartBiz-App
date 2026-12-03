# SmartBiz — Full-Stack Business Management Platform

**SmartBiz** is a full-stack business management application designed to help small businesses manage their operations through a centralized platform. The project is being developed with a modern web frontend, a Java-based backend, and a PostgreSQL database.

The goal is to build a modular, secure, and scalable platform that brings business operations, financial workflows, and inventory management together.

> **Project status:** Active development  
> **Repository:** [SmartBiz-App](https://github.com/sneha-nina/SmartBiz-App)

---

## Key Features

### Implemented

- **Authentication and Authorization Foundation**
  - User registration and login.
  - JWT-based authentication.
  - Access and refresh token handling.
  - Refresh token invalidation.
  - Password change functionality.

- **Business Management**
  - Business profile creation and retrieval.
  - Business membership management.
  - Role and permission management foundation.
  - Centralized business authorization.

- **Backend Architecture**
  - Layered Spring Boot application structure.
  - RESTful API design.
  - PostgreSQL integration.
  - Database versioning with Flyway.
  - Centralized exception handling.

- **Frontend**
  - Angular application structure.
  - Dashboard and application layout.
  - Feature-based organization.
  - Docker support.

### Planned Features

- Role-specific dashboards for Admin, Accountant, and Employee.
- Sales and purchase management.
- Customer and supplier management.
- Inventory management with weighted average costing.
- GST-aware invoicing and reporting.
- Double-entry accounting.
- Financial statements and business analytics.
- Approval workflows and audit trails.
- Bank reconciliation.

---

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | Angular, TypeScript, HTML, CSS |
| Backend | Java 21, Spring Boot |
| Security | Spring Security, JWT |
| Database | PostgreSQL |
| Database Migrations | Flyway |
| ORM | Spring Data JPA, Hibernate |
| Build Tool | Maven |
| Containerization | Docker, Docker Compose |
| Version Control | Git, GitHub |

---

## Architecture

SmartBiz follows a frontend-backend architecture in which the Angular client communicates with the Spring Boot REST API.

```text
              ┌──────────────────────┐
              │      Angular UI      │
              │     SmartBiz-UI      │
              └──────────┬───────────┘
                         │
                    HTTP / REST
                         │
              ┌──────────▼───────────┐
              │    Spring Boot API   │
              │     Smartbiz-API     │
              ├──────────────────────┤
              │ Authentication       │
              │ Business Management  │
              │ Authorization        │
              │ Service Layer        │
              └──────────┬───────────┘
                         │
                   Spring Data JPA
                         │
              ┌──────────▼───────────┐
              │     PostgreSQL      │
              │                     │
              │   Flyway Migrations │
              └──────────────────────┘
```

### Backend Design

The backend is organized by business domains and responsibilities:

- `auth` — Authentication, JWT security, and refresh tokens.
- `business` — Business profiles, memberships, and authorization.
- `user` — User entities and user-related operations.
- `common` — Shared exception handling and common infrastructure.

---

## Repository Structure

```text
SmartBiz/
│
├── SmartBiz-UI/
│   ├── public/
│   ├── src/
│   │   └── app/
│   │       ├── features/
│   │       └── layout/
│   ├── angular.json
│   ├── package.json
│   └── Dockerfile
│
├── Smartbiz-API/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/smartbiz/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   ├── mvnw
│   └── application.example.properties
│
├── infrastructure/
│   └── docker-compose.yml
│
├── .gitignore
└── README.md
```

---

## Getting Started

### Prerequisites

Install the following tools before running the project:

- Java 21 or later.
- Node.js and npm.
- Angular CLI (optional when using npm scripts).
- Docker Desktop and Docker Compose.
- Git.

### 1. Clone the Repository

```bash
git clone https://github.com/sneha-nina/SmartBiz-App.git
cd SmartBiz-App
```

To use the latest full-stack development branch:

```bash
git checkout smartbiz-fullstack-upgrade
```

### 2. Start the Database

From the project root:

```bash
docker compose -f infrastructure/docker-compose.yml up -d
```

This starts the services defined in the Docker Compose configuration.

### 3. Configure the Backend

Navigate to the backend directory:

```bash
cd Smartbiz-API
```

Create your local configuration file from the example:

```bash
cp src/main/resources/application.example.properties src/main/resources/application.properties
```

On Windows PowerShell, use:

```powershell
Copy-Item src/main/resources/application.example.properties src/main/resources/application.properties
```

Configure the following environment variables:

| Variable | Description |
|---|---|
| `SMARTBIZ_USER` | PostgreSQL username |
| `SMARTBIZ_PASSWORD` | PostgreSQL password |
| `JWT_SECRET` | Secret used for JWT signing |

Set these variables with values matching your local database configuration. Use a strong, securely generated JWT secret.

Run the backend:

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
./mvnw spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

### 4. Start the Frontend

Open another terminal:

```bash
cd SmartBiz-UI
npm install
npm start
```

The Angular application runs at:

```text
http://localhost:4200
```

---

## Security Considerations

Security is an important part of SmartBiz's development.

- JWT-based authentication.
- Access and refresh token lifecycle management.
- Business-level authorization.
- Role and permission management.
- Environment-based configuration for sensitive values.
- Local application configuration and secrets are excluded from Git.

**Never commit real database credentials, JWT secrets, API keys, or production environment files.**

---

## Development Roadmap

| Area | Status |
|---|---|
| Project infrastructure | In progress |
| Authentication and JWT security | Implemented |
| Business profile management | Implemented |
| Business authorization foundation | Implemented |
| Role-specific dashboards | Planned |
| Sales and purchase workflows | Planned |
| Inventory management | Planned |
| GST-aware invoicing | Planned |
| Double-entry accounting | Planned |
| Financial reporting | Planned |
| Audit trail and approval workflows | Planned |
| Deployment and CI/CD | Planned |

---

## Engineering Goals

SmartBiz is being developed with a focus on:

- **Scalability:** A modular architecture that supports future business domains.
- **Security:** Secure authentication and business-level access control.
- **Maintainability:** Clear separation of frontend, backend, and infrastructure.
- **Data Integrity:** Reliable persistence and database migration management.
- **Extensibility:** A foundation for accounting, inventory, and business intelligence features.

---

## Contributing

This project is actively evolving. Contributions, suggestions, and feedback are welcome.

1. Fork the repository.
2. Create a feature branch.
3. Implement your changes.
4. Test your changes.
5. Submit a pull request.

---

## Author

**Sneha Sahu**

GitHub: [@sneha-nina](https://github.com/sneha-nina)

---

*SmartBiz — Building a smarter way to manage business operations.*
