package co.edu.sena.fem.controller;

import co.edu.sena.fem.service.IaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Asistente FEMi: consume la API de IA para responder dudas sobre el fondo. */
@Controller
@RequestMapping("/ia")
public class IaController {

    private final IaService iaService;

    public IaController(IaService iaService) {
        this.iaService = iaService;
    }

    @GetMapping
    public String chat(Model model) {
        model.addAttribute("historial", iaService.historialChat());
        model.addAttribute("iaDisponible", iaService.disponible());
        model.addAttribute("iaModelo", iaService.modelo());
        return "ia/chat";
    }

    @PostMapping
    public String preguntar(@RequestParam String pregunta, RedirectAttributes ra) {
        iaService.preguntar(pregunta);
        return "redirect:/ia";
    }
}
