package com.example.viajesajt.service;

import com.example.viajesajt.entity.Ciudad;
import com.example.viajesajt.repository.CiudadRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CiudadService {

    private final CiudadRepository ciudadRepository;

    public List<Ciudad> listarTodas() {
        return ciudadRepository.findAllByOrderByNombreAsc();
    }

    public List<Ciudad> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarTodas();
        }
        return ciudadRepository.buscarPorTexto(texto.trim());
    }

    public Optional<Ciudad> buscarPorId(Integer id) {
        return ciudadRepository.findById(id);
    }

    @Transactional
    public Ciudad guardar(Ciudad ciudad) {
        String nombreLimpio = ciudad.getNombre().trim();
        String paisLimpio = ciudad.getPais().trim();
        ciudad.setNombre(nombreLimpio);
        ciudad.setPais(paisLimpio);

        Optional<Ciudad> existente = ciudadRepository.findByNombreIgnoreCaseAndPaisIgnoreCase(nombreLimpio, paisLimpio);
        if (existente.isPresent() && !existente.get().getIdCiudad().equals(ciudad.getIdCiudad())) {
            throw new IllegalArgumentException("Ya existe una ciudad con ese nombre y país.");
        }
        return ciudadRepository.save(ciudad);
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!ciudadRepository.existsById(id)) {
            throw new IllegalArgumentException("La ciudad solicitada no existe.");
        }
        try {
            ciudadRepository.deleteById(id);
            ciudadRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalStateException("No se puede eliminar la ciudad porque está en uso por paquetes, hospedajes o tramos.");
        }
    }
}
