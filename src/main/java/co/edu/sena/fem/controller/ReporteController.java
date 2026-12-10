package co.edu.sena.fem.controller;

import co.edu.sena.fem.service.NominaService;
import co.edu.sena.fem.service.ReporteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ReporteController {

    private final ReporteService reporteService;
    private final NominaService nominaService;

    public ReporteController(ReporteService reporteService, NominaService nominaService) {
        this.reporteService = reporteService;
        this.nominaService = nominaService;
    }

    @GetMapping("/reportes")
    public String reportes(Model model) {
        model.addAttribute("porTipoEstado", reporteService.prestamosPorTipoYEstado());
        model.addAttribute("recaudo", reporteService.recaudoPorTipo());
        model.addAttribute("carga", reporteService.cargaPorEmpleado());
        model.addAttribute("aprobados", reporteService.estadoFirmas(true));
        model.addAttribute("pendientes", reporteService.estadoFirmas(false));
        model.addAttribute("periodos", nominaService.periodos());
        return "reportes/index";
    }
}
