package com.example.viajesajt.service;

import com.example.viajesajt.entity.Ciudad;
import com.example.viajesajt.entity.Hospedaje;
import com.example.viajesajt.repository.CiudadRepository;
import com.example.viajesajt.repository.HospedajeRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HospedajeService {

    private final HospedajeRepository hospedajeRepository;
    private final CiudadRepository ciudadRepository;

    public List<Hospedaje> listarTodos() {
        return hospedajeRepository.findAllConCiudad();
    }

    public List<Hospedaje> listarActivos() {
        return hospedajeRepository.findByActivoTrueOrderByNombreAsc();
    }

    public Optional<Hospedaje> buscarPorId(Integer id) {
        return hospedajeRepository.findById(id);
    }

    @Transactional
    public Hospedaje guardar(Hospedaje hospedaje, Integer idCiudad) {
        Ciudad ciudad = ciudadRepository.findById(idCiudad)
                .orElseThrow(() -> new IllegalArgumentException("Ciudad no encontrada."));
        String nombreLimpio = hospedaje.getNombre().trim();
        hospedaje.setNombre(nombreLimpio);
        hospedaje.setCiudad(ciudad);

        Optional<Hospedaje> existente = hospedajeRepository.findByCiudadIdCiudadAndNombreIgnoreCase(idCiudad, nombreLimpio);
        if (existente.isPresent() && !existente.get().getIdHospedaje().equals(hospedaje.getIdHospedaje())) {
            throw new IllegalArgumentException("Ya existe un hospedaje con ese nombre en la ciudad seleccionada.");
        }
        if (hospedaje.getActivo() == null) {
            hospedaje.setActivo(Boolean.TRUE);
        }
        return hospedajeRepository.save(hospedaje);
    }

    @Transactional
    public void toggleActivo(Integer id) {
        Hospedaje h = hospedajeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Hospedaje no encontrado."));
        h.setActivo(!Boolean.TRUE.equals(h.getActivo()));
        hospedajeRepository.save(h);
    }
}
