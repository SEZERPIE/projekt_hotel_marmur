# Dokumentacja techniczna – Hotel Marmur

## Stos technologiczny

| Element | Zastosowanie |
|---|---|
| **Java 25** | język programowania |
| **Spring Boot 4.1** (Spring Web MVC) | szkielet aplikacji, kontrolery, wzorzec MVC |
| **Spring Data JPA + Hibernate 7** | warstwa dostępu do danych (ORM), repozytoria |
| **Jakarta Bean Validation (Hibernate Validator)** | walidacja danych z formularzy |
| **Thymeleaf** | szablony widoków HTML generowane po stronie serwera |
| **MySQL** | relacyjna baza danych |
| **Flyway** | migracje struktury bazy danych i dane przykładowe |
| **Lombok** | generowanie getterów i setterów |
| **Maven** | budowanie projektu i zarządzanie zależnościami |
| **JUnit 5** | testy jednostkowe |

## Architektura

Aplikacja ma architekturę warstwową zgodną ze wzorcem **MVC**:

```
przeglądarka ──HTTP──▶ Controller ──▶ Service ──▶ Repository ──▶ MySQL
                          │               │
                          ▼               └── ReservationPolicy (reguły rezerwacji)
                     View (Thymeleaf)
```

| Warstwa | Pakiet | Odpowiedzialność |
|---|---|---|
| **Model** | `pl.merito.hotel.model` | encje JPA: `Room`, `Guest`, `Reservation` |
| **Widok** | `src/main/resources/templates` | szablony Thymeleaf – tylko wyświetlanie danych, bez logiki |
| **Kontroler** | `pl.merito.hotel.controller` | obsługa żądań HTTP, przekazanie danych do widoku, przekierowania |
| Serwis | `pl.merito.hotel.service` | logika biznesowa i transakcje |
| Repozytorium | `pl.merito.hotel.repository` | dostęp do bazy danych (Spring Data `CrudRepository`) |
| DTO | `pl.merito.hotel.dto` | `ReservationForm` – dane z formularza rezerwacji |
| Wyjątki | `pl.merito.hotel.exception` | `HotelException` (reguła biznesowa), `NotFoundException` (brak rekordu) |

W formularzu rezerwacji krótki skrypt (`static/reservation-form.js`) pokazuje zajęte terminy
wybranego pokoju i informuje, czy wpisany termin jest wolny. Dane przekazuje kontroler
(`ReservationService.findOccupiedPeriodsByRoom()`), a skrypt służy wyłącznie do podglądu –
ostateczne sprawdzenie terminu zawsze wykonuje serwer.

Kontrolery nie odwołują się bezpośrednio do repozytoriów – korzystają wyłącznie z serwisów.
Reguły rezerwacji wydzielono do klasy `ReservationPolicy`, która nie zależy od bazy danych,
dzięki czemu jest testowana jednostkowo (`ReservationPolicyTest`).

## Baza danych

Struktura tworzona jest migracjami Flyway (`src/main/resources/db/migration`):

| Migracja | Zawartość |
|---|---|
| `V1__Create_room_table.sql` | tabela `room` |
| `V2__Create_guest_table.sql` | tabela `guest` |
| `V3__Create_reservation_table.sql` | tabela `reservation` z kluczami obcymi i indeksem |
| `V4__Insert_sample_data.sql` | przykładowe pokoje, goście i rezerwacje |

### Diagram ERD

```mermaid
erDiagram
    ROOM ||--o{ RESERVATION : "ma"
    GUEST ||--o{ RESERVATION : "składa"

    ROOM {
        bigint id PK
        varchar room_number UK "unikalny"
        varchar name
        int capacity
        decimal price_per_night
        varchar description
    }

    GUEST {
        bigint id PK
        varchar first_name
        varchar last_name
        varchar email UK "unikalny"
        varchar phone
    }

    RESERVATION {
        bigint id PK
        bigint room_id FK
        bigint guest_id FK
        date check_in
        date check_out
        int guests_count
        decimal total_price
        datetime created
    }
```

### Tabele, klucze i indeksy

**room** – pokoje hotelowe

| Kolumna | Typ | Uwagi |
|---|---|---|
| `id` | bigint, auto_increment | **klucz główny** |
| `room_number` | varchar(10), not null | **indeks unikalny** `uk_room_room_number` |
| `name` | varchar(100), not null | |
| `capacity` | int, not null | liczba miejsc |
| `price_per_night` | decimal(10,2), not null | cena za noc w zł |
| `description` | varchar(500) | |

**guest** – goście hotelu

| Kolumna | Typ | Uwagi |
|---|---|---|
| `id` | bigint, auto_increment | **klucz główny** |
| `first_name` | varchar(100), not null | |
| `last_name` | varchar(100), not null | |
| `email` | varchar(255), not null | **indeks unikalny** `uk_guest_email` |
| `phone` | varchar(30) | |

**reservation** – rezerwacje (relacja wiele-do-jednego z `room` i `guest`)

| Kolumna | Typ | Uwagi |
|---|---|---|
| `id` | bigint, auto_increment | **klucz główny** |
| `room_id` | bigint, not null | **klucz obcy** `fk_reservation_room` → `room.id` |
| `guest_id` | bigint, not null | **klucz obcy** `fk_reservation_guest` → `guest.id` |
| `check_in` | date, not null | data przyjazdu |
| `check_out` | date, not null | data wyjazdu |
| `guests_count` | int, not null | liczba osób |
| `total_price` | decimal(10,2), not null | cena wyliczona przy rezerwacji |
| `created` | datetime(6), not null | data utworzenia |

Indeks `idx_reservation_room_dates (room_id, check_in, check_out)` przyspiesza wyszukiwanie
rezerwacji danego pokoju przy sprawdzaniu, czy termin jest wolny.

## Diagram klas

```mermaid
classDiagram
    class Room {
        -Long id
        -String roomNumber
        -String name
        -Integer capacity
        -BigDecimal pricePerNight
        -String description
    }

    class Guest {
        -Long id
        -String firstName
        -String lastName
        -String email
        -String phone
        +getFullName() String
    }

    class Reservation {
        -Long id
        -Room room
        -Guest guest
        -LocalDate checkIn
        -LocalDate checkOut
        -Integer guestsCount
        -BigDecimal totalPrice
        -LocalDateTime created
        +getNights() long
    }

    class ReservationForm {
        -Long roomId
        -Long guestId
        -String newGuestFirstName
        -String newGuestLastName
        -String newGuestEmail
        -String newGuestPhone
        -LocalDate checkIn
        -LocalDate checkOut
        -Integer guestsCount
    }

    class ReservationPolicy {
        +countNights(checkIn, checkOut) long
        +calculateTotalPrice(pricePerNight, checkIn, checkOut) BigDecimal
        +validateDates(checkIn, checkOut, today) void
        +validateCapacity(guestsCount, roomCapacity) void
        +overlaps(checkInA, checkOutA, checkInB, checkOutB) boolean
    }

    class ReservationService {
        +findAll() List~Reservation~
        +create(ReservationForm) Reservation
        +cancel(Long id) void
    }

    class RoomService {
        +findAll() List~Room~
        +findById(Long id) Room
        +save(Room) Room
        +delete(Long id) void
    }

    class GuestService {
        +findAll() List~Guest~
        +findById(Long id) Guest
        +save(Guest) Guest
        +delete(Long id) void
    }

    class ReservationController {
        +list(Model) String
        +create(Model) String
        +save(ReservationForm, BindingResult, Model) String
        +cancel(Long id) String
    }

    Reservation "*" --> "1" Room
    Reservation "*" --> "1" Guest
    ReservationController --> ReservationService
    ReservationController ..> ReservationForm
    ReservationService --> ReservationPolicy
    ReservationService --> RoomService
    ReservationService --> GuestService
    ReservationService ..> Reservation
```

Analogicznie zbudowane są `RoomController` i `GuestController` (lista, formularz, zapis, usunięcie)
oraz repozytoria `RoomRepository`, `GuestRepository` i `ReservationRepository`.

## Endpointy (kontrolery MVC)

| Metoda | Adres | Działanie |
|---|---|---|
| GET | `/` | strona główna z liczbą pokoi, gości i rezerwacji |
| GET | `/rooms` | lista pokoi |
| GET | `/rooms/new` | formularz nowego pokoju |
| GET | `/rooms/edit/{id}` | formularz edycji pokoju |
| POST | `/rooms/save` | zapis pokoju (nowego lub edytowanego) |
| POST | `/rooms/delete/{id}` | usunięcie pokoju |
| GET | `/guests` | lista gości |
| GET | `/guests/new` | formularz nowego gościa |
| GET | `/guests/edit/{id}` | formularz edycji gościa |
| POST | `/guests/save` | zapis gościa |
| POST | `/guests/delete/{id}` | usunięcie gościa |
| GET | `/reservations` | lista rezerwacji |
| GET | `/reservations/new` | formularz nowej rezerwacji |
| POST | `/reservations/save` | utworzenie rezerwacji |
| POST | `/reservations/delete/{id}` | anulowanie rezerwacji |

Operacje zmieniające dane wykonywane są metodą POST, a po zapisie stosowane jest przekierowanie
(wzorzec *Post/Redirect/Get*), dzięki czemu odświeżenie strony nie powtarza operacji.

## Obsługa błędów i logowanie

- Walidacja formularzy: adnotacje Bean Validation (`@NotBlank`, `@Email`, `@Min`, `@DecimalMin` itd.)
  na encjach i w `ReservationForm`, komunikaty wyświetlane przy polach formularza.
- Naruszenie reguły biznesowej (zajęty termin, za dużo osób, duplikat numeru pokoju lub emaila)
  zgłaszane jest wyjątkiem `HotelException` i wyświetlane użytkownikowi jako komunikat.
- Brak rekordu (`NotFoundException`) obsługuje `GlobalExceptionHandler` – zwraca stronę z kodem 404.
- `ReservationService` zapisuje w logach utworzenie i anulowanie każdej rezerwacji (SLF4J).

## Testy jednostkowe

`src/test/java/pl/merito/hotel/service/ReservationPolicyTest.java` – 8 testów reguł rezerwacji:

| Test | Sprawdza |
|---|---|
| `shouldCountNightsBetweenCheckInAndCheckOut` | liczenie nocy |
| `shouldCalculateTotalPriceForAllNights` | wyliczanie ceny (3 noce × 250 zł = 750 zł) |
| `shouldRejectCheckOutNotAfterCheckIn` | odrzucenie wyjazdu w dniu przyjazdu |
| `shouldRejectCheckInInThePast` | odrzucenie przyjazdu z przeszłości |
| `shouldAcceptValidDates` | akceptacja poprawnego terminu |
| `shouldRejectMoreGuestsThanRoomCapacity` | odrzucenie zbyt dużej liczby osób |
| `shouldDetectOverlappingStays` | wykrycie kolizji terminów |
| `shouldAllowCheckInOnDayOfPreviousCheckOut` | przyjazd w dniu wyjazdu poprzedniego gościa jest dozwolony |

Testy nie wymagają bazy danych. Uruchomienie: `./mvnw test`.
