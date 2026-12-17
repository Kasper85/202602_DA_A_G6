package com.example.viajesajt.controller;

import com.example.viajesajt.entity.Ciudad;
import com.example.viajesajt.service.CiudadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/ciudades")
@RequiredArgsConstructor
@Slf4j
public class CiudadController {

    private final CiudadService ciudadService;

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        if (!model.containsAttribute("ciudad")) {
            model.addAttribute("ciudad", new Ciudad());
        }
        model.addAttribute("ciudades", ciudadService.buscar(q));
        model.addAttribute("q", q);
        model.addAttribute("nav", "ciudades");
        return "ciudades";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Ciudad ciudad = ciudadService.buscarPorId(id).orElse(null);
        if (ciudad == null) {
            redirect.addFlashAttribute("error", "La ciudad solicitada no existe.");
            return "redirect:/admin/ciudades";
        }
        model.addAttribute("ciudad", ciudad);
        model.addAttribute("ciudades", ciudadService.listarTodas());
        model.addAttribute("nav", "ciudades");
        return "ciudades";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("ciudad") Ciudad ciudad,
                          BindingResult result,
                          Model model,
                          RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("ciudades", ciudadService.listarTodas());
            model.addAttribute("nav", "ciudades");
            return "ciudades";
        }
        try {
            ciudadService.guardar(ciudad);
            log.info("Ciudad guardada: {} ({})", ciudad.getNombre(), ciudad.getPais());
            redirect.addFlashAttribute("exito", "Ciudad guardada correctamente.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/ciudades";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            ciudadService.eliminar(id);
            log.info("Ciudad eliminada id={}", id);
            redirect.addFlashAttribute("exito", "Ciudad eliminada correctamente.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/ciudades";
    }
}
