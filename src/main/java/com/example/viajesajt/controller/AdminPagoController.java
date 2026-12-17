package com.example.viajesajt.controller;

import com.example.viajesajt.service.PagoService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/pagos")
@RequiredArgsConstructor
public class AdminPagoController {

    private final PagoService pagoService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pagos", pagoService.listarTodosAdmin());
        model.addAttribute("nav", "pagos");
        return "admin/pagos";
    }

    @PostMapping("/{id}/validar")
    public String validar(@PathVariable Integer id, HttpSession session, RedirectAttributes redirect) {
        Integer adminId = (Integer) session.getAttribute("usuarioId");
        try {
            pagoService.validarPago(id, adminId);
            redirect.addFlashAttribute("exito", "Pago validado correctamente. Cupos descontados y reserva marcada como PAGADA.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/pagos";
    }

    @PostMapping("/{id}/rechazar")
    public String rechazar(@PathVariable Integer id,
                           @RequestParam String motivoRechazo,
                           HttpSession session,
                           RedirectAttributes redirect) {
        Integer adminId = (Integer) session.getAttribute("usuarioId");
        try {
            pagoService.rechazarPago(id, adminId, motivoRechazo);
            redirect.addFlashAttribute("exito", "Pago rechazado con motivo registrado.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/pagos";
    }
}
