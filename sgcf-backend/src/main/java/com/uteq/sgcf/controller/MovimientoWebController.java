package com.uteq.sgcf.controller;

import com.uteq.sgcf.dto.MovimientoRequest;
import com.uteq.sgcf.exception.RecursoDuplicadoException;
import com.uteq.sgcf.exception.RecursoNoEncontradoException;
import com.uteq.sgcf.exception.ReglaNegocioException;
import com.uteq.sgcf.service.MovimientoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/movimientos")
public class MovimientoWebController {

    private final MovimientoService movimientoService;

    public MovimientoWebController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @GetMapping
    public String vistaMovimientos(Model model) {
        model.addAttribute("movimientos", movimientoService.listar());
        if (!model.containsAttribute("movimientoForm")) {
            model.addAttribute("movimientoForm", new MovimientoRequest());
        }
        return "movimientos";
    }

    @PostMapping("/registrar")
    public String registrarDesdeWeb(@ModelAttribute("movimientoForm") MovimientoRequest request,
                                    RedirectAttributes redirectAttributes) {
        try {
            movimientoService.registrar(request);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Movimiento " + request.getCodigoMovimiento().toUpperCase() + " registrado correctamente.");
        } catch (ReglaNegocioException | RecursoDuplicadoException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            redirectAttributes.addFlashAttribute("movimientoForm", request);
        }
        return "redirect:/movimientos";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarDesdeWeb(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            movimientoService.eliminar(id);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Movimiento ID " + id + " eliminado del inventario.");
        } catch (RecursoNoEncontradoException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/movimientos";
    }
}