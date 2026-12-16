package pl.merito.hotel.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.merito.hotel.exception.HotelException;
import pl.merito.hotel.exception.NotFoundException;
import pl.merito.hotel.model.Room;
import pl.merito.hotel.repository.ReservationRepository;
import pl.merito.hotel.repository.RoomRepository;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class RoomService {

    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public RoomService(RoomRepository roomRepository, ReservationRepository reservationRepository) {
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public List<Room> findAll() {
        return roomRepository.findAllByOrderByRoomNumberAsc();
    }

    @Transactional(readOnly = true)
    public Room findById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nie znaleziono pokoju o id " + id));
    }

    @Transactional(readOnly = true)
    public long count() {
        return roomRepository.count();
    }

    public Room save(Room room) {
        roomRepository.findByRoomNumber(room.getRoomNumber())
                .filter(existing -> !Objects.equals(existing.getId(), room.getId()))
                .ifPresent(existing -> {
                    throw new HotelException("Pokój o numerze " + room.getRoomNumber() + " już istnieje");
                });
        return roomRepository.save(room);
    }

    public void delete(Long id) {
        Room room = findById(id);
        if (reservationRepository.existsByRoomId(id)) {
            throw new HotelException("Nie można usunąć pokoju " + room.getRoomNumber() + ", ponieważ ma rezerwacje");
        }
        roomRepository.delete(room);
    }

}
