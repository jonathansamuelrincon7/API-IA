package co.edu.sena.fem.controller;

import co.edu.sena.fem.service.FirmaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** RF-16: registro de todas las firmas (evidencia del flujo OTP). */
@Controller
public class FirmaController {

    private final FirmaService firmaService;

    public FirmaController(FirmaService firmaService) {
        this.firmaService = firmaService;
    }

    @GetMapping("/firmas")
    public String listar(Model model) {
        model.addAttribute("firmas", firmaService.todas());
        model.addAttribute("minutos", firmaService.getMinutosVigencia());
        return "firmas/lista";
    }
}
