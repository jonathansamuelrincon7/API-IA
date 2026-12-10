package co.edu.sena.fem.controller;

import co.edu.sena.fem.dto.ActualizacionForm;
import co.edu.sena.fem.exception.ReglaNegocioException;
import co.edu.sena.fem.model.Empleado;
import co.edu.sena.fem.service.ActualizacionService;
import co.edu.sena.fem.service.EmpleadoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/actualizaciones")
public class ActualizacionController {

    private final ActualizacionService actualizacionService;
    private final EmpleadoService empleadoService;

    public ActualizacionController(ActualizacionService actualizacionService, EmpleadoService empleadoService) {
        this.actualizacionService = actualizacionService;
        this.empleadoService = empleadoService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("solicitudes", actualizacionService.listar());
        return "actualizaciones/lista";
    }

    @GetMapping("/nueva/{idEmpleado}")
    public String nueva(@PathVariable Integer idEmpleado, Model model) {
        Empleado e = empleadoService.obtener(idEmpleado);
        ActualizacionForm f = new ActualizacionForm();
        f.setNombres(e.getNombres());
        f.setApellidos(e.getApellidos());
        f.setCelular(e.getCelular());
        f.setCorreo(e.getCorreo());
        f.setDireccion(e.getDireccion());
        model.addAttribute("e", e);
        model.addAttribute("form", f);
        return "actualizaciones/form";
    }

    /** RF-13 / RF-14: el cambio queda pendiente y se envía el código al empleado. */
    @PostMapping("/nueva/{idEmpleado}")
    public String crear(@PathVariable Integer idEmpleado, @Valid @ModelAttribute("form") ActualizacionForm form,
                        BindingResult br, Model model, RedirectAttributes ra) {
        Empleado e = empleadoService.obtener(idEmpleado);
        if (br.hasErrors()) {
            model.addAttribute("e", e);
            return "actualizaciones/form";
        }
        try {
            var envio = actualizacionService.crear(idEmpleado, form);
            ra.addFlashAttribute("info", "Cambio registrado como «pendiente de firma». " + envio.mensajeUsuario());
            return "redirect:/actualizaciones";
        } catch (ReglaNegocioException ex) {
            model.addAttribute("e", e);
            model.addAttribute("error", ex.getMessage());
            return "actualizaciones/form";
        }
    }

    /** RF-15: el empleado ingresa el código; solo entonces se aplica el cambio. */
    @PostMapping("/{id}/firmar")
    public String firmar(@PathVariable Integer id, @RequestParam String codigo, RedirectAttributes ra) {
        actualizacionService.firmar(id, codigo);
        ra.addFlashAttribute("ok", "Firma válida: los datos del empleado quedaron actualizados.");
        return "redirect:/actualizaciones";
    }

    @PostMapping("/{id}/reenviar")
    public String reenviar(@PathVariable Integer id, RedirectAttributes ra) {
        ra.addFlashAttribute("info", actualizacionService.reenviarCodigo(id).mensajeUsuario());
        return "redirect:/actualizaciones";
    }
}
