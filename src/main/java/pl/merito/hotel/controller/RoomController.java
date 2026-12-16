package pl.merito.hotel.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.merito.hotel.exception.HotelException;
import pl.merito.hotel.model.Room;
import pl.merito.hotel.service.RoomService;

@Controller
@RequestMapping("/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping({"", "/"})
    public String list(Model model) {
        model.addAttribute("rooms", roomService.findAll());
        return "rooms/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("room", new Room());
        return "rooms/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") Long id, Model model) {
        model.addAttribute("room", roomService.findById(id));
        return "rooms/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("room") Room room,
                       BindingResult bindingResult,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "rooms/form";
        }
        try {
            roomService.save(room);
        } catch (HotelException e) {
            bindingResult.rejectValue("roomNumber", "duplicate", e.getMessage());
            return "rooms/form";
        }
        redirectAttributes.addFlashAttribute("success", "Zapisano pokój " + room.getRoomNumber());
        return "redirect:/rooms";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable(name = "id") Long id, RedirectAttributes redirectAttributes) {
        try {
            roomService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Usunięto pokój");
        } catch (HotelException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/rooms";
    }

}
