package pl.merito.hotel.repository;

import org.springframework.data.repository.CrudRepository;
import pl.merito.hotel.model.Reservation;

import java.util.List;

public interface ReservationRepository extends CrudRepository<Reservation, Long> {

    List<Reservation> findAllByOrderByCheckInAsc();

    List<Reservation> findAllByRoomId(Long roomId);

    boolean existsByRoomId(Long roomId);

    boolean existsByGuestId(Long guestId);

}
