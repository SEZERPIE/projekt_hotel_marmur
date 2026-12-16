package pl.merito.hotel.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pl.merito.hotel.service.GuestService;
import pl.merito.hotel.service.ReservationService;
import pl.merito.hotel.service.RoomService;

@Controller
public class HomeController {

    private final RoomService roomService;
    private final GuestService guestService;
    private final ReservationService reservationService;

    public HomeController(RoomService roomService, GuestService guestService, ReservationService reservationService) {
        this.roomService = roomService;
        this.guestService = guestService;
        this.reservationService = reservationService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("roomsCount", roomService.count());
        model.addAttribute("guestsCount", guestService.count());
        model.addAttribute("reservationsCount", reservationService.count());
        return "index";
    }

}
