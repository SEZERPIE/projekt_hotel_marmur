package pl.merito.hotel.repository;

import org.springframework.data.repository.CrudRepository;
import pl.merito.hotel.model.Room;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends CrudRepository<Room, Long> {

    List<Room> findAllByOrderByRoomNumberAsc();

    Optional<Room> findByRoomNumber(String roomNumber);

}
