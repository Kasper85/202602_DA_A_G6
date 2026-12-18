package com.example.viajesajt.component;

import com.example.viajesajt.entity.Reserva;
import com.example.viajesajt.repository.ReservaRepository;
import com.example.viajesajt.service.EmailService;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Job programado que envía un recordatorio por correo a los clientes cuyas
 * reservas PENDIENTE están a punto de expirar (ventana de 24 horas).
 * <p>
 * No modifica la base de datos: solo lee reservas y despacha correos.
 * Mantiene en memoria los envíos del día para evitar duplicados en la misma jornada.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RecordatorioExpiracionJob {

    private final ReservaRepository reservaRepository;
    private final EmailService emailService;

    private final Set<String> enviadosHoy = ConcurrentHashMap.newKeySet();
    private LocalDate diaActual = LocalDate.now();

    @Scheduled(cron = "0 0 9 * * *")
    @Transactional(readOnly = true)
    public void notificarReservasPorExpirar() {
        ejecutar(LocalDateTime.now());
    }

    /**
     * Ejecución manual (botón del panel admin para demostraciones).
     *
     * @return cantidad de recordatorios despachados.
     */
    @Transactional(readOnly = true)
    public int ejecutarManual() {
        return ejecutar(LocalDateTime.now());
    }

    private int ejecutar(LocalDateTime ahora) {
        LocalDate hoy = ahora.toLocalDate();
        if (!hoy.equals(diaActual)) {
            enviadosHoy.clear();
            diaActual = hoy;
        }

        LocalDateTime limite = ahora.plusHours(24);
        List<Reserva> pendientes = reservaRepository.findPendientesParaRecordatorio(ahora, limite);
        int enviados = 0;

        for (Reserva reserva : pendientes) {
            String clave = reserva.getCodigo() + "|" + reserva.getFechaExpiracion();
            if (!enviadosHoy.add(clave)) {
                continue;
            }
            long horas = Math.max(1, Duration.between(ahora, reserva.getFechaExpiracion()).toHours());
            emailService.enviarRecordatorioExpiracion(
                    reserva.getUsuario().getEmail(),
                    emailService.mapearReserva(reserva),
                    horas);
            enviados++;
        }

        log.info("Recordatorio de expiración: {} reserva(s) dentro de las próximas 24h, {} correo(s) despachado(s).",
                pendientes.size(), enviados);
        return enviados;
    }
}
