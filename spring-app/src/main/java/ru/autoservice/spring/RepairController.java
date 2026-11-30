package ru.autoservice.spring;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.autoservice.domain.*;

@Controller
class RepairController {
    private final CatalogService service;

    RepairController(CatalogService service) {
        this.service = service;
    }

    @GetMapping("/repairs")
    String list(Model model) {
        model.addAttribute("items", service.repairs());
        return "repairs";
    }

    @GetMapping("/repairs/form")
    String form(@RequestParam(required = false) Long id, Model model) {
        model.addAttribute("item", id == null ? new RepairData() : RepairData.from(service.repair(id)));
        model.addAttribute("cars", service.cars());
        model.addAttribute("statuses", RepairStatus.values());
        return "repair-form";
    }

    @PostMapping("/repairs/save")
    String save(@ModelAttribute RepairData item) {
        service.saveRepair(item.getId(), item);
        return "redirect:/repairs";
    }

    @PostMapping("/repairs/delete")
    String delete(@RequestParam long id) {
        service.deleteRepair(id);
        return "redirect:/repairs";
    }
}
