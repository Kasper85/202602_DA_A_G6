package com.example.viajesajt.controller;

import com.example.viajesajt.entity.enums.EstadoReclamacion;
import com.example.viajesajt.service.ReclamacionService;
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
@RequestMapping("/admin/reclamaciones")
@RequiredArgsConstructor
public class AdminReclamacionController {

    private final ReclamacionService reclamacionService;

    @GetMapping
    public String listar(@RequestParam(required = false) String estado, Model model) {
        model.addAttribute("reclamaciones", reclamacionService.listarAdmin(estado));
        model.addAttribute("estados", EstadoReclamacion.values());
        model.addAttribute("estadoSeleccionado", estado);
        model.addAttribute("nav", "reclamaciones");
        return "admin/reclamaciones";
    }

    @PostMapping("/{id}/responder")
    public String responder(@PathVariable Integer id,
                            @RequestParam String estado,
                            @RequestParam(required = false) String respuesta,
                            HttpSession session,
                            RedirectAttributes redirect) {
        Integer adminId = (Integer) session.getAttribute("usuarioId");
        try {
            reclamacionService.responder(id, estado, respuesta, adminId);
            redirect.addFlashAttribute("exito", "Reclamación actualizada correctamente.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/reclamaciones";
    }
}
