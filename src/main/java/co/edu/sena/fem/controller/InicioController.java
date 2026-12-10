package co.edu.sena.fem.controller;

import co.edu.sena.fem.model.Estados;
import co.edu.sena.fem.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

    private final EmpleadoService empleadoService;
    private final AfiliacionService afiliacionService;
    private final PrestamoService prestamoService;
    private final ReporteService reporteService;
    private final IaService iaService;
    private final WhatsAppService whatsApp;

    public InicioController(EmpleadoService empleadoService, AfiliacionService afiliacionService,
                            PrestamoService prestamoService, ReporteService reporteService,
                            IaService iaService, WhatsAppService whatsApp) {
        this.empleadoService = empleadoService;
        this.afiliacionService = afiliacionService;
        this.prestamoService = prestamoService;
        this.reporteService = reporteService;
        this.iaService = iaService;
        this.whatsApp = whatsApp;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        var prestamos = prestamoService.listar();
        model.addAttribute("totalEmpleados", empleadoService.activos().size());
        model.addAttribute("totalAfiliados", afiliacionService.listar().stream().filter(a -> a.getActiva()).count());
        model.addAttribute("totalPrestamos", prestamos.size());
        model.addAttribute("aprobados", prestamos.stream()
                .filter(p -> !p.getEstado().equals(Estados.SOLICITADO) && !p.getEstado().equals(Estados.ANULADO)).count());
        model.addAttribute("pendientesFirma", reporteService.estadoFirmas(false));
        model.addAttribute("iaDisponible", iaService.disponible());
        model.addAttribute("iaModelo", iaService.modelo());
        model.addAttribute("whatsappSimulado", whatsApp.esSimulado());
        return "index";
    }
}
