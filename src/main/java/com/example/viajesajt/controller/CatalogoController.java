package com.example.viajesajt.controller;

import com.example.viajesajt.entity.Paquete;
import com.example.viajesajt.entity.enums.AmbitoPaquete;
import com.example.viajesajt.service.CiudadService;
import com.example.viajesajt.service.PaqueteService;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/paquetes")
@RequiredArgsConstructor
public class CatalogoController {

    private final PaqueteService paqueteService;
    private final CiudadService ciudadService;

    @GetMapping
    public String catalogo(@RequestParam(required = false) String q,
                           @RequestParam(required = false) Integer ciudad,
                           @RequestParam(required = false) String ambito,
                           @RequestParam(required = false) BigDecimal precioMin,
                           @RequestParam(required = false) BigDecimal precioMax,
                           @RequestParam(defaultValue = "fecha") String orden,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        AmbitoPaquete ambitoEnum = null;
        if (ambito != null && !ambito.isBlank() && !"TODOS".equalsIgnoreCase(ambito)) {
            try {
                ambitoEnum = AmbitoPaquete.valueOf(ambito.toUpperCase());
            } catch (IllegalArgumentException ignored) {
            }
        }
        Page<Paquete> pagina = paqueteService.buscarCatalogo(q, ciudad, ambitoEnum, precioMin, precioMax, orden, page, 6);
        model.addAttribute("pagina", pagina);
        model.addAttribute("paquetes", pagina.getContent());
        model.addAttribute("ciudades", ciudadService.listarTodas());
        model.addAttribute("q", q);
        model.addAttribute("ciudadSeleccionada", ciudad);
        model.addAttribute("ambitoSeleccionado", ambito);
        model.addAttribute("precioMin", precioMin);
        model.addAttribute("precioMax", precioMax);
        model.addAttribute("orden", orden);
        return "catalogo";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            Paquete paquete = paqueteService.buscarPorId(id);
            model.addAttribute("paquete", paquete);
            model.addAttribute("tramos", paqueteService.listarTramos(id));
            model.addAttribute("hospedajes", paqueteService.listarHospedajes(id));
            return "detalle_paquete";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/paquetes";
        }
    }
}
