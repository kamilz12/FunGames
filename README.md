# FunGames - Game Management System

## 📋 Project Description

FunGames is a comprehensive video game management system built on a REST API architecture using Spring Boot and Vaadin. The application allows users to browse, manage, and review games, categorized by genre, platform, and publisher.

## 🎯 Features

### For Users:

  * 🔐 Registration and login with **JWT authentication**
  * 🎮 Browsing the game catalog
  * 🔍 Advanced search (title, genre, platform, year, rating)
  * 📚 Private game library
  * ⭐ Adding reviews and ratings
  * 📊 Viewing games' average ratings

### For Administrators:

  * ➕ Adding new games, genres, platforms, publishers
  * ✏️ Editing existing resources
  * 🗑️ Deleting resources
  * 📈 Managing the entire system

## 🏗️ Architecture

### Technologies:

  * **Backend:** Spring Boot 3.x, Java 17+
  * **Frontend:** Vaadin Flow
  * **Security:** Spring Security + JWT
  * **Database:** PostgreSQL (production), H2 (testing)
  * **ORM:** Spring Data JPA + Hibernate
  * **Tests:** JUnit 5, Mockito, Spring Boot Test
  * **Build:** Gradle
  * **Containers:** Docker + Docker Compose

### Layered Structure:

```
┌─────────────────────────────────┐
│     Frontend (Vaadin)           │
├─────────────────────────────────┤
│     Controllers (REST API)      │
├─────────────────────────────────┤
│     Services (Business Logic)   │
├─────────────────────────────────┤
│     Repositories (DB Access)    │
├─────────────────────────────────┤
│     Database (PostgreSQL)       │
└─────────────────────────────────┘
```

## 📦 Module Breakdown

### Backend Modules:

```
com.zpwj.fungames
├── Controller/          # REST API endpoints
├── Services/           # Business Logic
├── Repository/         # Data Access Layer
├── Model/             # JPA Entities
├── Request/           # Request DTOs
├── Response/          # Response DTOs
├── Security/          # JWT & Spring Security configuration
├── config/            # Application configurations
└── exception/         # Global exception handling
```

## 🔧 Project Setup

### Requirements:

  * Java 17+ (for development and running tests)
  * Gradle 8+ (building artifacts)
  * Docker + Docker Compose (mandatory for running the environment with PostgreSQL database)

> ℹ️ The application uses PostgreSQL. Due to network dependencies and schema initialization, full functionality is only available through the environment launched with the `docker-compose up` command.

### Launching with Docker Compose:

```bash
docker compose up
```

After the containers are up, the backend and Vaadin frontend are available at `http://localhost:8080/login`.

### Application Access:

  * **Vaadin Frontend:** http://localhost:8080 (login screen: `/login`)
  * **REST API:** http://localhost:8080/api
  * **Swagger UI:** http://localhost:8080/api/swagger-ui.html - API documentation

### Default Accounts:

  * **Admin:** `admin` / `admin123`

## 🔐 Security

  * **JWT Authentication** - JWT tokens
  * **Role-based Authorization** - ADMIN, USER
  * **Password Encryption** - BCrypt
  * **Spring Security** - security configuration
  * **@PreAuthorize** - method-level access control

## 🤝 Team Contribution

  * **Sebastian Żurawski:** Backend architecture design, user features (registration, reviews, ratings, search), game catalog management (add/edit/delete), repository integration with PostgreSQL, set of administrator service and API tests.
  * **Kamil Ziółkowski:** Vaadin views (login `/login`, authorization modules (JWT, Spring Security), game catalog, user library), Docker/Docker Compose configuration including the database, preparation of user documentation and schedule, Swagger configuration.
|

## 👨‍💻 Author

Project created as a project applying best programming practices.
