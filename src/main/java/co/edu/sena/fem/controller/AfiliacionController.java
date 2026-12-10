package co.edu.sena.fem.controller;

import co.edu.sena.fem.service.AfiliacionService;
import co.edu.sena.fem.service.EmpleadoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Controller
@RequestMapping("/afiliaciones")
public class AfiliacionController {

    private final AfiliacionService afiliacionService;
    private final EmpleadoService empleadoService;

    public AfiliacionController(AfiliacionService afiliacionService, EmpleadoService empleadoService) {
        this.afiliacionService = afiliacionService;
        this.empleadoService = empleadoService;
    }

    @GetMapping
    public String listar(Model model) {
        var afiliaciones = afiliacionService.listar();
        var afiliadosIds = afiliaciones.stream().map(a -> a.getEmpleado().getIdEmpleado()).toList();
        model.addAttribute("afiliaciones", afiliaciones);
        model.addAttribute("sinAfiliar", empleadoService.activos().stream()
                .filter(e -> !afiliadosIds.contains(e.getIdEmpleado())).toList());
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("periodoActual", YearMonth.now().toString());
        return "afiliaciones/lista";
    }

    @PostMapping
    public String afiliar(@RequestParam Integer idEmpleado,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                          @RequestParam BigDecimal aporte, RedirectAttributes ra) {
        var a = afiliacionService.afiliar(idEmpleado, fecha, aporte);
        ra.addFlashAttribute("ok", a.getEmpleado().getNombreCompleto() + " quedó afiliado al fondo.");
        return "redirect:/afiliaciones";
    }

    @PostMapping("/{id}/aporte")
    public String registrarAporte(@PathVariable Integer id, @RequestParam String periodo,
                                  @RequestParam BigDecimal monto, RedirectAttributes ra) {
        afiliacionService.registrarAporte(id, periodo, monto, "CAJA");
        ra.addFlashAttribute("ok", "Aporte de " + periodo + " registrado y saldo actualizado.");
        return "redirect:/afiliaciones";
    }

    @PostMapping("/{id}/cuota")
    public String cambiarAporte(@PathVariable Integer id, @RequestParam BigDecimal aporte, RedirectAttributes ra) {
        afiliacionService.cambiarAporte(id, aporte);
        ra.addFlashAttribute("ok", "Aporte mensual actualizado.");
        return "redirect:/afiliaciones";
    }
}
