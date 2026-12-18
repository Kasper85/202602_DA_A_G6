package com.example.viajesajt.controller;

import com.example.viajesajt.entity.Usuario;
import com.example.viajesajt.entity.enums.TipoDocumento;
import com.example.viajesajt.service.AuthService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @GetMapping("/login")
    public String loginForm(HttpSession session) {
        if (session.getAttribute("usuarioId") != null) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes redirect) {
        try {
            Usuario u = authService.autenticar(email, password);
            session.setAttribute("usuario", u.getIdUsuario());
            session.setAttribute("usuarioId", u.getIdUsuario());
            session.setAttribute("usuarioNombre", u.getPersona().getNombres());
            session.setAttribute("usuarioEmail", u.getEmail());
            session.setAttribute("usuarioRol", u.getRol().getNombre());
            session.removeAttribute("adminOriginalId");
            session.removeAttribute("adminOriginalNombre");
            session.removeAttribute("esImpersonado");
            log.info("Inicio de sesión exitoso: {} ({})", u.getEmail(), u.getRol().getNombre());
            if (u.isAdmin()) {
                return "redirect:/admin";
            }
            return "redirect:/";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/registro")
    public String registroForm(Model model) {
        model.addAttribute("tiposDocumento", TipoDocumento.values());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@RequestParam String nombres,
                            @RequestParam String apellidos,
                            @RequestParam TipoDocumento tipoDocumento,
                            @RequestParam String numeroDocumento,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaNacimiento,
                            @RequestParam(required = false) String telefono,
                            @RequestParam String email,
                            @RequestParam String password,
                            RedirectAttributes redirect) {
        try {
            Usuario u = authService.registrarCliente(
                    nombres, apellidos, tipoDocumento, numeroDocumento,
                    fechaNacimiento, telefono, email, password);
            log.info("Nuevo cliente registrado: {}", u.getEmail());
            redirect.addFlashAttribute("exito", "Cuenta creada correctamente. Ya puedes iniciar sesión.");
            return "redirect:/login";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/registro";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirect) {
        session.invalidate();
        redirect.addFlashAttribute("exito", "Has cerrado sesión correctamente.");
        return "redirect:/";
    }
}
