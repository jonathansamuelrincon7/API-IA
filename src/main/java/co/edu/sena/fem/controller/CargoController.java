package co.edu.sena.fem.controller;

import co.edu.sena.fem.service.CargoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/cargos")
public class CargoController {

    private final CargoService cargoService;

    public CargoController(CargoService cargoService) {
        this.cargoService = cargoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("cargos", cargoService.listar());
        return "cargos/lista";
    }

    @PostMapping
    public String crear(@RequestParam String nombre, @RequestParam BigDecimal salario, RedirectAttributes ra) {
        cargoService.crear(nombre, salario);
        ra.addFlashAttribute("ok", "Cargo creado.");
        return "redirect:/cargos";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Integer id, @RequestParam BigDecimal salario, RedirectAttributes ra) {
        cargoService.actualizarSalario(id, salario);
        ra.addFlashAttribute("ok", "Salario base del cargo actualizado.");
        return "redirect:/cargos";
    }
}
