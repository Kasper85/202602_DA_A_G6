package com.example.viajesajt.controller;

import com.example.viajesajt.entity.Usuario;
import com.example.viajesajt.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Soporte administrativo: restaura la sesión original de administrador
 * luego de haber impersonado (ingresado como) una cuenta de cliente.
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class AdminSoporteController {

    private final UsuarioService usuarioService;

    @GetMapping("/admin/volver-admin")
    public String volverAdmin(HttpSession session, RedirectAttributes redirect) {
        Object adminIdObj = session.getAttribute("adminOriginalId");
        if (!(adminIdObj instanceof Integer adminId)) {
            redirect.addFlashAttribute("error", "No hay una sesión de soporte activa.");
            return "redirect:/";
        }
        try {
            Usuario admin = usuarioService.buscarPorId(adminId);
            session.setAttribute("usuarioId", admin.getIdUsuario());
            session.setAttribute("usuario", admin.getIdUsuario());
            session.setAttribute("usuarioNombre", admin.getPersona().getNombres());
            session.setAttribute("usuarioEmail", admin.getEmail());
            session.setAttribute("usuarioRol", admin.getRol().getNombre());
            session.removeAttribute("adminOriginalId");
            session.removeAttribute("adminOriginalNombre");
            session.removeAttribute("esImpersonado");
            log.info("Sesión de administrador {} restaurada tras modo soporte", admin.getEmail());
            redirect.addFlashAttribute("exito", "Sesión de administrador restaurada correctamente.");
            return "redirect:/admin/usuarios";
        } catch (IllegalArgumentException ex) {
            session.invalidate();
            redirect.addFlashAttribute("error", "No se pudo restaurar la sesión de administrador.");
            return "redirect:/login";
        }
    }
}
