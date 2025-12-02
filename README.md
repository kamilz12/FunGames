# FunGames - System Zarządzania Grami

## 📋 Opis Projektu

FunGames to kompleksowy system zarządzania grami wideo zbudowany w architekturze REST API z wykorzystaniem Spring Boot i Vaadin. Aplikacja umożliwia przeglądanie, zarządzanie i recenzowanie gier z podziałem na gatunki, platformy i wydawców.

## 🎯 Funkcjonalności

### Dla użytkowników:
- 🔐 Rejestracja i logowanie z JWT authentication
- 🎮 Przeglądanie katalogu gier
- 🔍 Zaawansowane wyszukiwanie (tytuł, gatunek, platforma, rok, ocena)
- 📚 Prywatna biblioteka gier
- ⭐ Dodawanie recenzji i ocen
- 📊 Przeglądanie średnich ocen gier

### Dla administratorów:
- ➕ Dodawanie nowych gier, gatunków, platform, wydawców
- ✏️ Edycja istniejących zasobów
- 🗑️ Usuwanie zasobów
- 📈 Zarządzanie całym systemem

## 🏗️ Architektura

### Technologie:
- **Backend:** Spring Boot 3.x, Java 17+
- **Frontend:** Vaadin Flow
- **Bezpieczeństwo:** Spring Security + JWT
- **Baza danych:** PostgreSQL (produkcja), H2 (testy)
- **ORM:** Spring Data JPA + Hibernate
- **Testy:** JUnit 5, Mockito, Spring Boot Test
- **Build:** Gradle
- **Kontenery:** Docker + Docker Compose

### Struktura warstwowa:
```
┌─────────────────────────────────┐
│     Frontend (Vaadin)           │
├─────────────────────────────────┤
│     Controllers (REST API)      │
├─────────────────────────────────┤
│     Services (Logika biznesowa) │
├─────────────────────────────────┤
│     Repositories (Dostęp do DB) │
├─────────────────────────────────┤
│     Database (PostgreSQL/H2)    │
└─────────────────────────────────┘
```

## 📦 Podział na Moduły

### Backend Modules:
```
com.zpwj.fungames
├── Controller/          # REST API endpoints
├── Services/           # Logika biznesowa
├── Repository/         # Warstwa dostępu do danych
├── Model/             # Encje JPA
├── Request/           # DTOs dla żądań
├── Response/          # DTOs dla odpowiedzi
├── Security/          # Konfiguracja JWT & Spring Security
├── config/            # Konfiguracje aplikacji
└── exception/         # Globalna obsługa wyjątków
```

## 🎨 Zastosowane Zasady SOLID

Projekt został zaprojektowany z pełnym uwzględnieniem wszystkich 5 zasad SOLID:

### ✅ **S** - Single Responsibility Principle
- Każda klasa ma jedną odpowiedzialność
- `GamesService` - tylko logika biznesowa gier
- `GamesRepository` - tylko dostęp do danych
- `GamesController` - tylko obsługa HTTP

### ✅ **O** - Open/Closed Principle
- `GamesSpecifications` - łatwo rozszerzalne o nowe kryteria bez modyfikacji
- Spring Data Repositories - rozszerzalne o nowe metody

### ✅ **L** - Liskov Substitution Principle
- `UserDetailsService` - implementacja podstawialna
- `AuthenticationProvider` - zgodność z kontraktem

### ✅ **I** - Interface Segregation Principle
- Małe, dedykowane DTOs (`AuthRequest`, `RegisterRequest`)
- Repositories rozszerzają tylko potrzebne interfejsy

### ✅ **D** - Dependency Inversion Principle
- Wszystkie zależności przez Dependency Injection
- Zależność od abstrakcji (interfaces), nie konkretnych klas

**📖 Szczegółowa dokumentacja:** [docs/SOLID_PRINCIPLES.md](docs/SOLID_PRINCIPLES.md)

## ✨ Czysty Kod (Clean Code)

### Nazewnictwo:
- ✅ Klasy: `PascalCase`
- ✅ Metody: `camelCase` (czasowniki)
- ✅ Zmienne: `camelCase` (rzeczowniki)
- ✅ Stałe: `UPPER_SNAKE_CASE`

### Praktyki:
- ✅ Krótkie, jednozadaniowe metody
- ✅ Dependency Injection przez konstruktor
- ✅ Immutability (final fields, Java Records)
- ✅ Optional dla wartości opcjonalnych
- ✅ Walidacja danych wejściowych
- ✅ Komentarze SOLID w kodzie

**📖 Szczegółowa dokumentacja:** [docs/TESTS.md](docs/TESTS.md)

## 🔧 Uruchomienie Projektu

### Wymagania:
- Java 17+
- Gradle 8+
- Docker (opcjonalnie)

### Metoda 1: Lokalne uruchomienie
```bash
# Kompilacja
./gradlew build

# Uruchomienie
./gradlew bootRun
```

### Metoda 2: Docker Compose
```bash
docker-compose up --build
```

### Dostęp do aplikacji:
- **Frontend Vaadin:** http://localhost:8080
- **REST API:** http://localhost:8080/api
- **Swagger UI:** http://localhost:8080/api/swagger-ui.html - dokumentacja API 

### Domyślne konta:
- **Admin:** `admin` / `admin123`

## 🔐 Bezpieczeństwo

- **JWT Authentication** - tokeny JWT
- **Role-based Authorization** - ADMIN, USER
- **Password Encryption** - BCrypt
- **Spring Security** - konfiguracja bezpieczeństwa
- **@PreAuthorize** - kontrola dostępu na poziomie metod

## 🚀 Git Workflow

### Struktura commitów:
```
main
├── feat: implement JWT authentication system
├── feat: implement games management system
├── feat: implement reviews system
├── feat: implement user library system
└── feat: implement genres, platforms, publishers management
```

## 👨‍💻 Autor

Projekt stworzony jako projekt zaliczeniowy z zastosowaniem najlepszych praktyk programowania.

