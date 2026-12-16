package pl.merito.hotel.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pl.merito.hotel.exception.HotelException;
import pl.merito.hotel.model.Guest;
import pl.merito.hotel.service.GuestService;

@Controller
@RequestMapping("/guests")
public class GuestController {

    private final GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    @GetMapping({"", "/"})
    public String list(Model model) {
        model.addAttribute("guests", guestService.findAll());
        return "guests/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        model.addAttribute("guest", new Guest());
        return "guests/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") Long id, Model model) {
        model.addAttribute("guest", guestService.findById(id));
        return "guests/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("guest") Guest guest,
                       BindingResult bindingResult,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "guests/form";
        }
        try {
            guestService.save(guest);
        } catch (HotelException e) {
            bindingResult.rejectValue("email", "duplicate", e.getMessage());
            return "guests/form";
        }
        redirectAttributes.addFlashAttribute("success", "Zapisano gościa " + guest.getFullName());
        return "redirect:/guests";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable(name = "id") Long id, RedirectAttributes redirectAttributes) {
        try {
            guestService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Usunięto gościa");
        } catch (HotelException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/guests";
    }

}
