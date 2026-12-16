package pl.merito.hotel.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.merito.hotel.exception.HotelException;
import pl.merito.hotel.exception.NotFoundException;
import pl.merito.hotel.model.Guest;
import pl.merito.hotel.repository.GuestRepository;
import pl.merito.hotel.repository.ReservationRepository;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class GuestService {

    private final GuestRepository guestRepository;
    private final ReservationRepository reservationRepository;

    public GuestService(GuestRepository guestRepository, ReservationRepository reservationRepository) {
        this.guestRepository = guestRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional(readOnly = true)
    public List<Guest> findAll() {
        return guestRepository.findAllByOrderByLastNameAscFirstNameAsc();
    }

    @Transactional(readOnly = true)
    public Guest findById(Long id) {
        return guestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nie znaleziono gościa o id " + id));
    }

    @Transactional(readOnly = true)
    public long count() {
        return guestRepository.count();
    }

    public Guest save(Guest guest) {
        guestRepository.findByEmail(guest.getEmail())
                .filter(existing -> !Objects.equals(existing.getId(), guest.getId()))
                .ifPresent(existing -> {
                    throw new HotelException("Gość z adresem " + guest.getEmail() + " już istnieje");
                });
        return guestRepository.save(guest);
    }

    public void delete(Long id) {
        Guest guest = findById(id);
        if (reservationRepository.existsByGuestId(id)) {
            throw new HotelException("Nie można usunąć gościa " + guest.getFullName() + ", ponieważ ma rezerwacje");
        }
        guestRepository.delete(guest);
    }

}
