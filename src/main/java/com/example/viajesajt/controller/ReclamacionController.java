package com.example.viajesajt.controller;

import com.example.viajesajt.dto.ReclamacionDTO;
import com.example.viajesajt.entity.enums.TipoReclamacion;
import com.example.viajesajt.service.ReclamacionService;
import com.example.viajesajt.service.ReservaService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reclamaciones")
@RequiredArgsConstructor
public class ReclamacionController {

    private final ReclamacionService reclamacionService;
    private final ReservaService reservaService;

    @GetMapping
    public String listar(HttpSession session, Model model) {
        Integer usuarioId = (Integer) session.getAttribute("usuarioId");
        model.addAttribute("reclamaciones", reclamacionService.listarPorUsuario(usuarioId));
        model.addAttribute("reservas", reservaService.listarPorUsuario(usuarioId));
        model.addAttribute("tipos", TipoReclamacion.values());
        return "reclamaciones";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam(required = false) Integer idReserva,
                          @RequestParam String tipo,
                          @RequestParam String descripcion,
                          @RequestParam(required = false) String pedido,
                          HttpSession session,
                          RedirectAttributes redirect) {
        Integer usuarioId = (Integer) session.getAttribute("usuarioId");
        try {
            ReclamacionDTO dto = reclamacionService.registrar(usuarioId, idReserva, tipo, descripcion, pedido);
            redirect.addFlashAttribute("exito", "Reclamación " + dto.getCodigo() + " registrada correctamente.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/reclamaciones";
    }
}
