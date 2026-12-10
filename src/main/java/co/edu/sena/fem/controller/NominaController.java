package co.edu.sena.fem.controller;

import co.edu.sena.fem.service.NominaService;
import co.edu.sena.fem.service.ReporteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.YearMonth;

@Controller
@RequestMapping("/nomina")
public class NominaController {

    private final NominaService nominaService;
    private final ReporteService reporteService;

    public NominaController(NominaService nominaService, ReporteService reporteService) {
        this.nominaService = nominaService;
        this.reporteService = reporteService;
    }

    @GetMapping
    public String ver(@RequestParam(required = false) String periodo, Model model) {
        var periodos = nominaService.periodos();
        String p = periodo != null ? periodo : (periodos.isEmpty() ? null : periodos.get(0));
        model.addAttribute("periodos", periodos);
        model.addAttribute("periodo", p);
        model.addAttribute("periodoSugerido", YearMonth.now().toString());
        if (p != null) {
            var filas = reporteService.descuentosPorEmpleado(p);
            model.addAttribute("descuentos", nominaService.descuentos(p));
            model.addAttribute("resumen", filas);
            model.addAttribute("total", reporteService.totalRecaudado(filas));
        }
        return "nomina/index";
    }

    @PostMapping
    public String generar(@RequestParam String periodo, RedirectAttributes ra) {
        int n = nominaService.generar(periodo);
        ra.addFlashAttribute("ok", "Nómina " + periodo + " generada: " + n + " descuentos registrados.");
        return "redirect:/nomina?periodo=" + periodo;
    }
}
