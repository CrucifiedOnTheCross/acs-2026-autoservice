package ru.autoservice.spring;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.autoservice.domain.*;

@Controller
class CarController {
    private final CatalogService service;

    CarController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/")
    String home() {
        return "redirect:/cars";
    }

    @GetMapping("/cars")
    String list(Model model) {
        model.addAttribute("items", service.cars());
        return "cars";
    }

    @GetMapping("/cars/form")
    String form(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("item", id == null ? new CarData() : CarData.from(service.car(id)));
        return "car-form";
    }

    @PostMapping("/cars/save")
    String save(@ModelAttribute CarData item) {
        service.saveCar(item.getId(), item);
        return "redirect:/cars";
    }

    @PostMapping("/cars/delete")
    String delete(@RequestParam long id) {
        service.deleteCar(id);
        return "redirect:/cars";
    }
}
