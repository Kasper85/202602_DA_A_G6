package com.example.viajesajt.service;

import com.example.viajesajt.config.ViajesAjtProperties;
import com.example.viajesajt.entity.Pago;
import com.example.viajesajt.entity.Paquete;
import com.example.viajesajt.entity.Reserva;
import com.example.viajesajt.entity.ReservaDetalle;
import com.example.viajesajt.entity.Usuario;
import com.example.viajesajt.entity.enums.EstadoPago;
import com.example.viajesajt.entity.enums.EstadoPaquete;
import com.example.viajesajt.entity.enums.EstadoReserva;
import com.example.viajesajt.entity.enums.MetodoPago;
import com.example.viajesajt.repository.PagoRepository;
import com.example.viajesajt.repository.PaqueteRepository;
import com.example.viajesajt.repository.ReservaRepository;
import com.example.viajesajt.repository.UsuarioRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class PagoService {

    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of("jpg", "jpeg", "png", "pdf");
    private static final long MAX_BYTES = 5L * 1024L * 1024L;

    private final PagoRepository pagoRepository;
    private final ReservaRepository reservaRepository;
    private final PaqueteRepository paqueteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ViajesAjtProperties properties;
    private final EmailService emailService;

    @Transactional
    public Pago registrarPago(String codigoReserva, Integer idUsuario, MetodoPago metodo,
                              BigDecimal monto, String numeroOperacion, MultipartFile comprobante) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto del pago debe ser mayor a cero.");
        }
        if (numeroOperacion == null || numeroOperacion.isBlank()) {
            throw new IllegalArgumentException("El número de operación es obligatorio.");
        }
        String opLimpia = numeroOperacion.trim();
        if (pagoRepository.existsByMetodoAndNumeroOperacion(metodo, opLimpia)) {
            throw new IllegalArgumentException("Ese número de operación ya fue registrado para " + metodo + ".");
        }

        Reserva reserva = reservaRepository.findByCodigo(codigoReserva)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada."));
        if (!reserva.getUsuario().getIdUsuario().equals(idUsuario)) {
            throw new IllegalStateException("No tienes permiso para pagar esta reserva.");
        }
        if (reserva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new IllegalStateException("Solo se pueden registrar pagos en reservas PENDIENTE.");
        }

        String nombreArchivo = guardarComprobante(comprobante);

        Pago pago = new Pago();
        pago.setReserva(reserva);
        pago.setMetodo(metodo);
        pago.setMonto(monto);
        pago.setNumeroOperacion(opLimpia);
        pago.setComprobanteUrl(nombreArchivo);
        pago.setEstado(EstadoPago.PENDIENTE);
        return pagoRepository.save(pago);
    }

    private String guardarComprobante(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debes adjuntar el comprobante de pago (JPG, PNG o PDF).");
        }
        if (archivo.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("El comprobante excede el límite máximo de 5 MB.");
        }
        String original = archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : "";
        int punto = original.lastIndexOf('.');
        String ext = punto >= 0 ? original.substring(punto + 1).toLowerCase() : "";
        if (!EXTENSIONES_PERMITIDAS.contains(ext)) {
            throw new IllegalArgumentException("Formato no permitido. Solo se aceptan archivos JPG, PNG o PDF.");
        }

        String nombreGenerado = UUID.randomUUID() + "." + ext;
        Path carpeta = Paths.get(properties.getUploads().getDir()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(carpeta);
            Path destino = carpeta.resolve(nombreGenerado).normalize();
            if (!destino.startsWith(carpeta)) {
                throw new IllegalArgumentException("Ruta de archivo inválida.");
            }
            archivo.transferTo(destino.toFile());
            return nombreGenerado;
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo guardar el comprobante en el servidor.", ex);
        }
    }

    @Transactional(readOnly = true)
    public List<Pago> listarTodosAdmin() {
        return pagoRepository.findAllOrdenadosPendientesPrimero();
    }

    @Transactional(readOnly = true)
    public Pago buscarPorId(Integer idPago) {
        return pagoRepository.findById(idPago)
                .orElseThrow(() -> new IllegalArgumentException("Pago no encontrado."));
    }

    @Transactional
    public void validarPago(Integer idPago, Integer idAdmin) {
        Pago pago = buscarPorId(idPago);
        if (pago.getEstado() != EstadoPago.PENDIENTE) {
            throw new IllegalStateException("Este pago ya fue resuelto (" + pago.getEstado() + ") y no puede modificarse.");
        }

        Reserva reserva = pago.getReserva();
        if (reserva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new IllegalStateException("La reserva " + reserva.getCodigo() + " no está en estado PENDIENTE.");
        }

        Usuario admin = usuarioRepository.findById(idAdmin)
                .orElseThrow(() -> new IllegalArgumentException("Administrador no encontrado."));

        for (ReservaDetalle det : reserva.getDetalles()) {
            Paquete paquete = paqueteRepository.findByIdConBloqueo(det.getPaquete().getIdPaquete())
                    .orElseThrow(() -> new IllegalArgumentException("Paquete no encontrado."));
            int pasajeros = det.getPasajeros().size();
            if (paquete.getCuposDisponibles() < pasajeros) {
                throw new IllegalStateException("Cupos insuficientes en '" + paquete.getNombre()
                        + "' para validar el pago. Disponibles: " + paquete.getCuposDisponibles()
                        + ", requeridos: " + pasajeros + ".");
            }
            short nuevosCupos = (short) (paquete.getCuposDisponibles() - pasajeros);
            paquete.setCuposDisponibles(nuevosCupos);
            if (nuevosCupos == 0) {
                paquete.setEstado(EstadoPaquete.AGOTADO);
            }
            paqueteRepository.save(paquete);
        }

        pago.setEstado(EstadoPago.VALIDADO);
        pago.setUsuarioVerificador(admin);
        pago.setFechaVerificacion(LocalDateTime.now());
        pagoRepository.save(pago);

        reserva.setEstado(EstadoReserva.PAGADA);
        reservaRepository.save(reserva);
        log.info("Pago {} validado por admin {}; reserva {} marcada PAGADA.", idPago, idAdmin, reserva.getCodigo());

        emailService.enviarPagoValidado(reserva.getUsuario().getEmail(), emailService.mapearPago(pago));
    }

    @Transactional
    public void rechazarPago(Integer idPago, Integer idAdmin, String motivo) {
        Pago pago = buscarPorId(idPago);
        if (pago.getEstado() != EstadoPago.PENDIENTE) {
            throw new IllegalStateException("Este pago ya fue resuelto (" + pago.getEstado() + ") y no puede modificarse.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Debes ingresar un motivo de rechazo.");
        }
        Usuario admin = usuarioRepository.findById(idAdmin)
                .orElseThrow(() -> new IllegalArgumentException("Administrador no encontrado."));

        pago.setEstado(EstadoPago.RECHAZADO);
        pago.setMotivoRechazo(motivo.trim());
        pago.setUsuarioVerificador(admin);
        pago.setFechaVerificacion(LocalDateTime.now());
        pagoRepository.save(pago);
        log.info("Pago {} rechazado por admin {}. Motivo: {}", idPago, idAdmin, pago.getMotivoRechazo());

        emailService.enviarPagoRechazado(pago.getReserva().getUsuario().getEmail(), emailService.mapearPago(pago));
    }

    @Scheduled(fixedRate = 300000)
    @Transactional
    public void expirarReservasVencidas() {
        List<Reserva> vencidas = reservaRepository.findPendientesVencidasSinPagoValidado(LocalDateTime.now());
        if (!vencidas.isEmpty()) {
            for (Reserva r : vencidas) {
                r.setEstado(EstadoReserva.EXPIRADA);
            }
            reservaRepository.saveAll(vencidas);
            log.info("Se marcaron {} reserva(s) vencida(s) como EXPIRADA.", vencidas.size());
        }
    }
}
