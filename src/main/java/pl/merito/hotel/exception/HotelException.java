package pl.merito.hotel.exception;

/**
 * Naruszenie reguły biznesowej hotelu, np. pokój zajęty w wybranym terminie.
 */
public class HotelException extends RuntimeException {

    public HotelException(String message) {
        super(message);
    }

}
