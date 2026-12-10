package co.edu.sena.fem.controller;

import co.edu.sena.fem.exception.ReglaNegocioException;
import co.edu.sena.fem.model.Empleado;
import co.edu.sena.fem.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/empleados")
public class EmpleadoController {

    private final EmpleadoService empleadoService;
    private final CargoService cargoService;
    private final AfiliacionService afiliacionService;
    private final PrestamoService prestamoService;

    public EmpleadoController(EmpleadoService empleadoService, CargoService cargoService,
                              AfiliacionService afiliacionService, PrestamoService prestamoService) {
        this.empleadoService = empleadoService;
        this.cargoService = cargoService;
        this.afiliacionService = afiliacionService;
        this.prestamoService = prestamoService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("empleados", empleadoService.buscar(q));
        model.addAttribute("q", q);
        return "empleados/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Empleado nuevo = new Empleado();
        nuevo.setCargo(new co.edu.sena.fem.model.Cargo());
        model.addAttribute("empleado", nuevo);
        model.addAttribute("cargos", cargoService.listar());
        return "empleados/form";
    }

    @PostMapping
    public String registrar(@Valid @ModelAttribute("empleado") Empleado empleado, BindingResult br,
                            Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("cargos", cargoService.listar());
            return "empleados/form";
        }
        try {
            Empleado e = empleadoService.registrar(empleado);
            ra.addFlashAttribute("ok", "Empleado " + e.getNombreCompleto() + " registrado.");
            return "redirect:/empleados/" + e.getIdEmpleado();
        } catch (ReglaNegocioException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("cargos", cargoService.listar());
            return "empleados/form";
        }
    }

    /** Estado de cuenta (RF-07) y ficha del empleado. */
    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        Empleado e = empleadoService.obtener(id);
        model.addAttribute("e", e);
        model.addAttribute("cargos", cargoService.listar());
        var af = afiliacionService.deEmpleado(id).orElse(null);
        model.addAttribute("afiliacion", af);
        model.addAttribute("aportes", af == null ? java.util.List.of() : afiliacionService.aportes(af.getIdAfiliacion()));
        model.addAttribute("prestamos", prestamoService.deEmpleado(id));
        return "empleados/detalle";
    }

    @PostMapping("/{id}/laboral")
    public String editarLaboral(@PathVariable Integer id, @RequestParam Integer idCargo,
                                @RequestParam BigDecimal salario, RedirectAttributes ra) {
        empleadoService.editarDatosLaborales(id, idCargo, salario);
        ra.addFlashAttribute("ok", "Cargo y salario actualizados.");
        return "redirect:/empleados/" + id;
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Integer id, @RequestParam boolean activo, RedirectAttributes ra) {
        empleadoService.cambiarEstado(id, activo);
        ra.addFlashAttribute("ok", activo ? "Empleado reactivado." : "Empleado inactivado (borrado lógico).");
        return "redirect:/empleados/" + id;
    }
}
