package com.example.viajesajt.service;

import com.example.viajesajt.config.ViajesAjtProperties;
import com.example.viajesajt.dto.ReservaForm;
import com.example.viajesajt.entity.Ciudad;
import com.example.viajesajt.entity.Paquete;
import com.example.viajesajt.entity.Persona;
import com.example.viajesajt.entity.Reserva;
import com.example.viajesajt.entity.ReservaDetalle;
import com.example.viajesajt.entity.ReservaPasajero;
import com.example.viajesajt.entity.Usuario;
import com.example.viajesajt.entity.enums.AmbitoPaquete;
import com.example.viajesajt.entity.enums.EstadoPaquete;
import com.example.viajesajt.entity.enums.EstadoReserva;
import com.example.viajesajt.entity.Pago;
import com.example.viajesajt.repository.PagoRepository;
import com.example.viajesajt.repository.PaqueteRepository;
import com.example.viajesajt.repository.PersonaRepository;
import com.example.viajesajt.repository.ReservaRepository;
import com.example.viajesajt.repository.UsuarioRepository;
import com.example.viajesajt.util.CodigoUtil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final PagoRepository pagoRepository;
    private final PaqueteRepository paqueteRepository;
    private final PersonaRepository personaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ViajesAjtProperties properties;
    private final EmailService emailService;

    @Transactional
    public Reserva crearReserva(Integer idUsuario, ReservaForm form) {
        if (form == null || form.getItems() == null || form.getItems().isEmpty()) {
            throw new IllegalArgumentException("No hay paquetes en tu reserva.");
        }

        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setCodigo(generarCodigoUnico());
        reserva.setEstado(EstadoReserva.PENDIENTE);
        LocalDateTime ahora = LocalDateTime.now();
        reserva.setFechaReserva(ahora);
        reserva.setObservaciones(form.getObservaciones() != null && !form.getObservaciones().isBlank()
                ? form.getObservaciones().trim() : null);

        LocalDate primeraSalida = null;
        BigDecimal montoTotal = BigDecimal.ZERO;
        Set<Integer> paquetesVistos = new HashSet<>();

        for (ReservaForm.PaqueteItem item : form.getItems()) {
            if (item.getIdPaquete() == null || !paquetesVistos.add(item.getIdPaquete())) {
                throw new IllegalArgumentException("Paquete duplicado o inválido en la reserva.");
            }
            if (item.getPasajeros() == null || item.getPasajeros().isEmpty()) {
                throw new IllegalArgumentException("Cada paquete debe tener al menos un pasajero.");
            }

            Paquete paquete = paqueteRepository.findById(item.getIdPaquete())
                    .orElseThrow(() -> new IllegalArgumentException("Paquete no encontrado."));

            if (paquete.getEstado() != EstadoPaquete.DISPONIBLE) {
                throw new IllegalStateException("El paquete '" + paquete.getNombre() + "' no está disponible.");
            }
            int cantidadPasajeros = item.getPasajeros().size();
            if (paquete.getCuposDisponibles() < cantidadPasajeros) {
                throw new IllegalStateException("Cupos insuficientes para '" + paquete.getNombre()
                        + "'. Solicitados: " + cantidadPasajeros + ", disponibles: " + paquete.getCuposDisponibles() + ".");
            }

            if (primeraSalida == null || paquete.getFechaSalida().isBefore(primeraSalida)) {
                primeraSalida = paquete.getFechaSalida();
            }

            ReservaDetalle detalle = new ReservaDetalle();
            detalle.setReserva(reserva);
            detalle.setPaquete(paquete);
            detalle.setPrecioUnitario(paquete.getPrecio());

            BigDecimal subtotal = BigDecimal.ZERO;
            Set<String> docsEnPaquete = new HashSet<>();

            for (ReservaForm.PasajeroItem pItem : item.getPasajeros()) {
                if (pItem.getNumeroDocumento() == null || pItem.getNumeroDocumento().isBlank()
                        || pItem.getNombres() == null || pItem.getNombres().isBlank()
                        || pItem.getApellidos() == null || pItem.getApellidos().isBlank()
                        || pItem.getFechaNacimiento() == null) {
                    throw new IllegalArgumentException("Todos los datos del pasajero (documento, nombres, apellidos y fecha de nacimiento) son obligatorios.");
                }
                String numDoc = pItem.getNumeroDocumento().trim();
                String docKey = pItem.getTipoDocumento().name() + ":" + numDoc;
                if (!docsEnPaquete.add(docKey)) {
                    throw new IllegalArgumentException("El pasajero con documento " + numDoc + " está repetido en el paquete '" + paquete.getNombre() + "'.");
                }

                Persona persona = personaRepository
                        .findByTipoDocumentoAndNumeroDocumento(pItem.getTipoDocumento(), numDoc)
                        .orElseGet(() -> {
                            Persona nueva = new Persona();
                            nueva.setTipoDocumento(pItem.getTipoDocumento());
                            nueva.setNumeroDocumento(numDoc);
                            nueva.setNombres(pItem.getNombres().trim());
                            nueva.setApellidos(pItem.getApellidos().trim());
                            nueva.setFechaNacimiento(pItem.getFechaNacimiento());
                            nueva.setTelefono(pItem.getTelefono() != null && !pItem.getTelefono().isBlank()
                                    ? pItem.getTelefono().trim() : null);
                            return personaRepository.save(nueva);
                        });

                if (persona.getFechaNacimiento() == null) {
                    persona.setFechaNacimiento(pItem.getFechaNacimiento());
                    persona = personaRepository.save(persona);
                }

                int edad = Period.between(pItem.getFechaNacimiento(), paquete.getFechaSalida()).getYears();
                boolean esMenor2 = edad < properties.getInfante().getEdadLimite();
                BigDecimal precioAplicado = calcularPrecioPasajero(paquete, esMenor2);

                ReservaPasajero rp = new ReservaPasajero();
                rp.setReservaDetalle(detalle);
                rp.setPersona(persona);
                rp.setEsMenor2(esMenor2);
                rp.setPrecioAplicado(precioAplicado);
                detalle.getPasajeros().add(rp);

                subtotal = subtotal.add(precioAplicado);
            }

            detalle.setSubtotal(subtotal);
            reserva.getDetalles().add(detalle);
            montoTotal = montoTotal.add(subtotal);
        }

        LocalDateTime expiracion = ahora.plusHours(properties.getReserva().getHorasExpiracion());
        if (primeraSalida != null) {
            LocalDateTime topeSalida = primeraSalida.atTime(23, 59);
            if (topeSalida.isBefore(expiracion)) {
                expiracion = topeSalida;
            }
        }
        if (!expiracion.isAfter(ahora)) {
            expiracion = ahora.plusHours(1);
        }
        reserva.setFechaExpiracion(expiracion);
        reserva.setMontoTotal(montoTotal);

        Reserva guardada = reservaRepository.save(reserva);
        emailService.enviarConfirmacionReserva(usuario.getEmail(), emailService.mapearReserva(guardada));
        return guardada;
    }

    private BigDecimal calcularPrecioPasajero(Paquete paquete, boolean esMenor2) {
        if (!esMenor2) {
            return paquete.getPrecio().setScale(2, RoundingMode.HALF_UP);
        }
        int pct = paquete.getAmbito() == AmbitoPaquete.NACIONAL
                ? properties.getInfante().getPctNacional()
                : properties.getInfante().getPctInternacional();
        return paquete.getPrecio()
                .multiply(BigDecimal.valueOf(pct))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    private String generarCodigoUnico() {
        String codigo;
        do {
            codigo = CodigoUtil.generarCodigoReserva();
        } while (reservaRepository.existsByCodigo(codigo));
        return codigo;
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarPorUsuario(Integer idUsuario) {
        List<Reserva> reservas = reservaRepository.findByUsuario(idUsuario);
        reservas.forEach(r -> r.getDetalles().size());
        return reservas;
    }

    @Transactional(readOnly = true)
    public Reserva buscarPorCodigoConDetalles(String codigo) {
        Reserva r = reservaRepository.findByCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada: " + codigo));
        // Inicializar colecciones perezosas dentro de la transacción
        r.getDetalles().forEach(d -> d.getPasajeros().size());
        return r;
    }

    @Transactional(readOnly = true)
    public List<Pago> listarPagosDeReserva(Integer idReserva) {
        return pagoRepository.findByReservaIdReservaOrderByFechaPagoDesc(idReserva);
    }

    @Transactional(readOnly = true)
    public List<Reserva> listarAdmin(EstadoReserva estado) {
        return reservaRepository.findAllAdmin(estado);
    }

    @Transactional
    public void cancelarAdmin(Integer idReserva) {
        Reserva r = reservaRepository.findById(idReserva)
                .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada."));
        if (r.getEstado() == EstadoReserva.PAGADA) {
            throw new IllegalStateException("No se puede cancelar una reserva ya pagada.");
        }
        r.setEstado(EstadoReserva.CANCELADA);
        reservaRepository.save(r);
    }

    // ===== Historial de viajes (calculado en memoria, sin cambios en la base de datos) =====

    @Transactional(readOnly = true)
    public List<Reserva> buscarHistorial(Integer idUsuario, Integer anio, Integer idCiudad) {
        List<Reserva> resultado = reservaRepository.findByUsuario(idUsuario).stream()
                .filter(this::esViajeFinalizado)
                .filter(r -> anio == null || anioCoincide(r, anio))
                .filter(r -> idCiudad == null || ciudadCoincide(r, idCiudad))
                .sorted(Comparator.comparing(this::fechaRetornoPrincipal).reversed())
                .toList();
        // Inicializar asociaciones perezosas antes de salir de la transacción
        resultado.forEach(r -> r.getDetalles().forEach(d -> d.getPaquete().getNombre()));
        return resultado;
    }

    @Transactional(readOnly = true)
    public List<Integer> aniosHistorial(Integer idUsuario) {
        Set<Integer> anios = new LinkedHashSet<>();
        reservaRepository.findByUsuario(idUsuario).stream()
                .filter(this::esViajeFinalizado)
                .forEach(r -> r.getDetalles().forEach(d -> anios.add(d.getPaquete().getFechaSalida().getYear())));
        return anios.stream().sorted(Comparator.reverseOrder()).toList();
    }

    @Transactional(readOnly = true)
    public List<Ciudad> ciudadesHistorial(Integer idUsuario) {
        Map<Integer, Ciudad> mapa = new LinkedHashMap<>();
        reservaRepository.findByUsuario(idUsuario).stream()
                .filter(this::esViajeFinalizado)
                .forEach(r -> r.getDetalles().forEach(d -> {
                    Ciudad ciudad = d.getPaquete().getCiudadDestino();
                    if (ciudad != null) {
                        mapa.putIfAbsent(ciudad.getIdCiudad(), ciudad);
                    }
                }));
        return mapa.values().stream().sorted(Comparator.comparing(Ciudad::getNombre)).toList();
    }

    private boolean esViajeFinalizado(Reserva reserva) {
        return reserva.getEstado() == EstadoReserva.PAGADA
                && !reserva.getDetalles().isEmpty()
                && reserva.getDetalles().stream()
                        .allMatch(d -> d.getPaquete().getFechaRetorno().isBefore(LocalDate.now()));
    }

    private boolean anioCoincide(Reserva reserva, int anio) {
        return reserva.getDetalles().stream()
                .anyMatch(d -> d.getPaquete().getFechaSalida().getYear() == anio);
    }

    private boolean ciudadCoincide(Reserva reserva, Integer idCiudad) {
        return reserva.getDetalles().stream()
                .anyMatch(d -> d.getPaquete().getCiudadDestino() != null
                        && idCiudad.equals(d.getPaquete().getCiudadDestino().getIdCiudad()));
    }

    private LocalDate fechaRetornoPrincipal(Reserva reserva) {
        return reserva.getDetalles().stream()
                .map(d -> d.getPaquete().getFechaRetorno())
                .max(Comparator.naturalOrder())
                .orElse(LocalDate.MIN);
    }
}
