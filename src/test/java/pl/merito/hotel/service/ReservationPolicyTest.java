package pl.merito.hotel.service;

import org.junit.jupiter.api.Test;
import pl.merito.hotel.exception.HotelException;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReservationPolicyTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);

    private final ReservationPolicy policy = new ReservationPolicy();

    @Test
    void shouldCountNightsBetweenCheckInAndCheckOut() {
        long nights = policy.countNights(LocalDate.of(2027, 1, 12), LocalDate.of(2027, 1, 15));

        assertEquals(3, nights);
    }

    @Test
    void shouldCalculateTotalPriceForAllNights() {
        BigDecimal total = policy.calculateTotalPrice(
                new BigDecimal("250.00"), LocalDate.of(2027, 1, 12), LocalDate.of(2027, 1, 15));

        assertEquals(0, new BigDecimal("750.00").compareTo(total));
    }

    @Test
    void shouldRejectCheckOutNotAfterCheckIn() {
        HotelException exception = assertThrows(HotelException.class,
                () -> policy.validateDates(LocalDate.of(2027, 1, 15), LocalDate.of(2027, 1, 15), TODAY));

        assertEquals("Data wyjazdu musi być późniejsza niż data przyjazdu", exception.getMessage());
    }

    @Test
    void shouldRejectCheckInInThePast() {
        assertThrows(HotelException.class,
                () -> policy.validateDates(LocalDate.of(2027, 1, 9), LocalDate.of(2027, 1, 12), TODAY));
    }

    @Test
    void shouldAcceptValidDates() {
        assertDoesNotThrow(() -> policy.validateDates(TODAY, TODAY.plusDays(2), TODAY));
    }

    @Test
    void shouldRejectMoreGuestsThanRoomCapacity() {
        assertThrows(HotelException.class, () -> policy.validateCapacity(3, 2));
    }

    @Test
    void shouldDetectOverlappingStays() {
        boolean overlaps = policy.overlaps(
                LocalDate.of(2027, 1, 12), LocalDate.of(2027, 1, 15),
                LocalDate.of(2027, 1, 14), LocalDate.of(2027, 1, 18));

        assertTrue(overlaps);
    }

    @Test
    void shouldAllowCheckInOnDayOfPreviousCheckOut() {
        boolean overlaps = policy.overlaps(
                LocalDate.of(2027, 1, 12), LocalDate.of(2027, 1, 15),
                LocalDate.of(2027, 1, 15), LocalDate.of(2027, 1, 18));

        assertFalse(overlaps);
    }

}
