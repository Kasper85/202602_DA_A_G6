package com.example.viajesajt.controller;

import com.example.viajesajt.config.ViajesAjtProperties;
import com.example.viajesajt.entity.Pago;
import com.example.viajesajt.entity.Reserva;
import com.example.viajesajt.entity.enums.MetodoPago;
import com.example.viajesajt.service.PagoService;
import com.example.viajesajt.service.ReservaService;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;
    private final ReservaService reservaService;
    private final ViajesAjtProperties properties;

    @GetMapping("/nuevo/{codigo}")
    public String formulario(@PathVariable String codigo, HttpSession session, Model model, RedirectAttributes redirect) {
        try {
            Reserva reserva = reservaService.buscarPorCodigoConDetalles(codigo);
            Integer usuarioId = (Integer) session.getAttribute("usuarioId");
            if (!reserva.getUsuario().getIdUsuario().equals(usuarioId)) {
                redirect.addFlashAttribute("error", "No tienes permiso para pagar esta reserva.");
                return "redirect:/reservas";
            }
            model.addAttribute("reserva", reserva);
            model.addAttribute("metodos", MetodoPago.values());
            return "pagos_nuevo";
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/reservas";
        }
    }

    @PostMapping("/nuevo/{codigo}")
    public String registrar(@PathVariable String codigo,
                            @RequestParam MetodoPago metodo,
                            @RequestParam BigDecimal monto,
                            @RequestParam String numeroOperacion,
                            @RequestParam("comprobante") MultipartFile comprobante,
                            HttpSession session,
                            RedirectAttributes redirect) {
        Integer usuarioId = (Integer) session.getAttribute("usuarioId");
        try {
            pagoService.registrarPago(codigo, usuarioId, metodo, monto, numeroOperacion, comprobante);
            redirect.addFlashAttribute("exito", "Comprobante registrado correctamente. Quedará pendiente de validación.");
            return "redirect:/reservas/" + codigo;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/pagos/nuevo/" + codigo;
        }
    }

    @GetMapping("/comprobante/{idPago}")
    public ResponseEntity<Resource> verComprobante(@PathVariable Integer idPago, HttpSession session) throws IOException {
        Integer usuarioId = (Integer) session.getAttribute("usuarioId");
        String rol = (String) session.getAttribute("usuarioRol");
        Pago pago = pagoService.buscarPorId(idPago);

        boolean esAdmin = "ADMINISTRADOR".equals(rol);
        boolean esDueno = pago.getReserva().getUsuario().getIdUsuario().equals(usuarioId);
        if (!esAdmin && !esDueno) {
            return ResponseEntity.status(403).build();
        }

        Path carpeta = Paths.get(properties.getUploads().getDir()).toAbsolutePath().normalize();
        Path archivo = carpeta.resolve(pago.getComprobanteUrl()).normalize();
        if (!archivo.startsWith(carpeta) || !Files.exists(archivo)) {
            return ResponseEntity.notFound().build();
        }

        String contentType = Files.probeContentType(archivo);
        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }
        Resource resource = new UrlResource(archivo.toUri());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + archivo.getFileName() + "\"")
                .body(resource);
    }
}
