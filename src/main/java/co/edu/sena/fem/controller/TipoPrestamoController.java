package co.edu.sena.fem.controller;

import co.edu.sena.fem.service.TipoPrestamoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/tipos")
public class TipoPrestamoController {

    private final TipoPrestamoService tipoService;

    public TipoPrestamoController(TipoPrestamoService tipoService) {
        this.tipoService = tipoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("tipos", tipoService.listar());
        return "tipos/lista";
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Integer id, @RequestParam BigDecimal montoMax,
                             @RequestParam Integer plazoMax, @RequestParam BigDecimal tasa, RedirectAttributes ra) {
        var t = tipoService.actualizar(id, montoMax, plazoMax, tasa);
        ra.addFlashAttribute("ok", "Parámetros del préstamo " + t.getNombre() + " actualizados.");
        return "redirect:/tipos";
    }
}
