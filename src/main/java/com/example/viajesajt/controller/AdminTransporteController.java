package com.example.viajesajt.controller;

import com.example.viajesajt.entity.Transporte;
import com.example.viajesajt.entity.enums.TipoTransporte;
import com.example.viajesajt.service.TransporteService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/transportes")
@RequiredArgsConstructor
public class AdminTransporteController {

    private final TransporteService transporteService;

    @GetMapping
    public String listar(Model model) {
        if (!model.containsAttribute("transporte")) {
            model.addAttribute("transporte", new Transporte());
        }
        model.addAttribute("transportes", transporteService.listarTodos());
        model.addAttribute("tipos", TipoTransporte.values());
        model.addAttribute("nav", "transportes");
        return "admin/transportes";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Transporte t = transporteService.buscarPorId(id).orElse(null);
        if (t == null) {
            redirect.addFlashAttribute("error", "Transporte no encontrado.");
            return "redirect:/admin/transportes";
        }
        model.addAttribute("transporte", t);
        model.addAttribute("transportes", transporteService.listarTodos());
        model.addAttribute("tipos", TipoTransporte.values());
        model.addAttribute("nav", "transportes");
        return "admin/transportes";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("transporte") Transporte transporte,
                          BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("transportes", transporteService.listarTodos());
            model.addAttribute("tipos", TipoTransporte.values());
            model.addAttribute("nav", "transportes");
            return "admin/transportes";
        }
        try {
            transporteService.guardar(transporte);
            redirect.addFlashAttribute("exito", "Transporte guardado correctamente.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/transportes";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            transporteService.toggleActivo(id);
            redirect.addFlashAttribute("exito", "Estado del transporte actualizado.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/transportes";
    }
}
