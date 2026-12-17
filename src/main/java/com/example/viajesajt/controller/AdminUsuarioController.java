package com.example.viajesajt.controller;

import com.example.viajesajt.service.UsuarioService;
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
@RequestMapping("/admin/usuarios")
@RequiredArgsConstructor
public class AdminUsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        model.addAttribute("nav", "usuarios");
        return "admin/usuarios";
    }

    @PostMapping("/{id}/toggle")
    public String toggleActivo(@PathVariable Integer id, HttpSession session, RedirectAttributes redirect) {
        Integer adminId = (Integer) session.getAttribute("usuarioId");
        try {
            usuarioService.toggleActivo(id, adminId);
            redirect.addFlashAttribute("exito", "Estado del usuario actualizado.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/rol")
    public String cambiarRol(@PathVariable Integer id,
                             @RequestParam String rol,
                             HttpSession session,
                             RedirectAttributes redirect) {
        Integer adminId = (Integer) session.getAttribute("usuarioId");
        try {
            usuarioService.cambiarRol(id, rol, adminId);
            redirect.addFlashAttribute("exito", "Rol actualizado correctamente.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}
