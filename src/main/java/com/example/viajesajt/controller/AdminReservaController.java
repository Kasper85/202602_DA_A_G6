package com.example.viajesajt.controller;

import com.example.viajesajt.entity.Reserva;
import com.example.viajesajt.entity.enums.EstadoReserva;
import com.example.viajesajt.service.ReservaService;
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
@RequestMapping("/admin/reservas")
@RequiredArgsConstructor
public class AdminReservaController {

    private final ReservaService reservaService;

    @GetMapping
    public String listar(@RequestParam(required = false) String estado, Model model) {
        EstadoReserva estadoEnum = null;
        if (estado != null && !estado.isBlank()) {
            try {
                estadoEnum = EstadoReserva.valueOf(estado.toUpperCase());
            } catch (IllegalArgumentException ignored) {
            }
        }
        model.addAttribute("reservas", reservaService.listarAdmin(estadoEnum));
        model.addAttribute("estados", EstadoReserva.values());
        model.addAttribute("estadoSeleccionado", estado);
        model.addAttribute("nav", "reservas");
        return "admin/reservas";
    }

    @GetMapping("/{codigo}")
    public String detalle(@PathVariable String codigo, Model model, RedirectAttributes redirect) {
        try {
            Reserva reserva = reservaService.buscarPorCodigoConDetalles(codigo);
            model.addAttribute("reserva", reserva);
            model.addAttribute("nav", "reservas");
            return "admin/reserva_detalle";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/reservas";
        }
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            reservaService.cancelarAdmin(id);
            redirect.addFlashAttribute("exito", "Reserva cancelada correctamente.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/reservas";
    }
}
