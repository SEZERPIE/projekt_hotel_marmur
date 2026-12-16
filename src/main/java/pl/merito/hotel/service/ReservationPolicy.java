package pl.merito.hotel.service;

import org.springframework.stereotype.Component;
import pl.merito.hotel.exception.HotelException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Reguły rezerwacji: walidacja terminu i liczby osób, wykrywanie kolizji terminów
 * oraz wyliczanie ceny. Klasa nie zależy od bazy danych, dzięki czemu łatwo ją testować.
 */
@Component
public class ReservationPolicy {

    public long countNights(LocalDate checkIn, LocalDate checkOut) {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public BigDecimal calculateTotalPrice(BigDecimal pricePerNight, LocalDate checkIn, LocalDate checkOut) {
        return pricePerNight.multiply(BigDecimal.valueOf(countNights(checkIn, checkOut)));
    }

    public void validateDates(LocalDate checkIn, LocalDate checkOut, LocalDate today) {
        if (checkIn.isBefore(today)) {
            throw new HotelException("Data przyjazdu nie może być z przeszłości");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new HotelException("Data wyjazdu musi być późniejsza niż data przyjazdu");
        }
    }

    public void validateCapacity(int guestsCount, int roomCapacity) {
        if (guestsCount > roomCapacity) {
            throw new HotelException("Pokój mieści maksymalnie " + roomCapacity + " os.");
        }
    }

    /**
     * Dwa pobyty kolidują, gdy jeden zaczyna się przed końcem drugiego.
     * Dzień wyjazdu jednego gościa może być dniem przyjazdu kolejnego.
     */
    public boolean overlaps(LocalDate checkInA, LocalDate checkOutA, LocalDate checkInB, LocalDate checkOutB) {
        return checkInA.isBefore(checkOutB) && checkInB.isBefore(checkOutA);
    }

}
