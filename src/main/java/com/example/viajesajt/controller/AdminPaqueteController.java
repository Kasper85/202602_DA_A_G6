package com.example.viajesajt.controller;

import com.example.viajesajt.entity.Paquete;
import com.example.viajesajt.entity.enums.AmbitoPaquete;
import com.example.viajesajt.entity.enums.EstadoPaquete;
import com.example.viajesajt.entity.enums.RegimenHospedaje;
import com.example.viajesajt.entity.enums.TipoHabitacion;
import com.example.viajesajt.entity.enums.TramoTransporte;
import com.example.viajesajt.service.CiudadService;
import com.example.viajesajt.service.HospedajeService;
import com.example.viajesajt.service.PaqueteService;
import com.example.viajesajt.service.TransporteService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/paquetes")
@RequiredArgsConstructor
public class AdminPaqueteController {

    private final PaqueteService paqueteService;
    private final CiudadService ciudadService;
    private final TransporteService transporteService;
    private final HospedajeService hospedajeService;

    @GetMapping
    public String listar(Model model) {
        if (!model.containsAttribute("paquete")) {
            model.addAttribute("paquete", new Paquete());
        }
        cargarCatalogos(model);
        return "admin/paquetes";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("paquete", paqueteService.buscarPorId(id));
            cargarCatalogos(model);
            return "admin/paquetes";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/paquetes";
        }
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("paquete") Paquete paquete,
                          @RequestParam Integer idCiudadDestino,
                          HttpSession session,
                          RedirectAttributes redirect) {
        Integer adminId = (Integer) session.getAttribute("usuarioId");
        try {
            Paquete guardado = paqueteService.guardarPaquete(paquete, idCiudadDestino, adminId);
            redirect.addFlashAttribute("exito", "Paquete guardado correctamente (" + guardado.getNombre() + ").");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/paquetes";
    }

    @GetMapping("/{id}/itinerario")
    public String itinerario(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            Paquete paquete = paqueteService.buscarPorId(id);
            model.addAttribute("paquete", paquete);
            model.addAttribute("tramos", paqueteService.listarTramos(id));
            model.addAttribute("hospedajesAsignados", paqueteService.listarHospedajes(id));
            model.addAttribute("transportes", transporteService.listarActivos());
            model.addAttribute("hospedajes", hospedajeService.listarActivos());
            model.addAttribute("ciudades", ciudadService.listarTodas());
            model.addAttribute("tiposTramo", TramoTransporte.values());
            model.addAttribute("tiposHabitacion", TipoHabitacion.values());
            model.addAttribute("regimenes", RegimenHospedaje.values());
            model.addAttribute("nav", "paquetes");
            return "admin/paquete_itinerario";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/paquetes";
        }
    }

    @PostMapping("/{id}/tramos/agregar")
    public String agregarTramo(@PathVariable Integer id,
                               @RequestParam Integer idTransporte,
                               @RequestParam Integer idCiudadOrigen,
                               @RequestParam Integer idCiudadDestino,
                               @RequestParam TramoTransporte tramo,
                               @RequestParam Byte orden,
                               @RequestParam(required = false) String codigoServicio,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaHoraSalida,
                               @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaHoraLlegada,
                               RedirectAttributes redirect) {
        try {
            paqueteService.agregarTramo(id, idTransporte, idCiudadOrigen, idCiudadDestino, tramo, orden,
                    codigoServicio, fechaHoraSalida, fechaHoraLlegada);
            redirect.addFlashAttribute("exito", "Tramo de transporte agregado al itinerario.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/paquetes/" + id + "/itinerario";
    }

    @PostMapping("/{id}/tramos/{idTramo}/eliminar")
    public String eliminarTramo(@PathVariable Integer id, @PathVariable Integer idTramo, RedirectAttributes redirect) {
        paqueteService.eliminarTramo(idTramo);
        redirect.addFlashAttribute("exito", "Tramo eliminado del itinerario.");
        return "redirect:/admin/paquetes/" + id + "/itinerario";
    }

    @PostMapping("/{id}/hospedajes/agregar")
    public String agregarHospedaje(@PathVariable Integer id,
                                   @RequestParam Integer idHospedaje,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaCheckin,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaCheckout,
                                   @RequestParam TipoHabitacion tipoHabitacion,
                                   @RequestParam RegimenHospedaje regimen,
                                   RedirectAttributes redirect) {
        try {
            paqueteService.agregarHospedaje(id, idHospedaje, fechaCheckin, fechaCheckout, tipoHabitacion, regimen);
            redirect.addFlashAttribute("exito", "Hospedaje asignado al paquete.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/paquetes/" + id + "/itinerario";
    }

    @PostMapping("/{id}/hospedajes/{idPh}/eliminar")
    public String eliminarHospedaje(@PathVariable Integer id, @PathVariable Integer idPh, RedirectAttributes redirect) {
        paqueteService.eliminarHospedaje(idPh);
        redirect.addFlashAttribute("exito", "Hospedaje desvinculado del paquete.");
        return "redirect:/admin/paquetes/" + id + "/itinerario";
    }

    private void cargarCatalogos(Model model) {
        model.addAttribute("paquetes", paqueteService.listarTodosAdmin());
        model.addAttribute("ciudades", ciudadService.listarTodas());
        model.addAttribute("ambitos", AmbitoPaquete.values());
        model.addAttribute("estados", EstadoPaquete.values());
        model.addAttribute("nav", "paquetes");
    }
}
