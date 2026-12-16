package pl.merito.hotel.repository;

import org.springframework.data.repository.CrudRepository;
import pl.merito.hotel.model.Guest;

import java.util.List;
import java.util.Optional;

public interface GuestRepository extends CrudRepository<Guest, Long> {

    List<Guest> findAllByOrderByLastNameAscFirstNameAsc();

    Optional<Guest> findByEmail(String email);

}
