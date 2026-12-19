package com.example.viajesajt.controller;

import com.example.viajesajt.service.CiudadService;
import com.example.viajesajt.service.PaqueteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PaqueteService paqueteService;
    private final CiudadService ciudadService;

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("destacados", paqueteService.listarDestacados());
        model.addAttribute("ciudades", ciudadService.listarTodas());
        return "index";
    }

    @GetMapping("/catalogo")
    public String catalogo() {
        return "redirect:/paquetes";
    }
}
