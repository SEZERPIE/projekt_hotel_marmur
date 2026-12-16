package pl.merito.hotel.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Dane z formularza nowej rezerwacji. Gościa można wybrać z listy (guestId)
 * albo - gdy go jeszcze nie ma w systemie - podać dane nowego gościa.
 */
@Getter
@Setter
public class ReservationForm {

    @NotNull(message = "Wybierz pokój")
    private Long roomId;

    private Long guestId;

    @Size(max = 100, message = "Imię może mieć maksymalnie 100 znaków")
    private String newGuestFirstName;

    @Size(max = 100, message = "Nazwisko może mieć maksymalnie 100 znaków")
    private String newGuestLastName;

    @Email(message = "Niepoprawny adres email")
    private String newGuestEmail;

    @Size(max = 30, message = "Numer telefonu może mieć maksymalnie 30 znaków")
    private String newGuestPhone;

    @NotNull(message = "Podaj datę przyjazdu")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate checkIn;

    @NotNull(message = "Podaj datę wyjazdu")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate checkOut;

    @NotNull(message = "Podaj liczbę osób")
    @Min(value = 1, message = "Rezerwacja musi obejmować co najmniej 1 osobę")
    private Integer guestsCount = 1;

}
