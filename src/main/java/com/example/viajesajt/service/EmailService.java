package com.example.viajesajt.service;

import com.example.viajesajt.dto.ReclamacionDTO;
import com.example.viajesajt.dto.email.EmailPagoDTO;
import com.example.viajesajt.dto.email.EmailReservaDTO;
import com.example.viajesajt.entity.Usuario;
import com.example.viajesajt.util.FormatoUtil;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

/**
 * Servicio de notificaciones por correo electrónico.
 * <p>
 * Los envíos son asíncronos (no bloquean la respuesta HTTP). Si la propiedad
 * {@code viajesajt.email.habilitado} es {@code false} o no hay SMTP configurado,
 * el correo se registra en el log (modo simulación) para no romper el flujo.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final TemplateEngine templateEngine;
    private final FormatoUtil fmt;

    @Value("${viajesajt.email.habilitado:false}")
    private boolean habilitado;

    @Value("${viajesajt.email.remitente:no-reply@viajesajt.pe}")
    private String remitente;

    @Value("${viajesajt.email.remitente-nombre:Viajes AJT}")
    private String remitenteNombre;

    @Value("${viajesajt.email.url-base:http://localhost:8080}")
    private String urlBase;

    @Async("emailExecutor")
    public void enviarConfirmacionReserva(String destinatario, EmailReservaDTO datos) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("codigo", datos.getCodigo());
        vars.put("cliente", datos.getClienteNombre());
        vars.put("monto", fmt.moneda(datos.getMontoTotal()));
        vars.put("expiracion", fmt.fechaHora(datos.getFechaExpiracion()));
        vars.put("observaciones", datos.getObservaciones());
        vars.put("urlReserva", urlBase + "/reservas/" + datos.getCodigo());
        vars.put("paquetes", datos.getPaquetes().stream().map(p -> Map.of(
                "nombre", valor(p.getNombre()),
                "ciudad", valor(p.getCiudad()),
                "fechas", fmt.fecha(p.getFechaSalida()) + " al " + fmt.fecha(p.getFechaRetorno()),
                "pasajeros", String.valueOf(p.getPasajeros())
        )).toList());
        enviarHtml(destinatario,
                "Reserva " + datos.getCodigo() + " registrada - Viajes AJT",
                "emails/reserva_confirmada", vars);
    }

    @Async("emailExecutor")
    public void enviarRecordatorioExpiracion(String destinatario, EmailReservaDTO datos, long horasRestantes) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("codigo", datos.getCodigo());
        vars.put("cliente", datos.getClienteNombre());
        vars.put("monto", fmt.moneda(datos.getMontoTotal()));
        vars.put("expiracion", fmt.fechaHora(datos.getFechaExpiracion()));
        vars.put("horasRestantes", String.valueOf(horasRestantes));
        vars.put("urlPago", urlBase + "/pagos/nuevo/" + datos.getCodigo());
        enviarHtml(destinatario,
                "Tu reserva " + datos.getCodigo() + " expira en " + horasRestantes + " horas - Viajes AJT",
                "emails/reserva_expira_24h", vars);
    }

    @Async("emailExecutor")
    public void enviarPagoValidado(String destinatario, EmailPagoDTO datos) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("codigoReserva", datos.getCodigoReserva());
        vars.put("cliente", datos.getClienteNombre());
        vars.put("metodo", datos.getMetodo());
        vars.put("monto", fmt.moneda(datos.getMonto()));
        vars.put("numeroOperacion", datos.getNumeroOperacion());
        vars.put("fecha", fmt.fechaHora(datos.getFechaVerificacion()));
        vars.put("urlReserva", urlBase + "/reservas/" + datos.getCodigoReserva());
        enviarHtml(destinatario,
                "Pago validado - Reserva " + datos.getCodigoReserva() + " - Viajes AJT",
                "emails/pago_validado", vars);
    }

    @Async("emailExecutor")
    public void enviarPagoRechazado(String destinatario, EmailPagoDTO datos) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("codigoReserva", datos.getCodigoReserva());
        vars.put("cliente", datos.getClienteNombre());
        vars.put("metodo", datos.getMetodo());
        vars.put("monto", fmt.moneda(datos.getMonto()));
        vars.put("numeroOperacion", datos.getNumeroOperacion());
        vars.put("motivo", datos.getMotivoRechazo());
        vars.put("fecha", fmt.fechaHora(datos.getFechaVerificacion()));
        vars.put("urlReintentar", urlBase + "/pagos/nuevo/" + datos.getCodigoReserva());
        enviarHtml(destinatario,
                "Pago rechazado - Reserva " + datos.getCodigoReserva() + " - Viajes AJT",
                "emails/pago_rechazado", vars);
    }

    @Async("emailExecutor")
    public void enviarRespuestaReclamacion(String destinatario, String clienteNombre, ReclamacionDTO reclamo) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("cliente", clienteNombre);
        vars.put("codigo", reclamo.getCodigo());
        vars.put("tipo", reclamo.getTipo());
        vars.put("estado", reclamo.getEstado());
        vars.put("descripcion", reclamo.getDescripcion());
        vars.put("respuesta", reclamo.getRespuesta());
        vars.put("fecha", fmt.fechaHora(reclamo.getFechaRespuesta()));
        vars.put("urlReclamaciones", urlBase + "/reclamaciones");
        enviarHtml(destinatario,
                "Reclamación " + reclamo.getCodigo() + " actualizada - Viajes AJT",
                "emails/reclamacion_respondida", vars);
    }

    @Async("emailExecutor")
    public void enviarResetPassword(Usuario usuario, String passwordTemporal) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("cliente", usuario.getPersona() != null ? usuario.getPersona().getNombres() : "Cliente");
        vars.put("email", usuario.getEmail());
        vars.put("password", passwordTemporal);
        vars.put("urlLogin", urlBase + "/login");
        enviarHtml(usuario.getEmail(),
                "Nueva contraseña temporal - Viajes AJT",
                "emails/reset_password", vars);
    }

    private void enviarHtml(String destinatario, String asunto, String plantilla, Map<String, Object> variables) {
        if (destinatario == null || destinatario.isBlank()) {
            log.warn("Correo destino vacío; se omite el envío de '{}'.", asunto);
            return;
        }

        String html;
        try {
            Context ctx = new Context();
            ctx.setVariables(variables);
            html = templateEngine.process(plantilla, ctx);
        } catch (RuntimeException ex) {
            log.error("No se pudo renderizar la plantilla {}: {}", plantilla, ex.getMessage());
            return;
        }

        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        if (!habilitado || sender == null) {
            log.info("[EMAIL SIMULADO] Para: {} | Asunto: {} | Plantilla: {}", destinatario, asunto, plantilla);
            log.info("[EMAIL SIMULADO] Contenido:\n{}", html);
            return;
        }

        try {
            MimeMessage mensaje = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");
            helper.setFrom(remitente, remitenteNombre);
            helper.setTo(destinatario);
            helper.setSubject(asunto);
            helper.setText(html, true);
            sender.send(mensaje);
            log.info("Email '{}' enviado a {}", asunto, destinatario);
        } catch (MessagingException | UnsupportedEncodingException ex) {
            log.error("Error enviando email a {}: {}", destinatario, ex.getMessage());
        }
    }

    private String valor(String texto) {
        return texto != null ? texto : "";
    }

    /**
     * Convierte una reserva ya cargada en su DTO de email (debe invocarse dentro de la transacción).
     */
    public EmailReservaDTO mapearReserva(com.example.viajesajt.entity.Reserva reserva) {
        EmailReservaDTO dto = new EmailReservaDTO();
        dto.setCodigo(reserva.getCodigo());
        dto.setClienteNombre(reserva.getUsuario().getPersona().getNombreCompleto());
        dto.setMontoTotal(reserva.getMontoTotal());
        dto.setFechaExpiracion(reserva.getFechaExpiracion());
        dto.setObservaciones(reserva.getObservaciones());
        reserva.getDetalles().forEach(det -> {
            EmailReservaDTO.ItemPaquete item = new EmailReservaDTO.ItemPaquete();
            item.setNombre(det.getPaquete().getNombre());
            item.setCiudad(det.getPaquete().getCiudadDestino() != null
                    ? det.getPaquete().getCiudadDestino().getNombre() : "");
            item.setFechaSalida(det.getPaquete().getFechaSalida());
            item.setFechaRetorno(det.getPaquete().getFechaRetorno());
            item.setPasajeros(det.getPasajeros().size());
            dto.getPaquetes().add(item);
        });
        return dto;
    }

    /**
     * Convierte un pago ya cargado en su DTO de email (debe invocarse dentro de la transacción).
     */
    public EmailPagoDTO mapearPago(com.example.viajesajt.entity.Pago pago) {
        EmailPagoDTO dto = new EmailPagoDTO();
        dto.setCodigoReserva(pago.getReserva().getCodigo());
        dto.setClienteNombre(pago.getReserva().getUsuario().getPersona().getNombreCompleto());
        dto.setMetodo(pago.getMetodo() != null ? pago.getMetodo().name() : "");
        dto.setMonto(pago.getMonto());
        dto.setNumeroOperacion(pago.getNumeroOperacion());
        dto.setMotivoRechazo(pago.getMotivoRechazo());
        dto.setFechaVerificacion(pago.getFechaVerificacion());
        return dto;
    }
}
