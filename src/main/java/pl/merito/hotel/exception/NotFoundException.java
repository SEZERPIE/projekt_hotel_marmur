package pl.merito.hotel.exception;

/**
 * Brak rekordu o podanym identyfikatorze.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

}
