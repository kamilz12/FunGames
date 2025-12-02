# Dokumentacja Testów - FunGames

## Testy Jednostkowe (Unit Tests)

### 1. AuthServiceTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/Services/AuthServiceTest.java`

**Testowane metody:**
- Login użytkownika
- Rejestracja użytkownika
- Generowanie tokenów JWT

### 2. GamesServiceTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/Services/GamesServiceTest.java`

**Testowane metody:**
- Wyszukiwanie gier z filtrowaniem
- Tworzenie gry
- Aktualizacja gry
- Usuwanie gry
- Pobieranie gry po ID

### 3. GenresServiceTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/Services/GenresServiceTest.java`

**Testowane metody:**
- Operacje CRUD na gatunkach

### 4. PlatformsServiceTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/Services/PlatformsServiceTest.java`

**Testowane metody:**
- Operacje CRUD na platformach

### 5. PublisherServiceTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/Services/PublisherServiceTest.java`

**Testowane metody:**
- Operacje CRUD na wydawcach

### 6. ReviewServiceTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/Services/ReviewServiceTest.java`

**Testowane metody:**
- Dodawanie recenzji
- Pobieranie recenzji
- Aktualizacja recenzji

### 7. UserGameServiceTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/Services/UserGameServiceTest.java`

**Testowane metody:**
- Dodawanie gier do biblioteki użytkownika
- Pobieranie gier użytkownika

### 8. JwtServiceTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/Services/JwtServiceTest.java`

**Testowane metody:**
- Generowanie tokenów JWT
- Walidacja tokenów
- Ekstrakcja danych z tokenów

---

## Testy Integracyjne (Integration Tests)

### 1. AuthControllerIntegrationTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/controller/AuthControllerIntegrationTest.java`

**Testowane endpointy:**
- `POST /api/auth/login` - Logowanie użytkownika
- `POST /api/auth/register` - Rejestracja użytkownika

**Testowane scenariusze:**
- Poprawne logowanie
- Niepoprawne dane logowania
- Rejestracja nowego użytkownika
- Rejestracja z istniejącą nazwą użytkownika

### 2. GamesControllerIntegrationTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/controller/GamesControllerIntegrationTest.java`

**Testowane endpointy:**
- `GET /api/games` - Pobieranie listy gier (z filtrowaniem)
- `GET /api/games/{id}` - Pobieranie szczegółów gry
- `POST /api/games` - Tworzenie nowej gry (tylko ADMIN)
- `PUT /api/games/{id}` - Aktualizacja gry (tylko ADMIN)
- `DELETE /api/games/{id}` - Usuwanie gry (tylko ADMIN)

**Testowane scenariusze:**
- Wyszukiwanie gier z różnymi filtrami
- Tworzenie gry przez administratora
- Próba tworzenia gry przez zwykłego użytkownika (odmowa dostępu)
- Aktualizacja danych gry
- Usuwanie gry

### 3. GenresControllerIntegrationTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/controller/GenresControllerIntegrationTest.java`

**Testowane endpointy:**
- `GET /api/genres` - Pobieranie listy gatunków
- `POST /api/genres` - Tworzenie nowego gatunku (tylko ADMIN)
- `PUT /api/genres/{id}` - Aktualizacja gatunku (tylko ADMIN)
- `DELETE /api/genres/{id}` - Usuwanie gatunku (tylko ADMIN)

### 4. PlatformsControllerIntegrationTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/controller/PlatformsControllerIntegrationTest.java`

**Testowane endpointy:**
- `GET /api/platforms` - Pobieranie listy platform
- `POST /api/platforms` - Tworzenie nowej platformy (tylko ADMIN)
- `PUT /api/platforms/{id}` - Aktualizacja platformy (tylko ADMIN)
- `DELETE /api/platforms/{id}` - Usuwanie platformy (tylko ADMIN)

### 5. PublisherControllerIntegrationTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/controller/PublisherControllerIntegrationTest.java`

**Testowane endpointy:**
- `GET /api/publishers` - Pobieranie listy wydawców
- `POST /api/publishers` - Tworzenie nowego wydawcy (tylko ADMIN)
- `PUT /api/publishers/{id}` - Aktualizacja wydawcy (tylko ADMIN)
- `DELETE /api/publishers/{id}` - Usuwanie wydawcy (tylko ADMIN)

### 6. ReviewControllerIntegrationTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/controller/ReviewControllerIntegrationTest.java`

**Testowane endpointy:**
- `GET /api/reviews` - Pobieranie listy recenzji
- `POST /api/reviews` - Dodawanie recenzji
- `PUT /api/reviews/{id}` - Aktualizacja recenzji
- `DELETE /api/reviews/{id}` - Usuwanie recenzji

### 7. AuthControllerMockMvcSecurityTest
**Lokalizacja:** `src/test/java/com/zpwj/fungames/controller/AuthControllerMockMvcSecurityTest.java`

**Testowane scenariusze:**
- Testy bezpieczeństwa endpointów
- Weryfikacja autoryzacji
- Testy z użyciem MockMvc

---

## Podsumowanie Testów

### Statystyki:
- **Testy jednostkowe:** 8 klas testowych
- **Testy integracyjne:** 7 klas testowych
- **Łącznie:** 15+ klas testowych

### Pokrycie testami:
✅ **Services (logika biznesowa):** Pełne pokrycie
✅ **Controllers (endpointy API):** Pełne pokrycie
✅ **Security (autoryzacja):** Pełne pokrycie

### Metodologie testowania:
1. **Unit Testing** - izolowane testowanie poszczególnych komponentów
2. **Integration Testing** - testowanie współpracy komponentów
3. **Security Testing** - testowanie mechanizmów bezpieczeństwa
4. **API Testing** - testowanie endpointów REST API

### Używane narzędzia:
- **JUnit 5** - framework do testowania
- **Mockito** - mockowanie zależności
- **Spring Boot Test** - wsparcie dla testów integracyjnych
- **MockMvc** - testowanie kontrolerów
- **@DataJpaTest** - testowanie repozytoriów

---

**Data utworzenia:** 2025-12-02
**Projekt:** FunGames

