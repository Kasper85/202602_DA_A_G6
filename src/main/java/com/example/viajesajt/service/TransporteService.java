package com.example.viajesajt.service;

import com.example.viajesajt.entity.Transporte;
import com.example.viajesajt.repository.TransporteRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransporteService {

    private final TransporteRepository transporteRepository;

    public List<Transporte> listarTodos() {
        return transporteRepository.findAllByOrderByNombreAsc();
    }

    public List<Transporte> listarActivos() {
        return transporteRepository.findByActivoTrueOrderByNombreAsc();
    }

    public Optional<Transporte> buscarPorId(Integer id) {
        return transporteRepository.findById(id);
    }

    @Transactional
    public Transporte guardar(Transporte transporte) {
        String nombreLimpio = transporte.getNombre().trim();
        transporte.setNombre(nombreLimpio);
        Optional<Transporte> existente = transporteRepository.findByNombreIgnoreCase(nombreLimpio);
        if (existente.isPresent() && !existente.get().getIdTransporte().equals(transporte.getIdTransporte())) {
            throw new IllegalArgumentException("Ya existe un transporte con ese nombre.");
        }
        if (transporte.getActivo() == null) {
            transporte.setActivo(Boolean.TRUE);
        }
        return transporteRepository.save(transporte);
    }

    @Transactional
    public void toggleActivo(Integer id) {
        Transporte t = transporteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transporte no encontrado."));
        t.setActivo(!Boolean.TRUE.equals(t.getActivo()));
        transporteRepository.save(t);
    }
}
