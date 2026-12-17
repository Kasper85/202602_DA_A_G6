package com.example.viajesajt.controller;

import com.example.viajesajt.entity.Hospedaje;
import com.example.viajesajt.service.CiudadService;
import com.example.viajesajt.service.HospedajeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/admin/hospedajes")
@RequiredArgsConstructor
public class AdminHospedajeController {

    private final HospedajeService hospedajeService;
    private final CiudadService ciudadService;

    @GetMapping
    public String listar(Model model) {
        if (!model.containsAttribute("hospedaje")) {
            model.addAttribute("hospedaje", new Hospedaje());
        }
        model.addAttribute("hospedajes", hospedajeService.listarTodos());
        model.addAttribute("ciudades", ciudadService.listarTodas());
        model.addAttribute("nav", "hospedajes");
        return "admin/hospedajes";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Hospedaje h = hospedajeService.buscarPorId(id).orElse(null);
        if (h == null) {
            redirect.addFlashAttribute("error", "Hospedaje no encontrado.");
            return "redirect:/admin/hospedajes";
        }
        model.addAttribute("hospedaje", h);
        model.addAttribute("hospedajes", hospedajeService.listarTodos());
        model.addAttribute("ciudades", ciudadService.listarTodas());
        model.addAttribute("nav", "hospedajes");
        return "admin/hospedajes";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("hospedaje") Hospedaje hospedaje,
                          BindingResult result,
                          @RequestParam Integer idCiudad,
                          Model model,
                          RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("hospedajes", hospedajeService.listarTodos());
            model.addAttribute("ciudades", ciudadService.listarTodas());
            model.addAttribute("nav", "hospedajes");
            return "admin/hospedajes";
        }
        try {
            hospedajeService.guardar(hospedaje, idCiudad);
            redirect.addFlashAttribute("exito", "Hospedaje guardado correctamente.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/hospedajes";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            hospedajeService.toggleActivo(id);
            redirect.addFlashAttribute("exito", "Estado del hospedaje actualizado.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/hospedajes";
    }
}
