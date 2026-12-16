package pl.merito.hotel.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.merito.hotel.dto.ReservationForm;
import pl.merito.hotel.exception.HotelException;
import pl.merito.hotel.exception.NotFoundException;
import pl.merito.hotel.model.Guest;
import pl.merito.hotel.model.Reservation;
import pl.merito.hotel.model.Room;
import pl.merito.hotel.repository.ReservationRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository reservationRepository;
    private final RoomService roomService;
    private final GuestService guestService;
    private final ReservationPolicy reservationPolicy;

    public ReservationService(ReservationRepository reservationRepository,
                              RoomService roomService,
                              GuestService guestService,
                              ReservationPolicy reservationPolicy) {
        this.reservationRepository = reservationRepository;
        this.roomService = roomService;
        this.guestService = guestService;
        this.reservationPolicy = reservationPolicy;
    }

    @Transactional(readOnly = true)
    public List<Reservation> findAll() {
        return reservationRepository.findAllByOrderByCheckInAsc();
    }

    /**
     * Zajęte terminy pokoi (od dzisiaj w przyszłość) - używane do podglądu dostępności
     * w formularzu rezerwacji. Klucz: id pokoju, wartość: lista par [przyjazd, wyjazd].
     */
    @Transactional(readOnly = true)
    public Map<String, List<List<String>>> findOccupiedPeriodsByRoom() {
        LocalDate today = LocalDate.now();
        Map<String, List<List<String>>> occupied = new LinkedHashMap<>();
        for (Reservation reservation : reservationRepository.findAllByOrderByCheckInAsc()) {
            if (reservation.getCheckOut().isAfter(today)) {
                occupied.computeIfAbsent(String.valueOf(reservation.getRoom().getId()), id -> new ArrayList<>())
                        .add(List.of(reservation.getCheckIn().toString(), reservation.getCheckOut().toString()));
            }
        }
        return occupied;
    }

    @Transactional(readOnly = true)
    public long count() {
        return reservationRepository.count();
    }

    public Reservation create(ReservationForm form) {
        Room room = roomService.findById(form.getRoomId());
        Guest guest = resolveGuest(form);

        reservationPolicy.validateDates(form.getCheckIn(), form.getCheckOut(), LocalDate.now());
        reservationPolicy.validateCapacity(form.getGuestsCount(), room.getCapacity());

        boolean roomTaken = reservationRepository.findAllByRoomId(room.getId()).stream()
                .anyMatch(existing -> reservationPolicy.overlaps(
                        form.getCheckIn(), form.getCheckOut(), existing.getCheckIn(), existing.getCheckOut()));
        if (roomTaken) {
            throw new HotelException("Pokój " + room.getRoomNumber() + " jest już zarezerwowany w wybranym terminie");
        }

        if (guest.getId() == null) {
            guest = guestService.save(guest);
            log.info("Dodano nowego gościa {} z formularza rezerwacji", guest.getEmail());
        }

        Reservation reservation = new Reservation();
        reservation.setRoom(room);
        reservation.setGuest(guest);
        reservation.setCheckIn(form.getCheckIn());
        reservation.setCheckOut(form.getCheckOut());
        reservation.setGuestsCount(form.getGuestsCount());
        reservation.setTotalPrice(reservationPolicy.calculateTotalPrice(
                room.getPricePerNight(), form.getCheckIn(), form.getCheckOut()));

        Reservation saved = reservationRepository.save(reservation);
        log.info("Utworzono rezerwację id={} pokój={} gość={} termin {} - {}",
                saved.getId(), room.getRoomNumber(), guest.getEmail(), saved.getCheckIn(), saved.getCheckOut());
        return saved;
    }

    /**
     * Zwraca gościa wybranego z listy albo (jeszcze niezapisanego) nowego gościa z danych formularza.
     * Nowy gość zapisywany jest dopiero po sprawdzeniu terminu, w tej samej transakcji co rezerwacja.
     */
    private Guest resolveGuest(ReservationForm form) {
        if (form.getGuestId() != null) {
            return guestService.findById(form.getGuestId());
        }
        if (isBlank(form.getNewGuestFirstName()) || isBlank(form.getNewGuestLastName())
                || isBlank(form.getNewGuestEmail())) {
            throw new HotelException("Wybierz gościa z listy albo podaj imię, nazwisko i email nowego gościa");
        }
        Guest guest = new Guest();
        guest.setFirstName(form.getNewGuestFirstName().trim());
        guest.setLastName(form.getNewGuestLastName().trim());
        guest.setEmail(form.getNewGuestEmail().trim());
        guest.setPhone(isBlank(form.getNewGuestPhone()) ? null : form.getNewGuestPhone().trim());
        return guest;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public void cancel(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nie znaleziono rezerwacji o id " + id));
        reservationRepository.delete(reservation);
        log.info("Anulowano rezerwację id={} pokój={}", id, reservation.getRoom().getRoomNumber());
    }

}
