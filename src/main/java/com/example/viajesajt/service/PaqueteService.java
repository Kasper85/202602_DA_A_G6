package com.example.viajesajt.service;

import com.example.viajesajt.entity.Ciudad;
import com.example.viajesajt.entity.Hospedaje;
import com.example.viajesajt.entity.Paquete;
import com.example.viajesajt.entity.PaqueteHospedaje;
import com.example.viajesajt.entity.PaqueteTransporte;
import com.example.viajesajt.entity.Transporte;
import com.example.viajesajt.entity.Usuario;
import com.example.viajesajt.entity.enums.AmbitoPaquete;
import com.example.viajesajt.entity.enums.EstadoPaquete;
import com.example.viajesajt.entity.enums.RegimenHospedaje;
import com.example.viajesajt.entity.enums.TipoHabitacion;
import com.example.viajesajt.entity.enums.TramoTransporte;
import com.example.viajesajt.repository.CiudadRepository;
import com.example.viajesajt.repository.HospedajeRepository;
import com.example.viajesajt.repository.PaqueteHospedajeRepository;
import com.example.viajesajt.repository.PaqueteRepository;
import com.example.viajesajt.repository.PaqueteTransporteRepository;
import com.example.viajesajt.repository.TransporteRepository;
import com.example.viajesajt.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaqueteService {

    private final PaqueteRepository paqueteRepository;
    private final PaqueteTransporteRepository paqueteTransporteRepository;
    private final PaqueteHospedajeRepository paqueteHospedajeRepository;
    private final CiudadRepository ciudadRepository;
    private final TransporteRepository transporteRepository;
    private final HospedajeRepository hospedajeRepository;
    private final UsuarioRepository usuarioRepository;

    public List<Paquete> listarDestacados() {
        return paqueteRepository.findDestacados(EstadoPaquete.DISPONIBLE, PageRequest.of(0, 6));
    }

    public Page<Paquete> buscarCatalogo(String texto, Integer idCiudad, AmbitoPaquete ambito,
                                        BigDecimal precioMin, BigDecimal precioMax,
                                        String orden, int page, int size) {
        Sort sort = Sort.by(Sort.Direction.ASC, "fechaSalida");
        if ("precio_asc".equals(orden)) {
            sort = Sort.by(Sort.Direction.ASC, "precio");
        } else if ("precio_desc".equals(orden)) {
            sort = Sort.by(Sort.Direction.DESC, "precio");
        }
        String textoLimpio = (texto != null && !texto.isBlank()) ? texto.trim() : null;
        return paqueteRepository.buscarCatalogo(
                textoLimpio, idCiudad, ambito, precioMin, precioMax,
                PageRequest.of(Math.max(0, page), size, sort));
    }

    public List<Paquete> listarTodosAdmin() {
        return paqueteRepository.findAllConCiudad();
    }

    public Paquete buscarPorId(Integer id) {
        return paqueteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Paquete turístico no encontrado."));
    }

    public List<PaqueteTransporte> listarTramos(Integer idPaquete) {
        return paqueteTransporteRepository.findByPaqueteOrdenado(idPaquete);
    }

    public List<PaqueteHospedaje> listarHospedajes(Integer idPaquete) {
        return paqueteHospedajeRepository.findByPaqueteOrdenado(idPaquete);
    }

    @Transactional
    public Paquete guardarPaquete(Paquete paquete, Integer idCiudadDestino, Integer idUsuarioCreador) {
        if (paquete.getFechaRetorno().isBefore(paquete.getFechaSalida())) {
            throw new IllegalArgumentException("La fecha de retorno no puede ser anterior a la fecha de salida.");
        }
        if (paquete.getCuposDisponibles() > paquete.getCupoTotal()) {
            throw new IllegalArgumentException("Los cupos disponibles no pueden superar al cupo total.");
        }

        Ciudad destino = ciudadRepository.findById(idCiudadDestino)
                .orElseThrow(() -> new IllegalArgumentException("Ciudad destino no encontrada."));
        Usuario creador = usuarioRepository.findById(idUsuarioCreador)
                .orElseThrow(() -> new IllegalArgumentException("Usuario creador no encontrado."));

        if (paquete.getIdPaquete() != null) {
            Paquete existente = buscarPorId(paquete.getIdPaquete());
            existente.setNombre(paquete.getNombre().trim());
            existente.setDescripcion(paquete.getDescripcion());
            existente.setCiudadDestino(destino);
            existente.setAmbito(paquete.getAmbito());
            existente.setFechaSalida(paquete.getFechaSalida());
            existente.setFechaRetorno(paquete.getFechaRetorno());
            existente.setPrecio(paquete.getPrecio());
            existente.setCupoTotal(paquete.getCupoTotal());
            existente.setCuposDisponibles(paquete.getCuposDisponibles());
            existente.setEstado(paquete.getEstado());
            if (paquete.getImagenUrl() != null && !paquete.getImagenUrl().isBlank()) {
                existente.setImagenUrl(paquete.getImagenUrl().trim());
            }
            return paqueteRepository.save(existente);
        }

        paquete.setNombre(paquete.getNombre().trim());
        paquete.setCiudadDestino(destino);
        paquete.setUsuarioCreador(creador);
        if (paquete.getImagenUrl() == null || paquete.getImagenUrl().isBlank()) {
            paquete.setImagenUrl("assets/img/hero/hero-home.jpg");
        }
        if (paquete.getEstado() == null) {
            paquete.setEstado(EstadoPaquete.DISPONIBLE);
        }
        return paqueteRepository.save(paquete);
    }

    @Transactional
    public void agregarTramo(Integer idPaquete, Integer idTransporte, Integer idCiudadOrigen, Integer idCiudadDestino,
                             TramoTransporte tramo, Byte orden, String codigoServicio,
                             LocalDateTime fechaHoraSalida, LocalDateTime fechaHoraLlegada) {
        if (idCiudadOrigen.equals(idCiudadDestino)) {
            throw new IllegalArgumentException("La ciudad de origen y destino del tramo deben ser distintas.");
        }
        if (!fechaHoraLlegada.isAfter(fechaHoraSalida)) {
            throw new IllegalArgumentException("La fecha/hora de llegada debe ser posterior a la de salida.");
        }
        if (paqueteTransporteRepository.existsByPaqueteIdPaqueteAndOrden(idPaquete, orden)) {
            throw new IllegalArgumentException("Ya existe un tramo con el orden " + orden + " en este paquete.");
        }

        Paquete paquete = buscarPorId(idPaquete);
        Transporte transporte = transporteRepository.findById(idTransporte)
                .orElseThrow(() -> new IllegalArgumentException("Transporte no encontrado."));
        Ciudad origen = ciudadRepository.findById(idCiudadOrigen)
                .orElseThrow(() -> new IllegalArgumentException("Ciudad origen no encontrada."));
        Ciudad destino = ciudadRepository.findById(idCiudadDestino)
                .orElseThrow(() -> new IllegalArgumentException("Ciudad destino no encontrada."));

        PaqueteTransporte pt = new PaqueteTransporte();
        pt.setPaquete(paquete);
        pt.setTransporte(transporte);
        pt.setCiudadOrigen(origen);
        pt.setCiudadDestino(destino);
        pt.setTramo(tramo);
        pt.setOrden(orden);
        pt.setCodigoServicio(codigoServicio != null && !codigoServicio.isBlank() ? codigoServicio.trim() : null);
        pt.setFechaHoraSalida(fechaHoraSalida);
        pt.setFechaHoraLlegada(fechaHoraLlegada);
        paqueteTransporteRepository.save(pt);
    }

    @Transactional
    public void eliminarTramo(Integer idPaqueteTransporte) {
        paqueteTransporteRepository.deleteById(idPaqueteTransporte);
    }

    @Transactional
    public void agregarHospedaje(Integer idPaquete, Integer idHospedaje,
                                 LocalDate fechaCheckin, LocalDate fechaCheckout,
                                 TipoHabitacion tipoHabitacion, RegimenHospedaje regimen) {
        if (!fechaCheckout.isAfter(fechaCheckin)) {
            throw new IllegalArgumentException("La fecha de check-out debe ser posterior al check-in.");
        }
        Paquete paquete = buscarPorId(idPaquete);
        Hospedaje hospedaje = hospedajeRepository.findById(idHospedaje)
                .orElseThrow(() -> new IllegalArgumentException("Hospedaje no encontrado."));

        PaqueteHospedaje ph = new PaqueteHospedaje();
        ph.setPaquete(paquete);
        ph.setHospedaje(hospedaje);
        ph.setFechaCheckin(fechaCheckin);
        ph.setFechaCheckout(fechaCheckout);
        ph.setTipoHabitacion(tipoHabitacion);
        ph.setRegimen(regimen);
        paqueteHospedajeRepository.save(ph);
    }

    @Transactional
    public void eliminarHospedaje(Integer idPaqueteHospedaje) {
        paqueteHospedajeRepository.deleteById(idPaqueteHospedaje);
    }
}
