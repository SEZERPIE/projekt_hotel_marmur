# Hotel Marmur – system rezerwacji hotelowej

Projekt zaliczeniowy z przedmiotu **Języki obiektowe 2 (Java)**, WSB Merito Poznań.
Temat nr 12: *Aplikacja wspierająca system rezerwacji hotelowej*, realizowany według **Wariantu II** (wzorzec MVC).

Aplikacja pozwala prowadzić ewidencję pokoi i gości oraz tworzyć rezerwacje. System pilnuje,
żeby pokój nie został zarezerwowany dwa razy w tym samym terminie, i sam wylicza cenę pobytu.

## Dokumentacja

- [Specyfikacja](docs/specyfikacja.md) – opis, wymagania funkcjonalne i pozafunkcjonalne, odbiorcy, korzyści biznesowe
- [Dokumentacja techniczna](docs/dokumentacja-techniczna.md) – stos technologiczny, architektura MVC, diagram bazy danych, diagram klas, endpointy, testy

## Uruchomienie

Wymagania: Java 25, MySQL (lub MariaDB) na `localhost:3306` z użytkownikiem `root` bez hasła.
Inne dane logowania do bazy można ustawić w `src/main/resources/application.properties`.

1. Uruchom serwer MySQL.
2. Uruchom aplikację – klasa `pl.merito.hotel.HotelMarmurApplication` w IDE albo z terminala:
   ```
   ./mvnw spring-boot:run
   ```
   Baza `hotel_marmur` utworzy się automatycznie, a Flyway założy tabele i doda przykładowe dane.
3. Otwórz w przeglądarce: <http://localhost:8080>

Testy jednostkowe (nie wymagają bazy danych):
```
./mvnw test
```

## Struktura projektu

```
src/main/java/pl/merito/hotel
├── HotelMarmurApplication.java    klasa startowa
├── model/                         encje JPA: Room, Guest, Reservation
├── repository/                    repozytoria Spring Data
├── service/                       logika biznesowa + ReservationPolicy (reguły rezerwacji)
├── controller/                    kontrolery MVC + GlobalExceptionHandler
├── dto/                           ReservationForm – dane formularza rezerwacji
└── exception/                     HotelException, NotFoundException
src/main/resources
├── db/migration/                  migracje Flyway (V1–V4)
├── templates/                     widoki Thymeleaf
├── static/                        style.css + reservation-form.js (podgląd dostępności)
└── application.properties         konfiguracja
src/test/java/pl/merito/hotel/service
└── ReservationPolicyTest.java     testy jednostkowe
docs/                              specyfikacja i dokumentacja techniczna
```

## Zgodność z kryteriami oceny (Wariant II)

Poniższa tabela wskazuje, gdzie w projekcie znajduje się realizacja każdego kryterium
(zamiast demonstracji – rozszerzona dokumentacja, zgodnie z punktem 8 kryteriów).

| Kryterium | Realizacja |
|---|---|
| **1. Specyfikacja** | [docs/specyfikacja.md](docs/specyfikacja.md): krótki opis projektu, 10 wymagań funkcjonalnych, 5 pozafunkcjonalnych, 3 grupy odbiorców, 3 korzyści biznesowe |
| **2. Dokumentacja techniczna** | [docs/dokumentacja-techniczna.md](docs/dokumentacja-techniczna.md): stos technologiczny (10 elementów), diagram ERD i opis 3 tabel z kluczami głównymi, obcymi i indeksami, diagram klas (9 klas) |
| **3. Wzorzec MVC** | model: `model/`, widok: `templates/`, kontroler: `controller/`; dodatkowo wydzielone warstwy serwisów i repozytoriów – kontrolery nie odwołują się bezpośrednio do bazy |
| **4. Relacyjna baza danych** | MySQL, migracje Flyway `V1`–`V4`, encje JPA z relacjami wiele-do-jednego (`Reservation` → `Room`, `Guest`), Hibernate w trybie `validate` sprawdza zgodność encji ze strukturą bazy |
| **5. Warstwa widoku** | szablony Thymeleaf w `templates/` (wspólny nagłówek w `fragments.html`); widoki tylko wyświetlają dane z modelu – cała logika jest w serwisach |
| **6. Testy jednostkowe** | `ReservationPolicyTest` – 8 testów reguł rezerwacji |
| **7. Konwencje nazewnicze** | standardowe konwencje Javy (PascalCase dla klas, camelCase dla metod i pól, pakiety małymi literami), snake_case w bazie danych, nazwy migracji zgodne z konwencją Flyway |
| **8. Demonstracja** | niniejszy README wraz z dokumentacją w `docs/` |

### Funkcjonalności a kod

| Wymaganie | Gdzie |
|---|---|
| WF-1, WF-2 – pokoje | `RoomController`, `RoomService`, `templates/rooms/` |
| WF-3 – goście | `GuestController`, `GuestService`, `templates/guests/` |
| WF-4, WF-8 – rezerwacje | `ReservationController`, `ReservationService`, `templates/reservations/` |
| WF-5 – kolizje terminów | `ReservationPolicy.overlaps()`, użyte w `ReservationService.create()` |
| WF-6 – walidacja terminu i liczby osób | `ReservationPolicy.validateDates()`, `validateCapacity()` |
| WF-7 – wyliczanie ceny | `ReservationPolicy.calculateTotalPrice()` |
| WF-9 – unikalność | `RoomService.save()`, `GuestService.save()` + indeksy unikalne w bazie |
| WF-10 – podgląd dostępności | `ReservationService.findOccupiedPeriodsByRoom()`, `static/reservation-form.js` |
