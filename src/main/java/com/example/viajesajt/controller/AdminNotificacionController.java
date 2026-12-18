package com.example.viajesajt.controller;

import com.example.viajesajt.component.RecordatorioExpiracionJob;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Acciones administrativas sobre notificaciones por correo.
 */
@Controller
@RequestMapping("/admin/notificaciones")
@RequiredArgsConstructor
public class AdminNotificacionController {

    private final RecordatorioExpiracionJob recordatorioJob;

    @PostMapping("/recordatorios")
    public String enviarRecordatorios(RedirectAttributes redirect) {
        try {
            int enviados = recordatorioJob.ejecutarManual();
            if (enviados == 0) {
                redirect.addFlashAttribute("info",
                        "No hay reservas PENDIENTE que expiren en las próximas 24 horas (o ya se notificaron hoy).");
            } else {
                redirect.addFlashAttribute("exito",
                        "Se despacharon " + enviados + " recordatorio(s) de expiración.");
            }
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("error", "No se pudieron enviar los recordatorios: " + ex.getMessage());
        }
        return "redirect:/admin/reportes";
    }
}
