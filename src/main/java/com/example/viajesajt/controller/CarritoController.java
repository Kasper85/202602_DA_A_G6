package com.example.viajesajt.controller;

import com.example.viajesajt.entity.Paquete;
import com.example.viajesajt.entity.enums.EstadoPaquete;
import com.example.viajesajt.service.PaqueteService;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final PaqueteService paqueteService;

    @GetMapping
    public String verCarrito(HttpSession session, Model model) {
        List<Integer> ids = obtenerIdsCarrito(session);
        List<Paquete> paquetes = new ArrayList<>();
        for (Integer id : ids) {
            try {
                paquetes.add(paqueteService.buscarPorId(id));
            } catch (IllegalArgumentException ignored) {
            }
        }
        model.addAttribute("paquetes", paquetes);
        return "carrito";
    }

    @PostMapping("/agregar/{id}")
    public String agregar(@PathVariable Integer id, HttpSession session, RedirectAttributes redirect) {
        try {
            Paquete p = paqueteService.buscarPorId(id);
            if (p.getEstado() != EstadoPaquete.DISPONIBLE || p.getCuposDisponibles() <= 0) {
                redirect.addFlashAttribute("error", "Este paquete no tiene cupos disponibles.");
                return "redirect:/paquetes/" + id;
            }
            List<Integer> ids = obtenerIdsCarrito(session);
            if (!ids.contains(id)) {
                ids.add(id);
                session.setAttribute("carrito", ids);
                redirect.addFlashAttribute("exito", "Paquete '" + p.getNombre() + "' agregado a tu carrito.");
            } else {
                redirect.addFlashAttribute("exito", "Este paquete ya está en tu carrito.");
            }
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/carrito";
    }

    @PostMapping("/quitar/{id}")
    public String quitar(@PathVariable Integer id, HttpSession session, RedirectAttributes redirect) {
        List<Integer> ids = obtenerIdsCarrito(session);
        ids.remove(id);
        session.setAttribute("carrito", ids);
        redirect.addFlashAttribute("exito", "Paquete retirado del carrito.");
        return "redirect:/carrito";
    }

    @SuppressWarnings("unchecked")
    private List<Integer> obtenerIdsCarrito(HttpSession session) {
        Object attr = session.getAttribute("carrito");
        if (attr instanceof List<?>) {
            return (List<Integer>) attr;
        }
        List<Integer> nueva = new ArrayList<>();
        session.setAttribute("carrito", nueva);
        return nueva;
    }
}
