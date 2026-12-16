package pl.merito.hotel.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.merito.hotel.dto.ReservationForm;
import pl.merito.hotel.exception.HotelException;
import pl.merito.hotel.model.Reservation;
import pl.merito.hotel.service.GuestService;
import pl.merito.hotel.service.ReservationService;
import pl.merito.hotel.service.RoomService;

import java.time.LocalDate;

@Controller
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final RoomService roomService;
    private final GuestService guestService;

    public ReservationController(ReservationService reservationService,
                                 RoomService roomService,
                                 GuestService guestService) {
        this.reservationService = reservationService;
        this.roomService = roomService;
        this.guestService = guestService;
    }

    @GetMapping({"", "/"})
    public String list(Model model) {
        model.addAttribute("reservations", reservationService.findAll());
        return "reservations/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        ReservationForm form = new ReservationForm();
        form.setCheckIn(LocalDate.now().plusDays(1));
        form.setCheckOut(LocalDate.now().plusDays(2));
        model.addAttribute("reservationForm", form);
        addSelectOptions(model);
        return "reservations/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("reservationForm") ReservationForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            addSelectOptions(model);
            return "reservations/form";
        }
        try {
            Reservation reservation = reservationService.create(form);
            redirectAttributes.addFlashAttribute("success",
                    "Zarezerwowano pokój " + reservation.getRoom().getRoomNumber()
                            + " (noclegi: " + reservation.getNights() + ", do zapłaty: " + reservation.getTotalPrice() + " zł)");
        } catch (HotelException e) {
            model.addAttribute("error", e.getMessage());
            addSelectOptions(model);
            return "reservations/form";
        }
        return "redirect:/reservations";
    }

    @PostMapping("/delete/{id}")
    public String cancel(@PathVariable(name = "id") Long id, RedirectAttributes redirectAttributes) {
        reservationService.cancel(id);
        redirectAttributes.addFlashAttribute("success", "Anulowano rezerwację");
        return "redirect:/reservations";
    }

    private void addSelectOptions(Model model) {
        model.addAttribute("rooms", roomService.findAll());
        model.addAttribute("guests", guestService.findAll());
        model.addAttribute("occupied", reservationService.findOccupiedPeriodsByRoom());
    }

}
