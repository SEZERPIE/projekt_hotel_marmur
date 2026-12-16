# Specyfikacja – System rezerwacji Hotelu Marmur

## Opis projektu

Hotel Marmur to aplikacja webowa wspierająca obsługę rezerwacji pokoi w niewielkim hotelu
(temat nr 12 z listy przykładowych tematów: *Aplikacja wspierająca system rezerwacji hotelowej*).

Recepcjonista prowadzi w niej ewidencję pokoi i gości, a następnie tworzy rezerwacje
na wybrany termin. System pilnuje, żeby ten sam pokój nie został zarezerwowany dwa razy
w tym samym czasie, żeby liczba osób nie przekraczała liczby miejsc w pokoju,
i sam wylicza cenę pobytu na podstawie liczby nocy i ceny pokoju.

## Wymagania funkcjonalne

| Nr | Wymaganie |
|---|---|
| WF-1 | Użytkownik może przeglądać listę pokoi wraz z numerem, nazwą, liczbą miejsc i ceną za noc. |
| WF-2 | Użytkownik może dodać, edytować i usunąć pokój. Pokoju z rezerwacjami nie można usunąć. |
| WF-3 | Użytkownik może przeglądać listę gości oraz dodać, edytować i usunąć gościa. Gościa z rezerwacjami nie można usunąć. |
| WF-4 | Użytkownik może utworzyć rezerwację, wybierając pokój, gościa, datę przyjazdu, datę wyjazdu i liczbę osób. Jeżeli gościa nie ma jeszcze w systemie, można go dodać bezpośrednio w formularzu rezerwacji. |
| WF-5 | System odrzuca rezerwację, jeżeli pokój jest już zajęty w wybranym terminie. Dzień wyjazdu jednego gościa może być dniem przyjazdu kolejnego. |
| WF-6 | System odrzuca rezerwację, jeżeli liczba osób przekracza liczbę miejsc w pokoju, data przyjazdu jest z przeszłości lub data wyjazdu nie jest późniejsza niż data przyjazdu. |
| WF-7 | System automatycznie wylicza cenę rezerwacji: liczba nocy × cena pokoju za noc. |
| WF-8 | Użytkownik może przeglądać listę rezerwacji (posortowaną po dacie przyjazdu) i anulować rezerwację. |
| WF-9 | Numer pokoju i adres email gościa są unikalne – system nie pozwala zapisać duplikatu. |
| WF-10 | W formularzu rezerwacji po wybraniu pokoju widać jego zajęte terminy, a po wpisaniu dat – informację, czy wybrany termin jest wolny. |

## Wymagania pozafunkcjonalne

| Nr | Wymaganie |
|---|---|
| WN-1 | Dane przechowywane są w relacyjnej bazie danych MySQL, a struktura bazy jest wersjonowana migracjami (Flyway). |
| WN-2 | Dane wprowadzane w formularzach są walidowane po stronie serwera, a błędy wyświetlane są przy odpowiednich polach w języku polskim. |
| WN-3 | Aplikacja ma architekturę warstwową zgodną ze wzorcem MVC (model – widok – kontroler) z wydzieloną warstwą serwisów i repozytoriów. |
| WN-4 | Reguły rezerwacji (walidacja terminu, kolizje, wyliczanie ceny) są pokryte testami jednostkowymi. |
| WN-5 | Utworzenie i anulowanie rezerwacji jest rejestrowane w logach aplikacji. |

## Potencjalni odbiorcy systemu

1. **Recepcja hotelu** – codzienna obsługa gości: przyjmowanie i anulowanie rezerwacji, sprawdzanie dostępności pokoi.
2. **Kierownik / właściciel hotelu** – zarządzanie ofertą pokoi i cenami, wgląd w obłożenie.
3. **Małe obiekty noclegowe** (pensjonaty, apartamenty na wynajem) – jako proste i tanie narzędzie zamiast arkusza kalkulacyjnego.

## Korzyści biznesowe

1. **Brak podwójnych rezerwacji** – system automatycznie wykrywa kolizje terminów, co eliminuje kosztowne pomyłki i niezadowolenie gości.
2. **Szybsza obsługa i mniej błędów** – cena pobytu wyliczana jest automatycznie, a dane gościa wprowadzane są raz i używane przy kolejnych rezerwacjach.
3. **Jedno źródło danych** – pokoje, goście i rezerwacje są w jednej bazie zamiast w zeszytach i arkuszach, co ułatwia kontrolę obłożenia i dalszy rozwój (np. raporty, płatności online).
