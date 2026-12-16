package pl.merito.hotel.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "room")
@Getter
@Setter
@NoArgsConstructor
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @NotBlank(message = "Numer pokoju jest wymagany")
    @Size(max = 10, message = "Numer pokoju może mieć maksymalnie 10 znaków")
    @Column(name = "room_number", nullable = false, unique = true, length = 10)
    private String roomNumber;

    @NotBlank(message = "Nazwa pokoju jest wymagana")
    @Size(max = 100, message = "Nazwa może mieć maksymalnie 100 znaków")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotNull(message = "Podaj liczbę miejsc")
    @Min(value = 1, message = "Pokój musi mieć co najmniej 1 miejsce")
    @Max(value = 10, message = "Pokój może mieć maksymalnie 10 miejsc")
    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @NotNull(message = "Podaj cenę za noc")
    @DecimalMin(value = "0.01", message = "Cena musi być większa od zera")
    @Column(name = "price_per_night", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerNight;

    @Size(max = 500, message = "Opis może mieć maksymalnie 500 znaków")
    @Column(name = "description", length = 500)
    private String description;

}
