# FunGames - System Zarządzania Grami

## 📋 Opis Projektu

FunGames to kompleksowy system zarządzania grami wideo zbudowany w architekturze REST API z wykorzystaniem Spring Boot i
Vaadin. Aplikacja umożliwia przeglądanie, zarządzanie i recenzowanie gier z podziałem na gatunki, platformy i wydawców.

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
│     Database (PostgreSQL)       │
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

## 🔧 Uruchomienie Projektu

### Wymagania:

- Java 17+ (na potrzeby developmentu oraz uruchamiania testów)
- Gradle 8+ (budowanie artefaktów)
- Docker + Docker Compose (obowiązkowe do uruchomienia środowiska z bazą PostgreSQL)

> ℹ️ Aplikacja korzysta z PostgreSQL. Ze względu na zależności sieciowe i inicjalizację schematu dostęp do pełnej
> funkcjonalności jest możliwy wyłącznie poprzez środowisko uruchomione komendą `docker-compose up`.

### Uruchomienie za pomocą Docker Compose:

```bash
docker compose up
```

Po podniesieniu kontenerów backend i frontend Vaadin są dostępne pod `http://localhost:8080/login`.

### Dostęp do aplikacji:

- **Frontend Vaadin:** http://localhost:8080 (ekran logowania: `/login`)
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

## 🤝 Wkład zespołu

- **Sebastian Żurawski:** Projekt architektury backendu, funkcje użytkownika (rejestracja, recenzje, oceny,
  wyszukiwanie), zarządzanie katalogiem gier (dodawanie/edycja/usuwanie), integracja repozytoriów z PostgreSQL, zestaw
  testów usług i API administratora.
- **Kamil Ziółkowski:** Widoki Vaadin (logowanie `/login`, moduły autoryzacji (JWT, Spring Security), katalog gier,
  biblioteka użytkownika), konfiguracja Docker/Docker Compose wraz z bazą, przygotowanie dokumentacji użytkownika i
  harmonogramu, konfiguracja Swaggera.

## 🗓️ Harmonogram Rozwoju

| Etap                   | Czas trwania | Kluczowe zadania                                                                                                     | Zależności                  | Efekt końcowy                                                    |
|------------------------|--------------|----------------------------------------------------------------------------------------------------------------------|-----------------------------|------------------------------------------------------------------|
| Analiza i planowanie   | 2 tygodnie   | Warsztaty produktowe, model dziedzinowy, user stories i backlog, architektura wysokiego poziomu                      | Brak                        | Zatwierdzony zakres, priorytety i artefakty analityczne          |
| Fundament backendu     | 2 tygodnie   | Implementacja kontrolerów, serwisów i repozytoriów `src/main/java`, migracje DB, kontrakty API, pierwsze testy usług | Backlog z etapu analizy     | Działające REST API z testową bazą i spójnymi DTO                |
| Moduły Vaadin          | 2 tygodnie   | Widoki katalogu, biblioteki i recenzji w `src/main/frontend`, integracja z API, UX/UI                                | Stabilne endpointy backendu | Spójny interfejs pokrywający scenariusze użytkownika             |
| Bezpieczeństwo i testy | 2 tygodnie   | Konfiguracja Spring Security/JWT, testy integracyjne i jednostkowe w `src/test/java`, pokrycie ról, audyt uprawnień  | Działający backend i UI     | Utwardzona autoryzacja, raporty pokrycia i pipeline testowy      |
| Wdrożenie i monitoring | 2 tygodnie   | Optymalizacja `Dockerfile` i `docker-compose.yml`, CI/CD, logowanie/monitoring, alerty                               | Ukończone funkcje i testy   | Środowisko produkcyjne z obserwowalnością i planem utrzymaniowym |

## 👨‍💻 Autor

Projekt stworzony jako projekt zaliczeniowy z zastosowaniem najlepszych praktyk programowania.
