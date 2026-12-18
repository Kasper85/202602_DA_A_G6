package com.example.viajesajt.controller;

import com.example.viajesajt.entity.Usuario;
import com.example.viajesajt.service.EmailService;
import com.example.viajesajt.service.ReclamacionService;
import com.example.viajesajt.service.ReservaService;
import com.example.viajesajt.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
public class AdminUsuarioController {

    private final UsuarioService usuarioService;
    private final ReservaService reservaService;
    private final ReclamacionService reclamacionService;
    private final EmailService emailService;

    @GetMapping
    public String listar(@RequestParam(required = false) String q,
                         @RequestParam(required = false) String rol,
                         @RequestParam(required = false) Boolean activo,
                         Model model) {
        model.addAttribute("usuarios", usuarioService.buscarAdmin(q, rol, activo));
        model.addAttribute("roles", usuarioService.listarRoles());
        model.addAttribute("q", q);
        model.addAttribute("rolSeleccionado", rol);
        model.addAttribute("activoSeleccionado", activo);
        model.addAttribute("nav", "usuarios");
        return "admin/usuarios";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            Usuario usuario = usuarioService.buscarPorId(id);
            model.addAttribute("usuario", usuario);
            model.addAttribute("reservas", reservaService.listarPorUsuario(id));
            model.addAttribute("reclamaciones", reclamacionService.listarPorUsuario(id));
            model.addAttribute("nav", "usuarios");
            return "admin/usuario_detalle";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/usuarios";
        }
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

    @PostMapping("/{id}/reset-password")
    public String resetPassword(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            Usuario usuario = usuarioService.buscarPorId(id);
            String temporal = usuarioService.resetPassword(id);
            emailService.enviarResetPassword(usuario, temporal);
            log.info("ADMIN {} restableció la contraseña de usuario {}", id, usuario.getEmail());
            redirect.addFlashAttribute("exito",
                    "Contraseña restablecida. Se envió una contraseña temporal a " + usuario.getEmail()
                    + " (en modo simulación revise el log).");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/{id}/impersonar")
    public String impersonar(@PathVariable Integer id, HttpSession session, RedirectAttributes redirect) {
        Integer adminId = (Integer) session.getAttribute("usuarioId");
        try {
            if (adminId != null && adminId.equals(id)) {
                throw new IllegalStateException("Ya estás usando esta cuenta.");
            }
            if (Boolean.TRUE.equals(session.getAttribute("esImpersonado"))) {
                throw new IllegalStateException("Ya estás en modo soporte. Vuelve a Admin antes de cambiar de usuario.");
            }
            Usuario objetivo = usuarioService.buscarPorId(id);
            if (objetivo.isAdmin()) {
                throw new IllegalStateException("Solo se permite impersonar cuentas de cliente.");
            }
            if (!Boolean.TRUE.equals(objetivo.getActivo())) {
                throw new IllegalStateException("No puedes impersonar una cuenta inactiva.");
            }

            session.setAttribute("adminOriginalId", adminId);
            session.setAttribute("adminOriginalNombre", session.getAttribute("usuarioNombre"));
            session.setAttribute("usuarioId", objetivo.getIdUsuario());
            session.setAttribute("usuario", objetivo.getIdUsuario());
            session.setAttribute("usuarioNombre", objetivo.getPersona().getNombres());
            session.setAttribute("usuarioEmail", objetivo.getEmail());
            session.setAttribute("usuarioRol", objetivo.getRol().getNombre());
            session.setAttribute("esImpersonado", true);
            session.removeAttribute("carrito");

            log.info("ADMIN {} IMPERSONA a cliente {} ({})", adminId, objetivo.getIdUsuario(), objetivo.getEmail());
            redirect.addFlashAttribute("info",
                    "Ahora navegas como " + objetivo.getPersona().getNombreCompleto()
                    + ". Usa 'Volver a Admin' en el menú de usuario.");
            return "redirect:/";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/usuarios";
        }
    }
}
