package co.edu.sena.fem.controller;

import co.edu.sena.fem.exception.ReglaNegocioException;
import co.edu.sena.fem.model.Estados;
import co.edu.sena.fem.model.Prestamo;
import co.edu.sena.fem.service.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;
    private final EmpleadoService empleadoService;
    private final TipoPrestamoService tipoService;
    private final FirmaService firmaService;
    private final PdfService pdfService;
    private final IaService iaService;

    public PrestamoController(PrestamoService prestamoService, EmpleadoService empleadoService,
                              TipoPrestamoService tipoService, FirmaService firmaService,
                              PdfService pdfService, IaService iaService) {
        this.prestamoService = prestamoService;
        this.empleadoService = empleadoService;
        this.tipoService = tipoService;
        this.firmaService = firmaService;
        this.pdfService = pdfService;
        this.iaService = iaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("prestamos", prestamoService.listar());
        return "prestamos/lista";
    }

    /** Formulario de solicitud; con accion=simular muestra cuota, capacidad y plan sin guardar. */
    @GetMapping("/nuevo")
    public String nuevo(@RequestParam(required = false) Integer idEmpleado,
                        @RequestParam(required = false) Integer idTipo,
                        @RequestParam(required = false) BigDecimal monto,
                        @RequestParam(required = false) Integer plazo,
                        @RequestParam(required = false) String accion,
                        Model model) {
        model.addAttribute("empleados", empleadoService.activos());
        model.addAttribute("tipos", tipoService.listar());
        model.addAttribute("idEmpleado", idEmpleado);
        model.addAttribute("idTipo", idTipo);
        model.addAttribute("monto", monto);
        model.addAttribute("plazo", plazo);
        if ("simular".equals(accion)) {
            try {
                model.addAttribute("sim", prestamoService.simular(idEmpleado, idTipo, monto, plazo));
            } catch (ReglaNegocioException ex) {
                model.addAttribute("error", ex.getMessage());
            }
        }
        return "prestamos/form";
    }

    @PostMapping
    public String solicitar(@RequestParam Integer idEmpleado, @RequestParam Integer idTipo,
                            @RequestParam BigDecimal monto, @RequestParam Integer plazo,
                            @RequestParam(defaultValue = "false") boolean descuentaNomina,
                            RedirectAttributes ra) {
        try {
            Prestamo p = prestamoService.solicitar(idEmpleado, idTipo, monto, plazo, descuentaNomina);
            ra.addFlashAttribute("ok", "Solicitud N.º " + p.getIdPrestamo()
                    + " registrada. Siga con «Enviar código al empleado» para firmar el documento.");
            return "redirect:/prestamos/" + p.getIdPrestamo();
        } catch (ReglaNegocioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/prestamos/nuevo?accion=simular&idEmpleado=" + idEmpleado + "&idTipo=" + idTipo
                    + "&monto=" + monto.toPlainString() + "&plazo=" + plazo;
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model) {
        Prestamo p = prestamoService.obtener(id);
        model.addAttribute("p", p);
        model.addAttribute("cap", prestamoService.capacidadDe(p));
        model.addAttribute("firmas", firmaService.historial(Estados.DOC_PRESTAMO, id));
        model.addAttribute("firmaEmpleado", firmaService.firmaVigente(Estados.DOC_PRESTAMO, id, Estados.FIRMANTE_EMPLEADO));
        model.addAttribute("firmaGerente", firmaService.firmaVigente(Estados.DOC_PRESTAMO, id, Estados.FIRMANTE_GERENTE));
        model.addAttribute("pendEmpleado", firmaService.tienePendiente(Estados.DOC_PRESTAMO, id, Estados.FIRMANTE_EMPLEADO));
        model.addAttribute("pendGerente", firmaService.tienePendiente(Estados.DOC_PRESTAMO, id, Estados.FIRMANTE_GERENTE));
        model.addAttribute("dobleFirma", firmaService.tieneDobleFirma(id));
        model.addAttribute("gerenteNombre", prestamoService.getGerenteNombre());
        model.addAttribute("analisis", iaService.ultimoAnalisis(id));
        model.addAttribute("iaDisponible", iaService.disponible());
        return "prestamos/detalle";
    }

    @PostMapping("/{id}/codigo-empleado")
    public String codigoEmpleado(@PathVariable Integer id, RedirectAttributes ra) {
        ra.addFlashAttribute("info", prestamoService.enviarCodigoEmpleado(id).mensajeUsuario());
        return "redirect:/prestamos/" + id;
    }

    @PostMapping("/{id}/codigo-gerente")
    public String codigoGerente(@PathVariable Integer id, RedirectAttributes ra) {
        ra.addFlashAttribute("info", prestamoService.enviarCodigoGerente(id).mensajeUsuario());
        return "redirect:/prestamos/" + id;
    }

    @PostMapping("/{id}/firmar")
    public String firmar(@PathVariable Integer id, @RequestParam String firmante, @RequestParam String codigo,
                         RedirectAttributes ra) {
        String msg = prestamoService.firmar(id, firmante, codigo);
        ra.addFlashAttribute(msg.contains("SIMULADO") ? "info" : "ok", msg);
        return "redirect:/prestamos/" + id;
    }

    @PostMapping("/{id}/anular")
    public String anular(@PathVariable Integer id, RedirectAttributes ra) {
        prestamoService.anular(id);
        ra.addFlashAttribute("ok", "La solicitud N.º " + id + " fue anulada (queda en el historial).");
        return "redirect:/prestamos/" + id;
    }

    @PostMapping("/{id}/ia")
    public String analizarConIa(@PathVariable Integer id, RedirectAttributes ra) {
        var c = iaService.analizarPrestamo(id);
        ra.addFlashAttribute(c.getModelo().startsWith("local") ? "error" : "ok",
                c.getModelo().startsWith("local") ? "La IA no respondió; se generó un análisis local."
                        : "Análisis generado con " + c.getModelo() + ".");
        return "redirect:/prestamos/" + id + "#ia";
    }

    /** RF-24: exporta el documento firmado por el empleado y la gerente. */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Integer id) {
        Prestamo p = prestamoService.obtener(id);
        byte[] pdf = pdfService.documentoPrestamo(p);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=prestamo-" + id + "-firmado.pdf")
                .body(pdf);
    }
}
