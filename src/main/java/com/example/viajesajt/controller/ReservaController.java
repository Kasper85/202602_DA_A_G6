package com.example.viajesajt.controller;

import com.example.viajesajt.config.ViajesAjtProperties;
import com.example.viajesajt.dto.ReservaForm;
import com.example.viajesajt.entity.Paquete;
import com.example.viajesajt.entity.Persona;
import com.example.viajesajt.entity.Reserva;
import com.example.viajesajt.entity.Usuario;
import com.example.viajesajt.entity.enums.TipoDocumento;
import com.example.viajesajt.service.PaqueteService;
import com.example.viajesajt.service.ReservaService;
import com.example.viajesajt.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
@RequestMapping("/reservas")
@RequiredArgsConstructor
@Slf4j
public class ReservaController {

    private final ReservaService reservaService;
    private final PaqueteService paqueteService;
    private final UsuarioService usuarioService;
    private final ViajesAjtProperties properties;

    @GetMapping
    public String misReservas(HttpSession session, Model model) {
        Integer usuarioId = (Integer) session.getAttribute("usuarioId");
        model.addAttribute("reservas", reservaService.listarPorUsuario(usuarioId));
        return "reservas";
    }

    @GetMapping("/historial")
    public String historial(@RequestParam(required = false) Integer anio,
                            @RequestParam(required = false) Integer ciudad,
                            HttpSession session,
                            Model model) {
        Integer usuarioId = (Integer) session.getAttribute("usuarioId");
        model.addAttribute("reservas", reservaService.buscarHistorial(usuarioId, anio, ciudad));
        model.addAttribute("anios", reservaService.aniosHistorial(usuarioId));
        model.addAttribute("ciudades", reservaService.ciudadesHistorial(usuarioId));
        model.addAttribute("anioSeleccionado", anio);
        model.addAttribute("ciudadSeleccionada", ciudad);
        return "reservas_historial";
    }

    @GetMapping("/nueva")
    public String nuevaForm(HttpSession session, Model model, RedirectAttributes redirect) {
        @SuppressWarnings("unchecked")
        List<Integer> carrito = (List<Integer>) session.getAttribute("carrito");
        if (carrito == null || carrito.isEmpty()) {
            redirect.addFlashAttribute("error", "Tu carrito está vacío. Agrega al menos un paquete.");
            return "redirect:/paquetes";
        }

        Integer usuarioId = (Integer) session.getAttribute("usuarioId");
        Usuario usuario = usuarioService.buscarPorId(usuarioId);
        Persona p = usuario.getPersona();

        List<Paquete> paquetes = new ArrayList<>();
        ReservaForm form = new ReservaForm();
        for (Integer idPaq : carrito) {
            Paquete paq = paqueteService.buscarPorId(idPaq);
            paquetes.add(paq);

            ReservaForm.PaqueteItem item = new ReservaForm.PaqueteItem();
            item.setIdPaquete(paq.getIdPaquete());

            ReservaForm.PasajeroItem pas1 = new ReservaForm.PasajeroItem();
            pas1.setTipoDocumento(p.getTipoDocumento());
            pas1.setNumeroDocumento(p.getNumeroDocumento());
            pas1.setNombres(p.getNombres());
            pas1.setApellidos(p.getApellidos());
            pas1.setFechaNacimiento(p.getFechaNacimiento());
            pas1.setTelefono(p.getTelefono());
            item.getPasajeros().add(pas1);
            form.getItems().add(item);
        }

        model.addAttribute("paquetes", paquetes);
        model.addAttribute("reservaForm", form);
        model.addAttribute("tiposDocumento", TipoDocumento.values());
        model.addAttribute("edadLimite", properties.getInfante().getEdadLimite());
        model.addAttribute("pctNacional", properties.getInfante().getPctNacional());
        model.addAttribute("pctInternacional", properties.getInfante().getPctInternacional());
        return "reservas_nueva";
    }

    @PostMapping("/nueva")
    public String confirmar(@ModelAttribute("reservaForm") ReservaForm form,
                            HttpSession session,
                            RedirectAttributes redirect) {
        Integer usuarioId = (Integer) session.getAttribute("usuarioId");
        try {
            Reserva reserva = reservaService.crearReserva(usuarioId, form);
            session.removeAttribute("carrito");
            log.info("Reserva creada {} por usuario {}", reserva.getCodigo(), usuarioId);
            redirect.addFlashAttribute("exito", "Reserva " + reserva.getCodigo() + " registrada exitosamente.");
            return "redirect:/reservas/" + reserva.getCodigo();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/reservas/nueva";
        }
    }

    @GetMapping("/{codigo}")
    public String detalle(@PathVariable String codigo, HttpSession session, Model model, RedirectAttributes redirect) {
        try {
            Reserva reserva = reservaService.buscarPorCodigoConDetalles(codigo);
            Integer usuarioId = (Integer) session.getAttribute("usuarioId");
            String rol = (String) session.getAttribute("usuarioRol");
            if (!reserva.getUsuario().getIdUsuario().equals(usuarioId) && !"ADMINISTRADOR".equals(rol)) {
                redirect.addFlashAttribute("error", "No tienes permiso para ver esta reserva.");
                return "redirect:/reservas";
            }
            model.addAttribute("reserva", reserva);
            model.addAttribute("pagos", reservaService.listarPagosDeReserva(reserva.getIdReserva()));
            return "reserva_detalle";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/reservas";
        }
    }
}
