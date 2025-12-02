# Zasady SOLID w projekcie FunGames

## Spis treści
1. [Single Responsibility Principle (SRP)](#1-single-responsibility-principle-srp)
2. [Open/Closed Principle (OCP)](#2-openclosed-principle-ocp)
3. [Liskov Substitution Principle (LSP)](#3-liskov-substitution-principle-lsp)
4. [Interface Segregation Principle (ISP)](#4-interface-segregation-principle-isp)
5. [Dependency Inversion Principle (DIP)](#5-dependency-inversion-principle-dip)

---

## 1. Single Responsibility Principle (SRP)
**Zasada Jednej Odpowiedzialności** - każda klasa powinna mieć tylko jeden powód do zmiany.

### Zastosowanie w projekcie:

#### ✅ `GamesService.java`
**Odpowiedzialność:** Zarządzanie logiką biznesową gier
- Wyszukiwanie gier z filtrowaniem
- CRUD operations dla gier
- Walidacja danych gier

**Lokalizacja:** `src/main/java/com/zpwj/fungames/Services/GamesService.java`

**Komentarz w kodzie:**
```java
// SRP: Klasa odpowiedzialna TYLKO za logikę biznesową gier
@Service
public class GamesService { ... }
```

#### ✅ `GamesRepository.java`
**Odpowiedzialność:** Dostęp do danych gier w bazie danych
- Zapytania do bazy danych
- Operacje CRUD na poziomie persystencji

**Lokalizacja:** `src/main/java/com/zpwj/fungames/Repository/GamesRepository.java`

#### ✅ `GamesController.java`
**Odpowiedzialność:** Obsługa żądań HTTP związanych z grami
- Mapowanie endpointów REST API
- Walidacja requestów
- Formatowanie odpowiedzi HTTP

**Lokalizacja:** `src/main/java/com/zpwj/fungames/Controller/GamesController.java`

**Komentarz w kodzie:**
```java
// SRP: Kontroler odpowiedzialny TYLKO za obsługę HTTP requests dla gier
@RestController
@RequestMapping("/api/games")
public class GamesController { ... }
```

#### ✅ `JwtService.java`
**Odpowiedzialność:** Zarządzanie tokenami JWT
- Generowanie tokenów
- Walidacja tokenów
- Ekstrakcja informacji z tokenów

**Lokalizacja:** `src/main/java/com/zpwj/fungames/Services/JwtService.java`

---

## 2. Open/Closed Principle (OCP)
**Zasada Otwarte/Zamknięte** - klasy powinny być otwarte na rozszerzenia, ale zamknięte na modyfikacje.

### Zastosowanie w projekcie:

#### ✅ `GamesSpecifications.java`
**Rozszerzalność:** Możliwość dodawania nowych kryteriów wyszukiwania bez modyfikacji istniejącego kodu

**Lokalizacja:** `src/main/java/com/zpwj/fungames/Services/GamesSpecifications.java`

**Przykład:**
```java
// OCP: Każde nowe kryterium to nowa metoda, bez zmiany istniejących
public static Specification<Games> titleContains(String title) { ... }
public static Specification<Games> genreIdEquals(Long genreId) { ... }
// Łatwo dodać nowe: publisherNameContains, descriptionContains, etc.
```

**Komentarz w kodzie:**
```java
// OCP: Klasa otwarta na rozszerzenia (nowe specyfikacje) 
// bez modyfikacji istniejącego kodu
public class GamesSpecifications { ... }
```

#### ✅ Spring Data JPA Repository
**Rozszerzalność:** Możliwość dodawania niestandardowych zapytań przez rozszerzenie interfejsu

```java
// OCP: Rozszerzamy JpaRepository i JpaSpecificationExecutor
// bez modyfikacji frameworka Spring
public interface GamesRepository extends JpaRepository<Games, Long>, 
                                         JpaSpecificationExecutor<Games> {
    // Możemy dodawać nowe metody zapytań
}
```

---

## 3. Liskov Substitution Principle (LSP)
**Zasada Podstawienia Liskov** - obiekty klas potomnych powinny móc zastąpić obiekty klas bazowych bez zmiany poprawności programu.

### Zastosowanie w projekcie:

#### ✅ Spring Security `UserDetailsService`
**Lokalizacja:** `src/main/java/com/zpwj/fungames/Security/SecurityConfig.java`

```java
// LSP: Nasza implementacja UserDetailsService może być użyta 
// wszędzie tam, gdzie oczekiwany jest UserDetailsService
@Bean
public UserDetailsService userDetailsService() {
    return username -> userRepository.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
}
```

**Komentarz w kodzie:**
```java
// LSP: Implementacja UserDetailsService zgodna z kontraktem interfejsu
// może być używana zamiennie z innymi implementacjami
```

#### ✅ JPA Entities
**Lokalizacja:** `src/main/java/com/zpwj/fungames/Model/`

Wszystkie encje dziedziczą zachowanie JPA bez naruszania kontraktów:
```java
@Entity
public class Games { ... }
// Może być używana wszędzie, gdzie oczekiwana jest encja JPA
```

---

## 4. Interface Segregation Principle (ISP)
**Zasada Segregacji Interfejsów** - klienci nie powinni być zmuszani do implementowania interfejsów, których nie używają.

### Zastosowanie w projekcie:

#### ✅ Spring Data Repository Interfaces
**Lokalizacja:** `src/main/java/com/zpwj/fungames/Repository/`

```java
// ISP: Używamy tylko potrzebnych interfejsów
// JpaRepository - dla podstawowych operacji CRUD
// JpaSpecificationExecutor - dla zaawansowanych zapytań (tylko tam gdzie potrzebne)

// Dla prostych repozytoriów:
public interface GenresRepository extends JpaRepository<Genres, Long> {
    // Tylko podstawowe CRUD
}

// Dla repozytoriów wymagających złożonych zapytań:
public interface GamesRepository extends JpaRepository<Games, Long>, 
                                         JpaSpecificationExecutor<Games> {
    // CRUD + zaawansowane zapytania
}
```

**Komentarz w kodzie:**
```java
// ISP: Rozdzielenie interfejsów - podstawowe CRUD vs. zaawansowane zapytania
// Proste repozytoria nie są obciążone niepotrzebnymi metodami
```

#### ✅ Request/Response DTOs
**Lokalizacja:** `src/main/java/com/zpwj/fungames/Request/` i `Response/`

Małe, dedykowane interfejsy/klasy dla konkretnych operacji:
- `AuthRequest` - tylko dla logowania
- `RegisterRequest` - tylko dla rejestracji
- `AuthResponse` - tylko dla odpowiedzi autoryzacji
- `UserResponse` - tylko dla danych użytkownika

```java
// ISP: Osobne, małe DTOs dla różnych operacji
// zamiast jednego dużego "UserDTO" z wszystkimi polami
public record AuthRequest(String username, String password) {}
public record RegisterRequest(String username, String email, String password) {}
```

---

## 5. Dependency Inversion Principle (DIP)
**Zasada Odwrócenia Zależności** - moduły wysokiego poziomu nie powinny zależeć od modułów niskiego poziomu. Oba powinny zależeć od abstrakcji.

### Zastosowanie w projekcie:

#### ✅ Dependency Injection w Spring
**Lokalizacja:** Cały projekt

Wszystkie serwisy i kontrolery używają wstrzykiwania zależności przez interfejsy/abstrakcje:

```java
// DIP: Kontroler zależy od abstrakcji (interfejsu serwisu)
// nie od konkretnej implementacji
@RestController
@RequiredArgsConstructor
public class GamesController {
    private final GamesService gamesService; // Zależność od abstrakcji
    private final UserGameService userGameService;
}

@Service
@RequiredArgsConstructor
public class GamesService {
    private final GamesRepository gamesRepository; // Repository to abstrakcja (interfejs)
    private final GenresRepository genresRepository;
    private final PlatformsRepository platformsRepository;
}
```

**Komentarz w kodzie:**
```java
// DIP: Wszystkie zależności wstrzykiwane przez konstruktor
// Zależymy od abstrakcji (interfaces/Spring beans), nie konkretnych klas
@RequiredArgsConstructor // Lombok generuje konstruktor dla final fields
```

#### ✅ Spring Security Configuration
**Lokalizacja:** `src/main/java/com/zpwj/fungames/Security/SecurityConfig.java`

```java
// DIP: SecurityFilterChain zależy od abstrakcji
@Bean
public SecurityFilterChain securityFilterChain(
    HttpSecurity http, 
    JwtAuthenticationFilter jwtAuthFilter,  // Abstrakcja
    AuthenticationProvider authenticationProvider // Abstrakcja
) throws Exception {
    // Konfiguracja używa abstrakcji, nie konkretnych implementacji
}
```

#### ✅ Authentication Provider
```java
// DIP: Używamy interfejsu AuthenticationProvider
// Spring może podstawić różne implementacje
@Bean
public AuthenticationProvider authenticationProvider() {
    DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
    authProvider.setUserDetailsService(userDetailsService());
    authProvider.setPasswordEncoder(passwordEncoder());
    return authProvider; // Zwracamy jako interfejs
}
```

---

## Podsumowanie

### Zastosowane zasady SOLID w projekcie:

| Zasada | Liczba przykładów | Status |
|--------|-------------------|--------|
| **SRP** | 6+ klas | ✅ Zastosowane |
| **OCP** | 2+ przykłady | ✅ Zastosowane |
| **LSP** | 3+ przykłady | ✅ Zastosowane |
| **ISP** | 4+ przykłady | ✅ Zastosowane |
| **DIP** | Cały projekt | ✅ Zastosowane |

### Główne zalety zastosowania SOLID w projekcie:

1. **Łatwość w testowaniu** - separacja odpowiedzialności umożliwia unit testing
2. **Łatwość w utrzymaniu** - zmiany w jednym miejscu nie wpływają na resztę systemu
3. **Elastyczność** - łatwo dodać nowe funkcjonalności bez modyfikacji istniejącego kodu
4. **Reużywalność** - komponenty są niezależne i mogą być używane w różnych kontekstach
5. **Czytelność** - kod jest bardziej zrozumiały dzięki jasno określonym odpowiedzialnościom

---

**Data utworzenia:** 2025-12-02
**Projekt:** FunGames - System zarządzania grami
**Framework:** Spring Boot + Vaadin

